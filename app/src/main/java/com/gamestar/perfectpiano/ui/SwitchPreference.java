package com.gamestar.perfectpiano.ui;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.LinearLayout;

import com.gamestar.perfectpiano.R;

/**
 * A custom preference switch component for enabling/disabling features.
 * It inflates from XML and applies a custom title.
 */
public class SwitchPreference extends LinearLayout {

    private CompoundButton switchButton; // The actual switch component
    private final CharSequence titleText; // The title associated with the switch

    public SwitchPreference(Context context, AttributeSet attrs) {
        super(context, attrs);

        // Retrieve custom attributes (icon and title)
        TypedArray styledAttrs = context.obtainStyledAttributes(attrs, new int[]{R.attr.customIcon, R.attr.customTitle});
        this.titleText = styledAttrs.getText(1);
        styledAttrs.recycle();

        // Set layout properties
        setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setOrientation(VERTICAL);

        // Inflate layout
        LayoutInflater.from(context).inflate(R.layout.switch_preference_view, this);
    }

    /**
     * Called when the view hierarchy is inflated. Finds the switch button and applies the title.
     */
    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        // Find the switch button within the inflated layout
        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            View child = getChildAt(i);
            if (child instanceof CompoundButton) {
                this.switchButton = (CompoundButton) child;
                break;
            }
        }

        // Ensure the switch button is found before proceeding
        if (this.switchButton == null) {
            throw new IllegalStateException("SwitchPreference must contain a CompoundButton (e.g., Switch or CheckBox).");
        }

        // Set title text if available
        if (titleText != null) {
            this.switchButton.setText(titleText);
        }
    }

    /**
     * Sets the checked state of the switch.
     *
     * @param isChecked True to check the switch, false to uncheck it.
     */
    public void setChecked(boolean isChecked) {
        if (switchButton != null) {
            switchButton.setChecked(isChecked);
        }
    }

    /**
     * Sets whether the switch is enabled or disabled.
     *
     * @param isEnabled True to enable, false to disable.
     */
    @Override
    public void setEnabled(boolean isEnabled) {
        if (switchButton != null) {
            switchButton.setEnabled(isEnabled);
        }
    }

    /**
     * Sets the title text for the switch.
     *
     * @param title The title to display.
     */
    public void setTitle(String title) {
        if (switchButton != null) {
            switchButton.setText(title);
        }
    }

    /**
     * Alternative method to set the checked state using a key-value pair.
     *
     * @param key      Unused parameter, retained for compatibility.
     * @param isChecked True to check the switch, false to uncheck it.
     */
    public void setChecked(String key, boolean isChecked) {
        setChecked(isChecked);
    }
}
