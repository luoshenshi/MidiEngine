package com.gamestar.perfectpiano.midiengine.event.meta;

/* loaded from: classes.dex */
public class CopyrightNotice extends TextualMetaEvent {
    public CopyrightNotice(long j2, long j10, String str) {
        super(j2, j10, 2, str);
    }

    public String getNotice() {
        return getText();
    }

    public void setNotice(String str) {
        setText(str);
    }
}
