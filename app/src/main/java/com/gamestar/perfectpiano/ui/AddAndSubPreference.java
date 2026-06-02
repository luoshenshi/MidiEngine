package com.gamestar.perfectpiano.ui;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.gamestar.perfectpiano.R;

public class AddAndSubPreference extends LinearLayout {

    private TextView titleTextView;

    private final CharSequence title;

    private ImageButton increaseButton;
    private ImageButton decreaseButton;

    private UpdateSidebar updateSidebarListener;

    public AddAndSubPreference(Context context, AttributeSet attrs) {
        super(context, attrs);

        TypedArray attributes = context.obtainStyledAttributes(attrs, new int[]{R.attr.customIcon, R.attr.customTitle});
        this.title = attributes.getText(1);
        attributes.recycle();

        setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setOrientation(VERTICAL);

        LayoutInflater.from(context).inflate(R.layout.add_sub_preference_view, this);
    }

    public void setUpdateSidebarListener(UpdateSidebar listener) {
        this.updateSidebarListener = listener;
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        titleTextView = findViewById(R.id.title);
        increaseButton = findViewById(R.id.add_tempo_bt);
        decreaseButton = findViewById(R.id.sub_tempo_bt);

        titleTextView.setText(this.title);

        increaseButton.setOnClickListener(view -> {
            if (updateSidebarListener != null) {
                updateSidebarListener.increase();
            }
        });

        decreaseButton.setOnClickListener(view -> {
            if (updateSidebarListener != null) {
                updateSidebarListener.decrease();
            }
        });
    }

    public void setTitle(String title) {
        titleTextView.setText(title);
    }

    public interface UpdateSidebar {
        void increase();

        void decrease();
    }
}
