package com.gamestar.perfectpiano.midiengine.event.meta;

/* loaded from: classes.dex */
public class Text extends TextualMetaEvent {
    public Text(long j2, long j10, String str) {
        super(j2, j10, 1, str);
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.meta.TextualMetaEvent
    public String getText() {
        return super.getText();
    }

    @Override // com.gamestar.perfectpiano.midiengine.event.meta.TextualMetaEvent
    public void setText(String str) {
        super.setText(str);
    }
}
