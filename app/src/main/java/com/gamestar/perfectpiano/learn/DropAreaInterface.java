package com.gamestar.perfectpiano.learn;

import com.gamestar.perfectpiano.midiengine.event.MidiEvent;
import com.gamestar.perfectpiano.midiengine.event.NoteEvent;
import com.gamestar.perfectpiano.midiengine.util.MidiProcessor;

/**
 * Interface for handling MIDI drop areas in the learning mode.
 */
public interface DropAreaInterface {

    /**
     * Enum representing the different play modes for MIDI learning.
     */
    enum PlayMode {
        BOTH,   // Both hands
        LEFT,   // Left hand
        RIGHT,  // Right hand
        VOICE;  // Voice-based input

        /**
         * Converts the PlayMode to an integer representation.
         *
         * @return -1 for BOTH, 0 for LEFT, 1 for RIGHT, 3 for VOICE.
         */
        public final int toInt() {
            return switch (this) {
                case LEFT -> 0;
                case RIGHT -> 1;
                case VOICE -> 3;
                default -> -1;
            };
        }
    }

    /**
     * Enum for defining marker positions in learning mode.
     */
    interface Marker {
        enum Position {
            START_A,
            END_B,
            NONE
        }
    }

    /**
     * Initializes the drop area.
     */
    void initializeScene();

    /**
     * Resets the drop area.
     */
    void resetScene();

    /**
     * Clears all active MIDI inputs.
     */
    void clearMidiBuffer();

    /**
     * Handles MIDI note events.
     */
    void enableAutoScrollIfNeeded();

    /**
     * Moves the note area to a specific timestamp.
     *
     * @param timestamp The MIDI timestamp to move to.
     */
    void seekTo(long timestamp);

    /**
     * Sets the play mode (left, right, both, or voice).
     *
     * @param mode The selected play mode.
     */
    void changePlayMode(PlayMode mode);

    /**
     * Enables or disables MIDI processing.
     *
     * @param enabled True to enable, false to disable.
     */
    void toggleMidiProcessing(boolean enabled);

    /**
     * Sets the marker position.
     *
     * @param marker The marker to set.
     */
    void updateMarkerPosition(Marker marker);

    /**
     * Sets the marker position using a specific marker type.
     *
     * @param position The marker position.
     */
    void updateMarkerPosition(Marker.Position position);

    /**
     * Adjusts the playback speed.
     *
     * @param speedFactor The speed factor to apply.
     */
    void adjustPlaybackSpeed(float speedFactor);

    /**
     * Assigns a MIDI processor to this drop area.
     *
     * @param midiProcessor The MIDI processor instance.
     */
    void setMidiProcessor(MidiProcessor midiProcessor);

    /**
     * Starts playback.
     */
    void startPlayback();

    /**
     * Pauses playback.
     */
    void pausePlayback();

    /**
     * Resumes playback.
     */
    void resumePlayback();

    /**
     * Releases resources and cleans up the drop area.
     */
    void release();

    /**
     * Stops playback completely.
     */
    void stopPlayback();

    /**
     * Handles MIDI note and event processing.
     *
     * @param noteEvent The note event to process.
     * @param midiEvent The corresponding MIDI event.
     */
    void processNoteEvent(NoteEvent noteEvent, MidiEvent midiEvent);

    void resumeSurfaceRendering();
}
