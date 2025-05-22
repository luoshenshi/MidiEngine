package com.gamestar.perfectpiano.midiengine.util;

import a6.b;
import com.gamestar.perfectpiano.midiengine.event.meta.MetaEvent;
import java.io.IOException;
import java.io.InputStream;

/* loaded from: classes.dex */
public class VariableLengthInt {
    private byte[] mBytes;
    private int mSizeInBytes;
    private int mValue;

    public VariableLengthInt(int i10) {
        setValue(i10);
    }

    private void buildBytes() {
        int i10;
        int i11 = this.mValue;
        int i12 = 0;
        if (i11 == 0) {
            this.mBytes = new byte[]{0};
            byte[] bArr = {0};
            this.mSizeInBytes = 1;
            return;
        }
        this.mSizeInBytes = 0;
        int[] iArr = new int[4];
        while (true) {
            int i13 = this.mSizeInBytes;
            if (i13 >= 4 || i11 <= 0) {
                break;
            }
            iArr[i13] = i11 & MetaEvent.SEQUENCER_SPECIFIC;
            this.mSizeInBytes = i13 + 1;
            i11 >>= 7;
        }
        int i14 = 1;
        while (true) {
            i10 = this.mSizeInBytes;
            if (i14 >= i10) {
                break;
            }
            iArr[i14] = iArr[i14] | 128;
            i14++;
        }
        this.mBytes = new byte[i10];
        while (true) {
            int i15 = this.mSizeInBytes;
            if (i12 < i15) {
                this.mBytes[i12] = (byte) iArr[(i15 - i12) - 1];
                i12++;
            } else {
                return;
            }
        }
    }

    private void parseBytes(InputStream inputStream) throws IOException {
        int i10;
        int i11;
        boolean z10;
        int[] iArr = new int[4];
        this.mSizeInBytes = 0;
        this.mValue = 0;
        int read = inputStream.read();
        while (true) {
            int i12 = this.mSizeInBytes;
            i10 = 1;
            if (i12 >= 4) {
                break;
            }
            int i13 = i12 + 1;
            this.mSizeInBytes = i13;
            z10 = (read & 128) > 0;
            if (!z10) {
                iArr[i13 - 1] = read & MetaEvent.SEQUENCER_SPECIFIC;
                break;
            } else {
                iArr[i13 - 1] = read & MetaEvent.SEQUENCER_SPECIFIC;
                read = inputStream.read();
            }
        }
        int i14 = 0;
        while (true) {
            i11 = this.mSizeInBytes;
            if (i10 >= i11) {
                break;
            }
            i14 += 7;
            i10++;
        }
        this.mBytes = new byte[i11];
        for (int i15 = 0; i15 < this.mSizeInBytes; i15++) {
            byte[] bArr = this.mBytes;
            int i16 = iArr[i15];
            bArr[i15] = (byte) i16;
            this.mValue += i16 << i14;
            i14 -= 7;
        }
    }

    public int getByteCount() {
        return this.mSizeInBytes;
    }

    public byte[] getBytes() {
        return this.mBytes;
    }

    public int getValue() {
        return this.mValue;
    }

    public void setValue(int i10) {
        this.mValue = i10;
        buildBytes();
    }

    public String toString() {
        StringBuilder sb2 = new StringBuilder();
        sb2.append(MidiUtil.bytesToHex(this.mBytes));
        sb2.append(" (");
        return b.g(sb2, this.mValue, ")");
    }

    public VariableLengthInt(InputStream inputStream) throws IOException {
        parseBytes(inputStream);
    }
}
