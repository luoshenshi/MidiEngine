package com.gamestar.perfectpiano.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.content.res.Configuration;
import androidx.appcompat.widget.AppCompatImageView;

import com.gamestar.perfectpiano.R;


public class GalleryItemView extends AppCompatImageView {

    private float viewWidth;
    private float viewHeight;

    private final Paint textPaint;

    private final String labelText;

    private float textWidth;
    private float textSize;

    private int screenOrientation;

    public GalleryItemView(Context context, String label) {
        super(context);
        this.labelText = label;

        this.textSize = getResources().getDimension(R.dimen.nav_item_text_size);

        this.textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.textPaint.setDither(true);
        this.textPaint.setTextSize(this.textSize);
        this.textPaint.setTypeface(Typeface.DEFAULT);
        this.textPaint.setColor(-1); // White color

        this.textWidth = this.textPaint.measureText(label);
    }

    @Override
    public final void offsetLeftAndRight(int offset) {
        super.offsetLeftAndRight(offset);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float textX = (viewWidth - textWidth) / 2.0f;
        float textY = (screenOrientation == Configuration.ORIENTATION_LANDSCAPE)
                ? (viewHeight * 4.0f) / 5.0f
                : (viewHeight * 0.85f);

        canvas.drawText(labelText, textX, textY, textPaint);
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);

        this.viewWidth = width;
        this.viewHeight = height;

        this.screenOrientation = getResources().getConfiguration().orientation;

        if (screenOrientation == Configuration.ORIENTATION_LANDSCAPE) {
            this.textSize = getResources().getDimension(R.dimen.nav_item_text_size);
        } else {
            this.textSize = getResources().getDimension(R.dimen.nav_item_text_size_port);
        }

        this.textPaint.setTextSize(this.textSize);
        this.textWidth = this.textPaint.measureText(labelText);
    }
}
