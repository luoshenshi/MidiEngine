package com.gamestar.perfectpiano.midiengine.event;

import com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent;
import com.gamestar.perfectpiano.midiengine.util.VariableLengthInt;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/* loaded from: classes.dex */
public abstract class MidiEvent implements Comparable<MidiEvent> {
    private static int sChannel = -1;
    private static int sId = -1;
    private static int sType = -1;
    protected VariableLengthInt mDelta;
    protected long mTick;
    public boolean isAvailable = true;
    public int trackNum = 0;

    public MidiEvent(long j2, long j10) {
        this.mTick = j2;
        this.mDelta = new VariableLengthInt((int) j10);
    }

    public static final MidiEvent parseEvent(long j2, long j10, InputStream inputStream) throws IOException {
        boolean z10 = true;
        inputStream.mark(1);
        if (!verifyIdentifier(inputStream.read())) {
            inputStream.reset();
        } else {
            z10 = false;
        }
        int i10 = sType;
        if (i10 >= 8 && i10 <= 14) {
            return ChannelEvent.parseChannelEvent(j2, j10, i10, sChannel, inputStream);
        }
        int i11 = sId;
        if (i11 == 255) {
            return MetaEvent.parseMetaEvent(j2, j10, inputStream);
        }
        if (i11 != 240 && i11 != 247) {
            if (z10) {
                inputStream.read();
                return null;
            }
            return null;
        }
        byte[] bArr = new byte[new VariableLengthInt(inputStream).getValue()];
        inputStream.read(bArr);
        return new SystemExclusiveEvent(sId, j2, j10, bArr);
    }

    private static boolean verifyIdentifier(int i10) {
        sId = i10;
        int i11 = i10 >> 4;
        int i12 = i10 & 15;
        if (i11 >= 8 && i11 <= 14) {
            sId = i10;
            sType = i11;
            sChannel = i12;
            return true;
        }
        if (i10 == 255) {
            sId = i10;
            sType = -1;
            sChannel = -1;
            return true;
        }
        if (i11 == 15) {
            sId = i10;
            sType = i11;
            sChannel = -1;
            return true;
        }
        return false;
    }

    public long getDelta() {
        return this.mDelta.getValue();
    }

    public abstract int getEventSize();

    public int getSize() {
        return this.mDelta.getByteCount() + getEventSize();
    }

    public long getTick() {
        return this.mTick;
    }

    public boolean requiresStatusByte(MidiEvent midiEvent) {
        return midiEvent == null || (this instanceof MetaEvent) || !getClass().equals(midiEvent.getClass());
    }

    public void setDelta(long j2) {
        this.mDelta.setValue((int) j2);
    }

    public void setTick(long j2) {
        this.mTick = j2;
    }

    public String toString() {
        return this.mTick + " (" + this.mDelta.getValue() + "): " + getClass().getSimpleName();
    }

    public void writeToFile(OutputStream outputStream, boolean z10) throws IOException {
        outputStream.write(this.mDelta.getBytes());
    }
}
