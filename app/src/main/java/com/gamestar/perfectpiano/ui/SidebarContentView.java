package com.gamestar.perfectpiano.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.FrameLayout;
import android.widget.Scroller;

public class SidebarContentView extends FrameLayout {

    public final Scroller scroller;

    private class ShowSidebarRunnable implements Runnable {
        @Override
        public void run() {
            SidebarContentView.this.setVisibility(VISIBLE);
        }
    }

    public SidebarContentView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.scroller = new Scroller(context);
    }

    public void animateSidebar(boolean isOpening) {
        int sidebarWidth = getMeasuredWidth() / 3;
        int animationTime = isOpening ? 200 : 0;

        // Start scrolling animation
        scroller.startScroll(0, 0, -sidebarWidth, 0, animationTime);
        invalidate();

        // If opening, ensure visibility after animation delay
        if (isOpening) {
            postDelayed(new ShowSidebarRunnable(), animationTime);
        }
    }

    @Override
    public void computeScroll() {
        if (scroller.computeScrollOffset()) {
            scrollTo(scroller.getCurrX(), scroller.getCurrY());
            postInvalidate();
        }
    }
}
