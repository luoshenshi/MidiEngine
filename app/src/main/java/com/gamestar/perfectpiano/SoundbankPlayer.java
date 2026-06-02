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
        // LATENCY CONFIGURATION
        if (!bassInitialized) {
            // Request the lowest buffer...
            BASS.BASS_SetConfig(BASS.BASS_CONFIG_BUFFER, 30);

            // Set update period to 5ms (default is 100ms tho)
            BASS.BASS_SetConfig(BASS.BASS_CONFIG_UPDATEPERIOD, 5);

            // Enable Android native low-latency audio path (AAudio / OpenSL ES)
            BASS.BASS_SetConfig(BASS.BASS_CONFIG_DEV_BUFFER, 0);

            if (!BASS.BASS_Init(-1, 44100, 0)) {
                throw new RuntimeException("BASS_Init failed! Error: " + BASS.BASS_ErrorGetCode());
            }
            bassInitialized = true;
        }

        // Load the SoundFont
        soundFontHandle = BASSMIDI.BASS_MIDI_FontInit(soundFontPath, 0);
        if (soundFontHandle == 0) {
            throw new RuntimeException("Failed to load SoundFont! Error: " + BASS.BASS_ErrorGetCode());
        }

        // Create a MIDI stream with 1 channel.
        // Standard MIDI natively handles unlimited polyphony (chords) on a single channel.
        midiStream = BASSMIDI.BASS_MIDI_StreamCreate(1, BASSMIDI.BASS_MIDI_NOSYSRESET, 0);
        if (midiStream == 0) {
            throw new RuntimeException("MIDI Stream Creation Failed! Error: " + BASS.BASS_ErrorGetCode());
        }

        // Assign the SoundFont to the MIDI stream
        BASS_MIDI_FONT[] fonts = new BASS_MIDI_FONT[1];
        fonts[0] = new BASS_MIDI_FONT();
        fonts[0].font = soundFontHandle;
        fonts[0].preset = -1; // Use all presets
        fonts[0].bank = 0;
        BASSMIDI.BASS_MIDI_StreamSetFonts(midiStream, fonts, 1);

        // Pre-start the MIDI stream so it is ready to receive stream events instantly
        if (!BASS.BASS_ChannelPlay(midiStream, false)) {
            throw new RuntimeException("Failed to start MIDI stream! Error: " + BASS.BASS_ErrorGetCode());
        }
    }

    public void playNote(int noteIndex, int velocity) {
        // Trigger note-on event on Channel 0
        // Event 1 is MIDI_EVENT_NOTE. Low byte = noteIndex, High byte = velocity
        int eventParam = (noteIndex & 0xFF) | ((velocity & 0xFF) << 8);
        BASSMIDI.BASS_MIDI_StreamEvent(midiStream, 0, 1, eventParam);
    }

    public void stopNote(int noteIndex) {
        // Trigger note-off event (velocity = 0) on Channel 0
        BASSMIDI.BASS_MIDI_StreamEvent(midiStream, 0, 1, noteIndex);
    }

    public void stopAllNotes() {
        // BASSMIDI Event 120: All Sound Off (Instantly cuts sound, ignoring release/sustain envelopes)
        BASSMIDI.BASS_MIDI_StreamEvent(midiStream, 0, 120, 0);
        // BASSMIDI Event 123: All Notes Off
        BASSMIDI.BASS_MIDI_StreamEvent(midiStream, 0, 123, 0);
    }

    public void setSustain(boolean enabled) {
        if (this.sustainEnabled != enabled) {
            this.sustainEnabled = enabled;
            // MIDI CC 64 (Sustain Pedal): 127 = On, 0 = Off
            // Event 64 is MIDI_EVENT_SUSTAIN in BASSMIDI
            BASSMIDI.BASS_MIDI_StreamEvent(midiStream, 0, 64, enabled ? 127 : 0);
        }
    }

    public SoundbankPlayer withSustain() {
        setSustain(true);
        return this;
    }

    public SoundbankPlayer withoutSustain() {
        setSustain(false);
        return this;
    }

    public void release() {
        // Instantly kill all audio output on this stream
        stopAllNotes();
        BASS.BASS_ChannelStop(midiStream);

        BASS.BASS_StreamFree(midiStream);
        BASSMIDI.BASS_MIDI_FontFree(soundFontHandle);

        BASS.BASS_Free();

        bassInitialized = false;
    }
}