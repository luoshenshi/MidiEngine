package com.gamestar.perfectpiano.midiengine.event.meta;

import com.gamestar.perfectpiano.midiengine.event.MidiEvent;
import com.gamestar.perfectpiano.midiengine.util.VariableLengthInt;
import java.io.IOException;
import java.io.OutputStream;

/* loaded from: classes.dex */
public class EndOfTrack extends MetaEvent {
    public EndOfTrack(long j2, long j10) {
        super(j2, j10, 47, new VariableLengthInt(0));
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent, com.gamestar.perfectpiano.midiengine.event.MidiEvent
    public int getEventSize() {
        return 3;
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent
    public void writeToFile(OutputStream outputStream) throws IOException {
        super.writeToFile(outputStream);
        outputStream.write(0);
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
            return 1;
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
