package com.gamestar.perfectpiano.midiengine;

import com.gamestar.perfectpiano.midiengine.util.MidiUtil;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;

/* loaded from: classes.dex */
public class MidiFile {
    public static final int DEFAULT_RESOLUTION = 480;
    public static final int HEADER_SIZE = 14;
    public static final byte[] IDENTIFIER = {77, 84, 104, 100};
    private int mOriginTrackCount;
    private int mResolution;
    private int mTrackCount;
    private final ArrayList<MidiTrack> mTracks;
    private int mType;

    public MidiFile() {
        this(DEFAULT_RESOLUTION);
    }

    private void initFromBuffer(byte[] bArr) {
        if (!MidiUtil.bytesEqual(bArr, IDENTIFIER, 0, 4)) {
            this.mType = 0;
            this.mTrackCount = 0;
            this.mOriginTrackCount = 0;
            this.mResolution = DEFAULT_RESOLUTION;
            return;
        }
        this.mType = MidiUtil.bytesToInt(bArr, 8, 2);
        int bytesToInt = MidiUtil.bytesToInt(bArr, 10, 2);
        this.mTrackCount = bytesToInt;
        this.mOriginTrackCount = bytesToInt;
        this.mResolution = MidiUtil.bytesToInt(bArr, 12, 2);
    }

    public void addTrack(MidiTrack midiTrack) {
        addTrack(midiTrack, this.mTracks.size());
    }

    public long getLengthInTicks() {
        Iterator<MidiTrack> it = this.mTracks.iterator();
        long j2 = 0;
        while (it.hasNext()) {
            long lengthInTicks = it.next().getLengthInTicks();
            if (lengthInTicks > j2) {
                j2 = lengthInTicks;
            }
        }
        return j2;
    }

    public int getResolution() {
        return this.mResolution;
    }

    public int getTrackCount() {
        return this.mTrackCount;
    }

    public ArrayList<MidiTrack> getTracks() {
        return this.mTracks;
    }

    public int getType() {
        return this.mType;
    }

    public boolean isChanged() {
        if (this.mOriginTrackCount != this.mTrackCount) {
            return true;
        }
        Iterator<MidiTrack> it = this.mTracks.iterator();
        while (it.hasNext()) {
            if (it.next().isChanged()) {
                return true;
            }
        }
        return false;
    }

    public void removeTrack(int i10) {
        if (i10 >= 0 && i10 < this.mTracks.size()) {
            this.mTracks.remove(i10);
            int size = this.mTracks.size();
            this.mTrackCount = size;
            int i11 = 1;
            if (size <= 1) {
                i11 = 0;
            }
            this.mType = i11;
        }
    }

    public void setResolution(int i10) {
        if (i10 >= 0) {
            this.mResolution = i10;
        }
    }

    public void setType(int i10) {
        if (i10 < 0) {
            i10 = 0;
        } else if (i10 > 2 || (i10 == 0 && this.mTrackCount > 1)) {
            i10 = 1;
        }
        this.mType = i10;
    }

    public void updateTrack(int i10, MidiTrack midiTrack) {
        this.mTracks.set(i10, midiTrack);
    }

    public void writeToFile(File file) throws IOException {
        FileOutputStream fileOutputStream = new FileOutputStream(file);
        fileOutputStream.write(IDENTIFIER);
        fileOutputStream.write(MidiUtil.intToBytes(6, 4));
        fileOutputStream.write(MidiUtil.intToBytes(this.mType, 2));
        fileOutputStream.write(MidiUtil.intToBytes(this.mTrackCount, 2));
        fileOutputStream.write(MidiUtil.intToBytes(this.mResolution, 2));
        Iterator<MidiTrack> it = this.mTracks.iterator();
        while (it.hasNext()) {
            it.next().writeToFile(fileOutputStream);
        }
        fileOutputStream.flush();
        fileOutputStream.close();
    }

    public MidiFile(int i10) {
        this(i10, new ArrayList());
    }

    public void addTrack(MidiTrack midiTrack, int i10) {
        if (i10 > this.mTracks.size()) {
            i10 = this.mTracks.size();
        } else if (i10 < 0) {
            i10 = 0;
        }
        this.mTracks.add(i10, midiTrack);
        int size = this.mTracks.size();
        this.mTrackCount = size;
        this.mType = size > 1 ? 1 : 0;
    }

    public MidiFile(int i10, ArrayList<MidiTrack> arrayList) {
        this.mOriginTrackCount = 0;
        this.mResolution = i10 < 0 ? DEFAULT_RESOLUTION : i10;
        this.mTracks = arrayList != null ? arrayList : new ArrayList<>();
        int size = arrayList != null ? arrayList.size() : 0;
        this.mTrackCount = size;
        this.mType = size > 1 ? 1 : 0;
    }

    public MidiFile(File file) throws IOException {
        this(new FileInputStream(file));
    }

    public MidiFile(InputStream inputStream) throws IOException {
        this.mOriginTrackCount = 0;
        BufferedInputStream bufferedInputStream = new BufferedInputStream(inputStream);
        byte[] bArr = new byte[14];
        bufferedInputStream.read(bArr);
        initFromBuffer(bArr);
        this.mTracks = new ArrayList<>();
        for (int i10 = 0; i10 < this.mTrackCount; i10++) {
            this.mTracks.add(new MidiTrack(bufferedInputStream, this.mResolution, i10));
        }
    }
}
