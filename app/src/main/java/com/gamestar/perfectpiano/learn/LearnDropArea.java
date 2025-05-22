package com.gamestar.perfectpiano.learn;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Message;

import com.chengtao.pianoview.view.PianoView;
import com.gamestar.perfectpiano.keyboard.KeyBoards;
import com.gamestar.perfectpiano.keyboard.KeyBoardsInterface;

import java.util.concurrent.LinkedBlockingQueue;

import i3.Prefs;
import w3.LearnNote;
import w3.LearnNoteHelper;

/* compiled from: LearnDropArea.java */
/* loaded from: classes.dex */
public final class LearnDropArea extends DropScene implements SharedPreferences.OnSharedPreferenceChangeListener, DropSeekBar.SeekBarListener {
    public int T;
    public boolean U;
    public int V;
    public float W;
    public int X;
    public int Y;
    public int Z;

    public LearnDropArea(Context context, LearnNoteHelper learnNoteHelperVar, PianoView pianoView) {
        super(context, learnNoteHelperVar, false, pianoView);
        this.T = -1;
        this.U = true;
        this.W = 1.0f;
        this.X = 0;
        this.Y = 0;
        this.Z = 0;
        NotesChannel.isDebugMode = this.isSurfaceInitialized;
        Prefs.registerPreferenceChangeListener(context, this);
    }

    public final void C() {
        Handler handler;
        if (this.isMidiInputCleared && (handler = this.handler) != null) {
            handler.removeMessages(8);
            Message obtainMessage = this.handler.obtainMessage(8);
            obtainMessage.obj = Boolean.TRUE;
            this.handler.sendMessage(obtainMessage);
        }
    }

    public final void D(LearnNote learnNoteVar) {
        Handler handler;
        if (this.U && (handler = this.handler) != null && learnNoteVar.isPressable && !learnNoteVar.isAlreadyPlayed && !this.isMidiInputCleared) {
            Message obtainMessage = handler.obtainMessage(8);
            obtainMessage.obj = Boolean.FALSE;
            this.handler.sendMessage(obtainMessage);
            int i10 = learnNoteVar.noteIndex;
            this.T = i10;
            KeyBoardsInterface keyBoardsInterfaceVar = this.keyBoardsInterface;
            if (keyBoardsInterfaceVar != null) {
//                ((KeyBoards) cVar).m(i10, qVar.f32424g);
            }
        }
    }

    @Override // com.gamestar.perfectpiano.learn.h, com.gamestar.perfectpiano.keyboard.c.a
    public final void updateKeyState(int keyIndex, boolean isPressed) {
        super.updateKeyState(keyIndex, isPressed);
        if (this.T == keyIndex) {
            C();
        }
    }

    @Override // com.gamestar.perfectpiano.learn.f
    public final void seekTo(long j2) {
        boolean z10;
        DropProgressBar dropProgressBarVar = this.dropProgressBar;
        if (dropProgressBarVar != null) {
            dropProgressBarVar.maxProgress = j2;
            dropProgressBarVar.setProgress(0.0d);
        }
        this.isPlaybackStopped = false;
        this.currentPlayTime = 0.0d;
        int u10 = Prefs.getAutoPlayS1(this.context);
        this.V = u10;
        if (u10 == 2) {
            z10 = true;
        } else {
            z10 = false;
        }
        this.U = z10;
        this.W = 1.0f;
        if (u10 != 1) {
            if (u10 == 2 && 1.0f > 0.0f) {
                this.W = 0.5f;
            }
        } else {
            this.W = 0.0f;
        }
        this.X = 0;
        this.Y = 0;
        this.Z = 0;
    }

    @Override
    public void updateMarkerPosition(Marker markerVar) {

    }

    public final boolean onNotePlayed(LearnNote learnNote) {
        boolean z10;
        Integer peek;
        KeyBoardsInterface keyBoardsInterfaceVar;
        Handler handler;
        int i10 = learnNote.noteIndex;
        LinkedBlockingQueue<Integer> linkedBlockingQueue = this.midiQueue;
        linkedBlockingQueue.poll();
        KeyBoardsInterface keyBoardsInterfaceVar2 = this.keyBoardsInterface;
        if (keyBoardsInterfaceVar2 != null) {
            int s8 = ((KeyBoards) keyBoardsInterfaceVar2).getScrollDirection(i10);
            int i11 = this.V;
            PlayMode playModeVar = PlayMode.BOTH;
            z10 = true;
            if (i11 == 1) {
                PlayMode playModeVar2 = this.playMode;
                if (playModeVar2 == playModeVar) {
                    ((KeyBoards) this.keyBoardsInterface).p(learnNote.noteEvent);
                } else if (s8 == 0 && learnNote.handType == playModeVar2.toInt()) {
                    ((KeyBoards) this.keyBoardsInterface).p(learnNote.noteEvent);
                } else {
//                    ((KeyBoards) this.f10422g).r(qVar.f32420a);
                }
            } else {
                PlayMode playModeVar3 = this.playMode;
                if (playModeVar3 == playModeVar) {
                    if (s8 != 0) {
                        ((KeyBoards) this.keyBoardsInterface).p(learnNote.noteEvent);
                        sendMidiNoteEvent(i10, learnNote.noteEvent.getType());
                    } else {
                        D(learnNote);
                    }
                } else if (s8 == 0 && learnNote.handType == playModeVar3.toInt()) {
                    D(learnNote);
                } else {
//                    ((KeyBoards) this.f10422g).r(qVar.f32420a);
                    sendMidiNoteEvent(i10, learnNote.noteEvent.getType());
                }
            }
            peek = linkedBlockingQueue.peek();
            keyBoardsInterfaceVar = this.keyBoardsInterface;
            if (keyBoardsInterfaceVar != null && (handler = this.handler) != null) {
                if (peek != null) {
                    handler.sendEmptyMessage(4);
                    return z10;
                }
                int s10 = ((KeyBoards) keyBoardsInterfaceVar).getScrollDirection(peek);
                if (s10 == 0) {
                    this.handler.sendEmptyMessage(4);
                } else if (s10 < 0) {
                    this.handler.sendEmptyMessage(5);
                } else {
                    this.handler.sendEmptyMessage(6);
                }
            }
            return z10;
        }
        z10 = false;
        peek = linkedBlockingQueue.peek();
        keyBoardsInterfaceVar = this.keyBoardsInterface;
        return z10;
    }


    @Override // com.gamestar.perfectpiano.learn.w.a
    public final void onMissedNote(int noteIndex, int intensity) {
        if (((KeyBoards) this.keyBoardsInterface).getScrollDirection(noteIndex) == 0 && intensity != -1) {
            if (intensity != 0) {
                if (intensity != 4) {
                    this.X++;
                    return;
                } else {
                    this.Z++;
                    return;
                }
            }
            this.Y++;
        }
    }

    @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
    public final void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String str) {
        boolean z10;
        if (str.equals("AUTOPLAY_S1")) {
            int u10 = Prefs.getAutoPlayS1(this.context);
            this.V = u10;
            if (u10 == 2) {
                z10 = true;
            } else {
                z10 = false;
            }
            this.U = z10;
            if (!z10) {
                this.T = -1;
                C();
            }
            int i10 = this.V;
            if (i10 != 1) {
                if (i10 == 2 && this.W > 0.0f) {
                    this.W = 0.5f;
                    return;
                }
                return;
            }
            this.W = 0.0f;
        }
    }

    @Override // com.gamestar.perfectpiano.learn.h, com.gamestar.opengl.components.Scene
    public final void updateScene(float f7) {
        recalculateSceneLayout();
        if (this.isMidiInputCleared) {
            return;
        }
        super.updateScene(f7);
    }

    @Override // com.gamestar.perfectpiano.learn.h
    public final DropProgressBar createProgressBar() {
        DropSeekBar dropSeekBarVar = new DropSeekBar(this.context);
        dropSeekBarVar.listener = this;
        return dropSeekBarVar;
    }

    @Override // com.gamestar.perfectpiano.learn.h
    public final boolean shouldEnableSurfaceRendering() {
        Prefs.initialize(this.context);
        return Prefs.sharedPreferences.getBoolean("DROP_RECT", false);
    }

    @Override // com.gamestar.perfectpiano.learn.h
    public final boolean shouldAutoScrollNotes() {
        return true;
    }

    @Override
    public void onSeekStarted(double progress) {

    }

    @Override
    public void onSeeking(double progress) {

    }

    @Override
    public void onSeekEnded(double progress) {

    }
}
