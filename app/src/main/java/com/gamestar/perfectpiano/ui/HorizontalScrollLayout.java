package com.gamestar.perfectpiano.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import android.widget.Scroller;
import com.gamestar.perfectpiano.BaseActivity;

public class HorizontalScrollLayout extends FrameLayout {

    public final Context contextRef;
    public final Scroller scroller;
    public boolean isOpen;
    public int viewWidth;

    public HorizontalScrollLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.isOpen = false;
        this.contextRef = context;
        this.scroller = new Scroller(context);
    }

    /**
     * Closes the sidebar with an optional animation.
     *
     * @param animate true to animate the closing, false for an immediate hide.
     */
    public void closeSidebar(boolean animate) {
        int deltaX = -getScrollX(); // Get current offset to return to position 0.
        int duration = animate ? 200 : 0;
        scroller.startScroll(getScrollX(), 0, deltaX, 0, duration);
        invalidate();
        isOpen = false;
    }

    @Override
    public void computeScroll() {
        if (scroller.computeScrollOffset()) {
            scrollTo(scroller.getCurrX(), scroller.getCurrY());
            postInvalidate();
        }
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN && isOpen) {
            float touchX = event.getX();
            float sidebarEdge = (viewWidth - getScrollX());

            if (touchX > sidebarEdge) {
                // Close sidebar if the user taps outside its area.
                if (contextRef instanceof BaseActivity) {
                    ((BaseActivity) contextRef).hideSidebar(true);
                }
                return true;
            }
        }
        return super.onInterceptTouchEvent(event);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        viewWidth = getMeasuredWidth(); // Store the measured width for future use.
    }
}
