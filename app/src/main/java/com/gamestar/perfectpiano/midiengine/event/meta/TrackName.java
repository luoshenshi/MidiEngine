package com.gamestar.perfectpiano.midiengine.event.meta;

/* loaded from: classes.dex */
public class TrackName extends TextualMetaEvent {
    public TrackName(long j2, long j10, String str) {
        super(j2, j10, 3, str);
    }

    public String getTrackName() {
        return getText();
    }

    public void setName(String str) {
        setText(str);
    }
}
