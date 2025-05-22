package com.gamestar.perfectpiano;

import com.un4seen.bass.BASS;
import com.un4seen.bass.BASSMIDI;
import com.un4seen.bass.BASSMIDI.BASS_MIDI_FONT;

public class SoundbankPlayer {
    private static boolean bassInitialized = false;
    private final int soundFontHandle;
    private final int midiStream;
    private boolean sustainEnabled = false;

    public SoundbankPlayer(String soundFontPath) {
        // Only initialize BASS if it hasn't been done yet.
        if (!bassInitialized) {
            if (!BASS.BASS_Init(-1, 44100, 0)) {
                throw new RuntimeException("BASS_Init failed! Error: " + BASS.BASS_ErrorGetCode());
            }
            bassInitialized = true;
        }

        // Reduce output buffering for lower latency.
        BASS.BASS_SetConfig(BASS.BASS_CONFIG_BUFFER, 50);
        BASS.BASS_SetConfig(BASS.BASS_CONFIG_UPDATEPERIOD, 5);

        // Load the SoundFont.
        soundFontHandle = BASSMIDI.BASS_MIDI_FontInit(soundFontPath, 0);
        if (soundFontHandle == 0) {
            throw new RuntimeException("Failed to load SoundFont! Error: " + BASS.BASS_ErrorGetCode());
        }

        // Create a MIDI stream with 16 channels; disable system reset events.
        midiStream = BASSMIDI.BASS_MIDI_StreamCreate(16, BASSMIDI.BASS_MIDI_NOSYSRESET, 0);
        if (midiStream == 0) {
            throw new RuntimeException("MIDI Stream Creation Failed! Error: " + BASS.BASS_ErrorGetCode());
        }

        // Assign the SoundFont to the MIDI stream.
        BASS_MIDI_FONT[] fonts = new BASS_MIDI_FONT[1];
        fonts[0] = new BASS_MIDI_FONT();
        fonts[0].font = soundFontHandle;
        fonts[0].preset = -1; // Use all presets.
        fonts[0].bank = 0;
        BASSMIDI.BASS_MIDI_StreamSetFonts(midiStream, fonts, 1);

        // Pre-start the MIDI stream so it’s continuously playing.
        if (!BASS.BASS_ChannelPlay(midiStream, false)) {
            throw new RuntimeException("Failed to start MIDI stream! Error: " + BASS.BASS_ErrorGetCode());
        }
    }


    public void playNote(int noteIndex, int velocity) {
        // Send a MIDI NOTE event on channel 0.
        // For MIDI_EVENT_NOTE, the low byte is the note number and the high byte is the velocity.
        int eventParam = (noteIndex & 0xFF) | ((velocity & 0xFF) << 8);
        BASSMIDI.BASS_MIDI_StreamEvent(midiStream, 0, 1, eventParam);
    }

    public SoundbankPlayer withSustain() {
        this.sustainEnabled = true;
        return this;
    }

    public SoundbankPlayer withoutSustain() {
        this.sustainEnabled = false;
        return this;
    }

    public void stopNote(int noteIndex) {
        // Send a MIDI event to stop (note-off).
        // (Depending on your soundfont, sending just the note value may suffice.)
        BASSMIDI.BASS_MIDI_StreamEvent(midiStream, 0, 1, noteIndex);
    }

    public void release() {
        BASSMIDI.BASS_MIDI_FontFree(soundFontHandle);
        BASS.BASS_Free();
    }
}
