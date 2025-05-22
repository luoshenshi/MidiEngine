package com.gamestar.perfectpiano;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import com.gamestar.perfectpiano.ui.HorizontalScrollLayout;
import com.gamestar.perfectpiano.ui.SidebarContentView;

public abstract class BaseActivity extends AbsFragmentActivity {

    // Sidebar view component.
    public SidebarContentView sidebarContentView;

    // Root horizontal scrolling layout that holds the main content.
    public HorizontalScrollLayout horizontalScrollLayout;

    // Flag indicating if the sidebar is currently open.
    public boolean isSidebarOpen;

    /**
     * Hides the sidebar with an optional animation.
     *
     * @param animate true to animate the hiding, false for an immediate change.
     */
    public final void hideSidebar(boolean animate) {
        if (horizontalScrollLayout.isOpen) {
            horizontalScrollLayout.closeSidebar(animate);
            sidebarContentView.animateSidebar(animate);
            isSidebarOpen = horizontalScrollLayout.isOpen;
        }
    }

    /**
     * Toggles the sidebar's visibility.
     * <p>
     * If the sidebar is closed, it starts an animated scroll to open it; if it's open, it hides it.
     * </p>
     */
    public final void toggleSidebar() {
        if (!horizontalScrollLayout.isOpen) {
            // Animate opening the sidebar.
            horizontalScrollLayout.scroller.startScroll(
                    horizontalScrollLayout.getScrollX(), 0,
                    sidebarContentView.getMeasuredWidth(), 0, 200);
            horizontalScrollLayout.invalidate();
            horizontalScrollLayout.isOpen = true;
            sidebarContentView.setVisibility(View.VISIBLE);

            // Animate a slight adjustment for the sidebar content.
            int thirdWidth = sidebarContentView.getMeasuredWidth() / 3;
            sidebarContentView.scroller.startScroll(
                    -thirdWidth, 0, thirdWidth, 0, 200);
            sidebarContentView.invalidate();
            isSidebarOpen = horizontalScrollLayout.isOpen;
        } else {
            // Sidebar is open; hide it with animation.
            horizontalScrollLayout.closeSidebar(true);
            sidebarContentView.animateSidebar(true);
            isSidebarOpen = horizontalScrollLayout.isOpen;
        }
    }

    /**
     * Abstract method to adjust window flags based on the current orientation.
     * <p>
     * Subclasses must implement this to configure the window appropriately.
     * </p>
     */
    public abstract void adjustWindowFlagsForOrientation();

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Inflate and set the base layout for instrument activities.
        setContentView(LayoutInflater.from(this).inflate(R.layout.base_instrument_layout, null));
        // Initialize the sidebar and horizontal scroll layout.
        sidebarContentView = findViewById(R.id.sidebar_contentview);
        horizontalScrollLayout = findViewById(R.id.root);
        isSidebarOpen = horizontalScrollLayout.isOpen;
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // If the back key is pressed while the sidebar is open, hide the sidebar.
        if (keyCode == KeyEvent.KEYCODE_BACK && isSidebarOpen) {
            hideSidebar(true);
            return true;
        }
        // If the menu key is pressed, toggle the sidebar's visibility.
        if (keyCode == KeyEvent.KEYCODE_MENU) {
            toggleSidebar();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public final void setContentView(int layoutResID) {
        setContentView(LayoutInflater.from(this).inflate(layoutResID, null));
    }

    @Override
    public void setContentView(View view) {
        // Wrap the provided view in a FrameLayout with match_parent parameters.
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
        horizontalScrollLayout.removeAllViews();
        horizontalScrollLayout.addView(view, params);
    }
}
