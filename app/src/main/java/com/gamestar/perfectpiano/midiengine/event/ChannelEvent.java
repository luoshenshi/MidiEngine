package com.gamestar.perfectpiano.midiengine.event;

import com.gamestar.perfectpiano.midiengine.event.meta.EndOfTrack;
import com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;

/* loaded from: classes.dex */
public class ChannelEvent extends MidiEvent {
    public static final int CHANNEL_AFTERTOUCH = 13;
    public static final int CONTROLLER = 11;
    public static final int NOTE_AFTERTOUCH = 10;
    public static final int NOTE_OFF = 8;
    public static final int NOTE_ON = 9;
    public static final int PITCH_BEND = 14;
    public static final int PROGRAM_CHANGE = 12;
    private static HashMap<Integer, Integer> mOrderMap;
    public long _time;
    protected int mChannel;
    protected int mType;
    protected int mValue1;
    protected int mValue2;
    protected float mVolumeScale;

    public ChannelEvent(long j2, int i10, int i11, int i12, int i13) {
        this(j2, 0L, i10, i11, i12, i13);
    }

    private static void buildOrderMap() {
        HashMap<Integer, Integer> hashMap = new HashMap<>();
        mOrderMap = hashMap;
        hashMap.put(12, 0);
        mOrderMap.put(11, 1);
        mOrderMap.put(9, 2);
        mOrderMap.put(8, 3);
        mOrderMap.put(10, 4);
        mOrderMap.put(13, 5);
        mOrderMap.put(14, 6);
    }

    public static ChannelEvent parseChannelEvent(long j2, long j10, int i10, int i11, InputStream inputStream) throws IOException {
        int i12;
        int read = inputStream.read();
        if (i10 != 12 && i10 != 13) {
            i12 = inputStream.read();
        } else {
            i12 = 0;
        }
        int i13 = i12;
        switch (i10) {
            case 8:
                return new NoteOff(j2, j10, i11, read, i13);
            case 9:
                if (i13 == 0) {
                    return new NoteOff(j2, j10, i11, read, i13);
                }
                return new NoteOn(j2, j10, i11, read, i13);
            case 10:
                return new NoteAftertouch(j2, j10, i11, read, i13);
            case 11:
                return new Controller(j2, j10, i11, read, i13);
            case 12:
                return new ProgramChange(j2, j10, i11, read);
            case 13:
                return new ChannelAftertouch(j2, j10, i11, read);
            case 14:
                return new PitchBend(j2, j10, i11, read, i13);
            default:
                return new ChannelEvent(j2, j10, i10, i11, read, i13);
        }
    }

    public int getChannel() {
        return this.mChannel;
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.MidiEvent
    public int getEventSize() {
        int i10 = this.mType;
        if (i10 != 12 && i10 != 13) {
            return 3;
        }
        return 2;
    }

    public int getType() {
        return this.mType;
    }

    public boolean isChanged() {
        return this.mVolumeScale != 1.0f;
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.MidiEvent
    public boolean requiresStatusByte(MidiEvent midiEvent) {
        if (midiEvent == null || !(midiEvent instanceof ChannelEvent channelEvent)) {
            return true;
        }
        return this.mType != channelEvent.getType() || this.mChannel != channelEvent.getChannel();
    }

    public void setChannel(int i10) {
        if (i10 < 0) {
            i10 = 0;
        } else if (i10 > 15) {
            i10 = 15;
        }
        this.mChannel = i10;
    }

    public void setVolumeScale(float f7) {
        this.mVolumeScale = f7;
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.MidiEvent
    public void writeToFile(OutputStream outputStream, boolean z10) throws IOException {
        super.writeToFile(outputStream, z10);
        if (z10) {
            outputStream.write((this.mType << 4) + this.mChannel);
        }
        outputStream.write(this.mValue1);
        int i10 = this.mType;
        if (i10 != 12 && i10 != 13) {
            outputStream.write((int) (this.mValue2 * this.mVolumeScale));
        }
    }

    public ChannelEvent(long j2, long j10, int i10, int i11, int i12, int i13) {
        super(j2, j10);
        this.mVolumeScale = 1.0f;
        this.mType = i10 & 15;
        this.mChannel = i11 & 15;
        this.mValue1 = i12 & 255;
        this.mValue2 = i13 & 255;
    }

    @Override // java.lang.Comparable
    public int compareTo(MidiEvent midiEvent) {
        if (this.mTick != midiEvent.getTick()) {
            return this.mTick < midiEvent.getTick() ? -1 : 1;
        }
        if (this.mDelta.getValue() != midiEvent.mDelta.getValue()) {
            return this.mDelta.getValue() < midiEvent.mDelta.getValue() ? 1 : -1;
        }
        if ((midiEvent instanceof SystemExclusiveEvent) || (midiEvent instanceof EndOfTrack)) {
            return -1;
        }
        if (midiEvent instanceof MetaEvent) {
            return 1;
        }
        ChannelEvent channelEvent = (ChannelEvent) midiEvent;
        if (this.mType != channelEvent.getType()) {
            if (mOrderMap == null) {
                buildOrderMap();
            }
            return mOrderMap.get(Integer.valueOf(this.mType)).intValue() < mOrderMap.get(Integer.valueOf(channelEvent.getType())).intValue() ? -1 : 1;
        }
        int i10 = this.mValue1;
        int i11 = channelEvent.mValue1;
        if (i10 != i11) {
            return i10 < i11 ? -1 : 1;
        }
        int i12 = this.mValue2;
        int i13 = channelEvent.mValue2;
        if (i12 != i13) {
            return i12 < i13 ? -1 : 1;
        }
        if (this.mChannel != channelEvent.getChannel()) {
            return this.mChannel < channelEvent.getChannel() ? -1 : 1;
        }
        return 0;
    }
}
