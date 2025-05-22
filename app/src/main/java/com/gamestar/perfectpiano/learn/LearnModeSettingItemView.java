package com.gamestar.perfectpiano.learn;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.gamestar.perfectpiano.R;

/**
 * A custom view representing an individual selectable learning mode setting.
 */
public class LearnModeSettingItemView extends RelativeLayout {

    private ImageView itemIcon;
    private TextView itemTitle;
    private ImageView selectionIndicator;

    public LearnModeSettingItemView(Context context, AttributeSet attrs) {
        super(context, attrs);
        LayoutInflater.from(context).inflate(R.layout.learnmode_setting_item_view, this);
        initializeViews();
        setBackgroundResource(R.drawable.lm_setting_item_bg_selector);
    }

    private void initializeViews() {
        itemIcon = findViewById(R.id.setting_item_icon);
        itemTitle = findViewById(R.id.setting_item_title);
        selectionIndicator = findViewById(R.id.setting_item_select_sign);
        selectionIndicator.setVisibility(View.GONE);
    }

    public String getTitle() {
        return itemTitle.getText().toString();
    }

    public void setIcon(int resourceId) {
        itemIcon.setImageResource(resourceId);
    }

    public void setSelected() {
        selectionIndicator.setVisibility(View.VISIBLE);
    }

    public void setTitle(int titleResId) {
        itemTitle.setText(titleResId);
    }

    public void setUnselected() {
        selectionIndicator.setVisibility(View.GONE);
    }
}
