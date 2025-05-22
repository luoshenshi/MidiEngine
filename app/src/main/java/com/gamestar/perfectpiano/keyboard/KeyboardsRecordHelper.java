package com.gamestar.perfectpiano.keyboard;

import h5.IRecordOut;

/* compiled from: KeyboardsRecordHelper.java */
/* loaded from: classes.dex */
public interface KeyboardsRecordHelper {
    boolean isRecordingEnabled();

    IRecordOut getRecordOutput();

    int getRecordingDuration();
}
