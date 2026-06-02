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

public class TextPreference extends LinearLayout {

    private ImageView iconView;
    private TextView titleView;
    private final int iconResId;
    private final CharSequence titleText;

    public TextPreference(Context context, AttributeSet attrs) {
        super(context, attrs);

        TypedArray styledAttrs = context.obtainStyledAttributes(attrs, new int[]{R.attr.customIcon, R.attr.customTitle});
        this.iconResId = styledAttrs.getResourceId(0, R.drawable.device_manager);
        this.titleText = styledAttrs.getText(1);
        styledAttrs.recycle();

        setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setOrientation(VERTICAL);

        LayoutInflater.from(context).inflate(R.layout.text_prefer_view, this);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        iconView = findViewById(R.id.item_icon);
        titleView = findViewById(R.id.item_title);

        if (iconView != null) {
            iconView.setImageResource(iconResId);
        }
        if (titleView != null) {
            titleView.setText(titleText);
        }
    }

    public void setIcon(int resId) {
        if (iconView != null) {
            iconView.setImageResource(resId);
        }
    }

    public void setTitle(int titleResId) {
        if (titleView != null) {
            titleView.setText(titleResId);
        }
    }

    public void setTitle(CharSequence title) {
        if (titleView != null) {
            titleView.setText(title);
        }
    }

    public void setTitleColor(int color) {
        if (titleView != null) {
            titleView.setTextColor(color);
        }
    }
}
