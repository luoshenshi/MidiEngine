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

/**
 * A custom preference view with a title and two buttons for incrementing and decrementing a value.
 * This view is typically used for adjusting tempo, volume, or other numerical settings.
 */
public class AddAndSubPreference extends LinearLayout {

    // Title text view
    private TextView titleTextView;

    // Title string
    private CharSequence title;

    // Buttons for increasing and decreasing the value
    private ImageButton increaseButton;
    private ImageButton decreaseButton;

    // Listener for handling button clicks
    private UpdateSidebar updateSidebarListener;

    public AddAndSubPreference(Context context, AttributeSet attrs) {
        super(context, attrs);

        // Retrieve custom attributes from XML
        TypedArray attributes = context.obtainStyledAttributes(attrs, new int[]{R.attr.customIcon, R.attr.customTitle});
        this.title = attributes.getText(1);
        attributes.recycle();

        // Set layout parameters
        setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setOrientation(VERTICAL);

        // Inflate the layout from XML
        LayoutInflater.from(context).inflate(R.layout.add_sub_preference_view, this);
    }

    /**
     * Sets a listener to handle increase and decrease button actions.
     *
     * @param listener The listener to handle updates.
     */
    public void setUpdateSidebarListener(UpdateSidebar listener) {
        this.updateSidebarListener = listener;
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        // Initialize UI elements
        titleTextView = findViewById(R.id.title);
        increaseButton = findViewById(R.id.add_tempo_bt);
        decreaseButton = findViewById(R.id.sub_tempo_bt);

        // Set title text
        titleTextView.setText(this.title);

        // Attach click listeners to the buttons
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

    /**
     * Updates the title text of this preference.
     *
     * @param title The new title to set.
     */
    public void setTitle(String title) {
        titleTextView.setText(title);
    }

    /**
     * Interface for handling button click events.
     */
    public interface UpdateSidebar {
        void increase();

        void decrease();
    }
}
