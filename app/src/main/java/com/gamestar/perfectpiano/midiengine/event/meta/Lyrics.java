package com.gamestar.perfectpiano.midiengine.event.meta;

/* loaded from: classes.dex */
public class Lyrics extends TextualMetaEvent {
    public Lyrics(long j2, long j10, String str) {
        super(j2, j10, 5, str);
    }

    public String getLyric() {
        return getText();
    }

    public void setLyric(String str) {
        setText(str);
    }
}
