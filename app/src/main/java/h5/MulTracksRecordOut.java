package h5;

import com.gamestar.perfectpiano.BaseInstrumentActivity;
import com.gamestar.perfectpiano.midiengine.MidiFile;
import com.gamestar.perfectpiano.midiengine.MidiTrack;
import com.gamestar.perfectpiano.midiengine.event.ChannelEvent;
import com.gamestar.perfectpiano.midiengine.event.Controller;
import com.gamestar.perfectpiano.midiengine.event.MidiEvent;
import com.gamestar.perfectpiano.midiengine.event.ProgramChange;
import com.gamestar.perfectpiano.midiengine.event.meta.Tempo;
import com.gamestar.perfectpiano.midiengine.event.meta.TimeSignature;
import com.gamestar.perfectpiano.midiengine.util.MidiUtil;
import i3.Prefs;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import p3.MidiRecordCallback;

/* compiled from: MulTracksRecordOut.java */
/* loaded from: classes.dex */
public final class MulTracksRecordOut implements IRecordOut, MidiRecordCallback {

    /* renamed from: c, reason: collision with root package name */
    public long f28238c;

    /* renamed from: d, reason: collision with root package name */
    public final int f28239d;
    public BaseInstrumentActivity e;
    public final String b = new SimpleDateFormat("yyyy.MM.dd-HH.mm.ss-aaa").format(new Date());

    /* renamed from: a, reason: collision with root package name */
    public final ArrayList f28237a = new ArrayList();

    /* compiled from: MulTracksRecordOut.java */
    /* loaded from: classes.dex */
    public final class RecordTrack {

        /* renamed from: a, reason: collision with root package name */
        public final ArrayList f28240a = new ArrayList();
        public int b = 0;

        public RecordTrack() {
        }

        public final void addNoteEvent(ChannelEvent channelEvent) {
            channelEvent.setTick((long) MidiUtil.msToTicks(System.currentTimeMillis() - MulTracksRecordOut.this.f28238c, 1.0f / f28239d, 120));
            this.f28240a.add(channelEvent);
        }
    }

    public MulTracksRecordOut(BaseInstrumentActivity baseInstrumentActivity) {
        this.e = baseInstrumentActivity;
        this.f28239d = Prefs.getMetronomeBPM(this.e);
    }

    @Override // h5.a
    public final String a() {
        this.e = null;
        return c(null, null);
    }

    @Override // h5.a
    public final void sendNoteEvent(int i10, int i11, int i12, int i13) {
        ArrayList arrayList = this.f28237a;
        if (arrayList.size() > 0) {
            Iterator it = arrayList.iterator();
            while (it.hasNext()) {
                RecordTrack recordTrackVar = (RecordTrack) it.next();
                if (i11 == 11 && i10 == 64) {
                    recordTrackVar.addNoteEvent(new Controller(0L, i13, 64, i12));
                }
            }
        }
    }

    @Override // h5.a
    public final String c(String str, String str2) {
        boolean z10;
        String str3;
        String str4;
        ArrayList arrayList;
        this.e = null;
        if (str == null) {
            z10 = true;
        } else {
            z10 = false;
        }
        if (str2 == null) {
            str3 = "Keyboards";
        } else {
            str3 = str2;
        }
        String str5 = this.b;
        if (z10) {
            str4 = str5;
        } else {
            str4 = str;
        }
        String a10 = i3.f.a();
        if (a10 == null || str4 == null) {
            return null;
        }
        File file = new File(a6.a.g(a6.b.i(a10), File.separator, str3));
        if (!file.exists()) {
            file.mkdir();
        }
        if (z10) {
            str4 = str4.replace(':', '.').replace(',', '-').replace(' ', '.');
        }
        File file2 = new File(file.getAbsolutePath(), a6.b.e(str4, ".mid"));
        ArrayList arrayList2 = this.f28237a;
        int size = arrayList2.size();
        if (size != 0) {
            ArrayList arrayList3 = new ArrayList();
            MidiTrack midiTrack = new MidiTrack(120);
            TimeSignature timeSignature = new TimeSignature();
            timeSignature.setTimeSignature(4, 4, 24, 8);
            Tempo tempo = new Tempo();
            tempo.setBpm(this.f28239d);
            midiTrack.insertEvent(timeSignature);
            midiTrack.insertEvent(tempo);
            arrayList3.add(midiTrack);
            int i10 = 0;
            while (i10 < size) {
                RecordTrack recordTrackVar = (RecordTrack) arrayList2.get(i10);
                ArrayList arrayList4 = recordTrackVar.f28240a;
                int size2 = arrayList4.size();
                if (size2 == 0) {
                    arrayList = arrayList2;
                } else {
                    MidiTrack midiTrack2 = new MidiTrack(120);
                    arrayList = arrayList2;
                    midiTrack2.insertEvent(new ProgramChange(0L, 0, recordTrackVar.b));
                    for (int i11 = 0; i11 < size2; i11++) {
                        midiTrack2.insertEvent((MidiEvent) arrayList4.get(i11));
                    }
                    arrayList3.add(midiTrack2);
                }
                i10++;
                arrayList2 = arrayList;
            }
            try {
                new MidiFile(120, arrayList3).writeToFile(file2);
            } catch (IOException e) {
                System.err.println(e);
            }
        }
        if (str4 != null) {
            return str4;
        }
        return str5;
    }

    @Override // h5.a
    public final String getTitle() {
        return this.b;
    }
}
