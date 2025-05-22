package com.gamestar.perfectpiano.midiengine.event.meta;

import com.gamestar.perfectpiano.midiengine.event.MidiEvent;
import com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent;
import com.gamestar.perfectpiano.midiengine.util.MidiUtil;
import com.gamestar.perfectpiano.midiengine.util.VariableLengthInt;
import java.io.IOException;
import java.io.OutputStream;

/* loaded from: classes.dex */
public class Tempo extends MetaEvent {
    public static final float DEFAULT_BPM = 120.0f;
    public static final int DEFAULT_MPQN = 500000;
    private float mBPM;
    private int mMPQN;

    public Tempo() {
        this(0L, 0L, DEFAULT_MPQN);
    }

    public static MetaEvent parseTempo(long j2, long j10, MetaEventData metaEventData) {
        if (metaEventData.length.getValue() != 3) {
            return new GenericMetaEvent(j2, j10, metaEventData);
        }
        return new Tempo(j2, j10, MidiUtil.bytesToInt(metaEventData.data, 0, 3));
    }

    public float getBpm() {
        return this.mBPM;
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent, com.gamestar.perfectpiano.midiengine.event.MidiEvent
    public int getEventSize() {
        return 6;
    }

    public int getMpqn() {
        return this.mMPQN;
    }

    public void setBpm(float f7) {
        this.mBPM = f7;
        this.mMPQN = (int) (6.0E7f / f7);
    }

    public void setMpqn(int i10) {
        this.mMPQN = i10;
        this.mBPM = 6.0E7f / i10;
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent
    public void writeToFile(OutputStream outputStream) throws IOException {
        super.writeToFile(outputStream);
        outputStream.write(3);
        outputStream.write(MidiUtil.intToBytes(this.mMPQN, 3));
    }

    public Tempo(long j2, long j10, int i10) {
        super(j2, j10, 81, new VariableLengthInt(3));
        setMpqn(i10);
    }

    @Override // java.lang.Comparable
    public int compareTo(MidiEvent midiEvent) {
        if (this.mTick != midiEvent.getTick()) {
            return this.mTick < midiEvent.getTick() ? -1 : 1;
        }
        if (this.mDelta.getValue() != midiEvent.getDelta()) {
            return ((long) this.mDelta.getValue()) < midiEvent.getDelta() ? 1 : -1;
        }
        if (!(midiEvent instanceof MetaEvent metaEvent)) {
            return -1;
        }
        if (this.mType != metaEvent.mType) {
            if (MetaEvent.mOrderMap == null) {
                MetaEvent.buildOrderMap();
            }
            Integer num = MetaEvent.mOrderMap.get(Integer.valueOf(this.mType));
            Integer num2 = MetaEvent.mOrderMap.get(Integer.valueOf(metaEvent.mType));
            return (num2 != null && num.intValue() < num2.intValue()) ? -1 : 1;
        }
        int i10 = this.mMPQN;
        int i11 = ((Tempo) midiEvent).mMPQN;
        if (i10 != i11) {
            return i10 < i11 ? -1 : 1;
        }
        return 0;
    }
}
