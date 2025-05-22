package com.gamestar.perfectpiano.midiengine.event.meta;

import com.applovin.exoplayer2.common.base.Ascii;
import com.gamestar.perfectpiano.midiengine.event.MidiEvent;
import com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent;
import com.gamestar.perfectpiano.midiengine.util.VariableLengthInt;
import java.io.IOException;
import java.io.OutputStream;

/* loaded from: classes.dex */
public class SmpteOffset extends MetaEvent {
    public static final int FRAME_RATE_24 = 0;
    public static final int FRAME_RATE_25 = 1;
    public static final int FRAME_RATE_30 = 3;
    public static final int FRAME_RATE_30_DROP = 2;
    private FrameRate mFrameRate;
    private int mFrames;
    private int mHours;
    private int mMinutes;
    private int mSeconds;
    private int mSubFrames;

    /* loaded from: classes.dex */
    public enum FrameRate {
        FRAME_RATE_24(0),
        FRAME_RATE_25(1),
        FRAME_RATE_30_DROP(2),
        FRAME_RATE_30(3);

        public final int value;

        FrameRate(int i10) {
            this.value = i10;
        }

        public static FrameRate fromInt(int i10) {
            if (i10 != 0) {
                if (i10 != 1) {
                    if (i10 != 2) {
                        if (i10 != 3) {
                            return null;
                        }
                        return FRAME_RATE_30;
                    }
                    return FRAME_RATE_30_DROP;
                }
                return FRAME_RATE_25;
            }
            return FRAME_RATE_24;
        }
    }

    public SmpteOffset(long j2, long j10, FrameRate frameRate, int i10, int i11, int i12, int i13, int i14) {
        super(j2, j10, 84, new VariableLengthInt(5));
        this.mFrameRate = frameRate;
        this.mHours = i10;
        this.mMinutes = i11;
        this.mSeconds = i12;
        this.mFrames = i13;
        this.mSubFrames = i14;
    }

    public static MetaEvent parseSmpteOffset(long j2, long j10, MetaEventData metaEventData) {
        if (metaEventData.length.getValue() != 5) {
            return new GenericMetaEvent(j2, j10, metaEventData);
        }
        byte b = metaEventData.data[0];
        FrameRate fromInt = FrameRate.fromInt(b >> 5);
        int i10 = b & Ascii.US;
        byte[] bArr = metaEventData.data;
        return new SmpteOffset(j2, j10, fromInt, i10, bArr[1], bArr[2], bArr[3], bArr[4]);
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent, com.gamestar.perfectpiano.midiengine.event.MidiEvent
    public int getEventSize() {
        return 8;
    }

    public FrameRate getFrameRate() {
        return this.mFrameRate;
    }

    public int getFrames() {
        return this.mFrames;
    }

    public int getHours() {
        return this.mHours;
    }

    public int getMinutes() {
        return this.mMinutes;
    }

    public int getSeconds() {
        return this.mSeconds;
    }

    public int getSubFrames() {
        return this.mSubFrames;
    }

    public void setFrameRate(FrameRate frameRate) {
        this.mFrameRate = frameRate;
    }

    public void setFrames(int i10) {
        this.mFrames = i10;
    }

    public void setHours(int i10) {
        this.mHours = i10;
    }

    public void setMinutes(int i10) {
        this.mMinutes = i10;
    }

    public void setSeconds(int i10) {
        this.mSeconds = i10;
    }

    public void setSubFrames(int i10) {
        this.mSubFrames = i10;
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent
    public void writeToFile(OutputStream outputStream) throws IOException {
        super.writeToFile(outputStream);
        outputStream.write(5);
        outputStream.write(this.mHours);
        outputStream.write(this.mMinutes);
        outputStream.write(this.mSeconds);
        outputStream.write(this.mFrames);
        outputStream.write(this.mSubFrames);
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
        if (this.mType == metaEvent.mType) {
            return 0;
        }
        if (MetaEvent.mOrderMap == null) {
            MetaEvent.buildOrderMap();
        }
        Integer num = MetaEvent.mOrderMap.get(Integer.valueOf(this.mType));
        Integer num2 = MetaEvent.mOrderMap.get(Integer.valueOf(metaEvent.mType));
        return (num2 != null && num.intValue() < num2.intValue()) ? -1 : 1;
    }
}
