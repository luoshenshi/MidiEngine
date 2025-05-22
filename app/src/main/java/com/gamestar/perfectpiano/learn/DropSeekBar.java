package com.gamestar.perfectpiano.learn;

import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.view.MotionEvent;

import com.gamestar.opengl.GLRect;
import com.gamestar.opengl.components.Node;
import com.gamestar.opengl.components.SpriteNode;
import com.gamestar.perfectpiano.R;

import java.util.ArrayList;

/* DropSeekBar: A draggable seek bar for MIDI playback */
public final class DropSeekBar extends DropProgressBar {

    public final float seekBarHeight;
    public final SpriteNode seekHandle;
    public boolean isDragging;
    public SeekBarListener listener;

    /* Interface for handling seek bar interactions */
    public interface SeekBarListener {
        void onSeekStarted(double progress);
        void onSeeking(double progress);
        void onSeekEnded(double progress);
    }

    public DropSeekBar(Context context) {
        super(context);
        this.isDragging = false;

        float dimensionPixelSize = context.getResources().getDimensionPixelSize(R.dimen.drop_seekbar_height);
        this.seekBarHeight = dimensionPixelSize * 2;

        SpriteNode seekHandle = new SpriteNode("seek_bar_ic.png");
        this.seekHandle = seekHandle;
        seekHandle.setAnchorPoint(0.5f, 0.0f);
        seekHandle.setLayoutType(Node.LayoutType.WRAP_CONTENT);
        seekHandle.setOriginWidth(dimensionPixelSize);
        seekHandle.setOriginHeight(dimensionPixelSize);

        float offsetY = (dimensionPixelSize - this.progressBarHeight) / 2.0f;
        this.progressBar.setY(offsetY);
        this.loopStartMarker.setY(offsetY);
        this.loopEndMarker.setY(offsetY);
    }

    @Override
    public final void addToParent(Node parent) {
        super.addToParent(parent);
        parent.addChild(this.seekHandle);
    }

    @Override
    public final boolean handleTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        int action = event.getAction();

        switch (action) {
            case MotionEvent.ACTION_DOWN:
                if (x > 0 && x < this.progressBarWidth && y > 0 && y < this.seekBarHeight) {
                    this.isDragging = true;
                    notifySeekStarted(x);
                }
                break;

            case MotionEvent.ACTION_MOVE:
                if (this.isDragging) {
                    notifySeeking(x);
                    return true;
                }
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (this.isDragging) {
                    this.isDragging = false;
                    notifySeekEnded(x);
                    return true;
                }
                break;
        }

        return false;
    }

    private void notifySeekStarted(float x) {
        if (this.listener != null) {
            double progress = (x / this.progressBarWidth) * this.maxProgress;
            setProgress(progress);
            listener.onSeekStarted(progress);
        }
    }

    private void notifySeeking(float x) {
        if (this.listener != null) {
            double progress = (x / this.progressBarWidth) * this.maxProgress;
            setProgress(progress);
            listener.onSeeking(progress);
        }
    }

    private void notifySeekEnded(float x) {
        if (this.listener != null) {
            double progress = (x / this.progressBarWidth) * this.maxProgress;
            setProgress(progress);
            listener.onSeekEnded(progress);
        }
    }

    @Override
    public void setProgress(double progress) {
        super.setProgress(progress);
        GLRect rect = this.progressBar.getRect();
        float handleX = rect.getWidth() + rect.getLeft();
        if (handleX >= 0.0f) {
            this.seekHandle.setX(handleX);
        }
    }
}
