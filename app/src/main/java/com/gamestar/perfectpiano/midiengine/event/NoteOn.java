package com.gamestar.perfectpiano.midiengine.event;

/* loaded from: classes.dex */
public class NoteOn extends NoteEvent {
    private NoteOff mNoteOff;

    public NoteOn(long j2, int i10, int i11, int i12) {
        super(j2, 9, i10, i11, i12);
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.NoteEvent
    public long getStartTicks() {
        return getTick();
    }

    public void setNoteOff(NoteOff noteOff) {
        this.mNoteOff = noteOff;
    }

    public void setNoteOffEnable(boolean z10) {
        NoteOff noteOff = this.mNoteOff;
        if (noteOff != null) {
            noteOff.isAvailable = z10;
        }
    }

    public NoteOn(long j2, long j10, int i10, int i11, int i12) {
        super(j2, j10, 9, i10, i11, i12);
    }
}
