package com.gamestar.perfectpiano.midiengine.event.meta;

import com.gamestar.perfectpiano.midiengine.MidiFile;
import com.gamestar.perfectpiano.midiengine.event.MidiEvent;
import com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent;
import com.gamestar.perfectpiano.midiengine.util.VariableLengthInt;
import java.io.IOException;
import java.io.OutputStream;

/* loaded from: classes.dex */
public class TimeSignature extends MetaEvent {
    public static final int DEFAULT_DIVISION = 8;
    public static final int DEFAULT_METER = 24;
    public static final int METER_EIGHTH = 12;
    public static final int METER_HALF = 48;
    public static final int METER_QUARTER = 24;
    public static final int METER_WHOLE = 96;
    private int mDenominator;
    private int mDivision;
    private int mMeasure;
    private int mMeter;
    private int mNumerator;

    public TimeSignature() {
        this(0L, 0L, 4, 4, 24, 8);
        computeMeasure(MidiFile.DEFAULT_RESOLUTION);
    }

    private int log2(int i10) {
        if (i10 != 2) {
            if (i10 == 4) {
                return 2;
            }
            if (i10 != 8) {
                if (i10 == 16) {
                    return 4;
                }
                if (i10 != 32) {
                    return 0;
                }
                return 5;
            }
            return 3;
        }
        return 1;
    }

    public static MetaEvent parseTimeSignature(long j2, long j10, MetaEventData metaEventData) {
        if (metaEventData.length.getValue() != 4) {
            return new GenericMetaEvent(j2, j10, metaEventData);
        }
        byte[] bArr = metaEventData.data;
        return new TimeSignature(j2, j10, bArr[0], (int) Math.pow(2.0d, bArr[1]), bArr[2], bArr[3]);
    }

    public void computeMeasure(int i10) {
        int i11;
        int realDenominator = getRealDenominator();
        if (realDenominator < 4) {
            i11 = i10 * 2;
        } else {
            i11 = i10 / (realDenominator / 4);
        }
        this.mMeasure = this.mNumerator * i11;
    }

    public int getDenominatorValue() {
        return this.mDenominator;
    }

    public int getDivision() {
        return this.mDivision;
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent, com.gamestar.perfectpiano.midiengine.event.MidiEvent
    public int getEventSize() {
        return 7;
    }

    public int getMeasure() {
        return this.mMeasure;
    }

    public int getMeter() {
        return this.mMeter;
    }

    public int getNumerator() {
        return this.mNumerator;
    }

    public int getRealDenominator() {
        return (int) Math.pow(2.0d, this.mDenominator);
    }

    public void setTimeSignature(int i10, int i11, int i12, int i13) {
        this.mNumerator = i10;
        this.mDenominator = log2(i11);
        this.mMeter = i12;
        this.mDivision = i13;
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.MidiEvent
    public String toString() {
        return super.toString() + " " + this.mNumerator + "/" + getRealDenominator();
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent
    public void writeToFile(OutputStream outputStream) throws IOException {
        super.writeToFile(outputStream);
        outputStream.write(4);
        outputStream.write(this.mNumerator);
        outputStream.write(this.mDenominator);
        outputStream.write(this.mMeter);
        outputStream.write(this.mDivision);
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
        if (!(midiEvent instanceof TimeSignature timeSignature)) {
            return 0;
        }
        int i10 = this.mNumerator;
        int i11 = timeSignature.mNumerator;
        if (i10 != i11) {
            return i10 < i11 ? -1 : 1;
        }
        int i12 = this.mDenominator;
        int i13 = timeSignature.mDenominator;
        if (i12 != i13) {
            return i12 < i13 ? -1 : 1;
        }
        return 0;
    }

    public TimeSignature(long j2, long j10, int i10, int i11, int i12, int i13) {
        super(j2, j10, 88, new VariableLengthInt(4));
        setTimeSignature(i10, i11, i12, i13);
    }
}
