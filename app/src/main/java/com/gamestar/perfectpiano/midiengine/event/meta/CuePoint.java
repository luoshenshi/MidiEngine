package com.gamestar.perfectpiano.midiengine.event.meta;

/* loaded from: classes.dex */
public class CuePoint extends TextualMetaEvent {
    public CuePoint(long j2, long j10, String str) {
        super(j2, j10, 7, str);
    }

    public String getCue() {
        return getText();
    }

    public void setCue(String str) {
        setText(str);
    }
}
