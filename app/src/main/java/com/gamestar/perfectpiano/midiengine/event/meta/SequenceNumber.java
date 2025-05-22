package com.gamestar.perfectpiano.midiengine.event.meta;

import com.gamestar.perfectpiano.midiengine.event.MidiEvent;
import com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent;
import com.gamestar.perfectpiano.midiengine.util.VariableLengthInt;
import java.io.IOException;
import java.io.OutputStream;

/* loaded from: classes.dex */
public class SequenceNumber extends MetaEvent {
    private final int mNumber;

    public SequenceNumber(long j2, long j10, int i10) {
        super(j2, j10, 0, new VariableLengthInt(2));
        this.mNumber = i10;
    }

    public static MetaEvent parseSequenceNumber(long j2, long j10, MetaEventData metaEventData) {
        if (metaEventData.length.getValue() != 2) {
            return new GenericMetaEvent(j2, j10, metaEventData);
        }
        byte[] bArr = metaEventData.data;
        return new SequenceNumber(j2, j10, (bArr[0] << 8) + bArr[1]);
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent, com.gamestar.perfectpiano.midiengine.event.MidiEvent
    public int getEventSize() {
        return 5;
    }

    public int getLeastSignificantBits() {
        return this.mNumber & 255;
    }

    public int getMostSignificantBits() {
        return this.mNumber >> 8;
    }

    public int getSequenceNumber() {
        return this.mNumber;
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent
    public void writeToFile(OutputStream outputStream) throws IOException {
        super.writeToFile(outputStream);
        outputStream.write(2);
        outputStream.write(getMostSignificantBits());
        outputStream.write(getLeastSignificantBits());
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
        int i10 = this.mNumber;
        int i11 = ((SequenceNumber) midiEvent).mNumber;
        if (i10 != i11) {
            return i10 < i11 ? -1 : 1;
        }
        return 0;
    }
}
