package com.gamestar.perfectpiano.keyboard;

import android.view.View;

import h5.MulTracksRecordOut;

/**
 * Interface for keyboard-related operations and event handling.
 */
public interface KeyBoardsInterface {

    // Major scale note intervals
    int[] MAJOR_SCALE_INTERVALS = {0, 2, 4, 6, 7, 9, 11};

    // Natural minor scale note intervals
    int[] NATURAL_MINOR_SCALE_INTERVALS = {0, 2, 4, 5, 7, 9, 11};

    // Mapping between chromatic scale and major scale positions
    int[] CHROMATIC_TO_MAJOR_MAP = {0, 0, 1, 1, 2, 3, 3, 4, 4, 5, 5, 6};

    /**
     * Listener for key press events.
     */
    interface KeyPressListener {
        void onZoom(float scaleFactor, float intensity);

        void updateKeyState(int keyIndex, boolean isPressed);
    }

    /**
     * Listener for keyboard movement events.
     */
    interface KeyboardMovedListener {
    }

    /**
     * Represents the state of a key press.
     */
    class KeyPressState {
        public int keyIndex = -1;  // The index of the pressed key (-1 if none)
        public int pressStrength = 99;  // Strength of the press (default 99)
        public int touchPressure = 99;  // Pressure applied to the key
        public Key activeKey = null;  // The currently active key
        public float velocity = 1.0f;  // Velocity of the key press
    }

    /**
     * Listener for multi-play (chord or multiple key press) events.
     */
    interface MultiPlayListener {
    }

    // ==========================
    // Keyboard Interaction Methods
    // ==========================

    /**
     * Retrieves a key at the specified index.
     *
     * @param keyIndex Index of the key
     * @return Key object at the given index
     */
    Key getKey(int keyIndex);

    /**
     * Gets the MIDI note value for a given key index.
     *
     * @param keyIndex Index of the key
     * @return MIDI note value
     */
    int getMidiNote(int keyIndex);

    /**
     * Gets the width of an individual key.
     *
     * @return Width of a key
     */
    float getKeyWidth();

    /**
     * Gets the number of visible white keys from the leftmost position.
     *
     * @return Number of visible white keys
     */
    int getLeftWhiteKeyNum();

    /**
     * Gets the horizontal offset of the keyboard.
     *
     * @return X-axis offset
     */
    float getKeyboardOffsetX();

    // com.gamestar.perfectpiano.keyboard.c
    float getOffsetX();

    /**
     * Retrieves the current recording track.
     *
     * @return Multi-track recording output
     */
    MulTracksRecordOut.RecordTrack getRecordTrack();

    /**
     * Gets the view representing the keyboard.
     *
     * @return Keyboard view
     */
    View getView();

    /**
     * Gets the number of white keys currently visible on the keyboard.
     *
     * @return Number of visible white keys
     */
    int getVisibleWhiteKeyCount();

    // com.gamestar.perfectpiano.keyboard.c
    int getVisibleWhiteKeyNum();

    /**
     * Sets the MIDI channel for the keyboard.
     *
     * @param channel MIDI channel number
     */
    void setKeyboardChannel(int channel);

    /**
     * Sets a listener for keyboard movement events.
     *
     * @param listener Listener for keyboard movements
     */
    void setOnMovedListener(KeyboardMovedListener listener);

    /**
     * Sets a listener for multi-play (chord) events.
     *
     * @param listener Listener for multi-key press events
     */
    void setOnMultiPlayListener(MultiPlayListener listener);

    /**
     * Sets a listener for key press events.
     *
     * @param listener Listener for key presses
     */
    void setOnPressKeyListener(KeyPressListener listener);
}