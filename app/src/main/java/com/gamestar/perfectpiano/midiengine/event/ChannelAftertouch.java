package com.gamestar.perfectpiano.midiengine.event;

/* loaded from: classes.dex */
public class ChannelAftertouch extends ChannelEvent {
    public ChannelAftertouch(long j2, int i10, int i11) {
        super(j2, 13, i10, i11, 0);
    }

    public int getAmount() {
        return this.mValue1;
    }

    public void setAmount(int i10) {
        this.mValue1 = i10;
    }

    public ChannelAftertouch(long j2, long j10, int i10, int i11) {
        super(j2, j10, 13, i10, i11, 0);
    }
}
