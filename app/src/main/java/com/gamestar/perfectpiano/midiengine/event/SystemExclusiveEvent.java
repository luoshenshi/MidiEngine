package com.gamestar.perfectpiano.midiengine.event;

import com.gamestar.perfectpiano.midiengine.event.meta.EndOfTrack;
import com.gamestar.perfectpiano.midiengine.util.VariableLengthInt;
import java.io.IOException;
import java.io.OutputStream;

/* loaded from: classes.dex */
public class SystemExclusiveEvent extends MidiEvent {
    private byte[] mData;
    private final VariableLengthInt mLength;
    private int mType;

    public SystemExclusiveEvent(int i10, long j2, byte[] bArr) {
        this(i10, j2, 0L, bArr);
    }

    public byte[] getData() {
        return this.mData;
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.MidiEvent
    public int getEventSize() {
        return this.mLength.getByteCount() + 1 + this.mData.length;
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.MidiEvent
    public boolean requiresStatusByte(MidiEvent midiEvent) {
        return true;
    }

    public void setData(byte[] bArr) {
        this.mLength.setValue(bArr.length);
        this.mData = bArr;
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.MidiEvent
    public void writeToFile(OutputStream outputStream, boolean z10) throws IOException {
        super.writeToFile(outputStream, z10);
        outputStream.write(this.mType);
        outputStream.write(this.mLength.getBytes());
        outputStream.write(this.mData);
    }

    public SystemExclusiveEvent(int i10, long j2, long j10, byte[] bArr) {
        super(j2, j10);
        int i11 = i10 & 255;
        this.mType = i11;
        if (i11 != 240 && i11 != 247) {
            this.mType = 240;
        }
        this.mLength = new VariableLengthInt(bArr.length);
        this.mData = bArr;
    }

    @Override // java.lang.Comparable
    public int compareTo(MidiEvent midiEvent) {
        long j2 = this.mTick;
        long j10 = midiEvent.mTick;
        if (j2 < j10) {
            return -1;
        }
        if (j2 > j10) {
            return 1;
        }
        if (this.mDelta.getValue() > midiEvent.mDelta.getValue()) {
            return -1;
        }
        if (this.mDelta.getValue() < midiEvent.mDelta.getValue()) {
            return 1;
        }
        if (midiEvent instanceof EndOfTrack) {
            return -1;
        }
        if (midiEvent instanceof SystemExclusiveEvent) {
            return new String(this.mData).compareTo(new String(((SystemExclusiveEvent) midiEvent).mData));
        }
        return 1;
    }
}
