package com.gamestar.perfectpiano.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.content.res.Configuration;
import androidx.appcompat.widget.AppCompatImageView;

import com.gamestar.perfectpiano.R;

/**
 * Custom ImageView that displays an image with a label underneath.
 * Used in the navigation grid for selecting different items.
 */
public class GalleryItemView extends AppCompatImageView {

    // View dimensions
    private float viewWidth;
    private float viewHeight;

    // Paint object for drawing text
    private final Paint textPaint;

    // Label text
    private final String labelText;

    // Text size and width
    private float textWidth;
    private float textSize;

    // Orientation flag (portrait/landscape)
    private int screenOrientation;

    /**
     * Constructor that initializes the view with a given label.
     *
     * @param context The application context.
     * @param label   The text to display under the image.
     */
    public GalleryItemView(Context context, String label) {
        super(context);
        this.labelText = label;

        // Initialize text size
        this.textSize = getResources().getDimension(R.dimen.nav_item_text_size);

        // Setup paint for text rendering
        this.textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.textPaint.setDither(true);
        this.textPaint.setTextSize(this.textSize);
        this.textPaint.setTypeface(Typeface.DEFAULT);
        this.textPaint.setColor(-1); // White color

        // Measure text width
        this.textWidth = this.textPaint.measureText(label);
    }

    /**
     * Ensures the view is redrawn when it is repositioned.
     */
    @Override
    public final void offsetLeftAndRight(int offset) {
        super.offsetLeftAndRight(offset);
        invalidate();
    }

    /**
     * Draws the image and the label text.
     */
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Calculate text position based on orientation
        float textX = (viewWidth - textWidth) / 2.0f;
        float textY = (screenOrientation == Configuration.ORIENTATION_LANDSCAPE)
                ? (viewHeight * 4.0f) / 5.0f
                : (viewHeight * 0.85f);

        // Draw the label text
        canvas.drawText(labelText, textX, textY, textPaint);
    }

    /**
     * Called when the view's size changes (e.g., due to rotation).
     */
    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);

        // Store new width and height
        this.viewWidth = width;
        this.viewHeight = height;

        // Get current screen orientation
        this.screenOrientation = getResources().getConfiguration().orientation;

        // Adjust text size based on orientation
        if (screenOrientation == Configuration.ORIENTATION_LANDSCAPE) {
            this.textSize = getResources().getDimension(R.dimen.nav_item_text_size);
        } else {
            this.textSize = getResources().getDimension(R.dimen.nav_item_text_size_port);
        }

        // Update paint properties
        this.textPaint.setTextSize(this.textSize);
        this.textWidth = this.textPaint.measureText(labelText);
    }
}
