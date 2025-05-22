package com.gamestar.perfectpiano.midiengine.util;

import com.gamestar.perfectpiano.midiengine.event.MidiEvent;

/* loaded from: classes.dex */
public interface MidiEventListener {
    void onEvent(int i10, MidiEvent midiEvent, MidiEvent midiEvent2, long j2);

    void onStart(boolean z10, int i10);

    void onStop(boolean z10);
}
