package com.gamestar.perfectpiano.keyboard;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;

/* compiled from: Key.java */
/* loaded from: classes.dex */
public abstract class Key {

    /* renamed from: u, reason: collision with root package name */
    public static final int[] WHITE_KEY_COLORS = {-273633104, -275322176, -269828458, -269838644, -275335446, -275326998, -170268010, -270688035, -271007784};

    /* renamed from: v, reason: collision with root package name */
    public static final int[] BLACK_KEY_COLORS = {-1346322240, -1346596977, -1342201734, -1343166836, -1348928616, -1354182196, -1352362515, -1344429859, -1344749608};

    /* renamed from: w, reason: collision with root package name */
    public static final String[] NOTE_NAMES = {"A0", "B0", "C1", "D1", "E1", "F1", "G1", "A1", "B1", "C2", "D2", "E2", "F2", "G2", "A2", "B2", "C3", "D3", "E3", "F3", "G3", "A3", "B3", "C4", "D4", "E4", "F4", "G4", "A4", "B4", "C5", "D5", "E5", "F5", "G5", "A5", "B5", "C6", "D6", "E6", "F6", "G6", "A6", "B6", "C7", "D7", "E7", "F7", "G7", "A7", "B7", "C8"};

    /* renamed from: x, reason: collision with root package name */
    public static final String[] SOLFEGE_NAMES = {"la", "si", "do", "re", "mi", "fa", "sol", "la", "si", "do", "re", "mi", "fa", "sol", "la", "si", "do", "re", "mi", "fa", "sol", "la", "si", "do", "re", "mi", "fa", "sol", "la", "si", "do", "re", "mi", "fa", "sol", "la", "si", "do", "re", "mi", "fa", "sol", "la", "si", "do", "re", "mi", "fa", "sol", "la", "si", "do"};

    /* renamed from: y, reason: collision with root package name */
    public static final String[] NUMBER_NOTATION = {"6", "7", "1", "2", "3", "4", "5", "6", "7", "1", "2", "3", "4", "5", "6", "7", "1", "2", "3", "4", "5", "6", "7", "1", "2", "3", "4", "5", "6", "7", "1", "2", "3", "4", "5", "6", "7", "1", "2", "3", "4", "5", "6", "7", "1", "2", "3", "4", "5", "6", "7", "1"};

    /* renamed from: a, reason: collision with root package name */
    public boolean isPressed;
    public final boolean isWhiteKey;

    /* renamed from: c, reason: collision with root package name */
    public final boolean isRootNote;

    /* renamed from: f, reason: collision with root package name */
    public final int midiNoteIndex;

    /* renamed from: g, reason: collision with root package name */
    public int xPosition;

    /* renamed from: i, reason: collision with root package name */
    public float yPosition;

    /* renamed from: j, reason: collision with root package name */
    public int keyWidth;

    /* renamed from: k, reason: collision with root package name */
    public float keyHeight;

    /* renamed from: l, reason: collision with root package name */
    public int octave;

    /* renamed from: m, reason: collision with root package name */
    public final int noteIndex;

    /* renamed from: n, reason: collision with root package name */
    public int f10207n;

    /* renamed from: o, reason: collision with root package name */
    public int f10208o;

    /* renamed from: p, reason: collision with root package name */
    public int f10209p;
    public int q;

    /* renamed from: r, reason: collision with root package name */
    public final Paint keyBackgroundPaint;

    /* renamed from: s, reason: collision with root package name */
    public final Paint keyBorderPaint;

    /* renamed from: t, reason: collision with root package name */
    public final Paint textPaint;

    /* renamed from: d, reason: collision with root package name */
    public boolean isActive = false;
    public int touchPointerId = -1;

    /* renamed from: h, reason: collision with root package name */
    public int keyLabelIndex = 0;

    /**
     * Constructor for a piano key.
     *
     * @param midiNoteIndex The MIDI note number of the key.
     */
    public Key(int midiNoteIndex) {
        this.midiNoteIndex = midiNoteIndex;

        // Determine whether the key is white or black
        int adjustedNoteIndex = (midiNoteIndex + 9) % 12;

        this.noteIndex = midiNoteIndex % 12;
        this.isWhiteKey = adjustedNoteIndex != 1 && adjustedNoteIndex != 3 &&
                adjustedNoteIndex != 6 && adjustedNoteIndex != 8 &&
                adjustedNoteIndex != 10;
        this.isRootNote = adjustedNoteIndex == 0;

        // Calculate the octave based on MIDI note index
        this.octave = (midiNoteIndex + 9) / 12;

        // Initialize paint objects for rendering
        this.keyBackgroundPaint = new Paint();
        this.keyBackgroundPaint.setDither(true);

        this.keyBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.keyBorderPaint.setColor(BLACK_KEY_COLORS[this.octave]);

        this.textPaint = new Paint();
        this.textPaint.setTextAlign(Paint.Align.CENTER);
        this.textPaint.setStrokeWidth(5.0f);
        this.textPaint.setStrokeCap(Paint.Cap.ROUND);
        this.textPaint.setTypeface(Typeface.DEFAULT);
    }

    /**
     * Resets the key state (deactivates it).
     */
    public final void resetKeyState() {
        this.isPressed = false;
        this.touchPointerId = -1;
        this.isActive = false;
    }

    /**
     * Abstract method for drawing the key.
     * Subclasses should override this method to implement specific drawing logic.
     *
     * @param canvas      The canvas on which to draw the key.
     * @param scaleFactor The scaling factor for rendering.
     * @param xOffset     The horizontal offset.
     * @param yOffset     The vertical offset.
     */
    public void drawKey(Canvas canvas, float scaleFactor, int xOffset, int yOffset) {
        // This method should be implemented in subclasses.
    }

}