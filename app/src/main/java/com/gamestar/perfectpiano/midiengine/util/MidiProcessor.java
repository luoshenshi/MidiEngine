package com.gamestar.perfectpiano.midiengine.util;

import com.gamestar.perfectpiano.midiengine.MidiFile;
import com.gamestar.perfectpiano.midiengine.MidiTrack;
import com.gamestar.perfectpiano.midiengine.event.ChannelEvent;
import com.gamestar.perfectpiano.midiengine.event.MidiEvent;
import com.gamestar.perfectpiano.midiengine.event.NoteOff;
import com.gamestar.perfectpiano.midiengine.event.NoteOn;
import com.gamestar.perfectpiano.midiengine.event.meta.Tempo;
import com.gamestar.perfectpiano.midiengine.event.meta.TimeSignature;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
public class MidiProcessor implements MidiPlayerCallback {
    private static final int PROCESS_RATE_MS = 8;
    private boolean isDisableTemoEvent;
    private boolean isPause;
    private Callback mCallback;
    private ArrayList<MidiTrackEventQueue> mEventQueues;
    private HashMap<Class<? extends MidiEvent>, ArrayList<MidiEventListener>> mEventsToListeners;
    private HashMap<MidiEventListener, ArrayList<Class<? extends MidiEvent>>> mListenersToEvents;
    private int mMPQN;
    private MetronomeTick mMetronome;
    private MidiFile mMidiFile;
    private long mMsElapsed;
    private int mPPQ;
    private boolean mRunning;
    private ArrayList<MidiEvent> mTempEvents;
    private double mTicksElapsed = 0.0d;
    private float mBPMScale = 1.0f;
    private boolean mTicksChanged = false;
    public int mNoteOnCount = 0;
    public TrackType mTrackType = TrackType.DOUBLE_HANDS;
    private boolean mIsSimplify = false;
    private final ArrayList<TimeSignature> mTimeSignatures = new ArrayList<>();

    /* loaded from: classes.dex */
    public interface Callback {
        void onMidiProcessUpdated(long j2);
    }

    /* loaded from: classes.dex */
    public class MidiTrackEventQueue {
        private final ArrayList<MidiEvent> mEventsToDispatch = new ArrayList<>();
        private Iterator<MidiEvent> mIterator;
        private MidiEvent mNext;
        private final MidiTrack mTrack;

        public MidiTrackEventQueue(MidiTrack midiTrack) {
            this.mTrack = midiTrack;
            this.mIterator = midiTrack.getEvents().iterator();
            if (this.mIterator.hasNext()) {
                this.mNext = this.mIterator.next();
            }
        }

        private boolean filterMidiEvent(MidiEvent midiEvent) {
            if (midiEvent instanceof TimeSignature) {
                MidiProcessor.this.mMetronome.setTimeSignature((TimeSignature) midiEvent);
                return false;
            }
            if (midiEvent instanceof Tempo) {
                MidiProcessor.this.mMPQN = ((Tempo) midiEvent).getMpqn();
                return false;
            }
            return false;
        }

        private void moveEventsUpToTick(double d3) {
            Iterator<MidiEvent> it = this.mTrack.getEvents().iterator();
            this.mIterator = it;
            if (it.hasNext()) {
                MidiEvent next = this.mIterator.next();
                this.mNext = next;
                filterMidiEvent(next);
            }
            while (true) {
                if (this.mNext != null && this.mNext.getTick() <= d3) {
                    filterMidiEvent(this.mNext);
                    if (this.mIterator.hasNext()) {
                        this.mNext = this.mIterator.next();
                    } else {
                        this.mNext = null;
                    }
                } else {
                    return;
                }
            }
        }

        public MidiEvent getMoreEvent() {
            return this.mNext;
        }

        public ArrayList<MidiEvent> getNextEventsUpToTick(double d3) {
            this.mEventsToDispatch.clear();
            if (MidiProcessor.this.mTicksChanged) {
                moveEventsUpToTick(d3);
                return this.mEventsToDispatch;
            }
            while (true) {
                if (this.mNext == null || this.mNext.getTick() > d3) {
                    break;
                }
                this.mEventsToDispatch.add(this.mNext);
                if (this.mIterator.hasNext()) {
                    this.mNext = this.mIterator.next();
                } else {
                    this.mNext = null;
                }
            }
            return this.mEventsToDispatch;
        }

        public boolean hasMoreEvents() {
            return this.mNext != null;
        }
    }

    /* loaded from: classes.dex */
    public enum TrackType {
        DOUBLE_HANDS,
        DOUBLE_HANDS_VOICE,
        NONE
    }

    public MidiProcessor(MidiFile midiFile) {
        if (midiFile == null) {
            return;
        }
        this.mMidiFile = midiFile;
        this.mMPQN = Tempo.DEFAULT_MPQN;
        this.mPPQ = midiFile.getResolution();
        this.mEventsToListeners = new HashMap<>();
        this.mListenersToEvents = new HashMap<>();
        this.mMetronome = new MetronomeTick(new TimeSignature(), this.mPPQ);
        reset();
    }

    private int computLeftKey() {
        int i10 = 0;
        Iterator<MidiTrack> it = this.mMidiFile.getTracks().iterator();
        while (it.hasNext()) {
            MidiTrack next = it.next();
            if (next.isNoteTrack()) {
                Iterator<MidiEvent> it2 = next.getEvents().iterator();
                while (it2.hasNext()) {
                    MidiEvent next2 = it2.next();
                    if (next2 instanceof NoteOn) {
                        if (((NoteOn) next2)._diffHand == 0 && ((NoteOn) next2)._noteIndex - 4 > 0) {
                            return i10;
                        }
                    }
                }
            }
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void process(int i10) {
        boolean z10;
        boolean z11;
        z10 = this.mTicksElapsed < 1.0d;
        onStart(z10, i10);
        long currentTimeMillis = System.currentTimeMillis();
        while (true) {
            if (this.mRunning) {
                while (this.isPause) {
                    try {
                        Thread.sleep(30L);
                        currentTimeMillis = System.currentTimeMillis();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
                long currentTimeMillis2 = System.currentTimeMillis();
                long j2 = currentTimeMillis2 - currentTimeMillis;
                if (j2 < 8) {
                    try {
                        Thread.sleep(8 - j2);
                    } catch (Exception unused) {
                    }
                } else {
                    double msToTicks = MidiUtil.msToTicks(j2, (int) (this.mMPQN / this.mBPMScale), this.mPPQ);
                    if (msToTicks >= 1.0d) {
                        if (this.mMetronome.update(msToTicks)) {
                            dispatch(0, this.mMetronome, null);
                        }
                        this.mMsElapsed += j2;
                        this.mTicksElapsed += msToTicks;
                        int size = this.mEventQueues.size();
                        boolean z12 = false;
                        for (int i11 = 0; i11 < size; i11++) {
                            MidiTrackEventQueue midiTrackEventQueue = this.mEventQueues.get(i11);
                            if (midiTrackEventQueue != null && midiTrackEventQueue.hasMoreEvents()) {
                                Iterator<MidiEvent> it = midiTrackEventQueue.getNextEventsUpToTick(this.mTicksElapsed).iterator();
                                while (it.hasNext()) {
                                    MidiEvent next = it.next();
                                    if (!(next instanceof ChannelEvent) || ((ChannelEvent) next).getChannel() != 9) {
                                        dispatch(i11, next, midiTrackEventQueue.getMoreEvent());
                                    }
                                }
                                if (midiTrackEventQueue.hasMoreEvents()) {
                                    z12 = true;
                                }
                            }
                        }
                        this.mTicksChanged = false;
                        Callback callback = this.mCallback;
                        if (callback != null) {
                            callback.onMidiProcessUpdated((long) this.mTicksElapsed);
                        }
                        if (!z12) {
                            z11 = true;
                            break;
                        }
                        currentTimeMillis = currentTimeMillis2;
                    } else {
                        continue;
                    }
                }
            } else {
                z11 = false;
                break;
            }
        }
        this.isPause = true;
        this.mRunning = false;
        onStop(z11);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processForSimple(int i10) {
        int i11;
        boolean z10;
        boolean z11;
        double d3 = 1.0d;
        if (this.mTicksElapsed < 1.0d) {
            i11 = i10;
            z10 = true;
        } else {
            i11 = i10;
            z10 = false;
        }
        onStart(z10, i11);
        long currentTimeMillis = System.currentTimeMillis();
        while (true) {
            if (this.mRunning) {
                while (this.isPause) {
                    try {
                        Thread.sleep(30L);
                        currentTimeMillis = System.currentTimeMillis();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
                long currentTimeMillis2 = System.currentTimeMillis();
                long j2 = currentTimeMillis2 - currentTimeMillis;
                if (j2 < 8) {
                    try {
                        Thread.sleep(8 - j2);
                    } catch (Exception unused) {
                    }
                } else {
                    double msToTicks = MidiUtil.msToTicks(j2, (int) (this.mMPQN / this.mBPMScale), this.mPPQ);
                    if (msToTicks >= d3) {
                        if (this.mMetronome.update(msToTicks)) {
                            dispatch(0, this.mMetronome, null);
                        }
                        this.mMsElapsed += j2;
                        this.mTicksElapsed += msToTicks;
                        int size = this.mEventQueues.size();
                        this.mTempEvents.clear();
                        boolean z12 = false;
                        for (int i12 = 0; i12 < size; i12++) {
                            MidiTrackEventQueue midiTrackEventQueue = this.mEventQueues.get(i12);
                            if (midiTrackEventQueue != null && midiTrackEventQueue.hasMoreEvents()) {
                                ArrayList<MidiEvent> nextEventsUpToTick = midiTrackEventQueue.getNextEventsUpToTick(this.mTicksElapsed);
                                int size2 = nextEventsUpToTick.size();
                                for (int i13 = 0; i13 < size2; i13++) {
                                    MidiEvent midiEvent = nextEventsUpToTick.get(i13);
                                    midiEvent.trackNum = i12;
                                    this.mTempEvents.add(midiEvent);
                                }
                                if (midiTrackEventQueue.hasMoreEvents()) {
                                    z12 = true;
                                }
                            }
                        }
                        if (!this.mTempEvents.isEmpty()) {
                            try {
                                Collections.sort(this.mTempEvents);
                            } catch (IllegalArgumentException e7) {
                                e7.printStackTrace();
                            }
                            Iterator<MidiEvent> it = this.mTempEvents.iterator();
                            MidiEvent next = it.next();
                            MidiEvent midiEvent2 = null;
                            while (it.hasNext()) {
                                midiEvent2 = it.next();
                                if (next instanceof NoteOn) {
                                    long tick = next.getTick();
                                    while (true) {
                                        if (tick != midiEvent2.getTick()) {
                                            break;
                                        }
                                        if (midiEvent2 instanceof NoteOn noteOn2) {
                                            NoteOn noteOn = (NoteOn) next;
                                            noteOn.setNoteOffEnable(false);
                                            noteOn2.setNoteOffEnable(false);
                                            if (noteOn.getNoteValue() < noteOn2.getNoteValue()) {
                                                next = midiEvent2;
                                            }
                                        } else {
                                            if (midiEvent2 instanceof NoteOff) {
                                                ((NoteOn) next).setNoteOffEnable(true);
                                                break;
                                            }
                                            dispatch(midiEvent2.trackNum, midiEvent2, midiEvent2);
                                        }
                                        if (!it.hasNext()) {
                                            midiEvent2 = null;
                                            break;
                                        }
                                        midiEvent2 = it.next();
                                    }
                                    ((NoteOn) next).setNoteOffEnable(true);
                                } else if (!next.isAvailable) {
                                    continue;
                                }
                                if (midiEvent2 == null) {
                                    break;
                                }
                                dispatch(next.trackNum, next, midiEvent2);
                                next = midiEvent2;
                            }
                            if (next.isAvailable) {
                                dispatch(next.trackNum, next, midiEvent2);
                            }
                        }
                        this.mTicksChanged = false;
                        Callback callback = this.mCallback;
                        if (callback != null) {
                            callback.onMidiProcessUpdated((long) this.mTicksElapsed);
                        }
                        if (!z12) {
                            z11 = true;
                            break;
                        } else {
                            currentTimeMillis = currentTimeMillis2;
                            d3 = 1.0d;
                        }
                    } else {
                        continue;
                    }
                }
            } else {
                z11 = false;
                break;
            }
        }
        this.isPause = true;
        this.mRunning = false;
        onStop(z11);
    }

    private void sendOnEventForClass(int i10, MidiEvent midiEvent, MidiEvent midiEvent2, Class<? extends MidiEvent> cls) {
        ArrayList<MidiEventListener> arrayList = this.mEventsToListeners.get(cls);
        if (arrayList == null) {
            return;
        }
        Iterator<MidiEventListener> it = arrayList.iterator();
        while (it.hasNext()) {
            it.next().onEvent(i10, midiEvent, midiEvent2, this.mMsElapsed);
        }
    }

    public void disableTempoChangeEvent() {
        this.isDisableTemoEvent = true;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public void dispatch(int i10, MidiEvent midiEvent, MidiEvent midiEvent2) {
        if (midiEvent == null) {
            return;
        }
        if (midiEvent.getClass().equals(Tempo.class)) {
            if (this.isDisableTemoEvent) {
                return;
            } else {
                this.mMPQN = ((Tempo) midiEvent).getMpqn();
            }
        } else if (midiEvent.getClass().equals(TimeSignature.class)) {
            boolean z10 = this.mMetronome.getBeatNumber() != 1;
            this.mMetronome.setTimeSignature((TimeSignature) midiEvent);
            if (z10) {
                dispatch(i10, this.mMetronome, null);
            }
        }
        sendOnEventForClass(i10, midiEvent, midiEvent2, midiEvent.getClass());
        sendOnEventForClass(i10, midiEvent, midiEvent2, MidiEvent.class);
    }

    @Override // com.gamestar.perfectpiano.midiengine.util.MidiPlayerCallback
    public double getCurrentTicks() {
        return this.mTicksElapsed;
    }

    public int getMPQN() {
        return this.mMPQN;
    }

    public long getMaxTicks() {
        MidiFile midiFile = this.mMidiFile;
        if (midiFile != null) {
            return midiFile.getLengthInTicks();
        }
        return 0L;
    }

    public int getPPQ() {
        return this.mPPQ;
    }

    @Override // com.gamestar.perfectpiano.midiengine.util.MidiPlayerCallback
    public int getSmallestMeasure64Ticks() {
        int size = this.mTimeSignatures.size();
        int i10 = 0;
        for (int i11 = 0; i11 < size; i11++) {
            int measure = this.mTimeSignatures.get(i11).getMeasure();
            if (i11 == 0 || measure < i10) {
                i10 = measure;
            }
        }
        if (i10 != 0) {
            return i10 / 128;
        }
        return 30;
    }

    public List<TimeSignature> getTimeSignatures() {
        return this.mTimeSignatures;
    }

    public boolean isPause() {
        return this.isPause;
    }

    public boolean isRunning() {
        return this.mRunning;
    }

    public boolean isStarted() {
        return this.mTicksElapsed > 0.0d;
    }

    public void onStart(boolean z10, int i10) {
        Iterator<MidiEventListener> it = this.mListenersToEvents.keySet().iterator();
        if (i10 == -1) {
            i10 = computLeftKey();
        }
        while (it.hasNext()) {
            it.next().onStart(z10, i10);
        }
    }

    public void onStop(boolean z10) {
        Iterator<MidiEventListener> it = this.mListenersToEvents.keySet().iterator();
        while (it.hasNext()) {
            it.next().onStop(z10);
        }
    }

    @Override // com.gamestar.perfectpiano.midiengine.util.MidiPlayerCallback
    public void onTicksChanged(double d3) {
        this.mTicksElapsed = d3;
        MetronomeTick metronomeTick = this.mMetronome;
        if (metronomeTick != null) {
            metronomeTick.onTicksChanged(d3);
        }
        this.mTicksChanged = true;
    }

    public void pause() {
        this.isPause = true;
    }

    public void registerEventListener(MidiEventListener midiEventListener, Class<? extends MidiEvent> cls) {
        ArrayList<MidiEventListener> arrayList = this.mEventsToListeners.get(cls);
        if (arrayList == null) {
            ArrayList<MidiEventListener> arrayList2 = new ArrayList<>();
            arrayList2.add(midiEventListener);
            this.mEventsToListeners.put(cls, arrayList2);
        } else {
            arrayList.add(midiEventListener);
        }
        ArrayList<Class<? extends MidiEvent>> arrayList3 = this.mListenersToEvents.get(midiEventListener);
        if (arrayList3 == null) {
            ArrayList<Class<? extends MidiEvent>> arrayList4 = new ArrayList<>();
            arrayList4.add(cls);
            this.mListenersToEvents.put(midiEventListener, arrayList4);
            return;
        }
        arrayList3.add(cls);
    }

    public void removeTrack(int i10) {
        this.mEventQueues.remove(i10);
    }

    public void reset() {
        this.mRunning = false;
        this.mTicksElapsed = 0.0d;
        this.mMsElapsed = 0L;
        this.mTimeSignatures.clear();
        this.mMetronome.setTimeSignature(new TimeSignature());
        ArrayList<MidiTrack> tracks = this.mMidiFile.getTracks();
        if (this.mEventQueues == null) {
            this.mEventQueues = new ArrayList<>(tracks.size());
        }
        this.mNoteOnCount = MidiUtil.calculateNoteOnTime(tracks, this.mPPQ, this.mTimeSignatures);
        this.mTrackType = MidiUtil.splitTrack(tracks);
        for (int i10 = 0; i10 < tracks.size(); i10++) {
            this.mEventQueues.add(new MidiTrackEventQueue(tracks.get(i10)));
        }
    }

    public void resume() {
        this.isPause = false;
    }

    public void setBPMScale(float f7) {
        this.mBPMScale = f7;
    }

    public void setCallback(Callback callback) {
        this.mCallback = callback;
    }

    public void setSimplify(boolean z10) {
        this.mIsSimplify = z10;
        if (z10) {
            this.mTempEvents = new ArrayList<>();
        }
    }

    public synchronized void start(final int i10) {
        if (this.mRunning) {
            return;
        }
        this.isDisableTemoEvent = false;
        this.isPause = false;
        this.mRunning = true;
        new Thread(new Runnable() { // from class: com.gamestar.perfectpiano.midiengine.util.MidiProcessor.1
            @Override // java.lang.Runnable
            public void run() {
                if (MidiProcessor.this.mIsSimplify) {
                    MidiProcessor.this.processForSimple(i10);
                } else {
                    MidiProcessor.this.process(i10);
                }
            }
        }).start();
    }

    public void stop() {
        this.mRunning = false;
        this.isPause = false;
    }

    public void unregisterAllEventListeners() {
        this.mEventsToListeners.clear();
        this.mListenersToEvents.clear();
    }

    public void unregisterEventListener(MidiEventListener midiEventListener) {
        ArrayList<Class<? extends MidiEvent>> arrayList = this.mListenersToEvents.get(midiEventListener);
        if (arrayList == null) {
            return;
        }
        Iterator<Class<? extends MidiEvent>> it = arrayList.iterator();
        while (it.hasNext()) {
            this.mEventsToListeners.get(it.next()).remove(midiEventListener);
        }
        this.mListenersToEvents.remove(midiEventListener);
    }

    public void unregisterEventListener(MidiEventListener midiEventListener, Class<? extends MidiEvent> cls) {
        ArrayList<MidiEventListener> arrayList = this.mEventsToListeners.get(cls);
        if (arrayList != null) {
            arrayList.remove(midiEventListener);
        }
        ArrayList<Class<? extends MidiEvent>> arrayList2 = this.mListenersToEvents.get(midiEventListener);
        if (arrayList2 != null) {
            arrayList2.remove(cls);
        }
    }
}
