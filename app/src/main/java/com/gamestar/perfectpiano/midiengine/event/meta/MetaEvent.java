package com.gamestar.perfectpiano.midiengine.event.meta;

import com.gamestar.perfectpiano.midiengine.event.MidiEvent;
import com.gamestar.perfectpiano.midiengine.util.VariableLengthInt;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;

/* loaded from: classes.dex */
public abstract class MetaEvent extends MidiEvent {
    public static final int COPYRIGHT_NOTICE = 2;
    public static final int CUE_POINT = 7;
    public static final int END_OF_TRACK = 47;
    public static final int INSTRUMENT_NAME = 4;
    public static final int KEY_SIGNATURE = 89;
    public static final int LYRICS = 5;
    public static final int MARKER = 6;
    public static final int MIDI_CHANNEL_PREFIX = 32;
    public static final int SEQUENCER_SPECIFIC = 127;
    public static final int SEQUENCE_NUMBER = 0;
    public static final int SMPTE_OFFSET = 84;
    public static final int TEMPO = 81;
    public static final int TEXT_EVENT = 1;
    public static final int TIME_SIGNATURE = 88;
    public static final int TRACK_NAME = 3;
    public static HashMap<Integer, Integer> mOrderMap;
    protected VariableLengthInt mLength;
    protected int mType;

    /* loaded from: classes.dex */
    public static class MetaEventData {
        public final byte[] data;
        public final VariableLengthInt length;
        public final int type;

        public MetaEventData(InputStream inputStream) throws IOException {
            this.type = inputStream.read();
            VariableLengthInt variableLengthInt = new VariableLengthInt(inputStream);
            this.length = variableLengthInt;
            byte[] bArr = new byte[variableLengthInt.getValue()];
            this.data = bArr;
            if (variableLengthInt.getValue() > 0) {
                inputStream.read(bArr);
            }
        }
    }

    public MetaEvent(long j2, long j10, int i10, VariableLengthInt variableLengthInt) {
        super(j2, j10);
        this.mType = i10 & 255;
        this.mLength = variableLengthInt;
    }

    public static void buildOrderMap() {
        HashMap<Integer, Integer> hashMap = new HashMap<>();
        mOrderMap = hashMap;
        hashMap.put(3, 0);
        mOrderMap.put(4, 1);
        mOrderMap.put(6, 2);
        mOrderMap.put(7, 3);
        mOrderMap.put(2, 4);
        mOrderMap.put(5, 5);
        mOrderMap.put(1, 6);
        mOrderMap.put(0, 7);
        mOrderMap.put(Integer.valueOf(SEQUENCER_SPECIFIC), 8);
        mOrderMap.put(32, 9);
        mOrderMap.put(81, 10);
        mOrderMap.put(88, 11);
        mOrderMap.put(84, 12);
        mOrderMap.put(89, 13);
        mOrderMap.put(47, 14);
    }

    public static MetaEvent parseMetaEvent(long j2, long j10, InputStream inputStream) throws IOException {
        boolean z10;
        MetaEventData metaEventData = new MetaEventData(inputStream);
        int i10 = metaEventData.type;
        z10 = i10 != 0 && i10 != 32 && i10 != 47 && i10 != 81 && i10 != 84 && i10 != 88 && i10 != 89;
        if (z10) {
            String str = new String(metaEventData.data);
            int i11 = metaEventData.type;
            if (i11 != 127) {
                switch (i11) {
                    case 1:
                        return new Text(j2, j10, str);
                    case 2:
                        return new CopyrightNotice(j2, j10, str);
                    case 3:
                        return new TrackName(j2, j10, str);
                    case 4:
                        return new InstrumentName(j2, j10, str);
                    case 5:
                        return new Lyrics(j2, j10, str);
                    case 6:
                        return new Marker(j2, j10, str);
                    case 7:
                        return new CuePoint(j2, j10, str);
                    default:
                        return new GenericMetaEvent(j2, j10, metaEventData);
                }
            }
            return new SequencerSpecificEvent(j2, j10, metaEventData.data);
        }
        if (i10 != 0) {
            if (i10 != 32) {
                if (i10 != 47) {
                    if (i10 != 81) {
                        if (i10 != 84) {
                            if (i10 != 88) {
                                if (i10 != 89) {
                                    return null;
                                }
                                return KeySignature.parseKeySignature(j2, j10, metaEventData);
                            }
                            return TimeSignature.parseTimeSignature(j2, j10, metaEventData);
                        }
                        return SmpteOffset.parseSmpteOffset(j2, j10, metaEventData);
                    }
                    return Tempo.parseTempo(j2, j10, metaEventData);
                }
                return new EndOfTrack(j2, j10);
            }
            return MidiChannelPrefix.parseMidiChannelPrefix(j2, j10, metaEventData);
        }
        return SequenceNumber.parseSequenceNumber(j2, j10, metaEventData);
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.MidiEvent
    public abstract int getEventSize();

    @Override // com.gamestar.perfectpiano.midiengine.event.MidiEvent
    public void writeToFile(OutputStream outputStream, boolean z10) throws IOException {
        writeToFile(outputStream);
    }

    public void writeToFile(OutputStream outputStream) throws IOException {
        super.writeToFile(outputStream, true);
        outputStream.write(255);
        outputStream.write(this.mType);
    }
}
