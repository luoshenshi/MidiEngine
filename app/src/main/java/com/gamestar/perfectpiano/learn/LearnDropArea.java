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
    public int activeNoteIndex;
    public boolean isAutoPlayEnabled;
    public int autoPlayState;
    public float playSpeed;
    public int missCount;
    public int perfectCount;
    public int goodCount;

    public LearnDropArea(Context context, LearnNoteHelper learnNoteHelperVar, PianoView pianoView) {
        super(context, learnNoteHelperVar, false, pianoView);
        this.activeNoteIndex = -1;
        this.isAutoPlayEnabled = true;
        this.playSpeed = 1.0f;
        this.missCount = 0;
        this.perfectCount = 0;
        this.goodCount = 0;
        NotesChannel.isDebugMode = this.isSurfaceInitialized;
        Prefs.registerPreferenceChangeListener(context, this);
    }

    public void checkAutoPlayState() {
        Handler localHandler;
        if (this.isMidiInputCleared && (localHandler = this.handler) != null) {
            localHandler.removeMessages(8);
            Message obtainMessage = this.handler.obtainMessage(8);
            obtainMessage.obj = Boolean.TRUE;
            this.handler.sendMessage(obtainMessage);
        }
    }

    public void playNoteAutomatically(LearnNote learnNoteVar) {
        Handler localHandler;
        if (this.isAutoPlayEnabled && (localHandler = this.handler) != null && learnNoteVar.isPressable && !learnNoteVar.isAlreadyPlayed && !this.isMidiInputCleared) {
            Message obtainMessage = localHandler.obtainMessage(8);
            obtainMessage.obj = Boolean.FALSE;
            this.handler.sendMessage(obtainMessage);
            this.activeNoteIndex = learnNoteVar.noteIndex;
            KeyBoardsInterface keyBoardsInterfaceVar = this.keyBoardsInterface;
            if (keyBoardsInterfaceVar != null) {
                // Implementation hook placeholder
            }
        }
    }

    @Override
    public void updateKeyState(int keyIndex, boolean isPressed) {
        super.updateKeyState(keyIndex, isPressed);
        if (this.activeNoteIndex == keyIndex) {
            checkAutoPlayState();
        }
    }

    @Override
    public void seekTo(long j2) {
        DropProgressBar dropProgressBarVar = this.dropProgressBar;
        if (dropProgressBarVar != null) {
            dropProgressBarVar.maxProgress = j2;
            dropProgressBarVar.setProgress(0.0d);
        }
        this.isPlaybackStopped = false;
        this.currentPlayTime = 0.0d;
        int autoState = Prefs.getAutoPlayS1(this.context);
        this.autoPlayState = autoState;

        this.isAutoPlayEnabled = (autoState == 2);
        this.playSpeed = 1.0f;

        if (autoState != 1) {
            if (autoState == 2) {
                this.playSpeed = 0.5f;
            }
        } else {
            this.playSpeed = 0.0f;
        }

        this.missCount = 0;
        this.perfectCount = 0;
        this.goodCount = 0;
    }

    @Override
    public void updateMarkerPosition(Marker markerVar) {
    }

    public boolean onNotePlayed(LearnNote learnNote) {
        boolean playedSuccessfully;
        Integer peek;
        KeyBoardsInterface kbInterface;
        Handler localHandler;
        int noteIdx = learnNote.noteIndex;
        LinkedBlockingQueue<Integer> linkedBlockingQueue = this.midiQueue;
        linkedBlockingQueue.poll();

        KeyBoardsInterface currentKbInterface = this.keyBoardsInterface;
        if (currentKbInterface != null) {
            int scrollDir = ((KeyBoards) currentKbInterface).getScrollDirection(noteIdx);
            int currentAutoState = this.autoPlayState;
            PlayMode bothMode = PlayMode.BOTH;
            playedSuccessfully = true;

            if (currentAutoState == 1) {
                PlayMode currentPlayMode = this.playMode;
                if (currentPlayMode == bothMode) {
                    ((KeyBoards) this.keyBoardsInterface).handleChannelEvent(learnNote.noteEvent);
                } else if (scrollDir == 0 && learnNote.handType == currentPlayMode.toInt()) {
                    ((KeyBoards) this.keyBoardsInterface).handleChannelEvent(learnNote.noteEvent);
                }
            } else {
                PlayMode currentPlayMode = this.playMode;
                if (currentPlayMode == bothMode) {
                    if (scrollDir != 0) {
                        ((KeyBoards) this.keyBoardsInterface).handleChannelEvent(learnNote.noteEvent);
                        sendMidiNoteEvent(noteIdx, learnNote.noteEvent.getType());
                    } else {
                        playNoteAutomatically(learnNote);
                    }
                } else if (scrollDir == 0 && learnNote.handType == currentPlayMode.toInt()) {
                    playNoteAutomatically(learnNote);
                } else {
                    sendMidiNoteEvent(noteIdx, learnNote.noteEvent.getType());
                }
            }

            peek = linkedBlockingQueue.peek();
            kbInterface = this.keyBoardsInterface;
            if (kbInterface != null && (localHandler = this.handler) != null) {
                if (peek != null) {
                    localHandler.sendEmptyMessage(4);
                    return playedSuccessfully;
                }
                int peekScrollDir = ((KeyBoards) kbInterface).getScrollDirection(peek);
                if (peekScrollDir == 0) {
                    this.handler.sendEmptyMessage(4);
                } else if (peekScrollDir < 0) {
                    this.handler.sendEmptyMessage(5);
                } else {
                    this.handler.sendEmptyMessage(6);
                }
            }
            return playedSuccessfully;
        }

        playedSuccessfully = false;
        return playedSuccessfully;
    }

    @Override
    public void onMissedNote(int noteIndex, int intensity) {
        if (((KeyBoards) this.keyBoardsInterface).getScrollDirection(noteIndex) == 0 && intensity != -1) {
            if (intensity != 0) {
                if (intensity != 4) {
                    this.missCount++;
                } else {
                    this.goodCount++;
                }
            } else {
                this.perfectCount++;
            }
        }
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        if ("AUTOPLAY_S1".equals(key)) {
            int autoState = Prefs.getAutoPlayS1(this.context);
            this.autoPlayState = autoState;
            this.isAutoPlayEnabled = (autoState == 2);
            if (!this.isAutoPlayEnabled) {
                this.activeNoteIndex = -1;
                checkAutoPlayState();
            }
            if (this.autoPlayState != 1) {
                if (this.autoPlayState == 2 && this.playSpeed > 0.0f) {
                    this.playSpeed = 0.5f;
                }
            } else {
                this.playSpeed = 0.0f;
            }
        }
    }

    @Override
    public void updateScene(float f7) {
        recalculateSceneLayout();
        if (this.isMidiInputCleared) {
            return;
        }
        super.updateScene(f7);
    }

    @Override
    public DropProgressBar createProgressBar() {
        DropSeekBar dropSeekBarVar = new DropSeekBar(this.context);
        dropSeekBarVar.listener = this;
        return dropSeekBarVar;
    }

    @Override
    public boolean shouldEnableSurfaceRendering() {
        Prefs.initialize(this.context);
        return Prefs.sharedPreferences.getBoolean("DROP_RECT", false);
    }

    @Override
    public boolean shouldAutoScrollNotes() {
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