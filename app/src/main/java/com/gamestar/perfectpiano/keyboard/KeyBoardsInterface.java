package com.gamestar.perfectpiano.keyboard;

import android.view.View;

import h5.MulTracksRecordOut;

public interface KeyBoardsInterface {

    // Major scale note intervals
    int[] MAJOR_SCALE_INTERVALS = {0, 2, 4, 6, 7, 9, 11};

    // Natural minor scale note intervals
    int[] NATURAL_MINOR_SCALE_INTERVALS = {0, 2, 4, 5, 7, 9, 11};

    // Mapping between chromatic scale and major scale positions
    int[] CHROMATIC_TO_MAJOR_MAP = {0, 0, 1, 1, 2, 3, 3, 4, 4, 5, 5, 6};

    interface KeyPressListener {
        void onZoom(float scaleFactor, float intensity);

        void updateKeyState(int keyIndex, boolean isPressed);
    }


    interface KeyboardMovedListener {
    }

    class KeyPressState {
        public int keyIndex = -1;  // The index of the pressed key (-1 if none)
        public int pressStrength = 99;  // Strength of the press (default 99)
        public int touchPressure = 99;  // Pressure applied to the key
        public Key activeKey = null;  // The currently active key
        public float velocity = 1.0f;  // Velocity of the key press
    }

    interface MultiPlayListener {
    }

    Key getKey(int keyIndex);


    int getMidiNote(int keyIndex);

    float getKeyWidth();

    int getLeftWhiteKeyNum();

    float getKeyboardOffsetX();

    float getOffsetX();

    MulTracksRecordOut.RecordTrack getRecordTrack();

    View getView();

    int getVisibleWhiteKeyCount();

    int getVisibleWhiteKeyNum();

    void setKeyboardChannel(int channel);

    void setOnMovedListener(KeyboardMovedListener listener);

    void setOnMultiPlayListener(MultiPlayListener listener);

    void setOnPressKeyListener(KeyPressListener listener);
}