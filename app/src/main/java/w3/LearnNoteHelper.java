package w3;

import com.gamestar.perfectpiano.keyboard.KeyboardsRecordHelper;

/**
 * LearnNoteHelper bridges the recording systems and high-precision playback clocks.
 * Helps synchronize audio buffer processing with OpenGL visual updates.
 */
public interface LearnNoteHelper extends KeyboardsRecordHelper {

    /**
     * Retrieves the current tick count of the playing MIDI file.
     *
     * @return Current playback position in MIDI ticks.
     */
    double getCurrentTicks();

    /**
     * Seeks the audio driver and visual timeline to a specific timestamp.
     *
     * @param targetTicks Target position in MIDI ticks.
     */
    void jumpToTime(double targetTicks);
}