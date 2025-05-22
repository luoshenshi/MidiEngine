package com.gamestar.perfectpiano.learn;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import com.gamestar.perfectpiano.midiengine.MidiFile;
import com.gamestar.perfectpiano.midiengine.event.MidiEvent;
import com.gamestar.perfectpiano.midiengine.event.meta.TimeSignature;
import com.gamestar.perfectpiano.midiengine.util.MidiEventListener;
import com.gamestar.perfectpiano.midiengine.util.MidiProcessor;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.List;

import i3.Prefs;

/* Handles MIDI file processing and event callbacks */
public final class LearningMidi implements MidiEventListener, MidiProcessor.Callback {

    private Context context;
    private String songPath;
    private MidiProcessor midiProcessor;
    private String songName;
    private int leftKeyIndex;
    private long totalTicks;
    private int noteCount;
    private MidiEventCallback eventCallback;
    private List<TimeSignature> timeSignatures;
    private int currentMeasure;
    private int previousMeasureIndex;
    private int previousMeasureTick;
    private long previousTick;
    private long measureDuration;
    private float playbackSpeed = 1.0f;
    private long lastProcessedTick = 0;

    /* Callback interface for MIDI event handling */
    public interface MidiEventCallback {
        void onMeasureChanged();

        void onStart(int noteCount);

        void onEvent(MidiEvent previousEvent, MidiEvent currentEvent);

        void onStop(boolean completed);
    }

    public LearningMidi(Context context, String songPath, int leftKeyIndex) {
        this.leftKeyIndex = -1;
        if (songPath == null) {
            return;
        }
        this.leftKeyIndex = leftKeyIndex;
        this.context = context;
        this.songPath = songPath;

        Prefs.isMetronomeEnabled(context);
        SharedPreferences.Editor prefsEditor = Prefs.sharedPreferences.edit();
        prefsEditor.putString("last_SONG_path", songPath);
        prefsEditor.apply();

        prefsEditor.putInt("last_SONG_left_key", leftKeyIndex);
        prefsEditor.apply();

        if (songPath.startsWith("file:///android_asset/")) {
            this.songName = songPath.replace("file:///android_asset/", "").substring(9, songPath.lastIndexOf("."));
        } else {
            this.songName = songPath.substring(songPath.lastIndexOf("/") + 1, songPath.lastIndexOf("."));
        }
    }

    /* Loads and initializes the MIDI file */
    public void loadMidiFile(MidiEventCallback callback, boolean simplifyNotes) {
        this.eventCallback = callback;
        MidiFile midiFile = null;

        try {
            if (songPath.startsWith("file:///android_asset/")) {
                InputStream assetStream = context.getAssets().open(songPath.replace("file:///android_asset/", ""));
                midiFile = new MidiFile(assetStream);
            } else {
                midiFile = new MidiFile(new File(songPath));
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (Exception e) {
            Toast.makeText(context, "Error loading MIDI file", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }

        if (midiFile == null) {
            return;
        }

        midiProcessor = new MidiProcessor(midiFile);
        midiProcessor.setSimplify(simplifyNotes);
        noteCount = midiProcessor.mNoteOnCount;
        totalTicks = midiProcessor.getMaxTicks();
        midiProcessor.setBPMScale(playbackSpeed);
        timeSignatures = midiProcessor.getTimeSignatures();

        lastProcessedTick = -1;
        currentMeasure = 0;
        previousMeasureIndex = 0;
        previousMeasureTick = 0;
        previousTick = 0;
        measureDuration = 0;

        midiProcessor.registerEventListener(this, com.gamestar.perfectpiano.midiengine.event.NoteOn.class);
        midiProcessor.registerEventListener(this, com.gamestar.perfectpiano.midiengine.event.NoteOff.class);
        midiProcessor.registerEventListener(this, com.gamestar.perfectpiano.midiengine.event.Controller.class);
        midiProcessor.setCallback(this);
        midiProcessor.start(leftKeyIndex);
    }

    /* Stops MIDI playback */
    public void stopMidi() {
        if (midiProcessor != null && midiProcessor.isRunning()) {
            midiProcessor.stop();
            midiProcessor = null;
        }
    }

    /* Cleans up event listeners and callbacks */
    public void cleanup() {
        if (midiProcessor != null) {
            midiProcessor.unregisterAllEventListeners();
            midiProcessor.setCallback(null);
        }
        eventCallback = null;
    }

    @Override
    public void onEvent(int trackIndex, MidiEvent previousEvent, MidiEvent currentEvent, long tick) {
        if (eventCallback != null) {
            eventCallback.onEvent(previousEvent, currentEvent);
        }
    }

    @Override
    public void onMidiProcessUpdated(long tick) {
        if (Math.abs(tick - lastProcessedTick) < 100) {
            return;
        }

        int measureIndex = 0;
        long measureTick = 0;
        long currentMeasureTicks = 0;

        for (int i = 0; i < timeSignatures.size(); i++) {
            TimeSignature signature = timeSignatures.get(i);
            int measure = signature.getMeasure();
            long tickPos = signature.getTick();
            if (tick < tickPos) {
                break;
            }
            currentMeasureTicks = measure;
            measureTick = tickPos;
            measureIndex = i;
        }

        if (currentMeasureTicks == 0) {
            return;
        }

        if (previousMeasureIndex != measureIndex) {
            if (measureDuration != 0) {
                int updatedMeasure = previousMeasureTick + ((int) ((tick - previousTick) / measureDuration));
                if (updatedMeasure != currentMeasure) {
                    currentMeasure = updatedMeasure;
                    if (eventCallback != null) {
                        eventCallback.onMeasureChanged();
                    }
                }
            }
            previousMeasureTick = currentMeasure;
            previousMeasureIndex = measureIndex;
        } else {
            previousTick = measureTick;
            measureDuration = currentMeasureTicks;
        }

        int updatedMeasure = previousMeasureTick + ((int) ((tick - measureTick) / currentMeasureTicks));
        if (updatedMeasure != currentMeasure) {
            currentMeasure = updatedMeasure;
            if (eventCallback != null) {
                eventCallback.onMeasureChanged();
            }
        }

        lastProcessedTick = tick;
    }

    @Override
    public void onStart(boolean isPlaying, int noteCount) {
        if (eventCallback != null) {
            eventCallback.onStart(noteCount);
        }
    }

    @Override
    public void onStop(boolean completed) {
        if (eventCallback != null) {
            eventCallback.onStop(completed);
        }
    }
}
