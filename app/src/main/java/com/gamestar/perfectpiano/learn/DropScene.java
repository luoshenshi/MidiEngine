package com.gamestar.perfectpiano.learn;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;

import com.chengtao.pianoview.view.PianoView;
import com.gamestar.opengl.GLRect;
import com.gamestar.opengl.GameSurfaceView;
import com.gamestar.opengl.components.FireworksParticleNode;
import com.gamestar.opengl.components.FrameAnimationNode;
import com.gamestar.opengl.components.LineNode;
import com.gamestar.opengl.components.Node;
import com.gamestar.opengl.components.ParticleNode;
import com.gamestar.opengl.components.RectNode;
import com.gamestar.opengl.components.Scene;
import com.gamestar.opengl.components.SpriteNode;
import com.gamestar.opengl.components.SurfaceProxy;
import com.gamestar.perfectpiano.CommonThings;
import com.gamestar.perfectpiano.keyboard.KeyBoards;
import com.gamestar.perfectpiano.keyboard.KeyBoardsInterface;
import com.gamestar.perfectpiano.midiengine.event.MidiEvent;
import com.gamestar.perfectpiano.midiengine.event.NoteEvent;
import com.gamestar.perfectpiano.midiengine.util.MidiProcessor;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.concurrent.LinkedBlockingQueue;

import h5.MulTracksRecordOut;
import i3.Prefs;
import w3.LearnNote;
import w3.LearnNoteHelper;
import w3.NotesManager;

public abstract class DropScene extends Scene implements DropAreaInterface, KeyBoardsInterface.KeyPressListener, NotesChannel.NoteEventListener {
    public static final int[] PARTICLE_EFFECT_SIZES = {2, 4, 6};

    public final LinkedList<ParticleNode> particleEffects;
    public final boolean isSpecialEffectEnabled;
    public final LinkedList<LineNode> fallingNoteLines;
    public final LinkedBlockingQueue<LineNode> lineQueue;
    public final ArrayList<LineNode> assistLines;
    public boolean isMidiProcessingEnabled;
    public final boolean isInteractiveMode;
    public float touchStartX;
    public float lastTouchX;
    public float initialScrollPosition;
    public float maxScrollLimit;
    private final PianoView pianoView;
    public float currentScrollOffset;

    public final Context context;
    public GameSurfaceView gameSurfaceView;
    public Handler handler;
    public final LearnNoteHelper learnNoteHelper;
    public KeyBoardsInterface keyBoardsInterface;

    public Node rootNode;
    public LineNode horizontalLine;
    public DropProgressBar dropProgressBar;

    public float keysForLearningMode;
    public float keyWidth;
    public float currentScrollX;
    public float playbackSpeed;

    public boolean isPlaybackStopped = false;
    public boolean isAutoScrollEnabled = false;
    public float scrollStep = 3.0f;
    public boolean isKeyBeingPressed = false;

    public Marker.Position markerPosition = Marker.Position.NONE;

    public double loopStartTime = 0.0d;
    public double loopEndTime = 0.0d;
    public double currentPlayTime = 0.0d;
    public PlayMode playMode = PlayMode.BOTH;

    public final Handler mainHandler = new Handler(new DropSceneHandler());

    public boolean isPaused = false;
    public boolean isResumed = false;
    public boolean isMidiInputCleared = false;
    public boolean needsRecalculation = false;

    public final ArrayList<NotesChannel> notesChannels = new ArrayList<>(88);
    public final LinkedBlockingQueue<Integer> midiQueue = new LinkedBlockingQueue<>();
    public final LinkedList<LearnNote> activeNotes = new LinkedList<>();

    public final boolean isSurfaceInitialized;

    public class DropSceneHandler implements Handler.Callback {
        @Override
        public boolean handleMessage(Message message) {
            int messageType = message.what;
            DropScene dropScene = DropScene.this;

            if (messageType == 101) {
                dropScene.sendMidiNoteEvent(message.arg1, 8);
            } else if (messageType == 102) {
                KeyBoardsInterface keyboardInterface = dropScene.keyBoardsInterface;
                if (keyboardInterface != null) {
                    ((KeyBoards) keyboardInterface).updateOffsetX(message.getData().getFloat("offsetX"));
                }
            } else if (messageType == 103 && !dropScene.notesChannels.isEmpty()) {
                for (NotesChannel noteChannel : dropScene.notesChannels) {
                    GLRect noteRect = noteChannel.getRect();
                    float noteWidth = noteRect.getWidth();
                    float noteX = noteRect.getX();
                    boolean shouldHide = true;

                    if (noteX < 0.0f) {
                        if ((noteWidth / 2.0f) + noteX >= 0.0f) {
                            shouldHide = false;
                        }
                        noteChannel.setHidden(shouldHide);
                    } else {
                        float sceneWidth = NotesChannel.sceneWidth;
                        if (noteX > sceneWidth) {
                            if (noteX - (noteWidth / 2.0f) <= sceneWidth) {
                                shouldHide = false;
                            }
                            noteChannel.setHidden(shouldHide);
                        } else {
                            noteChannel.setHidden(false);
                        }
                    }
                }
            }
            return false;
        }
    }

    public DropScene(Context context, LearnNoteHelper noteHelper, boolean isInteractiveMode, PianoView pianoView) {
        this.context = context;
        this.learnNoteHelper = noteHelper;
        this.isInteractiveMode = isInteractiveMode;
        this.pianoView = pianoView;

        this.isSurfaceInitialized = shouldEnableSurfaceRendering();

        this.gameSurfaceView = new GameSurfaceView(context);
        SurfaceProxy surfaceProxy = new SurfaceProxy(context);
        this.gameSurfaceView.setProxy(surfaceProxy);
        surfaceProxy.pushScene(this);

        setupSceneDefaults();

        this.lineQueue = new LinkedBlockingQueue<>(1);
        this.fallingNoteLines = new LinkedList<>();
        this.assistLines = new ArrayList<>();

        this.isMidiProcessingEnabled = Prefs.isMenuAssistLineVisible(context);
        this.keysForLearningMode = Prefs.getKeysNumberForLearningMode(context);

        this.rootNode = new Node(0.0f, 0.0f, 1.0f, 1.0f);
        this.rootNode.setAnchorPoint(0.0f, 0.0f);
        addChild(this.rootNode);

        if (!isInteractiveMode) {
            DropProgressBar progressBar = createProgressBar();
            this.dropProgressBar = progressBar;
            progressBar.addToParent(this);
            this.dropProgressBar.setProgress(0.0d);
        }

        for (int i = 0; i < 8; i++) {
            float xPosition = ((i * 7) + 2) * 0.01923077f;
            LineNode assistLine = new LineNode(xPosition, 0.0f, xPosition, 1.0f);
            assistLine.setColor(-9408400);
            assistLine.setHidden(!this.isMidiProcessingEnabled);
            this.rootNode.addChild(assistLine);
            this.assistLines.add(assistLine);
        }

        ArrayList<NotesChannel> whiteKeyChannels = new ArrayList<>();
        ArrayList<NotesChannel> blackKeyChannels = new ArrayList<>();

        for (int keyIndex = 0; keyIndex < 88; keyIndex++) {
            NotesChannel noteChannel = new NotesChannel(keyIndex);
            noteChannel.noteListener = this;
            this.notesChannels.add(noteChannel);

            if (noteChannel.isWhiteKey) {
                whiteKeyChannels.add(noteChannel);
            } else {
                blackKeyChannels.add(noteChannel);
            }
        }

        for (NotesChannel whiteKey : whiteKeyChannels) {
            this.rootNode.addChild(whiteKey);
        }
        for (NotesChannel blackKey : blackKeyChannels) {
            this.rootNode.addChild(blackKey);
        }

        this.horizontalLine = new LineNode(0.0f, 0.0f, 1.0f, 0.0f);
        this.horizontalLine.setColor(1598441030);
        this.horizontalLine.setHidden(this.isSurfaceInitialized);
        addChild(this.horizontalLine);

        this.particleEffects = new LinkedList<>();
        this.isSpecialEffectEnabled = false;
    }

    public final void sendMidiNoteEvent(int noteIndex, int velocity) {
        if (this.keyBoardsInterface == null) {
            return;
        }

        if (this.learnNoteHelper.isRecordingEnabled()) {
            boolean isValidNote = noteIndex < 88;
            int noteDuration = isValidNote ? 100 : 120;

            MulTracksRecordOut.RecordTrack recordTrack = this.keyBoardsInterface.getRecordTrack();

            if (recordTrack == null) {
                this.learnNoteHelper.getRecordOutput().sendNoteEvent(noteIndex, velocity, noteDuration, 1);
            } else {
                recordTrack.addNoteEvent(new NoteEvent(0L, velocity, 1, noteIndex + 21, noteDuration));
            }
        }
    }

    public final void recalculateSceneLayout() {
        if (!this.needsRecalculation) {
            return;
        }

        this.needsRecalculation = false;
        float sceneWidth = getRect().getWidth();
        float visibleKeys = CommonThings.VISIBLE_KEYS;
        this.keyWidth = sceneWidth / visibleKeys;
        this.rootNode.setScaleX(52.0f / visibleKeys);

        float totalPianoWidth = 52 * this.keyWidth;
        this.currentScrollX = Math.max(0, Math.min(this.currentScrollX, totalPianoWidth - sceneWidth));
        this.rootNode.setTranslateX(-this.currentScrollX);
        this.mainHandler.sendEmptyMessage(103);

        float effectFactor = this.isSpecialEffectEnabled ? 0.4f : 0.3f;
        float effectOffset = this.keyWidth * effectFactor;
        float noteHitStartY = getRect().getHeight() - effectOffset;
        float noteHitEndY = getRect().getHeight() + effectOffset;

        this.horizontalLine.setY(noteHitStartY);
        NotesChannel.noteHitStartY = noteHitStartY;
        NotesChannel.noteHitEndY = noteHitEndY;
        this.rootNode.setTranslateX(-this.currentScrollX);
        this.mainHandler.sendEmptyMessage(103);
        initializeScene();
    }

    @Override
    public final void initializeScene() {
        if (!this.isMidiProcessingEnabled) {
            return;
        }
        LineNode lineNode = new LineNode(0.0f, 0.0f, 1.0f, 0.0f);
        lineNode.setColor(1060582966);
        this.lineQueue.offer(lineNode); // Switched to non-blocking offer inside UI flow
    }

    @Override
    public final void resetScene() {
        this.handler = null;
    }

    @Override
    public final void onZoom(float scaleX, float scaleY) {
        this.currentScrollX = scaleX;
        this.keysForLearningMode = scaleY;
        this.needsRecalculation = true;
        recalculateSceneLayout();
    }

    @Override
    public void updateKeyState(int keyIndex, boolean isPressed) {
        this.isKeyBeingPressed = isPressed;

        NotesChannel notesChannel = this.notesChannels.get(keyIndex);
        SpriteNode yellowHighlight = notesChannel.yellowHighlight;
        SpriteNode greenHighlight = notesChannel.greenHighlight;

        try {
            greenHighlight.setHidden(true);
            yellowHighlight.setHidden(true);
            notesChannel.isNotePressed = isPressed;

            ArrayList<LearnNote> pendingNotes = notesChannel.pendingNotes;

            if (NotesChannel.isDebugMode) {
                if (isPressed) {
                    for (LearnNote pendingNote : pendingNotes) {
                        if (pendingNote.isPressable && !pendingNote.isAlreadyPlayed) {
                            pendingNote.isAlreadyPlayed = true;
                            notesChannel.notifyNoteMissed(1);
                            return;
                        }
                    }
                    notesChannel.notifyNoteMissed(4);
                } else {
                    notesChannel.hitAnimation.setHidden(true);
                }
                return;
            }

            if (isPressed) {
                for (LearnNote pendingNote : pendingNotes) {
                    if (pendingNote.isPressable && !pendingNote.isAlreadyPlayed) {
                        pendingNote.isAlreadyPlayed = true;
                        notesChannel.notifyNoteMissed(pendingNote.hitAccuracy);

                        if (pendingNote.hitAccuracy >= 1 && pendingNote.hitAccuracy <= 3 && notesChannel.noteListener != null) {
                            float effectX = (notesChannel.getRect().getSize().width / 2.0f) + notesChannel.getRect().getLeft();
                            notesChannel.noteListener.spawnParticleEffect(pendingNote.hitAccuracy, effectX, pendingNote.handType, pendingNote.extraData);
                        }
                        greenHighlight.setHidden(false);
                        return;
                    }
                }
                notesChannel.notifyNoteMissed(4);
                yellowHighlight.setHidden(false);
            }
        } catch (Exception e) {
            Log.e("CATCH", "Error in updateKeyState: " + e.getLocalizedMessage());
        }
    }

    @Override
    public final void clearMidiBuffer() {
        this.isMidiInputCleared = true;
    }

    @Override
    public final void enableAutoScrollIfNeeded() {
        this.isAutoScrollEnabled = this.isInteractiveMode || Prefs.isAutoSlideEnabled(this.context);
    }

    @Override
    public final void changePlayMode(PlayMode playMode) {
        for (NotesChannel channel : this.notesChannels) {
            channel.playMode = playMode;
        }
        this.playMode = playMode;
    }

    @Override
    public final void toggleMidiProcessing(boolean enableProcessing) {
        if (enableProcessing == this.isMidiProcessingEnabled) return;

        this.isMidiProcessingEnabled = enableProcessing;
        for (LineNode assistLine : this.assistLines) {
            assistLine.setHidden(!enableProcessing);
        }
    }

    @Override
    public final void updateMarkerPosition(Marker.Position position) {
        this.markerPosition = position;
        int positionIndex = position.ordinal();

        switch (positionIndex) {
            case 0:
                long earliestTick = Long.MAX_VALUE;
                for (NotesChannel channel : this.notesChannels) {
                    ArrayList<LearnNote> activeNotes = channel.activeNotes;
                    long noteTick = activeNotes.isEmpty() ? -1 : activeNotes.get(0).noteEvent.getTick();

                    if (noteTick >= 0 && noteTick < earliestTick) {
                        earliestTick = noteTick;
                    }
                }
                double calculatedLoopStart = (earliestTick == Long.MAX_VALUE) ? this.currentPlayTime : earliestTick;
                this.loopStartTime = calculatedLoopStart;

                if (this.dropProgressBar != null) {
                    this.dropProgressBar.startOffset = calculatedLoopStart;
                }
                break;

            case 1:
                this.loopEndTime = this.currentPlayTime;
                break;

            case 2:
                this.loopStartTime = 0.0d;
                break;
        }

        if (this.dropProgressBar != null && this.dropProgressBar.maxProgress != 0.0d && this.dropProgressBar.currentMarkerPosition != position) {
            this.dropProgressBar.currentMarkerPosition = position;
            RectNode loopStartMarker = this.dropProgressBar.loopStartMarker;
            RectNode loopEndMarker = this.dropProgressBar.loopEndMarker;

            switch (positionIndex) {
                case 0:
                    loopStartMarker.setHidden(false);
                    loopStartMarker.setX((float) ((this.dropProgressBar.startOffset / this.dropProgressBar.maxProgress) * this.dropProgressBar.progressBarWidth));
                    loopStartMarker.setWidth(0.0f);
                    break;
                case 1:
                    loopEndMarker.setHidden(false);
                    loopEndMarker.setX((float) ((this.dropProgressBar.startOffset / this.dropProgressBar.maxProgress) * this.dropProgressBar.progressBarWidth));
                    loopEndMarker.setWidth(0.0f);
                    break;
                case 2:
                    loopStartMarker.setHidden(false);
                    loopStartMarker.setWidth(0.0f);
                    loopEndMarker.setHidden(false);
                    loopEndMarker.setWidth(0.0f);
                    break;
            }
        }
    }

    @Override
    public final void adjustPlaybackSpeed(float speed) {
        this.playbackSpeed = speed;
    }

    @Override
    public final void startPlayback() {
        if (this.keyBoardsInterface != null) {
            this.keyBoardsInterface.setOnPressKeyListener(null);
            this.keyBoardsInterface = null;
        }
    }

    @Override
    public final void onTouch(MotionEvent motionEvent) {
        if (!this.isInteractiveMode) {
            if (this.dropProgressBar == null || !this.dropProgressBar.handleTouchEvent(motionEvent)) {
                int action = motionEvent.getAction();
                float currentX = motionEvent.getX();

                switch (action) {
                    case MotionEvent.ACTION_DOWN:
                        this.initialScrollPosition = this.currentScrollX;
                        this.lastTouchX = currentX;
                        break;
                    case MotionEvent.ACTION_MOVE:
                        float deltaX = currentX - this.lastTouchX;
                        this.currentScrollX = this.initialScrollPosition - deltaX;

                        float maxScroll = 52 * this.keyWidth - getRect().getWidth();
                        this.currentScrollX = Math.max(0, Math.min(this.currentScrollX, maxScroll));

                        this.rootNode.setTranslateX(-this.currentScrollX);
                        this.mainHandler.sendEmptyMessage(103);

                        float scrollProgress = (this.currentScrollX / maxScroll) * 100f;
                        pianoView.scroll(scrollProgress);
                        break;
                    case MotionEvent.ACTION_UP:
                        this.lastTouchX = 0;
                        break;
                }
            }
        }
    }

    @Override
    public void updateScene(float deltaTime) {
        float sceneHeight = getRect().getHeight();
        float scrollOffset = (sceneHeight * deltaTime) / this.playbackSpeed;

        if (this.isPlaybackStopped) {
            for (NotesChannel channel : this.notesChannels) {
                channel.clearNotes();
                channel.updateNotes(scrollOffset);
            }
            clearFallingNoteLines();
            return;
        }

        LineNode newLineNode = this.lineQueue.poll();
        if (newLineNode != null) {
            this.fallingNoteLines.offer(newLineNode);
            addChild(newLineNode);
            newLineNode.updateNode(this);
        }

        for (LineNode line : this.fallingNoteLines) {
            line.setY(line.getRect().getY() + scrollOffset);
        }

        LineNode topLine = this.fallingNoteLines.peek();
        if (topLine != null && topLine.getRect().getY() >= sceneHeight) {
            topLine.removeFromParent();
            this.fallingNoteLines.poll();
        }

        if (this.markerPosition == Marker.Position.END_B && this.currentPlayTime >= this.loopEndTime) {
            for (NotesChannel channel : this.notesChannels) {
                channel.clearNotes();
            }
            clearFallingNoteLines();
            this.learnNoteHelper.jumpToTime(this.loopStartTime);
        }

        double currentTicks = this.learnNoteHelper.getCurrentTicks();
        this.currentPlayTime = currentTicks;

        if (this.dropProgressBar != null) {
            this.dropProgressBar.setProgress(currentTicks);
        }

        if (!shouldAutoScrollNotes()) {
            for (NotesChannel channel : this.notesChannels) {
                channel.updateNotes(scrollOffset);
            }
        } else {
            for (NotesChannel channel : this.notesChannels) {
                channel.processNextNote();
                float channelHeight = channel.getRect().getHeight();
                ArrayList<LearnNote> activeNotesLocal = channel.activeNotes;
                int noteCount = activeNotesLocal.size();
                ArrayList<LearnNote> pendingNotesLocal = channel.pendingNotes;
                pendingNotesLocal.clear();

                boolean needsUpdate = false;
                for (int i = noteCount - 1; i >= 0; i--) {
                    if (i >= activeNotesLocal.size()) continue; // Safety boundary check

                    LearnNote note = activeNotesLocal.get(i);
                    if (note.isProcessed) continue;

                    boolean isValidHand = note.handType == 0 || note.handType == 1 || note.handType == 3;
                    if (isValidHand && note.isPressable) {
                        note.setProcessed(false);
                        needsUpdate = true;
                    } else {
                        note.setProcessed(true);
                    }

                    GLRect noteRect = note.noteVisual.getRect();
                    note.noteVisual.setY(noteRect.getY() + scrollOffset);

                    if (note.noteEffect != null) {
                        note.noteEffect.setY(note.noteEffect.getRect().getY() + scrollOffset);
                    }

                    float noteY = noteRect.getY();
                    note.isNoteHittable = note.isPressable && noteY > NotesChannel.noteHitStartY && noteY < NotesChannel.noteHitEndY;

                    if (NotesChannel.isDebugMode) {
                        FrameAnimationNode hitAnimation = channel.hitAnimation;
                        if (noteY >= channelHeight) {
                            if (note.isPressable && channel.isNotePressed) {
                                hitAnimation.setHidden(false);
                            }
                            if (channel.noteListener != null && !note.isAlreadyPlayed && channel.noteListener.onNotePlayed(note)) {
                                note.isAlreadyPlayed = true;
                            }
                            if (!note.isPressable) {
                                channel.removeNote(i);
                            }
                        }
                        if (noteRect.getTop() > channelHeight) {
                            if (note.isPressable && !note.isAlreadyPlayed) {
                                note.hitAccuracy = 0;
                                channel.notifyNoteMissed(0);
                            }
                            channel.removeNote(i);
                            hitAnimation.setHidden(true);
                        }
                    } else {
                        float perfectHitRange = (channelHeight - NotesChannel.noteHitStartY) / 3.0f;

                        if (note.isNoteHittable) {
                            if (noteY < NotesChannel.noteHitStartY + perfectHitRange || noteY > NotesChannel.noteHitEndY - perfectHitRange) {
                                note.hitAccuracy = 1;
                            } else if (noteY < channelHeight + perfectHitRange && noteY > channelHeight - perfectHitRange) {
                                note.hitAccuracy = 3;
                            } else {
                                note.hitAccuracy = 2;
                            }
                        }

                        if (noteY >= channelHeight && channel.noteListener != null && !note.isAlreadyPlayed && channel.noteListener.onNotePlayed(note)) {
                            note.isAlreadyPlayed = true;
                        }

                        if (note.isAlreadyPlayed) {
                            channel.removeNote(i);
                        } else if (noteRect.getTop() >= channelHeight) {
                            if (note.isPressable) {
                                note.hitAccuracy = 0;
                                channel.notifyNoteMissed(0);
                            }
                            channel.removeNote(i);
                            if (!note.isNoteHittable) {
                                pendingNotesLocal.add(0, note);
                            }
                        }
                    }
                }
                channel.needsUpdate = needsUpdate;
            }
        }

        if (this.isAutoScrollEnabled && !this.isKeyBeingPressed) {
            LearnNote lastNote = this.activeNotes.peekLast();
            if (lastNote != null) {
                if (!lastNote.isNoteHittable && !lastNote.isAlreadyPlayed) {
                    int scrollDirection = ((KeyBoards) this.keyBoardsInterface).getScrollDirection(lastNote.noteIndex);
                    float scrollAmount = 0.0f;
                    NotesChannel notesChannel = null;

                    if (scrollDirection < 0) {
                        scrollAmount = -this.scrollStep;
                        notesChannel = this.notesChannels.get(this.keyBoardsInterface.getMidiNote((int) (((this.currentScrollX + scrollAmount) / this.keyWidth) + this.keysForLearningMode)));
                    } else if (scrollDirection > 0) {
                        scrollAmount = this.scrollStep;
                        notesChannel = this.notesChannels.get(this.keyBoardsInterface.getMidiNote((int) ((this.currentScrollX + scrollAmount) / this.keyWidth)));
                    } else {
                        this.activeNotes.pollLast();
                    }

                    if (notesChannel != null && !notesChannel.needsUpdate) {
                        Message msg = this.mainHandler.obtainMessage(102);
                        Bundle data = msg.getData();
                        if (data == null) data = new Bundle();
                        data.putFloat("offsetX", this.currentScrollX + scrollAmount);
                        msg.setData(data);
                        this.mainHandler.sendMessage(msg);
                    }
                } else {
                    this.activeNotes.pollLast();
                }
            }
        }
    }


    @Override
    public final void onViewChanged(float f7, float f10) {
        this.rootNode.restoreScaleX();
        if (!this.isSurfaceInitialized) {
            this.rootNode.restoreScaleY();
        }
        this.rootNode.restoreTranslateX();
        if (this.dropProgressBar != null) {
            this.dropProgressBar.progressBarWidth = f7;
            this.dropProgressBar.progressBar.setOriginWidth(f7);
            this.dropProgressBar.progressBar.updateNode(this);
            this.dropProgressBar.loopStartMarker.setOriginWidth(f7);
            this.dropProgressBar.loopStartMarker.updateNode(this);
            this.dropProgressBar.loopEndMarker.setOriginWidth(f7);
            this.dropProgressBar.loopEndMarker.updateNode(this);
        }
        this.needsRecalculation = true;
        recalculateSceneLayout();
        NotesChannel.sceneWidth = f7;
        this.scrollStep = this.keyWidth / 160.0f;
    }

    @Override
    public void spawnParticleEffect(int effectType, float x, int mode, int intensity) {
        ParticleNode particleNode;
        if (this.particleEffects.size() < 6) {
            particleNode = new FireworksParticleNode(0.0f, 1.0f, 0.18f, 0.2f);
            particleNode.setLayoutType(Node.LayoutType.MATCH_WIDTH);
            particleNode.setMaxParticleCount(9);
            addChild(particleNode);
            particleNode.updateNode(this);
            particleNode.setAutoRemove(false);
        } else {
            particleNode = this.particleEffects.poll();
        }
        if (particleNode != null) {
            this.particleEffects.offer(particleNode);
            particleNode.setParticleCount(PARTICLE_EFFECT_SIZES[effectType - 1]);

            if (mode == PlayMode.RIGHT.toInt()) {
                particleNode.setImageName("mp_star_right.png");
            } else if (mode == PlayMode.LEFT.toInt()) {
                particleNode.setImageName("mp_star_left.png");
            } else {
                particleNode.setImageName("mp_star_voice.png");
            }

            particleNode.setScale((this.keyWidth * 0.7f) / particleNode.getOriginRect().getWidth());
            particleNode.setX(x);
            particleNode.setY(getRect().getHeight());
            particleNode.setStartRangeX(this.keyWidth * 0.2f);
            particleNode.setAngleRange(1.099557410031076d);
            particleNode.start();
        }
    }


    @Override
    public final void pausePlayback() {
        this.isMidiInputCleared = false;
    }

    @Override
    public final void resumePlayback() {
        if (this.gameSurfaceView != null) {
            this.gameSurfaceView.onPause();
        }
    }

    @Override
    public void release() {
        try {
            if (this.gameSurfaceView != null) {
                this.gameSurfaceView.destroy();
                this.gameSurfaceView = null;
            }
            NotesManager.releaseAll();
        } catch (Exception e) {
            Log.e("CATCH", "release: " + e.getLocalizedMessage());
        }
    }

    @Override
    public final void resumeSurfaceRendering() {
        if (this.gameSurfaceView != null) {
            this.gameSurfaceView.onResume();
        }
    }

    @Override
    public final void stopPlayback() {
        this.isPlaybackStopped = true;
        this.midiQueue.clear();
        this.isAutoScrollEnabled = false;
    }

    @Override
    public final void processNoteEvent(NoteEvent noteEvent, MidiEvent midiEvent) {
        int noteIndex = noteEvent._noteIndex;

        if (noteIndex < 0 || noteIndex > 87) {
            return;
        }

        NotesChannel notesChannel = this.notesChannels.get(noteIndex);
        int noteVelocity = getNoteVelocity(noteEvent);

        if (NotesManager.instance == null) {
            NotesManager.instance = new NotesManager(0);
        }

        Node noteContainer = notesChannel.noteContainer;

        LearnNote learnNote;
        try {
            learnNote = new LearnNote(noteEvent);
        } catch (Exception e) {
            learnNote = null;
        }

        if (learnNote != null && !learnNote.isProcessed) {
            learnNote.noteVisual.restore();
            learnNote.initializeNote(noteEvent);
        } else {
            learnNote = new LearnNote(noteEvent);
            if (learnNote.isDebugMode && learnNote.noteVisual != null) {
                learnNote.noteVisual.updateNode(noteContainer);
            }
        }

        learnNote.extraData = noteVelocity;
        notesChannel.noteQueue.offer(learnNote);

        this.midiQueue.offer(noteIndex);

        if (learnNote.isPressable) {
            if (this.playMode == PlayMode.BOTH) {
                if (learnNote.handType == PlayMode.RIGHT.toInt() || learnNote.handType == PlayMode.VOICE.toInt()) {
                    this.activeNotes.offer(learnNote);
                }
            } else if (learnNote.handType == this.playMode.toInt()) {
                this.activeNotes.offer(learnNote);
            }
        }
    }

    public final void clearFallingNoteLines() {
        for (LineNode lineNode : this.fallingNoteLines) {
            lineNode.removeFromParent();
        }
        this.fallingNoteLines.clear();
        this.lineQueue.clear();
    }

    public int getNoteVelocity(NoteEvent noteEvent) {
        return 0;
    }

    public abstract DropProgressBar createProgressBar();

    public abstract boolean shouldEnableSurfaceRendering();

    public abstract boolean shouldAutoScrollNotes();

    public void setupSceneDefaults() {
    }

    @Override
    public final void setMidiProcessor(MidiProcessor midiProcessor) {
    }
}