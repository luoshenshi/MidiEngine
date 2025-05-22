package com.gamestar.perfectpiano.midiengine.event;

/* loaded from: classes.dex */
public class NoteAftertouch extends ChannelEvent {
    public NoteAftertouch(long j2, int i10, int i11, int i12) {
        super(j2, 10, i10, i11, i12);
    }

    public int getAmount() {
        return this.mValue2;
    }

    public int getNoteValue() {
        return this.mValue1;
    }

    public void setAmount(int i10) {
        this.mValue2 = i10;
    }

    public void setNoteValue(int i10) {
        this.mValue1 = i10;
    }

    public NoteAftertouch(long j2, long j10, int i10, int i11, int i12) {
        super(j2, j10, 10, i10, i11, i12);
    }
}
