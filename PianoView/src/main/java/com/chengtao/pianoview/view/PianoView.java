package com.chengtao.pianoview.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Parcelable;

import androidx.core.content.ContextCompat;

import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.OverScroller;

import com.chengtao.pianoview.R;
import com.chengtao.pianoview.entity.Piano;
import com.chengtao.pianoview.entity.PianoKey;
import com.chengtao.pianoview.listener.OnPianoListener;

import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;

public class PianoView extends View {
    private final static String TAG = "PianoView";
    private Piano piano = null;
    private ArrayList<PianoKey[]> whitePianoKeys;
    private ArrayList<PianoKey[]> blackPianoKeys;
    private final CopyOnWriteArrayList<PianoKey> pressedKeys = new CopyOnWriteArrayList<>();
    private final Paint paint;
    private final RectF square;
    private String[] pianoColors = {"#d4d4d2", "#d1b2b0", "#ffbea2", "#f8efb0", "#b9fcb6", "#80e0da", "#97b7f3", "#e8bee5", "#e4d3e4"};
    private final Context context;
    private int layoutWidth = 0;
    private float scale = 1;
    private OnPianoListener pianoListener;
    private float progress = 0;
    private final boolean isAutoPlaying = false;
    private boolean isInitFinish = false;
    private int minRange = 0;
    private int maxRange = 0;
    private final OverScroller scroller;

    public PianoView(Context context) {
        this(context, null);
    }

    public PianoView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PianoView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.context = context;
        paint = new Paint();
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.FILL);
        square = new RectF();
        scroller = new OverScroller(context);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        Log.e(TAG, "onMeasure");
        Drawable whiteKeyDrawable = ContextCompat.getDrawable(context, R.drawable.white_piano_key);
        int whiteKeyHeight = whiteKeyDrawable.getIntrinsicHeight();
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int heightMode = MeasureSpec.getMode(heightMeasureSpec);
        int height = MeasureSpec.getSize(heightMeasureSpec);
        switch (heightMode) {
            case MeasureSpec.AT_MOST:
                height = Math.min(height, whiteKeyHeight);
                break;
            case MeasureSpec.UNSPECIFIED:
                height = whiteKeyHeight;
                break;
            default:
                break;
        }
        scale = (float) (height - getPaddingTop() - getPaddingBottom()) / (float) (whiteKeyHeight);
        layoutWidth = width - getPaddingLeft() - getPaddingRight();
        setMeasuredDimension(width, height);
    }


    public int getLeftWhiteKeyNum() {
        float scrollX = getScrollX();
        return Math.round(scrollX / piano.whiteKeyWidth);
    }


    public float getVisibleWhiteKeyNum() {
        Log.d(TAG, "visible: " + layoutWidth / piano.whiteKeyWidth);
        return layoutWidth / piano.whiteKeyWidth;
    }

    public float getKeyWidth() {
        Log.d(TAG, "width: " + piano.whiteKeyWidth);
        return piano.whiteKeyWidth;
    }


    @Override
    protected void onDraw(Canvas canvas) {
        if (piano == null) {
            minRange = 0;
            maxRange = layoutWidth;
            piano = new Piano(context, scale);

            whitePianoKeys = piano.getWhitePianoKeys();
            blackPianoKeys = piano.getBlackPianoKeys();
        }
        if (whitePianoKeys != null) {
            for (int i = 0; i < whitePianoKeys.size(); i++) {
                for (PianoKey key : whitePianoKeys.get(i)) {
                    paint.setColor(Color.parseColor(pianoColors[i]));
                    key.getKeyDrawable().draw(canvas);
                    Rect r = key.getKeyDrawable().getBounds();
                    int sideLength = (r.right - r.left) / 2;
                    int left = r.left + sideLength / 2;
                    int top = r.bottom - sideLength - sideLength / 3;
                    int right = r.right - sideLength / 2;
                    int bottom = r.bottom - sideLength / 3;
                    square.set(left, top, right, bottom);
                    canvas.drawRoundRect(square, 6f, 6f, paint);
                    paint.setStrokeWidth(5.0f);
                    paint.setStrokeCap(Paint.Cap.ROUND);
                    paint.setTypeface(Typeface.DEFAULT);
                    paint.setDither(true);
                    paint.setColor(Color.BLACK);
                    paint.setTextSize(sideLength / 2.0f);
                    Paint.FontMetricsInt fontMetrics = paint.getFontMetricsInt();
                    int baseline = (int) ((square.bottom + square.top - fontMetrics.bottom - fontMetrics.top) / 2);
                    paint.setTextAlign(Paint.Align.CENTER);
                    canvas.drawText(key.getLetterName(), square.centerX(), baseline, paint);
                }
            }
        }
        if (blackPianoKeys != null) {
            for (int i = 0; i < blackPianoKeys.size(); i++) {
                for (PianoKey key : blackPianoKeys.get(i)) {
                    key.getKeyDrawable().draw(canvas);
                }
            }
        }
        if (!isInitFinish && piano != null && pianoListener != null) {
            isInitFinish = true;
            pianoListener.onPianoInitFinish();
        }
    }

    private int getNoteIndex(PianoKey key) {
        // Standard MIDI mapping for a full 88-key piano:
        // A0 = 21, A#0 = 22, B0 = 23, then C1 = 24, etc.
        // We assume:
        //   - group 0 contains: white keys: [A0, B0], black keys: [A#0]
        //   - groups >= 1 are full octaves (7 white keys, 5 black keys)
        if (key.getGroup() == 0) {
            // In group 0, we expect:
            // For white keys, position 0 = A0 (21), position 1 = B0 (23)
            if (key.getType() == Piano.PianoKeyType.WHITE) {
                if (key.getPositionOfGroup() == 0) {
                    return 21; // A0
                } else if (key.getPositionOfGroup() == 1) {
                    return 23; // B0
                }
            } else if (key.getType() == Piano.PianoKeyType.BLACK) {
                // Only one black key in group 0: A#0
                return 22; // A#0
            }
        } else {
            // For groups >= 1, group 1 corresponds to the octave C1-B1.
            // Base note for group 1 is C1 which is MIDI note 24.
            int baseNote = 24 + (key.getGroup() - 1) * 12;
            // Offsets within a full octave:
            int[] whiteKeyOffsets = {0, 2, 4, 5, 7, 9, 11};  // C, D, E, F, G, A, B
            int[] blackKeyOffsets = {1, 3, 6, 8, 10};           // C#, D#, F#, G#, A#
            if (key.getType() == Piano.PianoKeyType.WHITE) {
                // Expect positions 0..6 for a full octave white keys.
                return baseNote + whiteKeyOffsets[key.getPositionOfGroup()];
            } else if (key.getType() == Piano.PianoKeyType.BLACK) {
                // Expect positions 0..4 for a full octave black keys.
                return baseNote + blackKeyOffsets[key.getPositionOfGroup()];
            }
        }
        return -1; // error case if key data is inconsistent
    }


    private void processTouchForPointer(MotionEvent event, int pointerIndex) {
        int pointerId = event.getPointerId(pointerIndex);
        int x = (int) event.getX(pointerIndex) + getScrollX();
        int y = (int) event.getY(pointerIndex);

        // Determine which key is currently under the finger.
        PianoKey newKey = null;

        // Check black keys first.
        for (PianoKey[] group : blackPianoKeys) {
            for (PianoKey key : group) {
                if (key.contains(x, y)) {
                    newKey = key;
                    break;
                }
            }
            if (newKey != null) break;
        }

        // If no black key is found, check white keys.
        if (newKey == null) {
            for (PianoKey[] group : whitePianoKeys) {
                for (PianoKey key : group) {
                    if (key.contains(x, y)) {
                        newKey = key;
                        break;
                    }
                }
                if (newKey != null) break;
            }
        }

        // Find the key currently pressed for this pointer.
        PianoKey currentKey = null;
        for (PianoKey key : pressedKeys) {
            if (key.getFingerID() == pointerId) {
                currentKey = key;
                break;
            }
        }

        // If the pointer moved to a different key, update the press state.
        if (newKey != currentKey) {
            // Release the currently pressed key and trigger onKeyUp
            if (currentKey != null) {
                currentKey.getKeyDrawable().setState(new int[]{-android.R.attr.state_pressed});
                invalidate(currentKey.getKeyDrawable().getBounds());
                currentKey.setPressed(false);
                currentKey.resetFingerID();
                pressedKeys.remove(currentKey);

                // Notify listener about key release
                if (pianoListener != null) {
                    pianoListener.onKeyUp(getNoteIndex(currentKey));
                }
            }

            // Press the new key (if any and not already pressed).
            if (newKey != null && !newKey.isPressed()) {
                if (newKey.getType() == Piano.PianoKeyType.BLACK) {
                    handleBlackKeyDown(pointerIndex, event, newKey);
                } else {
                    handleWhiteKeyDown(pointerIndex, event, newKey);
                }
            }
        }
    }


    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
            case MotionEvent.ACTION_MOVE:
                for (int i = 0; i < event.getPointerCount(); i++) {
                    processTouchForPointer(event, i);
                }
                break;
            case MotionEvent.ACTION_POINTER_UP:
                handlePointerUp(event.getPointerId(event.getActionIndex()));
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                handleUp();
                return false;
            default:
                break;
        }
        return true;
    }


    public void touchKey(final int note, int velocity, int duration) {
        // Ensure piano and key arrays are initialized
        if (piano == null) {
            piano = new Piano(context, scale);
            whitePianoKeys = piano.getWhitePianoKeys();
            blackPianoKeys = piano.getBlackPianoKeys();
        }

        PianoKey targetKey = null;

        // Search in white keys first
        if (whitePianoKeys != null) {
            for (PianoKey[] group : whitePianoKeys) {
                for (PianoKey key : group) {
                    if (getNoteIndex(key) == note) {
                        targetKey = key;
                        break;
                    }
                }
                if (targetKey != null) break;
            }
        }

        // If not found, search in black keys
        if (targetKey == null && blackPianoKeys != null) {
            for (PianoKey[] group : blackPianoKeys) {
                for (PianoKey key : group) {
                    if (getNoteIndex(key) == note) {
                        targetKey = key;
                        break;
                    }
                }
                if (targetKey != null) break;
            }
        }

        if (targetKey != null) {
            // If the key is already pressed, release it first so a new click can occur.
            if (targetKey.isPressed()) {
                targetKey.getKeyDrawable().setState(new int[]{-android.R.attr.state_pressed});
                invalidate(targetKey.getKeyDrawable().getBounds());
                targetKey.setPressed(false);
                targetKey.resetFingerID();
                pressedKeys.remove(targetKey);
                if (pianoListener != null) {
                    pianoListener.onKeyUp(getNoteIndex(targetKey));
                }
            }

            // Simulate a key press
            targetKey.getKeyDrawable().setState(new int[]{android.R.attr.state_pressed});
            targetKey.setPressed(true);
            pressedKeys.add(targetKey);
            invalidate(targetKey.getKeyDrawable().getBounds());

            if (pianoListener != null) {
                pianoListener.onKeyDown(getNoteIndex(targetKey), velocity);
            }

            // Release the key after the specified duration
            final PianoKey finalTargetKey = targetKey;
            postDelayed(() -> {
                finalTargetKey.getKeyDrawable().setState(new int[]{-android.R.attr.state_pressed});
                invalidate(finalTargetKey.getKeyDrawable().getBounds());
                finalTargetKey.setPressed(false);
                finalTargetKey.resetFingerID();
                pressedKeys.remove(finalTargetKey);
            }, duration);
        }
    }


    public void releaseKey(int note) {
        if (piano == null) {
            return;
        }

        PianoKey targetKey = null;

        // Search in pressed keys
        for (PianoKey key : pressedKeys) {
            if (getNoteIndex(key) == note) {
                targetKey = key;
                break;
            }
        }

        if (targetKey != null) {
            // Release the key
            targetKey.getKeyDrawable().setState(new int[]{-android.R.attr.state_pressed});
            invalidate(targetKey.getKeyDrawable().getBounds());
            targetKey.setPressed(false);
            targetKey.resetFingerID();
            pressedKeys.remove(targetKey);

            // Notify listener
            if (pianoListener != null) {
                pianoListener.onKeyUp(note);
            }
        }
    }

    public float getKeyPosition(int noteIndex) {
        return getKeyWidth() * (noteIndex - 21);
    }

    public void setVisibleKeys(float visibleKeyCount) {
        if (visibleKeyCount < 1 || visibleKeyCount > Piano.PIANO_NUMS) {
            return; // Prevent invalid values
        }

        // Remember the current leftmost white key before changing the layout
        int leftWhiteKeyNum = getLeftWhiteKeyNum();

        // Get total screen width
        int totalWidth = context.getResources().getDisplayMetrics().widthPixels;

        // Calculate new white key width so that 'visibleKeyCount' keys fit on screen
        float newWhiteKeyWidth = totalWidth / visibleKeyCount;
        float newBlackKeyWidth = (int) (newWhiteKeyWidth * 0.8f); // Black keys are narrower

        // Update instance key widths
        piano.whiteKeyWidth = newWhiteKeyWidth;
        piano.blackKeyWidth = newBlackKeyWidth;

        // Resize white keys
        for (int group = 0; group < whitePianoKeys.size(); group++) {
            PianoKey[] groupKeys = whitePianoKeys.get(group);
            int offset = (group == 0) ? 5 : 0;
            for (int j = 0; j < groupKeys.length; j++) {
                PianoKey key = groupKeys[j];
                float left = (7 * group - 5 + offset + j) * newWhiteKeyWidth;
                float right = (7 * group - 4 + offset + j) * newWhiteKeyWidth;
                key.getKeyDrawable().setBounds((int) left, 0, (int) right, piano.whiteKeyHeight);
                key.setAreaOfKey(new Rect[]{new Rect((int) left, 0, (int) right, piano.whiteKeyHeight)});
            }
        }

        // Resize black keys
        for (int group = 0; group < blackPianoKeys.size(); group++) {
            PianoKey[] groupKeys = blackPianoKeys.get(group);
            for (int j = 0; j < groupKeys.length; j++) {
                PianoKey key = groupKeys[j];
                float center;
                if (group == 0) {
                    center = newWhiteKeyWidth; // Group 0: single black key (A#0)
                } else {
                    switch (j) {
                        case 0:
                            center = (7 * group - 4) * newWhiteKeyWidth;
                            break;
                        case 1:
                            center = (7 * group - 3) * newWhiteKeyWidth;
                            break;
                        case 2:
                            center = (7 * group - 1) * newWhiteKeyWidth;
                            break;
                        case 3:
                            center = (7 * group) * newWhiteKeyWidth;
                            break;
                        case 4:
                            center = (7 * group + 1) * newWhiteKeyWidth;
                            break;
                        default:
                            center = 0;
                            break;
                    }
                }
                float left = center - newBlackKeyWidth / 2;
                float right = left + newBlackKeyWidth;
                key.getKeyDrawable().setBounds((int) left, 0, (int) right, piano.blackKeyHeight);
                key.setAreaOfKey(new Rect[]{new Rect((int) left, 0, (int) right, piano.blackKeyHeight)});
            }
        }

        // Update the total width of the piano
        int totalWhiteKeys = 52;
        piano.pianoWith = totalWhiteKeys * newWhiteKeyWidth;

        // Restore the scroll position to keep the same leftmost white key
        float newScrollX = leftWhiteKeyNum * newWhiteKeyWidth;
        float maxScroll = piano.pianoWith - layoutWidth;
        newScrollX = Math.max(0, Math.min(newScrollX, maxScroll));

        scrollTo((int) newScrollX, 0);
        requestLayout();
        invalidate();
    }


    private void handleDown(int which, MotionEvent event) {
        int x = (int) event.getX(which) + this.getScrollX();
        int y = (int) event.getY(which);

        // First, check black keys
        for (int i = 0; i < blackPianoKeys.size(); i++) {
            for (PianoKey key : blackPianoKeys.get(i)) {
                if (!key.isPressed() && key.contains(x, y)) {
                    handleBlackKeyDown(which, event, key);
                    // If a black key is pressed, return to avoid triggering underlying white key(s)
                    return;
                }
            }
        }

        // Then, check white keys
        for (int i = 0; i < whitePianoKeys.size(); i++) {
            for (PianoKey key : whitePianoKeys.get(i)) {
                if (!key.isPressed() && key.contains(x, y)) {
                    handleWhiteKeyDown(which, event, key);
                    // You might want to return here if you want to only trigger one white key per touch\n                // return;
                }
            }
        }
    }


    private void handleWhiteKeyDown(int which, MotionEvent event, PianoKey key) {
        key.getKeyDrawable().setState(new int[]{android.R.attr.state_pressed});
        key.setPressed(true);
        if (event != null) {
            key.setFingerID(event.getPointerId(which));
        }
        pressedKeys.add(key);
        invalidate(key.getKeyDrawable().getBounds());
        if (pianoListener != null) {
            pianoListener.onKeyDown(getNoteIndex(key), 100);
        } else {
            Log.d(TAG, "handleWhiteKeyDown: got up");
        }
    }

    private void handleBlackKeyDown(int which, MotionEvent event, PianoKey key) {
        key.getKeyDrawable().setState(new int[]{android.R.attr.state_pressed});
        key.setPressed(true);
        if (event != null) {
            key.setFingerID(event.getPointerId(which));
        }
        pressedKeys.add(key);
        invalidate(key.getKeyDrawable().getBounds());
        if (pianoListener != null) {
            pianoListener.onKeyDown(getNoteIndex(key), 100);
        }
    }

    private void handleMove(int which, MotionEvent event) {
        int x = (int) event.getX(which) + this.getScrollX();
        int y = (int) event.getY(which);
        for (PianoKey key : pressedKeys) {
            if (key.getFingerID() == event.getPointerId(which)) {
                if (!key.contains(x, y)) {
                    key.getKeyDrawable().setState(new int[]{-android.R.attr.state_pressed});
                    invalidate(key.getKeyDrawable().getBounds());
                    key.setPressed(false);
                    key.resetFingerID();
                    pressedKeys.remove(key);
                }
            }
        }
    }

    private void handlePointerUp(int pointerId) {
        for (PianoKey key : pressedKeys) {
            if (key.getFingerID() == pointerId) {
                key.setPressed(false);
                key.resetFingerID();
                key.getKeyDrawable().setState(new int[]{-android.R.attr.state_pressed});
                invalidate(key.getKeyDrawable().getBounds());
                pressedKeys.remove(key);
                Log.d(TAG, "handlePointerUp: Got Up");
                break;
            }
        }
    }

    private void handleUp() {
        if (pressedKeys.size() > 0) {
            int noteIndex = 0;
            for (PianoKey key : pressedKeys) {
                noteIndex = getNoteIndex(key);
                key.getKeyDrawable().setState(new int[]{-android.R.attr.state_pressed});
                key.setPressed(false);
                invalidate(key.getKeyDrawable().getBounds());
            }
            pressedKeys.clear();
            pianoListener.onKeyUp(noteIndex);
        }
    }

    public float getPianoWidth() {
        if (piano != null) {
            return piano.getPianoWith();
        }
        return 0;
    }

    public int getLayoutWidth() {
        return layoutWidth;
    }

    public void setPianoColors(String[] pianoColors) {
        if (pianoColors.length == 9) {
            this.pianoColors = pianoColors;
        }
    }

    public interface OnScrollChangeListener {
        void onScrollChanged(int leftWhiteKeyNum);
    }

    private OnScrollChangeListener scrollChangeListener;

    public void setOnScrollChangeListener(OnScrollChangeListener listener) {
        this.scrollChangeListener = listener;
    }

    public void scroll(float progress) {
        // Calculate the scroll ratio from the progress (0.0f to 100.0f)
        float ratio = progress / 100f;
        float maxScroll = getPianoWidth() - getLayoutWidth();
        int x = (int) (ratio * maxScroll);
        minRange = x;
        maxRange = x + getLayoutWidth();
        this.scrollTo(x, 0);
        // Store the progress as a float for finer resolution.
        this.progress = progress;

        if (scrollChangeListener != null) {
            scrollChangeListener.onScrollChanged(getLeftWhiteKeyNum());
        }
    }


    public void scrollSteps(int step) {
        // Ensure piano is initialized
        if (piano == null) {
            piano = new Piano(context, scale);
            whitePianoKeys = piano.getWhitePianoKeys();
            blackPianoKeys = piano.getBlackPianoKeys();
        }

        int currentX = getScrollX();
        float whiteKeyWidth = getKeyWidth();  // Width of one white key

        // Snap current scroll to the nearest white key boundary.
        int currentKeyIndex = Math.round((float) currentX / whiteKeyWidth);

        // Calculate new key index by moving 'step' keys from the snapped index
        int newKeyIndex = currentKeyIndex + step;

        // Calculate the new scroll position from the key index
        float newX = newKeyIndex * whiteKeyWidth;

        // Clamp newX so it doesn't exceed content boundaries
        float maxScroll = getPianoWidth() - getLayoutWidth();
        newX = Math.max(0, Math.min(newX, maxScroll));

        float delta = newX - currentX;
        int duration = 300; // Duration of the smooth scroll in ms

        // Start smooth scroll using OverScroller
        scroller.startScroll(currentX, 0, (int) delta, 0, duration);
        invalidate();
    }

    @Override
    public void computeScroll() {
        if (scroller.computeScrollOffset()) {
            int currentX = scroller.getCurrX();
            scrollTo(currentX, 0);
            // Update the visible range
            minRange = currentX;
            maxRange = currentX + getLayoutWidth();
            // Notify the scroll change listener (overview bar update)
            if (scrollChangeListener != null) {
                scrollChangeListener.onScrollChanged(getLeftWhiteKeyNum());
            }
            postInvalidate(); // Continue animating until finished
        }
    }


    public void setPianoListener(OnPianoListener pianoListener) {
        this.pianoListener = pianoListener;
    }

    private int dpToPx(int dp) {
        DisplayMetrics displayMetrics = getContext().getResources().getDisplayMetrics();
        return Math.round(dp * (displayMetrics.xdpi / DisplayMetrics.DENSITY_DEFAULT));
    }

    private void autoScroll(PianoKey key) {
        if (isAutoPlaying) {
            if (key != null) {
                Rect[] areas = key.getAreaOfKey();
                if (areas != null && areas.length > 0 && areas[0] != null) {
                    int left = areas[0].left, right = key.getAreaOfKey()[0].right;
                    for (int i = 1; i < areas.length; i++) {
                        if (areas[i] != null) {
                            if (areas[i].left < left) {
                                left = areas[i].left;
                            }
                            if (areas[i].right > right) {
                                right = areas[i].right;
                            }
                        }
                    }
                    if (left < minRange || right > maxRange) {
                        int progress = (int) ((float) left * 100 / getPianoWidth());
                        scroll(progress);
                    }
                }
            }
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        layoutWidth = w - getPaddingLeft() - getPaddingRight();
        if (piano == null) {
            // Use the already calculated scale from onMeasure
            piano = new Piano(context, scale);
            whitePianoKeys = piano.getWhitePianoKeys();
            blackPianoKeys = piano.getBlackPianoKeys();
        }
    }


    @Override
    protected void onRestoreInstanceState(Parcelable state) {
        super.onRestoreInstanceState(state);
        postDelayed(() -> scroll(progress), 200);
    }
}
