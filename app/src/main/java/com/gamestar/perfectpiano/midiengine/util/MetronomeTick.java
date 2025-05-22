package com.gamestar.perfectpiano.midiengine.util;

import com.gamestar.perfectpiano.midiengine.event.MidiEvent;
import com.gamestar.perfectpiano.midiengine.event.meta.TimeSignature;

/* loaded from: classes.dex */
public class MetronomeTick extends MidiEvent {
    private int mCurrentBeat;
    private int mCurrentMeasure;
    private int mMetronomeFrequency;
    private double mMetronomeProgress;
    private final int mResolution;
    private TimeSignature mSignature;

    public MetronomeTick(TimeSignature timeSignature, int i10) {
        super(0L, 0L);
        this.mResolution = i10;
        setTimeSignature(timeSignature);
        this.mCurrentMeasure = 1;
    }

    @Override // java.lang.Comparable
    public int compareTo(MidiEvent midiEvent) {
        return 0;
    }

    public int getBeatNumber() {
        return this.mCurrentBeat + 1;
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.MidiEvent
    public int getEventSize() {
        return 0;
    }

    public int getMeasure() {
        return this.mCurrentMeasure;
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.MidiEvent
    public int getSize() {
        return 0;
    }

    public void onTicksChanged(double d3) {
        this.mMetronomeProgress = d3;
    }

    public void setMetronomeFrequency(int i10) {
        if (i10 != 12) {
            if (i10 != 24) {
                if (i10 != 48) {
                    if (i10 == 96) {
                        this.mMetronomeFrequency = this.mResolution * 4;
                        return;
                    }
                    return;
                }
                this.mMetronomeFrequency = this.mResolution * 2;
                return;
            }
            this.mMetronomeFrequency = this.mResolution;
            return;
        }
        this.mMetronomeFrequency = this.mResolution / 2;
    }

    public void setTimeSignature(TimeSignature timeSignature) {
        this.mSignature = timeSignature;
        this.mCurrentBeat = 0;
        setMetronomeFrequency(timeSignature.getMeter());
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.MidiEvent
    public String toString() {
        return "Metronome: " + this.mCurrentMeasure + "\t" + getBeatNumber();
    }

    public boolean update(double d3) {
        double d10 = this.mMetronomeProgress + d3;
        this.mMetronomeProgress = d10;
        int i10 = this.mMetronomeFrequency;
        if (d10 >= i10) {
            this.mMetronomeProgress = d10 % i10;
            int numerator = (this.mCurrentBeat + 1) % this.mSignature.getNumerator();
            this.mCurrentBeat = numerator;
            if (numerator == 0) {
                this.mCurrentMeasure++;
            }
            return true;
        }
        return false;
    }
}
