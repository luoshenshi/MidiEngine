package com.gamestar.perfectpiano.keyboard;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import com.gamestar.perfectpiano.BaseInstrumentActivity;
import com.gamestar.perfectpiano.CommonThings;
import com.gamestar.perfectpiano.R;
import com.gamestar.perfectpiano.ui.AddAndSubPreference;
import com.gamestar.perfectpiano.ui.SwitchPreference;
import com.gamestar.perfectpiano.ui.TextPreference;

public class PerfectPianoSidebar extends LinearLayout implements AddAndSubPreference.UpdateSidebar {

    private BaseInstrumentActivity instrumentActivity;
    private TextPreference recordListPreference;
    private TextPreference settingsPreference;
    private SwitchPreference reverbSwitch;
    private SwitchPreference shakeSwitch;
    private SwitchPreference sustainSwitch;
    private SwitchPreference lockSwitch;
    private AddAndSubPreference keyCountPreference;
    public CommonThings.OnCommonThingsChanged commonThingsChanged;

    // Constructors for XML inflation
    public PerfectPianoSidebar(Context context) {
        super(context);
        initializeSidebar(context);
    }

    public PerfectPianoSidebar(Context context, AttributeSet attrs) {
        super(context, attrs);
        initializeSidebar(context);
    }

    public PerfectPianoSidebar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initializeSidebar(context);
    }

    /**
     * Initializes the sidebar, setting up layout and UI components.
     */
    private void initializeSidebar(Context context) {
        if (context instanceof BaseInstrumentActivity) {
            this.instrumentActivity = (BaseInstrumentActivity) context;
        }

        setLayoutParams(new ViewGroup.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        setOrientation(VERTICAL);
        LayoutInflater.from(context).inflate(R.layout.keyboard_sidebar_layout, this);

        initializePreferences();
    }

    /**
     * Initializes UI components and their default states.
     */
    private void initializePreferences() {
        recordListPreference = findViewById(R.id.menu_record_list);
        settingsPreference = findViewById(R.id.menu_setting);
        reverbSwitch = findViewById(R.id.menu_open_reverb);
        shakeSwitch = findViewById(R.id.menu_is_shake);
        sustainSwitch = findViewById(R.id.menu_open_sustain);
        lockSwitch = findViewById(R.id.menu_is_lock);
        keyCountPreference = findViewById(R.id.control_key_num);

        // Set default switch states
        reverbSwitch.setChecked(false);
        shakeSwitch.setChecked(false);
        sustainSwitch.setChecked(false);
        lockSwitch.setChecked(false);

        // Initialize key count display
        keyCountPreference.setTitle("Visible Keys: 14");
        keyCountPreference.setUpdateSidebarListener(this);
    }

    /**
     * Determines whether touch events should be intercepted.
     */
    @Override
    public final boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        return (instrumentActivity != null && !instrumentActivity.isSidebarOpen) || super.onInterceptTouchEvent(motionEvent);
    }

    /**
     * Increases the number of visible keys.
     */
    @Override
    public void increase() {
        CommonThings.increaseKeys();
        updateKeyCountDisplay();
    }

    /**
     * Decreases the number of visible keys.
     */
    @Override
    public void decrease() {
        CommonThings.decreaseKeys();
        updateKeyCountDisplay();
    }

    /**
     * Updates the key count preference title.
     */
    private void updateKeyCountDisplay() {
        keyCountPreference.setTitle("Visible Keys: " + (int) CommonThings.VISIBLE_KEYS);
    }
}
