package com.gamestar.perfectpiano.learn;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.gamestar.perfectpiano.R;

import java.util.ArrayList;
import java.util.List;

/**
 * A custom view that allows users to select different learning mode settings.
 */
public class LearnModeSettingChildView extends LinearLayout implements View.OnClickListener {

    private TextView titleTextView;
    private TextView descriptionTextView;
    private LearnModeSettingItemView firstItem;
    private LearnModeSettingItemView secondItem;
    private LearnModeSettingItemView thirdItem;
    private int[] itemSummaries;
    private final List<LearnModeSettingItemView> itemViews;
    private OnSettingItemSelectedListener settingItemSelectedListener;

    /**
     * Interface for handling item selection changes.
     */
    public interface OnSettingItemSelectedListener {
        void onItemSelected(int index, LearnModeSettingChildView view);
    }

    public LearnModeSettingChildView(Context context, AttributeSet attrs) {
        super(context, attrs);
        itemSummaries = null;
        itemViews = new ArrayList<>();

        removeAllViews();
        int layoutId = getResources().getConfiguration().orientation == 2
                ? R.layout.learnmode_setting_childview
                : R.layout.learnmode_setting_childview_vertical;
        LayoutInflater.from(context).inflate(layoutId, this);

        setOrientation(LinearLayout.VERTICAL);
        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        titleTextView = findViewById(R.id.setting_pro_title);
        descriptionTextView = findViewById(R.id.setting_pro_desc);
        firstItem = findViewById(R.id.setting_item_1);
        secondItem = findViewById(R.id.setting_item_2);
        thirdItem = findViewById(R.id.setting_item_3);

        itemViews.add(firstItem);
        itemViews.add(secondItem);
        itemViews.add(thirdItem);
    }

    private void setupClickListeners() {
        firstItem.setOnClickListener(this);
        secondItem.setOnClickListener(this);
        thirdItem.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        int selectedIndex = itemViews.indexOf(view);
        if (selectedIndex != -1) {
            setCurrentSelectedItem(selectedIndex);
            if (settingItemSelectedListener != null) {
                settingItemSelectedListener.onItemSelected(selectedIndex, this);
            }
        }
    }

    public void setCurrentSelectedItem(int index) {
        if (index >= 0 && index < itemViews.size()) {
            for (int i = 0; i < itemViews.size(); i++) {
                if (i == index) {
                    itemViews.get(i).setSelected();
                } else {
                    itemViews.get(i).setUnselected();
                }
            }
            updateDescription(itemViews.get(index).getTitle() + ": " + getContext().getString(itemSummaries[index]));
        }
    }

    public void updateDescription(String description) {
        descriptionTextView.setText(description);
    }

    public void setItemsEnabled(boolean isEnabled) {
        for (LearnModeSettingItemView item : itemViews) {
            item.setEnabled(isEnabled);
        }
    }

    public void setItemIcons(int[] icons) {
        firstItem.setIcon(icons[0]);
        secondItem.setIcon(icons[1]);
        thirdItem.setIcon(icons[2]);
    }

    public void setItemSummaries(int[] summaries) {
        this.itemSummaries = summaries;
    }

    public void setItemTitles(int[] titles) {
        firstItem.setTitle(titles[0]);
        secondItem.setTitle(titles[1]);
        thirdItem.setTitle(titles[2]);
    }

    public void setOnSettingItemSelectedListener(OnSettingItemSelectedListener listener) {
        this.settingItemSelectedListener = listener;
    }

    public void setTitle(String title) {
        titleTextView.setText(title);
    }
}
