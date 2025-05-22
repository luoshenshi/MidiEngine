package com.gamestar.perfectpiano.ui;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.gamestar.perfectpiano.R;

/**
 * A custom preference item that consists of an icon and a title.
 */
public class TextPreference extends LinearLayout {

    private ImageView iconView;   // Displays the preference icon
    private TextView titleView;   // Displays the preference title
    private final int iconResId;        // Resource ID for the icon
    private final CharSequence titleText; // Title text

    public TextPreference(Context context, AttributeSet attrs) {
        super(context, attrs);

        // Retrieve custom attributes (icon and title)
        TypedArray styledAttrs = context.obtainStyledAttributes(attrs, new int[]{R.attr.customIcon, R.attr.customTitle});
        this.iconResId = styledAttrs.getResourceId(0, R.drawable.device_manager);
        this.titleText = styledAttrs.getText(1);
        styledAttrs.recycle();

        // Set layout properties
        setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setOrientation(VERTICAL);

        // Inflate layout
        LayoutInflater.from(context).inflate(R.layout.text_prefer_view, this);
    }

    /**
     * Called when the view hierarchy is inflated.
     * Finds the icon and title views and sets their values.
     */
    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        // Initialize UI components
        iconView = findViewById(R.id.item_icon);
        titleView = findViewById(R.id.item_title);

        // Apply attributes
        if (iconView != null) {
            iconView.setImageResource(iconResId);
        }
        if (titleView != null) {
            titleView.setText(titleText);
        }
    }

    /**
     * Updates the icon of the preference item.
     *
     * @param resId The resource ID of the new icon.
     */
    public void setIcon(int resId) {
        if (iconView != null) {
            iconView.setImageResource(resId);
        }
    }

    /**
     * Updates the title of the preference item.
     *
     * @param titleResId The resource ID of the new title string.
     */
    public void setTitle(int titleResId) {
        if (titleView != null) {
            titleView.setText(titleResId);
        }
    }

    /**
     * Updates the title text of the preference item.
     *
     * @param title The new title text.
     */
    public void setTitle(CharSequence title) {
        if (titleView != null) {
            titleView.setText(title);
        }
    }

    /**
     * Sets the color of the title text.
     *
     * @param color The new text color.
     */
    public void setTitleColor(int color) {
        if (titleView != null) {
            titleView.setTextColor(color);
        }
    }
}
