package com.gamestar.perfectpiano.midiengine.event;

import com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent;

/* loaded from: classes.dex */
public class PitchBend extends ChannelEvent {
    public PitchBend(long j2, int i10, int i11, int i12) {
        super(j2, 14, i10, i11, i12);
    }

    public int getBendAmount() {
        return ((this.mValue2 & MetaEvent.SEQUENCER_SPECIFIC) << 7) + this.mValue1;
    }

    public int getLeastSignificantBits() {
        return this.mValue1;
    }

    public int getMostSignificantBits() {
        return this.mValue2;
    }

    public void setBendAmount(int i10) {
        int i11 = i10 & 16383;
        this.mValue1 = i11 & MetaEvent.SEQUENCER_SPECIFIC;
        this.mValue2 = i11 >> 7;
    }

    public void setLeastSignificantBits(int i10) {
        this.mValue1 = i10 & MetaEvent.SEQUENCER_SPECIFIC;
    }

    public void setMostSignificantBits(int i10) {
        this.mValue2 = i10 & MetaEvent.SEQUENCER_SPECIFIC;
    }

    public PitchBend(long j2, long j10, int i10, int i11, int i12) {
        super(j2, j10, 14, i10, i11, i12);
    }
}
