package com.gamestar.perfectpiano.keyboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import android.util.SparseIntArray;
import android.view.MotionEvent;
import android.view.View;

import com.gamestar.perfectpiano.midiengine.event.ChannelEvent;
import com.gamestar.perfectpiano.midiengine.event.NoteEvent;
import com.gamestar.perfectpiano.midiengine.event.NoteOff;
import com.gamestar.perfectpiano.midiengine.event.NoteOn;

import h5.MulTracksRecordOut;
import i3.Prefs;
import p3.IUSBMidiMessageListener;
import u5.CustomSparseArray;

import java.util.ArrayList;

/* loaded from: classes.dex */
public abstract class KeyBoards extends View implements KeyBoardsInterface, KeyboardAnimator.KeyboardAnimationListener, SharedPreferences.OnSharedPreferenceChangeListener, IUSBMidiMessageListener {
    public static SparseIntArray INPUT_KEYS_MAP;

    public KeyboardMovedListener keyboardMovedListener;
    public float offsetX;
    public KeyboardAnimator keyboardAnimator;
    public KeyPressListener keyPressListener;
    public MultiPlayListener multiPlayListener;
    public MulTracksRecordOut.RecordTrack recordTrack;

    public final Context context;
    public KeyboardsRecordHelper recordHelper;
    public Vibrator vibrator;
    public VibrationEffect vibrationEffect;
    public boolean isVibratorEnabled;
    public int keyboardChannel;

    public final CustomSparseArray<KeyPressState> keyPressStates;

    public int leftWhiteKeyIndex;
    public int rightWhiteKeyIndex;
    public int leftMidiNote;
    public int rightMidiNote;
    public int visibleWhiteKeys;

    public ArrayList<KeyboardMovedListener> moveListenersA;
    public ArrayList<KeyboardMovedListener> moveListenersB;
    public ArrayList<KeyboardMovedListener> moveListenersC;

    public int viewWidth;
    public int viewHeight;
    public float keyWidth;
    public int keyHeight;
    public boolean isPressureEnabled;
    public float pressureRatioNormal;
    public float pressureRatioMax;
    public int drawLabelType;

    /* loaded from: classes.dex */
    public class AnimationRunnable implements Runnable {
        public final float targetOffsetX;
        public final boolean isFastAnimation;

        public AnimationRunnable(float targetOffsetX, boolean isFastAnimation) {
            this.targetOffsetX = targetOffsetX;
            this.isFastAnimation = isFastAnimation;
        }

        @Override
        public final void run() {
            KeyBoards keyBoards = KeyBoards.this;
            KeyboardAnimator animator = new KeyboardAnimator(keyBoards.offsetX, this.targetOffsetX);
            keyBoards.keyboardAnimator = animator;
            animator.animationListener = keyBoards;

            float durationDivisor = this.isFastAnimation ? 100.0f : 200.0f;
            animator.animationStep = (float) (47.12388980384689d / (durationDivisor * 2.0f));
            animator.animationProgress = 3.1415927f;
            animator.isAnimationComplete = false;
            animator.animationHandler.sendEmptyMessage(101);

            if (animator.animationListener != null) {
                ((KeyBoards) animator.animationListener).postInvalidate();
            }
        }
    }

    public KeyBoards(Context context) {
        super(context);
        this.vibrator = null;
        this.vibrationEffect = null;
        this.isVibratorEnabled = false;
        this.keyPressStates = new CustomSparseArray<>();
        this.offsetX = 0.0f;
        this.keyboardAnimator = null;

        setClickable(true);
        this.context = context;
        this.recordHelper = (KeyboardsRecordHelper) context;
        Prefs.registerPreferenceChangeListener(context, this);

        float pressureRatio = Prefs.getPressureRatio(context);
        this.pressureRatioNormal = pressureRatio;
        this.pressureRatioMax = pressureRatio + 0.1f;

        Prefs.initialize(context);
        this.isPressureEnabled = Prefs.sharedPreferences.getBoolean("PRESSURESTATUS", true);
        this.drawLabelType = Prefs.getDrawLabelType(context);
        this.vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        this.isVibratorEnabled = Prefs.isVibratorEnabled(context);

        this.moveListenersA = new ArrayList<>();
        this.moveListenersB = new ArrayList<>();
        this.moveListenersC = new ArrayList<>();
        this.keyboardChannel = 0;
    }

    public static int getChromaticOffset(int noteIndex) {
        int indexOffset = noteIndex + 9;
        int octaves = indexOffset / 12;
        if (octaves == 0) {
            return noteIndex != 0 ? 1 : 0;
        }
        return ((octaves - 1) * 7) + 2 + KeyBoardsInterface.CHROMATIC_TO_MAJOR_MAP[indexOffset % 12];
    }

    public static SparseIntArray getInputKeysDic() {
        if (INPUT_KEYS_MAP == null) {
            INPUT_KEYS_MAP = new SparseIntArray();
            INPUT_KEYS_MAP.put(29, 60);
            INPUT_KEYS_MAP.put(51, 61);
            INPUT_KEYS_MAP.put(47, 62);
            INPUT_KEYS_MAP.put(33, 63);
            INPUT_KEYS_MAP.put(32, 64);
            INPUT_KEYS_MAP.put(34, 65);
            INPUT_KEYS_MAP.put(48, 66);
            INPUT_KEYS_MAP.put(35, 67);
            INPUT_KEYS_MAP.put(53, 68);
            INPUT_KEYS_MAP.put(36, 69);
            INPUT_KEYS_MAP.put(49, 70);
            INPUT_KEYS_MAP.put(38, 71);
            INPUT_KEYS_MAP.put(39, 72);
            INPUT_KEYS_MAP.put(43, 73);
            INPUT_KEYS_MAP.put(40, 74);
            INPUT_KEYS_MAP.put(44, 75);
            INPUT_KEYS_MAP.put(74, 76);
            INPUT_KEYS_MAP.put(68, 77);
        }
        return INPUT_KEYS_MAP;
    }

    public final void setVisibleKeysAndRecalculate(int keysCount) {
        this.visibleWhiteKeys = keysCount;
        int newRightIndex = this.leftWhiteKeyIndex + keysCount;
        if (newRightIndex > 52) {
            this.rightWhiteKeyIndex = 51;
            this.leftWhiteKeyIndex = (51 - keysCount) + 1;
        } else {
            this.rightWhiteKeyIndex = newRightIndex - 1;
        }
        this.leftMidiNote = getMidiNote(this.leftWhiteKeyIndex);
        this.rightMidiNote = getMidiNote(this.rightWhiteKeyIndex);

        Log.e("KeyBoards", "mRightKey: " + this.rightMidiNote);

        this.keyWidth = (this.viewWidth * 1.0f) / this.visibleWhiteKeys;
        this.keyHeight = this.viewHeight;
        scrollToKey(this.leftWhiteKeyIndex, false, false);
    }

    public final void updateKeys(int leftKey, int visibleKeys) {
        this.leftWhiteKeyIndex = leftKey;
        setVisibleKeysAndRecalculate(visibleKeys);
    }

    public final void scrollToKey(int keyIndex, boolean animate, boolean fastAnimation) {
        float targetOffsetX = keyIndex * this.keyWidth;
        if (this.keyboardAnimator != null && !this.keyboardAnimator.isAnimationComplete) {
            this.keyboardAnimator.isAnimationComplete = true;
            this.keyboardAnimator.animationProgress = 3.1415927f;
            if (this.keyboardAnimator.animationListener != null) {
                this.offsetX = this.keyboardAnimator.endScale;
                postInvalidate();
                if (this.keyboardMovedListener != null) {
                    ((OverviewBar) this.keyboardMovedListener).scrollToPosition(this.offsetX);
                }
                if (this.keyPressListener != null) {
                    this.keyPressListener.onZoom(this.offsetX, this.visibleWhiteKeys);
                }
            }
            this.keyboardAnimator = null;
        }
        if (animate) {
            post(new AnimationRunnable(targetOffsetX, fastAnimation));
            return;
        }
        this.offsetX = targetOffsetX;
        if (this.keyboardMovedListener != null) {
            ((OverviewBar) this.keyboardMovedListener).scrollToPosition(targetOffsetX);
        }
        if (this.keyPressListener != null) {
            this.keyPressListener.onZoom(this.offsetX, this.visibleWhiteKeys);
        }
        postInvalidate();
    }

    @Override
    public abstract int getMidiNote(int i10);

    public final void triggerKeyDown(int midiNote) {
        Log.e("KeyBoards", "Key down: " + midiNote);
        NoteOn noteOn = new NoteOn(0L, 0, midiNote, 120);
        if (this.recordTrack != null) {
            this.recordTrack.addNoteEvent(noteOn);
        } else if (this.recordHelper.isRecordingEnabled()) {
            this.recordHelper.getRecordOutput().sendNoteEvent(midiNote - 21, 9, 120, 0);
        }
    }

    public final void triggerKeyUp(int midiNote) {
        Log.e("KeyBoards", "Key up: " + midiNote);
        NoteOff noteOff = new NoteOff(0L, 0, midiNote, 120);
        if (this.recordTrack != null) {
            this.recordTrack.addNoteEvent(noteOff);
        } else if (this.recordHelper.isRecordingEnabled()) {
            this.recordHelper.getRecordOutput().sendNoteEvent(midiNote - 21, 8, 120, this.keyboardChannel);
        }
    }

    @Override
    public int getCurrentInstrumentType() {
        return 0;
    }

    @Override
    public float getKeyWidth() {
        return this.keyWidth;
    }

    public int getKeyboardChannel() {
        return this.keyboardChannel;
    }

    @Override
    public int getLeftWhiteKeyNum() {
        return this.leftWhiteKeyIndex;
    }

    @Override
    public float getOffsetX() {
        return this.offsetX;
    }

    @Override
    public MulTracksRecordOut.RecordTrack getRecordTrack() {
        return this.recordTrack;
    }

    public int getRightWhiteKeyNum() {
        return this.rightWhiteKeyIndex;
    }

    @Override
    public int getVisibleWhiteKeyNum() {
        return this.visibleWhiteKeys;
    }

    public final void unregisterPrefs() {
        Prefs.initialize(this.context);
        Prefs.sharedPreferences.unregisterOnSharedPreferenceChangeListener(this);
    }

    public final void handleTouchEvent(MotionEvent motionEvent, int pointerIndex) {
        int action = motionEvent.getActionMasked();
        if (action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_DOWN) {
            int idx = (action == MotionEvent.ACTION_POINTER_DOWN) ? motionEvent.getActionIndex() : 0;
            if (findViewForEvent(motionEvent, idx) != null) {
                int pointerId = motionEvent.getPointerId(idx);
                if (!keyPressStates.a(pointerId)) {
                    keyPressStates.put(pointerId, new KeyPressState());
                }
            }
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP) {
            int idx = (action == MotionEvent.ACTION_POINTER_UP) ? motionEvent.getActionIndex() : 0;
            if (findViewForEvent(motionEvent, idx) != null) {
                int pointerId = motionEvent.getPointerId(idx);
                KeyPressState state = keyPressStates.get(pointerId);
                if (state != null) {
                    keyPressStates.remove(pointerId);
                    state.pressStrength = 99;
                    state.touchPressure = 99;
                    state.activeKey = null;
                }
            }
        } else if (action == MotionEvent.ACTION_MOVE) {
            int pointerId = motionEvent.getPointerId(pointerIndex);
            if (findViewForEvent(motionEvent, pointerIndex) != null) {
                if (!keyPressStates.a(pointerId)) {
                    keyPressStates.put(pointerId, new KeyPressState());
                }
            }
        }
    }

    public final void shiftRightPage() {
        if (this.rightWhiteKeyIndex < 52 - this.visibleWhiteKeys) {
            this.leftWhiteKeyIndex += this.visibleWhiteKeys;
            this.rightWhiteKeyIndex += this.visibleWhiteKeys;
        } else if (this.rightWhiteKeyIndex < 51) {
            this.rightWhiteKeyIndex = 51;
            this.leftWhiteKeyIndex = (51 - this.visibleWhiteKeys) + 1;
        }
        this.leftMidiNote = getMidiNote(this.leftWhiteKeyIndex);
        this.rightMidiNote = getMidiNote(this.rightWhiteKeyIndex);
        scrollToKey(this.leftWhiteKeyIndex, true, false);
        if (this.recordHelper.isRecordingEnabled()) {
            this.recordHelper.getRecordOutput().sendNoteEvent(0, 2, 120, this.keyboardChannel);
        }
    }

    public final void shiftLeftPage() {
        if (this.leftWhiteKeyIndex >= this.visibleWhiteKeys) {
            this.leftWhiteKeyIndex -= this.visibleWhiteKeys;
            this.rightWhiteKeyIndex -= this.visibleWhiteKeys;
        } else if (this.leftWhiteKeyIndex > 0) {
            this.leftWhiteKeyIndex = 0;
            this.rightWhiteKeyIndex = this.visibleWhiteKeys - 1;
        }
        this.leftMidiNote = getMidiNote(this.leftWhiteKeyIndex);
        this.rightMidiNote = getMidiNote(this.rightWhiteKeyIndex);
        scrollToKey(this.leftWhiteKeyIndex, true, false);
        if (this.recordHelper.isRecordingEnabled()) {
            this.recordHelper.getRecordOutput().sendNoteEvent(0, 3, 120, this.keyboardChannel);
        }
    }

    public final void shiftRightStep() {
        if (this.rightWhiteKeyIndex < 51) {
            this.leftWhiteKeyIndex++;
            this.rightWhiteKeyIndex++;
        }
        this.leftMidiNote = getMidiNote(this.leftWhiteKeyIndex);
        this.rightMidiNote = getMidiNote(this.rightWhiteKeyIndex);
        scrollToKey(this.leftWhiteKeyIndex, true, true);
        if (this.recordHelper.isRecordingEnabled()) {
            this.recordHelper.getRecordOutput().sendNoteEvent(0, 4, 120, this.keyboardChannel);
        }
    }

    public final void shiftLeftStep() {
        if (this.leftWhiteKeyIndex > 0) {
            this.leftWhiteKeyIndex--;
            this.rightWhiteKeyIndex--;
        }
        this.leftMidiNote = getMidiNote(this.leftWhiteKeyIndex);
        this.rightMidiNote = getMidiNote(this.rightWhiteKeyIndex);
        scrollToKey(this.leftWhiteKeyIndex, true, true);
        if (this.recordHelper.isRecordingEnabled()) {
            this.recordHelper.getRecordOutput().sendNoteEvent(0, 5, 120, this.keyboardChannel);
        }
    }

    public final KeyboardMovedListener findViewForEvent(MotionEvent motionEvent, int pointerIndex) {
        float xPosition = motionEvent.getX(pointerIndex) + this.offsetX;
        float yPosition = motionEvent.getY(pointerIndex);
        return null;
    }

    @Override
    public final void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.save();
        canvas.translate(-this.offsetX, 0.0f);
        canvas.restore();
    }

    @Override
    public final void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        if (key == null) return;
        switch (key) {
            case "PRESSURESTATUS":
                Prefs.initialize(this.context);
                this.isPressureEnabled = Prefs.sharedPreferences.getBoolean("PRESSURESTATUS", true);
                break;
            case "VIBRATOR_STATE":
                this.isVibratorEnabled = Prefs.isVibratorEnabled(this.context);
                break;
            case "KEYSNUMBERLM":
                setVisibleKeysAndRecalculate(Prefs.getKeysNumberForLearningMode(this.context));
                break;
            case "DRAWLABELTYPE":
                this.drawLabelType = Prefs.getDrawLabelType(this.context);
                invalidate();
                break;
            case "KEYSNUMBERSHEET":
                setVisibleKeysAndRecalculate(Prefs.getSheetKeysNumber(this.context));
                break;
            case "PRESSURERATIO":
                float ratio = Prefs.getPressureRatio(this.context);
                this.pressureRatioNormal = ratio;
                this.pressureRatioMax = ratio + 0.1f;
                break;
            case "KEYSNUMBER":
                setVisibleKeysAndRecalculate(Prefs.getKeysNumber(this.context));
                break;
        }
    }

    @Override
    public final void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        this.viewWidth = w;
        this.viewHeight = h;
        this.keyWidth = (w * 1.0f) / this.visibleWhiteKeys;
        this.keyHeight = h;
        scrollToKey(this.leftWhiteKeyIndex, false, false);
    }

    @Override
    public final boolean onTouchEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == MotionEvent.ACTION_POINTER_DOWN || actionMasked == MotionEvent.ACTION_DOWN) {
            int pointerIndex = (actionMasked == MotionEvent.ACTION_POINTER_DOWN) ? motionEvent.getActionIndex() : 0;
            if (findViewForEvent(motionEvent, pointerIndex) != null) {
                int pointerId = motionEvent.getPointerId(pointerIndex);
                if (!this.keyPressStates.a(pointerId)) {
                    this.keyPressStates.put(pointerId, new KeyPressState());
                }
            } else {
                Log.e("KeyBoard", "can't find view");
            }
        } else if (actionMasked == MotionEvent.ACTION_UP || actionMasked == MotionEvent.ACTION_POINTER_UP) {
            int pointerIndex = (actionMasked == MotionEvent.ACTION_POINTER_UP) ? motionEvent.getActionIndex() : 0;
            if (findViewForEvent(motionEvent, pointerIndex) != null) {
                int pointerId = motionEvent.getPointerId(pointerIndex);
                KeyPressState state = this.keyPressStates.get(pointerId);
                if (state != null) {
                    this.keyPressStates.remove(pointerId);
                    state.pressStrength = 99;
                    state.touchPressure = 99;
                    state.activeKey = null;
                }
            }
        } else if (actionMasked == MotionEvent.ACTION_MOVE) {
            for (int i = 0; i < motionEvent.getPointerCount(); i++) {
                if (findViewForEvent(motionEvent, i) == null) break;
                int pointerId = motionEvent.getPointerId(i);
                if (!this.keyPressStates.a(pointerId)) {
                    this.keyPressStates.put(pointerId, new KeyPressState());
                }
            }
        }
        return true;
    }

    public final void handleChannelEvent(ChannelEvent channelEvent) {
        int type = channelEvent.getType();
        switch(type) {
            case 2:
                shiftRightPage();
                break;
            case 3:
                shiftLeftPage();
                break;
            case 4:
                shiftRightStep();
                break;
            case 5:
                shiftLeftStep();
                break;
            case 6:
                jumpToNote(((NoteEvent) channelEvent)._noteIndex);
                break;
        }
    }

    public final void jumpToNote(int noteIndex) {
        if (noteIndex < 0) noteIndex = 0;
        if (noteIndex + this.visibleWhiteKeys > 52) {
            noteIndex = 52 - this.visibleWhiteKeys;
        }
        updateKeys(noteIndex, this.visibleWhiteKeys);
        if (this.recordHelper.isRecordingEnabled()) {
            this.recordHelper.getRecordOutput().sendNoteEvent(noteIndex, 6, 120, this.keyboardChannel);
        }
    }

    public final int getScrollDirection(int midiNote) {
        if (midiNote < this.leftMidiNote) {
            return midiNote - this.leftMidiNote;
        }
        if (midiNote > this.rightMidiNote) {
            return midiNote - this.rightMidiNote;
        }
        return 0;
    }

    @Override
    public void setKeyboardChannel(int channel) {
        this.keyboardChannel = channel;
    }

    @Override
    public void setOnMovedListener(KeyboardMovedListener listener) {
        this.keyboardMovedListener = listener;
    }

    @Override
    public void setOnMultiPlayListener(MultiPlayListener listener) {
        this.multiPlayListener = listener;
    }

    @Override
    public void setOnPressKeyListener(KeyPressListener listener) {
        this.keyPressListener = listener;
    }

    public final void updateOffsetX(float newOffsetX) {
        if (this.keyboardAnimator != null && !this.keyboardAnimator.isAnimationComplete) {
            this.keyboardAnimator.isAnimationComplete = true;
            this.keyboardAnimator.animationProgress = 3.1415927f;
            if (this.keyboardAnimator.animationListener != null) {
                this.offsetX = this.keyboardAnimator.endScale;
                postInvalidate();
                if (this.keyboardMovedListener != null) {
                    ((OverviewBar) this.keyboardMovedListener).scrollToPosition(this.offsetX);
                }
                if (this.keyPressListener != null) {
                    this.keyPressListener.onZoom(this.offsetX, this.visibleWhiteKeys);
                }
            }
            this.keyboardAnimator = null;
        }
        this.offsetX = newOffsetX;

        int offsetIndex = (int) (newOffsetX / this.keyWidth);
        if (newOffsetX % this.keyWidth > this.keyWidth / 2.0f) {
            offsetIndex++;
        }
        if (newOffsetX <= 0.0f) {
            this.offsetX = 0.0f;
            offsetIndex = 0;
        }

        int maxIndex = 52 - this.visibleWhiteKeys;
        float maxOffset = maxIndex * this.keyWidth;
        if (this.offsetX >= maxOffset) {
            this.offsetX = maxOffset;
            offsetIndex = maxIndex;
        }

        this.leftWhiteKeyIndex = offsetIndex;
        int nextRightIndex = offsetIndex + this.visibleWhiteKeys;

        if (nextRightIndex > 52) {
            this.rightWhiteKeyIndex = 51;
            this.leftWhiteKeyIndex = (51 - this.visibleWhiteKeys) + 1;
        } else {
            this.rightWhiteKeyIndex = nextRightIndex - 1;
        }

        this.leftMidiNote = getMidiNote(this.leftWhiteKeyIndex);
        this.rightMidiNote = getMidiNote(this.rightWhiteKeyIndex);

        postInvalidate();
        if (this.keyboardMovedListener != null) {
            ((OverviewBar) this.keyboardMovedListener).scrollToPosition(this.offsetX);
        }
        if (this.keyPressListener != null) {
            this.keyPressListener.onZoom(this.offsetX, this.visibleWhiteKeys);
        }
        if (this.recordHelper.isRecordingEnabled()) {
            this.recordHelper.getRecordOutput().sendNoteEvent(offsetIndex, 6, 120, this.keyboardChannel);
        }
    }

    @Override
    public View getView() {
        return this;
    }
}