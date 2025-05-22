package com.gamestar.perfectpiano;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.gamestar.perfectpiano.ui.GalleryItemView;
import com.gamestar.perfectpiano.R;

/**
 * A custom vertical grid view for navigation that displays a two-column grid of items.
 * It draws divider lines and handles item selection via touch events.
 */
public class NavigationVerticalGrideView extends ViewGroup implements View.OnClickListener {

    // Array of resource IDs for string labels (for GalleryItemView)
    private int[] stringResIds;

    // Array of resource IDs for images (for GalleryItemView)
    private int[] imageResIds;

    // Total number of grid items.
    private int itemCount;

    // Width for each grid item.
    private int childWidth;

    // Height for each grid item.
    private int childHeight;

    // Callback interface for item selection.
    private OnItemClickListener onItemClickListener;

    // Paint for drawing divider lines.
    private final Paint dividerPaint;

    // Index of the currently pressed child.
    private int pressedChildIndex;

    /**
     * Runnable used to reset the pressed state after a delay.
     */
    private class ResetPressedStateRunnable implements Runnable {
        private final View childView;

        ResetPressedStateRunnable(View childView) {
            this.childView = childView;
        }

        @Override
        public void run() {
            childView.setPressed(false);
        }
    }

    /**
     * Interface definition for a callback to be invoked when an item is clicked.
     */
    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public NavigationVerticalGrideView(Context context, AttributeSet attrs) {
        super(context, attrs);
        dividerPaint = new Paint();
        dividerPaint.setDither(true);
        dividerPaint.setAntiAlias(true);
        dividerPaint.setColor(0xFF000000); // Black color
        // Use a dimension resource for divider stroke width.
        dividerPaint.setStrokeWidth(getResources().getDimensionPixelSize(R.dimen.nav_divider_width));
        // We will draw custom dividers.
        setWillNotDraw(false);
    }

    @Override
    public void onClick(View view) {
        // Retrieve the position from the view's tag and mark it as selected.
        int position = (Integer) view.getTag();
        setSelect(position);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        // Draw vertical divider line in the center of the view.
        float centerX = getMeasuredWidth() / 2.0f;
        float paddingTop = getPaddingTop();
        float measuredHeight = getMeasuredHeight();
        canvas.drawLine(centerX, paddingTop, centerX, measuredHeight, dividerPaint);

        // Draw two horizontal divider lines at positions childHeight and 2*childHeight.
        float paddingLeft = getPaddingLeft();
        float totalWidth = getMeasuredWidth() + paddingLeft;
        canvas.drawLine(paddingLeft, childHeight, totalWidth, childHeight, dividerPaint);
        float secondRowY = childHeight * 2;
        canvas.drawLine(paddingLeft, secondRowY, totalWidth, secondRowY, dividerPaint);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        // Layout children in a two-column grid.
        // Child index runs from 0 to itemCount - 1.
        for (int index = 0; index < itemCount; index++) {
            // Determine the column (0 for left, 1 for right).
            int column = index % 2;
            int left = column * childWidth;

            // Compute the row index (starting from 0).
            int row = (int) Math.ceil((index + 1) / 2.0);
            int top = (row - 1) * childHeight;

            // Apply padding for the child.
            int padding = childWidth / 8;
            View child = getChildAt(index);
            child.setPadding(padding, padding, padding, padding);
            // Layout the child within its cell.
            child.layout(left, top, left + childWidth, top + childHeight);
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        // Determine the total width and height available.
        int widthSize = MeasureSpec.getSize(widthMeasureSpec);
        int heightSize = MeasureSpec.getSize(heightMeasureSpec);

        // Each child's width is half the total width.
        childWidth = Math.round(widthSize / 2.0f);

        // Calculate number of rows, ensuring at least one row.
        int rows = (itemCount > 0) ? (int) Math.ceil(itemCount / 2.0) : 1;
        // Distribute the height evenly among rows.
        childHeight = heightSize / rows;

        // Measure each child with the calculated dimensions.
        for (int i = 0; i < itemCount; i++) {
            View child = getChildAt(i);
            int childWidthSpec = MeasureSpec.makeMeasureSpec(childWidth, MeasureSpec.EXACTLY);
            int childHeightSpec = MeasureSpec.makeMeasureSpec(childHeight, MeasureSpec.EXACTLY);
            child.measure(childWidthSpec, childHeightSpec);
        }
        setMeasuredDimension(widthSize, heightSize);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getAction() & MotionEvent.ACTION_MASK;
        int selectedIndex = -1;

        switch (action) {
            case MotionEvent.ACTION_DOWN: {
                // Determine which child was touched.
                float x = event.getX(0);
                float y = event.getY(0);
                selectedIndex = computeChildIndexFromCoordinates(x, y);
                if (selectedIndex != -1) {
                    pressedChildIndex = selectedIndex;
                    getChildAt(selectedIndex).setPressed(true);
                }
                break;
            }
            case MotionEvent.ACTION_UP: {
                float x = event.getX();
                // Compute the index based on current coordinates.
                selectedIndex = computeChildIndexFromCoordinates(x, event.getY());
                // Validate the index.
                if (selectedIndex >= 0 && selectedIndex < itemCount) {
                    // If the touched index is different from the previously pressed one, clear the previous state.
                    if (selectedIndex != pressedChildIndex) {
                        getChildAt(pressedChildIndex).setPressed(false);
                    } else {
                        View child = getChildAt(selectedIndex);
                        child.setPressed(true);
                        // Reset pressed state after system-defined pressed duration.
                        postDelayed(new ResetPressedStateRunnable(child), ViewConfiguration.getPressedStateDuration());
                        // Notify the selection.
                        setSelect(selectedIndex);
                    }
                }
                break;
            }
            case MotionEvent.ACTION_CANCEL: {
                // Clear the pressed state if the touch event is canceled.
                if (pressedChildIndex >= 0 && pressedChildIndex < itemCount) {
                    getChildAt(pressedChildIndex).setPressed(false);
                }
                break;
            }
            default:
                break;
        }
        return true;
    }

    /**
     * Helper method to compute the child index based on x and y coordinates.
     */
    private int computeChildIndexFromCoordinates(float x, float y) {
        int column = (int) (x / childWidth); // 0 for left, 1 for right
        int row = (int) (y / childHeight);
        int index = row * 2 + column;
        if (index < 0 || index >= itemCount) {
            return -1;
        }
        return index;
    }

    /**
     * Sets the arrays for string and image resource IDs and creates the child views.
     *
     * @param stringResIds Array of string resource IDs.
     * @param imageResIds  Array of image resource IDs.
     */
    public void setResIdArray(int[] stringResIds, int[] imageResIds) {
        this.stringResIds = stringResIds;
        this.imageResIds = imageResIds;
        // Remove any previous views.
        removeAllViews();
        // The number of items is determined by the length of the string resource array.
        itemCount = stringResIds.length;
        for (int i = 0; i < itemCount; i++) {
            // Create a new GalleryItemView for each item.
            GalleryItemView itemView = new GalleryItemView(getContext(), getResources().getString(stringResIds[i]));
            itemView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            // Use the index as the tag.
            itemView.setTag(i);
            // Set the image resource.
            itemView.setImageResource(imageResIds[i]);
            // Set a ripple background drawable.
            itemView.setBackgroundResource(R.drawable.ripple_grey_rect_drawable);
            // Add the view to the ViewGroup.
            addView(itemView, i);
        }
    }

    /**
     * Notifies the item click callback.
     *
     * @param index Index of the selected item.
     */
    public void setSelect(int index) {
        if (onItemClickListener != null) {
            onItemClickListener.onItemClick(index);
        }
    }

    /**
     * Sets the listener to be notified when an item is selected.
     *
     * @param listener The OnItemClickListener.
     */
    public void setSelectListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }
}
