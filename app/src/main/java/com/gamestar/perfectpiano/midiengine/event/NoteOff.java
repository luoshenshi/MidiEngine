package com.gamestar.perfectpiano.midiengine.event;

/* loaded from: classes.dex */
public class NoteOff extends NoteEvent {
    public NoteOff(long j2, int i10, int i11, int i12) {
        super(j2, 8, i10, i11, i12);
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.NoteEvent
    public long getEndTicks() {
        return getTick();
    }

    public NoteOff(long j2, long j10, int i10, int i11, int i12) {
        super(j2, j10, 8, i10, i11, i12);
    }
}
