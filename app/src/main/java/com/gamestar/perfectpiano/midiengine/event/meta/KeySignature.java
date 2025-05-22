package com.gamestar.perfectpiano.midiengine.event.meta;

import com.gamestar.perfectpiano.midiengine.event.MidiEvent;
import com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent;
import com.gamestar.perfectpiano.midiengine.util.VariableLengthInt;
import java.io.IOException;
import java.io.OutputStream;

/* loaded from: classes.dex */
public class KeySignature extends MetaEvent {
    public static final int SCALE_MAJOR = 0;
    public static final int SCALE_MINOR = 1;
    private int mKey;
    private int mScale;

    public KeySignature(long j2, long j10, int i10, int i11) {
        super(j2, j10, 89, new VariableLengthInt(2));
        setKey(i10);
        this.mScale = i11;
    }

    public static MetaEvent parseKeySignature(long j2, long j10, MetaEventData metaEventData) {
        if (metaEventData.length.getValue() != 2) {
            return new GenericMetaEvent(j2, j10, metaEventData);
        }
        byte[] bArr = metaEventData.data;
        return new KeySignature(j2, j10, bArr[0], bArr[1]);
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent, com.gamestar.perfectpiano.midiengine.event.MidiEvent
    public int getEventSize() {
        return 5;
    }

    public int getKey() {
        return this.mKey;
    }

    public int getScale() {
        return this.mScale;
    }

    public void setKey(int i10) {
        byte b = (byte) i10;
        this.mKey = b;
        if (b < -7) {
            this.mKey = -7;
        } else if (b > 7) {
            this.mKey = 7;
        }
    }

    public void setScale(int i10) {
        this.mScale = i10;
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent
    public void writeToFile(OutputStream outputStream) throws IOException {
        super.writeToFile(outputStream);
        outputStream.write(2);
        outputStream.write(this.mKey);
        outputStream.write(this.mScale);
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
        KeySignature keySignature = (KeySignature) midiEvent;
        int i10 = this.mKey;
        int i11 = keySignature.mKey;
        if (i10 != i11) {
            return i10 < i11 ? -1 : 1;
        }
        int i12 = this.mScale;
        int i13 = keySignature.mScale;
        if (i12 != i13) {
            return i10 < i13 ? -1 : 1;
        }
        return 0;
    }
}
