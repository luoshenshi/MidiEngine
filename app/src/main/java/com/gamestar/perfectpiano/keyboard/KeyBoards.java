package com.gamestar.perfectpiano.keyboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import android.util.SparseIntArray;
import android.view.MotionEvent;
import android.view.View;

import com.gamestar.perfectpiano.midiengine.event.ChannelEvent;
import com.gamestar.perfectpiano.midiengine.event.NoteEvent;
import com.gamestar.perfectpiano.midiengine.event.NoteOff;
import com.gamestar.perfectpiano.midiengine.event.NoteOn;

import h5.MulTracksRecordOut;
import i3.Prefs;
import p3.IUSBMidiMessageListener;
import u5.CustomSparseArray;

import java.util.ArrayList;

/* loaded from: classes.dex */
public abstract class KeyBoards extends View implements KeyBoardsInterface, KeyboardAnimator.KeyboardAnimationListener, SharedPreferences.OnSharedPreferenceChangeListener, IUSBMidiMessageListener {
    public static SparseIntArray G;
    public KeyboardMovedListener A;
    public float B;
    public KeyboardAnimator C;
    public KeyPressListener D;
    public MultiPlayListener E;
    public MulTracksRecordOut.RecordTrack F;

    /* renamed from: c, reason: collision with root package name */
    public final Context f10073c;

    /* renamed from: d, reason: collision with root package name */
    public KeyboardsRecordHelper f10074d;
    public Vibrator e;

    /* renamed from: f, reason: collision with root package name */
    public VibrationEffect f10075f;

    /* renamed from: g, reason: collision with root package name */
    public boolean f10076g;

    /* renamed from: h, reason: collision with root package name */
    public int f10077h;

    /* renamed from: i, reason: collision with root package name */
    public final CustomSparseArray<KeyPressState> f10078i;

    /* renamed from: j, reason: collision with root package name */
    public int f10079j;

    /* renamed from: k, reason: collision with root package name */
    public int f10080k;

    /* renamed from: l, reason: collision with root package name */
    public int f10081l;

    /* renamed from: m, reason: collision with root package name */
    public int f10082m;

    /* renamed from: n, reason: collision with root package name */
    public int f10083n;

    /* renamed from: o, reason: collision with root package name */
    public ArrayList<KeyboardMovedListener> f10084o;

    /* renamed from: p, reason: collision with root package name */
    public ArrayList<KeyboardMovedListener> f10085p;
    public ArrayList<KeyboardMovedListener> q;

    /* renamed from: r, reason: collision with root package name */
    public int f10086r;

    /* renamed from: s, reason: collision with root package name */
    public int f10087s;

    /* renamed from: t, reason: collision with root package name */
    public float f10088t;

    /* renamed from: u, reason: collision with root package name */
    public int f10089u;

    /* renamed from: v, reason: collision with root package name */
    public boolean f10090v;

    /* renamed from: w, reason: collision with root package name */
    public float f10091w;

    /* renamed from: x, reason: collision with root package name */
    public float f10092x;

    /* renamed from: y, reason: collision with root package name */
    public int f10093y;


    /* loaded from: classes.dex */
    public class a implements Runnable {

        /* renamed from: c, reason: collision with root package name */
        public final /* synthetic */ float f10095c;

        /* renamed from: d, reason: collision with root package name */
        public final /* synthetic */ boolean f10096d;

        public a(float f7, boolean z10) {
            this.f10095c = f7;
            this.f10096d = z10;
        }

        @Override // java.lang.Runnable
        public final void run() {
            float f7;
            KeyBoards keyBoards = KeyBoards.this;
            KeyboardAnimator keyboardAnimatorVar = new KeyboardAnimator(keyBoards.B, this.f10095c);
            keyBoards.C = keyboardAnimatorVar;
            keyboardAnimatorVar.animationListener = keyBoards;
            if (this.f10096d) {
                f7 = 100.0f;
            } else {
                f7 = 200.0f;
            }
            keyboardAnimatorVar.animationStep = (float) (47.12388980384689d / (f7 * 2.0f));
            keyboardAnimatorVar.animationProgress = 3.1415927f;
            keyboardAnimatorVar.isAnimationComplete = false;
            keyboardAnimatorVar.animationHandler.sendEmptyMessage(101);
            KeyboardAnimator.KeyboardAnimationListener keyboardAnimationListenerVar = keyboardAnimatorVar.animationListener;
            if (keyboardAnimationListenerVar != null) {
                KeyBoards keyBoards2 = (KeyBoards) keyboardAnimationListenerVar;
                keyBoards2.postInvalidate();
            }
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public KeyBoards(Context context) {
        super(context);
        this.e = null;
        this.f10075f = null;
        this.f10076g = false;
        this.f10078i = new CustomSparseArray<>();
        this.B = 0.0f;
        this.C = null;
        setClickable(true);
        this.f10073c = context;
        this.f10074d = (KeyboardsRecordHelper) context;
        Prefs.registerPreferenceChangeListener(context, this);
        float C = Prefs.getPressureRatio(context);
        this.f10091w = C;
        this.f10092x = C + 0.1f;
        Prefs.initialize(context);
        this.f10090v = Prefs.sharedPreferences.getBoolean("PRESSURESTATUS", true);
        this.f10093y = Prefs.getDrawLabelType(context);
        this.e = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        this.f10076g = Prefs.isVibratorEnabled(context);
        this.f10084o = new ArrayList<>();
        this.f10085p = new ArrayList<>();
        this.q = new ArrayList<>();
        this.f10077h = 0;
    }

    public static int g(int i10) {
        int i11 = i10 + 9;
        int i12 = i11 / 12;
        if (i12 == 0) {
            if (i10 != 0) {
                return 1;
            }
            return 0;
        }
        return ((i12 - 1) * 7) + 2 + KeyBoardsInterface.CHROMATIC_TO_MAJOR_MAP[i11 % 12];
    }

    public static SparseIntArray getInputKeysDic() {
        if (G == null) {
            G = new SparseIntArray();
        }
        if (G.size() == 0) {
            G.put(29, 60);
            G.put(51, 61);
            G.put(47, 62);
            G.put(33, 63);
            G.put(32, 64);
            G.put(34, 65);
            G.put(48, 66);
            G.put(35, 67);
            G.put(53, 68);
            G.put(36, 69);
            G.put(49, 70);
            G.put(38, 71);
            G.put(39, 72);
            G.put(43, 73);
            G.put(40, 74);
            G.put(44, 75);
            G.put(74, 76);
            G.put(68, 77);
        }
        return G;
    }

    public final void A(int i10) {
        this.f10083n = i10;
        int i11 = this.f10079j + i10;
        if (i11 > 52) {
            this.f10080k = 51;
            this.f10079j = (51 - i10) + 1;
        } else {
            this.f10080k = i11 - 1;
        }
        this.f10081l = getMidiNote(this.f10079j);
        this.f10082m = getMidiNote(this.f10080k);
        Log.e("KeyBoards", "mRightKey: " + this.f10082m);
        this.f10088t = (((float) this.f10086r) * 1.0f) / ((float) this.f10083n);
        this.f10089u = this.f10087s;
        C(this.f10079j, false, false);
    }

    public final void B(int i10, int i11) {
        this.f10079j = i10;
        A(i11);
    }

    public final void C(int i10, boolean z10, boolean z11) {
        float f7 = i10 * this.f10088t;
        KeyboardAnimator keyboardAnimatorVar = this.C;
        if (keyboardAnimatorVar != null && !keyboardAnimatorVar.isAnimationComplete) {
            keyboardAnimatorVar.isAnimationComplete = true;
            keyboardAnimatorVar.animationProgress = 3.1415927f;
            KeyboardAnimator.KeyboardAnimationListener keyboardAnimationListenerVar = keyboardAnimatorVar.animationListener;
            if (keyboardAnimationListenerVar != null) {
                KeyBoards keyBoards = (KeyBoards) keyboardAnimationListenerVar;
                keyBoards.B = keyboardAnimatorVar.endScale;
                keyBoards.postInvalidate();
                KeyboardMovedListener keyboardMovedListenerVar2 = keyBoards.A;
                if (keyboardMovedListenerVar2 != null) {
                    ((OverviewBar) keyboardMovedListenerVar2).scrollToPosition(keyBoards.B);
                }
                KeyPressListener keyPressListenerVar = keyBoards.D;
                if (keyPressListenerVar != null) {
                    keyPressListenerVar.onZoom(keyBoards.B, keyBoards.f10083n);
                }
            }
            this.C = null;
        }
        if (z10) {
            post(new a(f7, z11));
            return;
        }
        this.B = f7;
        KeyboardMovedListener keyboardMovedListenerVar4 = this.A;
        if (keyboardMovedListenerVar4 != null) {
            ((OverviewBar) keyboardMovedListenerVar4).scrollToPosition(f7);
        }
        KeyPressListener keyPressListenerVar2 = this.D;
        if (keyPressListenerVar2 != null) {
            keyPressListenerVar2.onZoom(this.B, this.f10083n);
        }
        postInvalidate();
    }

    @Override // com.gamestar.perfectpiano.keyboard.c
    public abstract int getMidiNote(int i10);

    public final void d(int i10) {
        Log.e("keyboards,", "key down" + i10);
        NoteOn noteOn = new NoteOn(0L, 0, i10, 120);
        MulTracksRecordOut.RecordTrack recordTrackVar = this.F;
        if (recordTrackVar != null) {
            recordTrackVar.addNoteEvent(noteOn);
        } else if (this.f10074d.isRecordingEnabled()) {
            this.f10074d.getRecordOutput().sendNoteEvent(i10 - 21, 9, 120, 0);
        }
    }

    public final void e(int i10) {
        Log.e("keyboards,", "key up" + i10);
        NoteOff noteOff = new NoteOff(0L, 0, i10, 120);
        MulTracksRecordOut.RecordTrack recordTrackVar = this.F;
        if (recordTrackVar != null) {
            recordTrackVar.addNoteEvent(noteOff);
        } else if (this.f10074d.isRecordingEnabled()) {
            this.f10074d.getRecordOutput().sendNoteEvent(i10 - 21, 8, 120, this.f10077h);
        }
    }

    @Override // p3.a
    public int getCurrentInstrumentType() {
        return 0;
    }

    @Override // com.gamestar.perfectpiano.keyboard.c
    public float getKeyWidth() {
        return this.f10088t;
    }

    public int getKeyboardChannel() {
        return this.f10077h;
    }

    @Override // com.gamestar.perfectpiano.keyboard.c
    public int getLeftWhiteKeyNum() {
        return this.f10079j;
    }

    @Override
    public float getOffsetX() {
        return this.B;
    }

    @Override // com.gamestar.perfectpiano.keyboard.c
    public MulTracksRecordOut.RecordTrack getRecordTrack() {
        return this.F;
    }

    public int getRightWhiteKeyNum() {
        return this.f10080k;
    }

    @Override
    public int getVisibleWhiteKeyNum() {
        return this.f10083n;
    }

    public final void i() {
        Prefs.initialize(this.f10073c);
        Prefs.sharedPreferences.unregisterOnSharedPreferenceChangeListener(this);
    }

    public final void j(MotionEvent motionEvent, int i10) {
        int action = motionEvent.getAction();
        int i11 = action & 255;
        CustomSparseArray<KeyPressState> customSparseArrayVar = this.f10078i;
        if (i11 == 5) {
            int i12 = action >> 8;
            KeyboardMovedListener o10 = o(motionEvent, i12);
            if (o10 == null) {
                Log.e("KeyBoard", "can't find view");
                return;
            }
            Integer valueOf = Integer.valueOf(motionEvent.getPointerId(i12));
            if (!customSparseArrayVar.a(valueOf.intValue())) {
                customSparseArrayVar.put(valueOf.intValue(), new KeyPressState());
            }
            return;
        }
        if (i11 == 0) {
            KeyboardMovedListener o11 = o(motionEvent, 0);
            if (o11 == null) {
                return;
            }
            Integer valueOf2 = Integer.valueOf(motionEvent.getPointerId(0));
            if (!customSparseArrayVar.a(valueOf2.intValue())) {
                customSparseArrayVar.put(valueOf2.intValue(), new KeyPressState());
            }
            return;
        }
        if (i11 == 1) {
            int pointerId = motionEvent.getPointerId(0);
            if (o(motionEvent, 0) == null) {
                return;
            }
            Integer valueOf3 = Integer.valueOf(pointerId);
            KeyPressState keyPressState3 = customSparseArrayVar.get(valueOf3.intValue());
            if (keyPressState3 == null) {
                return;
            }
            customSparseArrayVar.remove(valueOf3.intValue());
            keyPressState3.pressStrength = 99;
            keyPressState3.touchPressure = 99;
            keyPressState3.activeKey = null;
            return;
        }
        if (i11 == 6) {
            int i15 = action >> 8;
            int pointerId2 = motionEvent.getPointerId(i15);
            if (o(motionEvent, i15) == null) {
                return;
            }
            Integer valueOf4 = Integer.valueOf(pointerId2);
            KeyPressState keyPressState4 = customSparseArrayVar.get(valueOf4.intValue());
            if (keyPressState4 == null) {
                return;
            }
            customSparseArrayVar.remove(valueOf4.intValue());
            keyPressState4.pressStrength = 99;
            keyPressState4.touchPressure = 99;
            keyPressState4.activeKey = null;
            return;
        }
        if (i11 == 2) {
            int pointerId3 = motionEvent.getPointerId(i10);
            KeyboardMovedListener o12 = o(motionEvent, i10);
            if (o12 == null) {
                return;
            }
            Integer valueOf5 = Integer.valueOf(pointerId3);
            if (!customSparseArrayVar.a(valueOf5.intValue())) {
                customSparseArrayVar.put(valueOf5.intValue(), new KeyPressState());
            }
        }
    }

    public final void k() {
        int i10 = this.f10080k;
        int i11 = this.f10083n;
        if (i10 < 52 - i11) {
            this.f10079j += i11;
            this.f10080k = i10 + i11;
        } else if (i10 < 51) {
            this.f10080k = 51;
            this.f10079j = (51 - i11) + 1;
        }
        this.f10081l = getMidiNote(this.f10079j);
        this.f10082m = getMidiNote(this.f10080k);
        C(this.f10079j, true, false);
        if (this.f10074d.isRecordingEnabled()) {
            this.f10074d.getRecordOutput().sendNoteEvent(0, 2, 120, this.f10077h);
        }
    }

    public final void l() {
        int i10 = this.f10079j;
        int i11 = this.f10083n;
        if (i10 >= i11) {
            this.f10079j = i10 - i11;
            this.f10080k -= i11;
        } else if (i10 > 0) {
            this.f10079j = 0;
            this.f10080k = (i11 + 0) - 1;
        }
        this.f10081l = getMidiNote(this.f10079j);
        this.f10082m = getMidiNote(this.f10080k);
        C(this.f10079j, true, false);
        if (this.f10074d.isRecordingEnabled()) {
            this.f10074d.getRecordOutput().sendNoteEvent(0, 3, 120, this.f10077h);
        }
    }

    public final void n() {
        int i10 = this.f10080k;
        if (i10 < 51) {
            this.f10079j++;
            this.f10080k = i10 + 1;
        }
        this.f10081l = getMidiNote(this.f10079j);
        this.f10082m = getMidiNote(this.f10080k);
        C(this.f10079j, true, true);
        if (this.f10074d.isRecordingEnabled()) {
            this.f10074d.getRecordOutput().sendNoteEvent(0, 4, 120, this.f10077h);
        }
    }

    public final KeyboardMovedListener o(MotionEvent motionEvent, int i10) {
        int i11;
        KeyboardMovedListener keyboardMovedListenerVar;
        float x10 = motionEvent.getX(i10) + this.B;
        float y10 = motionEvent.getY(i10);
        return null;
    }

    @Override // android.view.View
    public final void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.save();
        canvas.translate(-this.B, 0.0f);
        canvas.restore();
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
    public final void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String str) {
        char c10;
        str.getClass();
        switch (str.hashCode()) {
            case -580500873:
                if (str.equals("PRESSURESTATUS")) {
                    c10 = 0;
                    break;
                }
                c10 = 65535;
                break;
            case -451435829:
                if (str.equals("VIBRATOR_STATE")) {
                    c10 = 1;
                    break;
                }
                c10 = 65535;
                break;
            case 547167358:
                if (str.equals("KEYSNUMBERLM")) {
                    c10 = 2;
                    break;
                }
                c10 = 65535;
                break;
            case 648612682:
                if (str.equals("DRAWLABELTYPE")) {
                    c10 = 3;
                    break;
                }
                c10 = 65535;
                break;
            case 1268258082:
                if (str.equals("KEYSNUMBERSHEET")) {
                    c10 = 4;
                    break;
                }
                c10 = 65535;
                break;
            case 1365275846:
                if (str.equals("PRESSURERATIO")) {
                    c10 = 5;
                    break;
                }
                c10 = 65535;
                break;
            case 1439673917:
                if (str.equals("KEYSNUMBER")) {
                    c10 = 6;
                    break;
                }
                c10 = 65535;
                break;
            default:
                c10 = 65535;
                break;
        }
        Context context = this.f10073c;
        switch (c10) {
            case 0:
                Prefs.initialize(context);
                this.f10090v = Prefs.sharedPreferences.getBoolean("PRESSURESTATUS", true);
                return;
            case 1:
                this.f10076g = Prefs.isVibratorEnabled(context);
                return;
            case 2:
                A(Prefs.getKeysNumberForLearningMode(context));
                return;
            case 3:
                this.f10093y = Prefs.getDrawLabelType(context);
                invalidate();
                return;
            case 4:
                A(Prefs.getSheetKeysNumber(context));
                return;
            case 5:
                float C = Prefs.getPressureRatio(context);
                this.f10091w = C;
                this.f10092x = C + 0.1f;
                return;
            case 6:
                A(Prefs.getKeysNumber(context));
                return;
            default:
                return;
        }
    }

    @Override // android.view.View
    public final void onSizeChanged(int i10, int i11, int i12, int i13) {
        super.onSizeChanged(i10, i11, i12, i13);
        this.f10086r = i10;
        this.f10087s = i11;
        this.f10088t = (i10 * 1.0f) / this.f10083n;
        this.f10089u = i11;
        C(this.f10079j, false, false);
    }

    @Override // android.view.View
    public final boolean onTouchEvent(MotionEvent motionEvent) {
        int action = motionEvent.getAction();
        int i10 = action & 255;
        CustomSparseArray<KeyPressState> customSparseArrayVar = this.f10078i;
        if (i10 == 5) {
            int i11 = action >> 8;
            KeyboardMovedListener o10 = o(motionEvent, i11);
            if (o10 == null) {
                Log.e("KeyBoard", "can't find view");
            } else {
                Integer valueOf = Integer.valueOf(motionEvent.getPointerId(i11));
                if (!customSparseArrayVar.a(valueOf.intValue())) {
                    customSparseArrayVar.put(valueOf.intValue(), new KeyPressState());
                }
            }
        } else {
            if (i10 == 0) {
                KeyboardMovedListener o11 = o(motionEvent, 0);
                if (o11 == null) {
                    Log.e("KeyBoard", "can't find view");
                } else {
                    Integer valueOf2 = Integer.valueOf(motionEvent.getPointerId(0));
                    if (!customSparseArrayVar.a(valueOf2.intValue())) {
                        customSparseArrayVar.put(valueOf2.intValue(), new KeyPressState());
                    }
                }
            } else if (i10 == 1) {
                int pointerId = motionEvent.getPointerId(0);
                if (o(motionEvent, 0) != null) {
                    Integer valueOf3 = Integer.valueOf(pointerId);
                    KeyPressState keyPressState3 = customSparseArrayVar.get(valueOf3.intValue());
                    if (keyPressState3 != null) {
                        customSparseArrayVar.remove(valueOf3.intValue());
                        keyPressState3.pressStrength = 99;
                        keyPressState3.touchPressure = 99;
                        keyPressState3.activeKey = null;
                    }
                }
            } else if (i10 == 6) {
                int i14 = action >> 8;
                int pointerId2 = motionEvent.getPointerId(i14);
                if (o(motionEvent, i14) != null) {
                    Integer valueOf4 = Integer.valueOf(pointerId2);
                    KeyPressState keyPressState4 = customSparseArrayVar.get(valueOf4.intValue());
                    if (keyPressState4 != null) {
                        customSparseArrayVar.remove(valueOf4.intValue());
                        keyPressState4.pressStrength = 99;
                        keyPressState4.touchPressure = 99;
                        keyPressState4.activeKey = null;
                    }
                }
            } else if (i10 == 2) {
                for (int i15 = 0; i15 < motionEvent.getPointerCount(); i15++) {
                    int pointerId3 = motionEvent.getPointerId(i15);
                    KeyboardMovedListener o12 = o(motionEvent, i15);
                    if (o12 == null) {
                        break;
                    }
                    Integer valueOf5 = Integer.valueOf(pointerId3);
                    if (!customSparseArrayVar.a(valueOf5.intValue())) {
                        customSparseArrayVar.put(valueOf5.intValue(), new KeyPressState());
                    }
                }
            }
        }
        return true;
    }

    public final void p(ChannelEvent channelEvent) {
        KeyboardMovedListener a10;
        KeyboardMovedListener a11;
        int type = channelEvent.getType();
        if (type != 2) {
            if (type != 3) {
                if (type != 4) {
                    if (type != 5) {
                        if (type != 6) {
                            if (type != 8) {
                                if (type != 9) {
                                    if (type == 14) {
                                        return;
                                    }
                                    return;
                                }
                                return;
                            }
                            return;
                        }
                        q(((NoteEvent) channelEvent)._noteIndex);
                        return;
                    }
                    y();
                    return;
                }
                n();
                return;
            }
            l();
            return;
        }
        k();
    }

    public final void q(int i10) {
        if (i10 < 0) {
            i10 = 0;
        }
        int i11 = this.f10083n;
        if (i10 + i11 > 52) {
            i10 = 52 - i11;
        }
        B(i10, i11);
        if (this.f10074d.isRecordingEnabled()) {
            this.f10074d.getRecordOutput().sendNoteEvent(i10, 6, 120, this.f10077h);
        }
    }

    public final int getScrollDirection(int i10) {
        int i11 = this.f10081l;
        if (i10 < i11) {
            return i10 - i11;
        }
        int i12 = this.f10082m;
        if (i10 > i12) {
            return i10 - i12;
        }
        return 0;
    }

    @Override // com.gamestar.perfectpiano.keyboard.c
    public void setKeyboardChannel(int i10) {
        this.f10077h = i10;
    }

    @Override // com.gamestar.perfectpiano.keyboard.c
    public void setOnMovedListener(KeyboardMovedListener keyboardMovedListenerVar) {
        this.A = keyboardMovedListenerVar;
    }

    @Override // com.gamestar.perfectpiano.keyboard.c
    public void setOnMultiPlayListener(MultiPlayListener multiPlayListenerVar) {
        this.E = multiPlayListenerVar;
    }

    @Override // com.gamestar.perfectpiano.keyboard.c
    public void setOnPressKeyListener(KeyPressListener keyPressListenerVar) {
        this.D = keyPressListenerVar;
    }

    public final void y() {
        int i10 = this.f10079j;
        if (i10 > 0) {
            this.f10079j = i10 - 1;
            this.f10080k--;
        }
        this.f10081l = getMidiNote(this.f10079j);
        this.f10082m = getMidiNote(this.f10080k);
        C(this.f10079j, true, true);
        if (this.f10074d.isRecordingEnabled()) {
            this.f10074d.getRecordOutput().sendNoteEvent(0, 5, 120, this.f10077h);
        }
    }

    public final void updateOffsetX(float f7) {
        KeyboardAnimator keyboardAnimatorVar = this.C;
        if (keyboardAnimatorVar != null && !keyboardAnimatorVar.isAnimationComplete) {
            keyboardAnimatorVar.isAnimationComplete = true;
            keyboardAnimatorVar.animationProgress = 3.1415927f;
            KeyboardAnimator.KeyboardAnimationListener keyboardAnimationListenerVar = keyboardAnimatorVar.animationListener;
            if (keyboardAnimationListenerVar != null) {
                KeyBoards keyBoards = (KeyBoards) keyboardAnimationListenerVar;
                keyBoards.B = keyboardAnimatorVar.endScale;
                keyBoards.postInvalidate();
                KeyboardMovedListener keyboardMovedListenerVar2 = keyBoards.A;
                if (keyboardMovedListenerVar2 != null) {
                    ((OverviewBar) keyboardMovedListenerVar2).scrollToPosition(keyBoards.B);
                }
                KeyPressListener keyPressListenerVar = keyBoards.D;
                if (keyPressListenerVar != null) {
                    keyPressListenerVar.onZoom(keyBoards.B, keyBoards.f10083n);
                }
            }
            this.C = null;
        }
        this.B = f7;
        float f10 = this.f10088t;
        int i10 = (int) (f7 / f10);
        if (f7 % f10 > f10 / 2.0f) {
            i10++;
        }
        if (f7 <= 0.0f) {
            this.B = 0.0f;
            i10 = 0;
        }
        int i11 = this.f10083n;
        int i12 = 52 - i11;
        float f11 = i12 * f10;
        if (this.B >= f11) {
            this.B = f11;
            i10 = i12;
        }
        this.f10079j = i10;
        int i13 = i10 + i11;
        if (i13 > 52) {
            this.f10080k = 51;
            this.f10079j = (51 - i11) + 1;
        } else {
            this.f10080k = i13 - 1;
        }
        this.f10081l = getMidiNote(this.f10079j);
        this.f10082m = getMidiNote(this.f10080k);

        postInvalidate();
        KeyboardMovedListener keyboardMovedListenerVar4 = this.A;
        if (keyboardMovedListenerVar4 != null) {
            ((OverviewBar) keyboardMovedListenerVar4).scrollToPosition(this.B);
        }
        KeyPressListener keyPressListenerVar2 = this.D;
        if (keyPressListenerVar2 != null) {
            keyPressListenerVar2.onZoom(this.B, this.f10083n);
        }
        if (this.f10074d.isRecordingEnabled()) {
            this.f10074d.getRecordOutput().sendNoteEvent(i10, 6, 120, this.f10077h);
        }
    }

    @Override // com.gamestar.perfectpiano.keyboard.c
    public View getView() {
        return this;
    }
}
