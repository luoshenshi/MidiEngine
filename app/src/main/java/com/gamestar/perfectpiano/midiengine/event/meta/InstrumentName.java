package com.gamestar.perfectpiano.midiengine.event.meta;

/* loaded from: classes.dex */
public class InstrumentName extends TextualMetaEvent {
    public InstrumentName(long j2, long j10, String str) {
        super(j2, j10, 4, str);
    }

    public String getName() {
        return getText();
    }

    public void setName(String str) {
        setText(str);
    }
}
