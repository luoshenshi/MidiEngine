package com.gamestar.perfectpiano.keyboard;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Message;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;

import com.chengtao.pianoview.view.PianoView;
import com.gamestar.perfectpiano.BaseInstrumentActivity;
import com.gamestar.perfectpiano.R;
import com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent;

/**
 * OverviewBar represents the UI component that shows an overview of the piano keys
 * and handles scrolling interaction.
 */
public class OverviewBar extends View {

    private float viewWidth;
    private float viewHeight;
    private float keyWidth;
    private float leftVisibleEdge;
    private float rightVisibleEdge;
    private boolean isFlipped = false;
    private float horizontalMargin;
    private final Paint paint;
    private Bitmap backgroundBitmap;
    private final Paint overlayPaint;
    private final Rect overlayRect;
    private final UpdateHandler updateHandler;
    private float visibleKeys = 10;
    private float defaultKeyWidth = 100;
    private float leftWhiteKeyIndex = 0;
    private boolean isScrolling;
    private PianoView pianoView;

    public OverviewBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.updateHandler = new UpdateHandler();
        this.isScrolling = false;

        // Load the background bitmap
        Bitmap originalBitmap = loadBitmap(getResources(), R.drawable.piano_bar);
        this.backgroundBitmap = isFlipped ? flipBitmap(originalBitmap) : originalBitmap;

        // Load attributes
        TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.OverviewBar);
        this.isFlipped = typedArray.getBoolean(0, false);
        typedArray.recycle();

        // Initialize paints
        this.paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.overlayPaint = new Paint();
        this.overlayPaint.setColor(0xFF000000); // Black color
        this.overlayPaint.setAlpha(MetaEvent.SEQUENCER_SPECIFIC);
        this.overlayRect = new Rect();
    }

    /**
     * Updates the layout and requests a redraw.
     */
    public void updateLayout() {
        recalculateLayout();
        requestLayout();
        invalidate();
    }

    /**
     * Recalculates key dimensions based on view size.
     */
    private void recalculateLayout() {
        float totalWidth = getWidth();
        this.horizontalMargin = (totalWidth * 2.0f) / 33.0f;
        this.keyWidth = (totalWidth - (horizontalMargin * 2.0f)) / 52.0f;

        float leftOffset = leftWhiteKeyIndex * keyWidth;
        this.leftVisibleEdge = leftOffset;
        this.rightVisibleEdge = (visibleKeys * keyWidth) + leftOffset;
    }

    public void setVisibleKeys(float visibleKeys) {
        this.visibleKeys = visibleKeys;
    }

    public void setKeyWidth(float keyWidth) {
        this.defaultKeyWidth = keyWidth;
    }

    public void setLeftWhiteKeyIndex(float index) {
        this.leftWhiteKeyIndex = index;
    }

    public void setPianoView(PianoView pianoView) {
        this.pianoView = pianoView;
    }

    /**
     * Handles UI updates in a separate thread.
     */
    private static class UpdateHandler extends Handler {
        @Override
        public void handleMessage(Message msg) {
            if (msg.what == 1) {
                OverviewBar overviewBar = (OverviewBar) msg.obj;
                overviewBar.requestLayout();
                overviewBar.invalidate();
            }
        }
    }

    /**
     * Scrolls the overview bar based on the provided offset.
     */
    public void scrollToPosition(float offset) {
        float adjustedOffset = (offset * keyWidth) / defaultKeyWidth;
        this.leftVisibleEdge = adjustedOffset;
        this.rightVisibleEdge = (visibleKeys * keyWidth) + adjustedOffset;
        updateHandler.sendEmptyMessage(1);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        invalidate();
        if (BaseInstrumentActivity.isActive) {
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        try {
            // Draw the background
            canvas.drawBitmap(backgroundBitmap, null, new RectF(0, 0, viewWidth, viewHeight), paint);

            // Draw overlay rectangles
            overlayRect.set((int) (leftVisibleEdge + horizontalMargin), 0,
                    (int) (rightVisibleEdge + horizontalMargin), (int) viewHeight);
            canvas.drawRect(horizontalMargin, 0, leftVisibleEdge + horizontalMargin, viewHeight, overlayPaint);
            canvas.drawRect(rightVisibleEdge + horizontalMargin, 0, viewWidth - horizontalMargin, viewHeight, overlayPaint);
        } catch (NullPointerException e) {
            handleBitmapError();
        }
    }

    @Override
    protected void onSizeChanged(int newWidth, int newHeight, int oldWidth, int oldHeight) {
        super.onSizeChanged(newWidth, newHeight, oldWidth, oldHeight);
        this.viewWidth = newWidth;
        this.viewHeight = newHeight;
        recalculateLayout();
        forceLayout();
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        int action = event.getAction();
        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
            float usableWidth = getWidth() - 2 * horizontalMargin;
            float clampedX = Math.max(horizontalMargin, Math.min(x, getWidth() - horizontalMargin));
            float progressRatio = (clampedX - horizontalMargin) / usableWidth;
            float progress = progressRatio * 100f;

            if (pianoView != null) {
                pianoView.scroll(progress);
            }
            return true;
        }
        return super.onTouchEvent(event);
    }

    /**
     * Converts the touch position to a scroll offset.
     */
    private float calculateScrollOffset(float x) {
        return (defaultKeyWidth * ((x - horizontalMargin) - ((visibleKeys * keyWidth) / 2.0f))) / keyWidth;
    }

    /**
     * Clamps the scroll offset to prevent scrolling out of bounds.
     */
    private float clampScrollOffset(float offset) {
        float maxOffset = (52 - leftWhiteKeyIndex) * defaultKeyWidth;
        return Math.max(0, Math.min(offset, maxOffset));
    }

    /**
     * Loads a bitmap resource with proper scaling.
     */
    private static Bitmap loadBitmap(Resources resources, int resId) {
        TypedValue typedValue = new TypedValue();
        resources.openRawResource(resId, typedValue);
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inTargetDensity = typedValue.density;
        return BitmapFactory.decodeResource(resources, resId, options);
    }

    /**
     * Flips the given bitmap vertically.
     */
    private static Bitmap flipBitmap(Bitmap bitmap) {
        Matrix matrix = new Matrix();
        matrix.preRotate(180.0f);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, false);
    }

    /**
     * Handles errors when loading bitmaps.
     */
    private void handleBitmapError() {
        Bitmap fallbackBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.piano_bar);
        this.backgroundBitmap = isFlipped ? flipBitmap(fallbackBitmap) : fallbackBitmap;
    }
}
