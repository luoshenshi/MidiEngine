package com.gamestar.perfectpiano.keyboard;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.chengtao.pianoview.view.PianoView;
import com.gamestar.perfectpiano.R;

public class Navigator extends LinearLayout {

    private ImageView fastForwardButton;
    private ImageView rewindButton;
    private OverviewBar overviewBar;
    private PianoView pianoView;

    public Navigator(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    /**
     * Resets the color filter of arrow buttons to default.
     */
    public void resetArrowButtons() {
        fastForwardButton.getBackground().clearColorFilter();
        rewindButton.getBackground().clearColorFilter();
        fastForwardButton.invalidate();
        rewindButton.invalidate();
    }

    public void setPianoView(PianoView pianoView) {
        this.pianoView = pianoView;
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        overviewBar = findViewById(R.id.overview);

        fastForwardButton = findViewById(R.id.ff_arrow);
        fastForwardButton.setOnClickListener(view -> {
            if (pianoView != null) {
                pianoView.scrollSteps(7);
            }
        });

        findViewById(R.id.f_arrow).setOnClickListener(view -> {
            if (pianoView != null) {
                pianoView.scrollSteps(1);
            }
        });

        rewindButton = findViewById(R.id.rr_arrow);
        rewindButton.setOnClickListener(view -> {
            if (pianoView != null) {
                pianoView.scrollSteps(-7);
            }
        });

        findViewById(R.id.r_arrow).setOnClickListener(view -> {
            if (pianoView != null) {
                pianoView.scrollSteps(-1);
            }
        });

        resetArrowButtons();
    }

    public Navigator(Context context, AttributeSet attrs) {
        super(context, attrs);
    }
}
