package com.gamestar.perfectpiano.midiengine.event.meta;

/* loaded from: classes.dex */
public class Marker extends TextualMetaEvent {
    public Marker() {
        this("");
    }

    public String getMarkerName() {
        return getText();
    }

    public void setMarkerName(String str) {
        setText(str);
    }

    public Marker(String str) {
        this(0L, 0L, str);
    }

    public Marker(long j2, long j10, String str) {
        super(j2, j10, 6, str);
    }
}
