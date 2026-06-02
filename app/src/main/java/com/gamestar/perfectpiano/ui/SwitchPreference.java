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

public class SwitchPreference extends LinearLayout {

    private CompoundButton switchButton;
    private final CharSequence titleText;

    public SwitchPreference(Context context, AttributeSet attrs) {
        super(context, attrs);

        TypedArray styledAttrs = context.obtainStyledAttributes(attrs, new int[]{R.attr.customIcon, R.attr.customTitle});
        this.titleText = styledAttrs.getText(1);
        styledAttrs.recycle();

        setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setOrientation(VERTICAL);

        LayoutInflater.from(context).inflate(R.layout.switch_preference_view, this);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            View child = getChildAt(i);
            if (child instanceof CompoundButton) {
                this.switchButton = (CompoundButton) child;
                break;
            }
        }

        if (this.switchButton == null) {
            throw new IllegalStateException("SwitchPreference must contain a CompoundButton (e.g., Switch or CheckBox).");
        }

        if (titleText != null) {
            this.switchButton.setText(titleText);
        }
    }

    public void setChecked(boolean isChecked) {
        if (switchButton != null) {
            switchButton.setChecked(isChecked);
        }
    }

    @Override
    public void setEnabled(boolean isEnabled) {
        if (switchButton != null) {
            switchButton.setEnabled(isEnabled);
        }
    }

    public void setTitle(String title) {
        if (switchButton != null) {
            switchButton.setText(title);
        }
    }

    public void setChecked(String key, boolean isChecked) {
        setChecked(isChecked);
    }
}
