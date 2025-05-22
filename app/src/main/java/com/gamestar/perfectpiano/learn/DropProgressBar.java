package com.gamestar.perfectpiano.learn;

import android.content.Context;
import android.content.res.Resources;
import android.view.MotionEvent;
import com.gamestar.opengl.components.Node;
import com.gamestar.opengl.components.RectNode;
import com.gamestar.perfectpiano.R;

/* DropProgressBar: A visual progress indicator for MIDI learning */
public class DropProgressBar {

    public double maxProgress;
    public double currentProgress;

    public final RectNode progressBar;
    public final RectNode loopStartMarker;
    public final RectNode loopEndMarker;

    public DropAreaInterface.Marker.Position currentMarkerPosition;
    public double startOffset;

    public float progressBarWidth = 0.0f;
    public final float progressBarHeight;

    public DropProgressBar(Context context) {
        RectNode progressBar = new RectNode();
        this.progressBar = progressBar;
        progressBar.setAnchorPoint(0.0f, 0.0f);
        progressBar.setLayoutType(Node.LayoutType.WRAP_CONTENT);

        RectNode loopStartMarker = new RectNode();
        this.loopStartMarker = loopStartMarker;
        loopStartMarker.setAnchorPoint(0.0f, 0.0f);
        loopStartMarker.setLayoutType(Node.LayoutType.WRAP_CONTENT);
        loopStartMarker.setHidden(true);

        RectNode loopEndMarker = new RectNode();
        this.loopEndMarker = loopEndMarker;
        loopEndMarker.setAnchorPoint(0.0f, 0.0f);
        loopEndMarker.setLayoutType(Node.LayoutType.WRAP_CONTENT);
        loopEndMarker.setHidden(true);

        this.maxProgress = 10.0d;

        Resources resources = context.getResources();
        int height = resources.getDimensionPixelSize(R.dimen.drop_progressbar_height);
        int progressColor = resources.getColor(R.color.button_white);
        int loopStartColor = resources.getColor(R.color.drop_progressbar_loop_1);
        int loopEndColor = resources.getColor(R.color.drop_progressbar_loop_2);

        float heightFloat = height;
        progressBar.setOriginHeight(heightFloat);
        progressBar.setColor(progressColor);
        loopStartMarker.setOriginHeight(heightFloat);
        loopStartMarker.setColor(loopStartColor);
        loopEndMarker.setOriginHeight(heightFloat);
        loopEndMarker.setColor(loopEndColor);

        this.progressBarHeight = heightFloat;
    }

    public void addToParent(Node parent) {
        parent.addChild(this.progressBar);
        parent.addChild(this.loopStartMarker);
        parent.addChild(this.loopEndMarker);
    }

    public boolean handleTouchEvent(MotionEvent event) {
        return false;
    }

    public void setProgress(double progress) {
        this.currentProgress = progress;
        if (this.maxProgress == 0.0d) {
            return;
        }

        this.progressBar.setScaleX((float) (progress / maxProgress));

        if (this.currentMarkerPosition == DropAreaInterface.Marker.Position.START_A) {
            this.loopStartMarker.setWidth((float) (((this.currentProgress - this.startOffset) / this.maxProgress) * this.progressBarWidth));
        } else if (this.currentMarkerPosition == DropAreaInterface.Marker.Position.END_B) {
            this.loopEndMarker.setWidth((float) (((this.currentProgress - this.startOffset) / this.maxProgress) * this.progressBarWidth));
        }
    }
}
