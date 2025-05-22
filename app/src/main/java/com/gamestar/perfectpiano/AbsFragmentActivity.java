package com.gamestar.perfectpiano;

import android.annotation.SuppressLint;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;

/* loaded from: classes.dex */
public abstract class AbsFragmentActivity extends ActionBarBaseActivity {

    private void adjustWindowFlagsForOrientation() {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        int orientation = getResources().getConfiguration().orientation;

        if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN);
        } else if (orientation == Configuration.ORIENTATION_PORTRAIT) {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN);
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }
    }

    @SuppressLint("MissingSuperCall")
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        System.out.println("AbsFragmentActivity: onConfigurationChanged");
        adjustWindowFlagsForOrientation();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        adjustWindowFlagsForOrientation();
        super.onCreate(savedInstanceState);
    }
}
