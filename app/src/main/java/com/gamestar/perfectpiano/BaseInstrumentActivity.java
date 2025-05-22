package com.gamestar.perfectpiano;

import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import androidx.appcompat.widget.AppCompatImageView;

public abstract class BaseInstrumentActivity extends BaseActivity {

    public static boolean isActive; // Tracks if the activity is active.
    public AppCompatImageView instrumentIcon; // UI element (likely an image representing an instrument).

    @Override
    public final void adjustWindowFlagsForOrientation() {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN);
    }

    /**
     * Abstract method for subclasses to update the UI based on an integer parameter.
     * This could be related to settings, modes, or different instrument types.
     */
    public abstract void updateUI(int value);

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        isActive = true; // Mark activity as active.
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        isActive = false; // Mark activity as inactive.
    }

    @Override
    public void onPause() {
        super.onPause();
        // Pause UI-related animations or interactions if needed.
    }

    @Override
    public final void onRestart() {
        super.onRestart();
        // Optionally refresh UI state when restarting.
    }

    @Override
    public void onResume() {
        super.onResume();
        // Restore UI state when resuming.
    }

    @Override
    public void onStart() {
        super.onStart();
        // Prevent screen from turning off while this activity is visible.
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    @Override
    public void onStop() {
        super.onStop();
        // Allow the screen to turn off when the activity is not visible.
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    @Override
    public final void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            // Adjust system UI visibility when the window gains focus.
            getWindow().getDecorView().setSystemUiVisibility(5894);
            // ⚠️ 5894 is a hardcoded flag. Consider using View.SYSTEM_UI_FLAG constants for clarity.
        }
    }

    /**
     * Abstract method to handle external events (e.g., alarms, notifications, or settings changes).
     */
    public abstract void handleExternalEvent();
}
