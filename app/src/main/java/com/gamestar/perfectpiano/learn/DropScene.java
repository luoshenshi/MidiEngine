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
    public static final int[] particleEffectSizes = {2, 4, 6};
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

    public final boolean isSurfaceInitialized = shouldEnableSurfaceRendering();

    public class DropSceneHandler implements Handler.Callback {

        public DropSceneHandler() {
        }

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

        // Initialize GameSurfaceView and SurfaceProxy
        this.gameSurfaceView = new GameSurfaceView(context);
        SurfaceProxy surfaceProxy = new SurfaceProxy(context);
        this.gameSurfaceView.setProxy(surfaceProxy);
        surfaceProxy.pushScene(this);

        // Setup initial scene properties
        setupSceneDefaults();

        // Initialize queues and lists
        this.lineQueue = new LinkedBlockingQueue<>(1);
        this.fallingNoteLines = new LinkedList<>();
        this.assistLines = new ArrayList<>();

        // Load preferences
        this.isMidiProcessingEnabled = Prefs.isMenuAssistLineVisible(context);
        this.keysForLearningMode = Prefs.getKeysNumberForLearningMode(context);

        // Initialize root node
        this.rootNode = new Node(0.0f, 0.0f, 1.0f, 1.0f);
        this.rootNode.setAnchorPoint(0.0f, 0.0f);
        addChild(this.rootNode);

        // Create progress bar (only in non-interactive mode)
        if (!isInteractiveMode) {
            DropProgressBar progressBar = createProgressBar();
            this.dropProgressBar = progressBar;
            progressBar.addToParent(this);
            this.dropProgressBar.setProgress(0.0d);
        }

        // Create assist lines
        for (int i = 0; i < 8; i++) {
            float xPosition = ((i * 7) + 2) * 0.01923077f;
            LineNode assistLine = new LineNode(xPosition, 0.0f, xPosition, 1.0f);
            assistLine.setColor(-9408400);
            assistLine.setHidden(!this.isMidiProcessingEnabled);
            this.rootNode.addChild(assistLine);
            this.assistLines.add(assistLine);
        }

        // Initialize note channels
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

        // Add note channels to the scene
        for (NotesChannel whiteKey : whiteKeyChannels) {
            this.rootNode.addChild(whiteKey);
        }
        for (NotesChannel blackKey : blackKeyChannels) {
            this.rootNode.addChild(blackKey);
        }

        // Initialize horizontal line indicator
        this.horizontalLine = new LineNode(0.0f, 0.0f, 1.0f, 0.0f);
        this.horizontalLine.setColor(1598441030);
        this.horizontalLine.setHidden(this.isSurfaceInitialized);
        addChild(this.horizontalLine);

        // Initialize special effects
        this.particleEffects = new LinkedList<>();
        this.isSpecialEffectEnabled = false;
    }

    public final void sendMidiNoteEvent(int noteIndex, int velocity) {
        if (this.keyBoardsInterface == null) {
            return;
        }

        // Check if recording is enabled
        if (this.learnNoteHelper.isRecordingEnabled()) {
            boolean isValidNote = noteIndex < 88;
            int noteDuration = isValidNote ? 100 : 120;

            // Get the recording track
            MulTracksRecordOut.RecordTrack recordTrack = this.keyBoardsInterface.getRecordTrack();

            if (recordTrack == null) {
                // If no track is available, send directly to the record output
                this.learnNoteHelper.getRecordOutput().sendNoteEvent(noteIndex, velocity, noteDuration, 1);
            } else {
                // Add the note event to the recording track
                recordTrack.addNoteEvent(new NoteEvent(0L, velocity, 1, noteIndex + 21, noteDuration));
            }
        }
    }

    public final void recalculateSceneLayout() {
        if (!this.needsRecalculation) {
            return;
        }

        this.needsRecalculation = false;

        // Calculate key width based on visible keys
        float sceneWidth = getRect().getWidth();
        float visibleKeys = CommonThings.VISIBLE_KEYS;
        this.keyWidth = sceneWidth / visibleKeys;

        // Adjust root node scale
        this.rootNode.setScaleX(52.0f / visibleKeys);

        // Recalculate maximum scroll limit
        float totalPianoWidth = 52 * this.keyWidth;
        this.currentScrollX = Math.max(0, Math.min(this.currentScrollX, totalPianoWidth - sceneWidth));

        // Update root node translation
        this.rootNode.setTranslateX(-this.currentScrollX);

        // Notify handler to refresh UI
        this.mainHandler.sendEmptyMessage(103);

        // Determine effect scaling factor
        float effectFactor = this.isSpecialEffectEnabled ? 0.4f : 0.3f;
        float effectOffset = this.keyWidth * effectFactor;

        // Calculate note hit positions
        float noteHitStartY = getRect().getHeight() - effectOffset;
        float noteHitEndY = getRect().getHeight() + effectOffset;

        // Update note hit positions and UI elements
        this.horizontalLine.setY(noteHitStartY);
        NotesChannel.noteHitStartY = noteHitStartY;
        NotesChannel.noteHitEndY = noteHitEndY;

        // Ensure root node translation is set correctly (redundant but ensures consistency)
        this.rootNode.setTranslateX(-this.currentScrollX);

        // Notify handler again to refresh the UI
        this.mainHandler.sendEmptyMessage(103);

        // Reinitialize scene settings
        initializeScene();
    }

    @Override
    public final void initializeScene() {
        if (!this.isMidiProcessingEnabled) {
            return;
        }
        LineNode lineNode = new LineNode(0.0f, 0.0f, 1.0f, 0.0f);
        lineNode.setColor(1060582966);
        try {
            this.lineQueue.put(lineNode);
        } catch (InterruptedException e) {
            Log.e("CATCH", "a: " + e.getLocalizedMessage());
        }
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
            // Hide both highlights initially
            greenHighlight.setHidden(true);
            yellowHighlight.setHidden(true);

            // Update key press state
            notesChannel.isNotePressed = isPressed;
            boolean isDebugMode = NotesChannel.isDebugMode;
            ArrayList<LearnNote> pendingNotes = notesChannel.pendingNotes;

            if (isDebugMode) {
                if (isPressed) {
                    // Process pending notes in debug mode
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
                // Process pending notes in normal mode
                for (LearnNote pendingNote : pendingNotes) {
                    if (pendingNote.isPressable && !pendingNote.isAlreadyPlayed) {
                        pendingNote.isAlreadyPlayed = true;
                        notesChannel.notifyNoteMissed(pendingNote.hitAccuracy);

                        // Spawn particle effect if the hit accuracy is valid
                        if (pendingNote.hitAccuracy >= 1 && pendingNote.hitAccuracy <= 3 && notesChannel.noteListener != null) {
                            float effectX = (notesChannel.getRect().getSize().width / 2.0f) + notesChannel.getRect().getLeft();
                            notesChannel.noteListener.spawnParticleEffect(pendingNote.hitAccuracy, effectX, pendingNote.handType, pendingNote.extraData);
                        }

                        greenHighlight.setHidden(false);
                        return;
                    }
                }
                // No matching note found, register as a miss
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
        for (NotesChannel NotesChannel : this.notesChannels) {
            NotesChannel.playMode = playMode;
        }
        this.playMode = playMode;
    }

    @Override
    public final void toggleMidiProcessing(boolean enableProcessing) {
        // Avoid redundant updates
        if (enableProcessing == this.isMidiProcessingEnabled) {
            return;
        }

        this.isMidiProcessingEnabled = enableProcessing;

        // Show or hide assist lines based on processing state
        for (LineNode assistLine : this.assistLines) {
            assistLine.setHidden(!enableProcessing);
        }
    }

    @Override
    public final void updateMarkerPosition(Marker.Position position) {
        this.markerPosition = position;
        int positionIndex = position.ordinal();

        switch (positionIndex) {
            case 0: // Start position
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

                DropProgressBar progressBar = this.dropProgressBar;
                if (progressBar != null) {
                    progressBar.startOffset = calculatedLoopStart;
                }
                break;

            case 1: // End position
                this.loopEndTime = this.currentPlayTime;
                break;

            case 2: // Reset loop start
                this.loopStartTime = 0.0d;
                break;
        }

        DropProgressBar progressBar = this.dropProgressBar;
        if (progressBar != null && progressBar.maxProgress != 0.0d && progressBar.currentMarkerPosition != position) {
            progressBar.currentMarkerPosition = position;
            RectNode loopStartMarker = progressBar.loopStartMarker;
            RectNode loopEndMarker = progressBar.loopEndMarker;

            switch (positionIndex) {
                case 0: // Start marker
                    loopStartMarker.setHidden(false);
                    loopStartMarker.setX((float) ((progressBar.startOffset / progressBar.maxProgress) * progressBar.progressBarWidth));
                    loopStartMarker.setWidth(0.0f);
                    break;

                case 1: // End marker
                    loopEndMarker.setHidden(false);
                    loopEndMarker.setX((float) ((progressBar.startOffset / progressBar.maxProgress) * progressBar.progressBarWidth));
                    loopEndMarker.setWidth(0.0f);
                    break;

                case 2: // Reset markers
                    loopStartMarker.setHidden(false);
                    loopStartMarker.setWidth(0.0f);
                    loopEndMarker.setHidden(false);
                    loopEndMarker.setWidth(0.0f);
                    break;
            }
        }
    }

    @Override
    public final void adjustPlaybackSpeed(float f7) {
        this.playbackSpeed = f7;
    }

    @Override
    public final void startPlayback() {
        KeyBoardsInterface keyBoardsInterface = this.keyBoardsInterface;
        if (keyBoardsInterface != null) {
            keyBoardsInterface.setOnPressKeyListener(null);
            this.keyBoardsInterface = null;
        }
    }

    @Override
    public final void onTouch(MotionEvent motionEvent) {
        if (!this.isInteractiveMode) {
            DropProgressBar dropProgressBar = this.dropProgressBar;
            if (dropProgressBar == null || !dropProgressBar.handleTouchEvent(motionEvent)) {
                int action = motionEvent.getAction();
                float currentX = motionEvent.getX();

                switch (action) {
                    case MotionEvent.ACTION_DOWN:
                        this.initialScrollPosition = this.currentScrollX;  // Store initial position
                        this.lastTouchX = currentX;  // Store touch start position
                        break;

                    case MotionEvent.ACTION_MOVE:
                        float deltaX = currentX - this.lastTouchX;
                        this.currentScrollX = this.initialScrollPosition - deltaX;  // Apply scroll change

                        // Ensure q stays within valid limits
                        float maxScroll = 52 * this.keyWidth - getRect().getWidth();
                        this.currentScrollX = Math.max(0, Math.min(this.currentScrollX, maxScroll));

                        // Scroll DropScene (falling notes)
                        this.rootNode.setTranslateX(-this.currentScrollX);
                        this.mainHandler.sendEmptyMessage(103);  // Refresh note visibility

                        // Scroll PianoView along with DropScene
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
        boolean noteProcessed;
        boolean noteHittable;
        boolean notePlayable;
        NotesChannel.NoteEventListener noteEventListener;
        LinkedList<LearnNote> activeNotesQueue;
        LearnNote lastNote;
        NotesChannel notesChannel;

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

        boolean hasUpdatedNotes = false;
        LearnNoteHelper learnNoteHelper = this.learnNoteHelper;

        if (this.markerPosition == Marker.Position.END_B && this.currentPlayTime >= this.loopEndTime) {
            for (NotesChannel channel : this.notesChannels) {
                channel.clearNotes();
            }
            clearFallingNoteLines();
            learnNoteHelper.jumpToTime(this.loopStartTime);
        }

        double currentTicks = learnNoteHelper.getCurrentTicks();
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
                ArrayList<LearnNote> activeNotes = channel.activeNotes;
                int noteCount = activeNotes.size();
                ArrayList<LearnNote> pendingNotes = channel.pendingNotes;
                pendingNotes.clear();

                boolean needsUpdate = false;
                for (int i = noteCount - 1; i >= 0; i--) {
                    LearnNote note = activeNotes.get(i);

                    if (note.isProcessed) {
                        continue;
                    }

                    boolean isPressable = note.isPressable;
                    boolean isValidHand = note.handType == 0 || note.handType == 1 || note.handType == 3;

                    if (isValidHand && isPressable) {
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
                    noteHittable = isPressable && noteY > NotesChannel.noteHitStartY && noteY < NotesChannel.noteHitEndY;
                    note.isNoteHittable = noteHittable;

                    if (NotesChannel.isDebugMode) {
                        FrameAnimationNode hitAnimation = channel.hitAnimation;
                        if (noteY >= channelHeight) {
                            if (isPressable && channel.isNotePressed) {
                                hitAnimation.setHidden(false);
                            }
                            noteEventListener = channel.noteListener;
                            if (noteEventListener != null && !note.isAlreadyPlayed && noteEventListener.onNotePlayed(note)) {
                                note.isAlreadyPlayed = true;
                            }
                            if (!isPressable) {
                                channel.removeNote(i);
                            }
                        }
                        if (noteRect.getTop() > channelHeight) {
                            if (isPressable && !note.isAlreadyPlayed) {
                                note.hitAccuracy = 0;
                                channel.notifyNoteMissed(0);
                            }
                            channel.removeNote(i);
                            hitAnimation.setHidden(true);
                        }
                    } else {
                        float hitZoneHeight = channelHeight - NotesChannel.noteHitStartY;
                        float perfectHitRange = hitZoneHeight / 3.0f;

                        if (noteHittable) {
                            if (noteY < NotesChannel.noteHitStartY + perfectHitRange) {
                                note.hitAccuracy = 1;
                            } else if (noteY > NotesChannel.noteHitEndY - perfectHitRange) {
                                note.hitAccuracy = 1;
                            } else if (noteY < channelHeight + perfectHitRange && noteY > channelHeight - perfectHitRange) {
                                note.hitAccuracy = 3;
                            } else {
                                note.hitAccuracy = 2;
                            }
                        }

                        if (noteY >= channelHeight && (noteEventListener = channel.noteListener) != null && !note.isAlreadyPlayed && noteEventListener.onNotePlayed(note)) {
                            note.isAlreadyPlayed = true;
                        }

                        if (note.isAlreadyPlayed) {
                            channel.removeNote(i);
                        } else if (noteRect.getTop() >= channelHeight) {
                            if (isPressable) {
                                note.hitAccuracy = 0;
                                channel.notifyNoteMissed(0);
                            }
                            channel.removeNote(i);
                            if (!note.isNoteHittable) {
                                pendingNotes.add(0, note);
                            }
                        }
                    }
                }
                channel.needsUpdate = needsUpdate;
            }
        }

        if (this.isAutoScrollEnabled && !this.isKeyBeingPressed && (lastNote = (activeNotesQueue = this.activeNotes).peekLast()) != null) {
            if (!lastNote.isNoteHittable && !lastNote.isAlreadyPlayed) {
                int scrollDirection = ((KeyBoards) this.keyBoardsInterface).getScrollDirection(lastNote.noteIndex);
                float scrollAmount = 0.0f;

                if (scrollDirection < 0) {
                    scrollAmount = -this.scrollStep;
                    notesChannel = this.notesChannels.get(this.keyBoardsInterface.getMidiNote((int) (((this.currentScrollX + scrollAmount) / this.keyWidth) + this.keysForLearningMode)));
                } else if (scrollDirection > 0) {
                    scrollAmount = this.scrollStep;
                    notesChannel = this.notesChannels.get(this.keyBoardsInterface.getMidiNote((int) ((this.currentScrollX + scrollAmount) / this.keyWidth)));
                } else {
                    activeNotesQueue.pollLast();
                    notesChannel = null;
                }

                if (notesChannel != null && !notesChannel.needsUpdate) {
                    Handler handler = this.mainHandler;
                    Message msg = handler.obtainMessage(102);
                    Bundle data = msg.getData();
                    if (data == null) {
                        data = new Bundle();
                    }
                    data.putFloat("offsetX", this.currentScrollX + scrollAmount);
                    msg.setData(data);
                    handler.sendMessage(msg);
                    return;
                }
                return;
            }
            activeNotesQueue.pollLast();
        }
    }


    @Override // com.gamestar.opengl.components.Scene
    public final void onViewChanged(float f7, float f10) {
        this.rootNode.restoreScaleX();
        if (!this.isSurfaceInitialized) {
            this.rootNode.restoreScaleY();
        }
        this.rootNode.restoreTranslateX();
        DropProgressBar dropProgressBar = this.dropProgressBar;
        if (dropProgressBar != null) {
            dropProgressBar.progressBarWidth = f7;
            RectNode rectNode = dropProgressBar.progressBar;
            rectNode.setOriginWidth(f7);
            rectNode.updateNode(this);
            RectNode rectNode2 = dropProgressBar.loopStartMarker;
            rectNode2.setOriginWidth(f7);
            rectNode2.updateNode(this);
            RectNode rectNode3 = dropProgressBar.loopEndMarker;
            rectNode3.setOriginWidth(f7);
            rectNode3.updateNode(this);
        }
        this.needsRecalculation = true;
        recalculateSceneLayout();
        NotesChannel.sceneWidth = f7;
        this.scrollStep = this.keyWidth / 160.0f;
    }

    @Override // com.gamestar.perfectpiano.learn.w.a
    public void spawnParticleEffect(int effectType, float x, int mode, int intensity) {
        ParticleNode particleNode;
        LinkedList linkedList = this.particleEffects;
        if (linkedList.size() < 6) {
            particleNode = new FireworksParticleNode(0.0f, 1.0f, 0.18f, 0.2f);
            particleNode.setLayoutType(Node.LayoutType.MATCH_WIDTH);
            particleNode.setMaxParticleCount(9);
            addChild(particleNode);
            particleNode.updateNode(this);
            particleNode.setAutoRemove(false);
        } else {
            particleNode = (ParticleNode) linkedList.poll();
        }
        if (particleNode != null) {
            linkedList.offer(particleNode);
            particleNode.setParticleCount(particleEffectSizes[effectType - 1]);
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


    @Override // com.gamestar.perfectpiano.learn.f
    public final void pausePlayback() {
        this.isMidiInputCleared = false;
    }

    @Override // com.gamestar.perfectpiano.learn.f
    public final void resumePlayback() {
        GameSurfaceView gameSurfaceView = this.gameSurfaceView;
        if (gameSurfaceView != null) {
            gameSurfaceView.onPause();
        }
    }

    @Override // com.gamestar.perfectpiano.learn.f
    public void release() {
        try {
            this.gameSurfaceView.destroy();
            this.gameSurfaceView = null;
            NotesManager.a();
        } catch (NullPointerException e) {
            Log.e("CATCH", "a: " + e.getLocalizedMessage());
        }
    }

    @Override // com.gamestar.perfectpiano.learn.f
    public final void resumeSurfaceRendering() {
        GameSurfaceView gameSurfaceView = this.gameSurfaceView;
        if (gameSurfaceView != null) {
            gameSurfaceView.onResume();
        }
    }

    @Override // com.gamestar.perfectpiano.learn.f
    public final void stopPlayback() {
        this.isPlaybackStopped = true;
        this.midiQueue.clear();
        this.isAutoScrollEnabled = false;
    }


    @Override
    public final void processNoteEvent(NoteEvent noteEvent, MidiEvent midiEvent) {
        int noteIndex = noteEvent._noteIndex;

        // Ensure note index is within valid range
        if (noteIndex < 0 || noteIndex > 87) {
            return;
        }

        NotesChannel notesChannel = this.notesChannels.get(noteIndex);
        int noteVelocity = getNoteVelocity(noteEvent);

        // Ensure NotesManager instance is initialized
        if (NotesManager.instance == null) {
            NotesManager.instance = new NotesManager(0);
        }

        NotesManager notesManager = NotesManager.instance;
        Node noteContainer = notesChannel.noteContainer;

        // Try to create a LearnNote object
        LearnNote learnNote;
        try {
            learnNote = new LearnNote(noteEvent);
        } catch (Exception e) {
            learnNote = null;
        }

        // Initialize LearnNote if it exists
        if (learnNote != null && !learnNote.isProcessed) {
            learnNote.noteVisual.restore();
            learnNote.initializeNote(noteEvent);
        } else {
            learnNote = new LearnNote(noteEvent);
            if (learnNote.isDebugMode && learnNote.noteVisual != null) {
                learnNote.noteVisual.updateNode(noteContainer);
            }
        }

        // Add the note to the queue
        try {
            learnNote.extraData = noteVelocity;
            notesChannel.noteQueue.put(learnNote);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Add note index to MIDI queue
        this.midiQueue.offer(noteIndex);

        // Process playable notes
        if (learnNote.isPressable) {
            PlayMode currentPlayMode = this.playMode;
            PlayMode bothHands = PlayMode.BOTH;
            LinkedList<LearnNote> activeNotesQueue = this.activeNotes;

            if (currentPlayMode == bothHands) {
                if (learnNote.handType == PlayMode.RIGHT.toInt() || learnNote.handType == PlayMode.VOICE.toInt()) {
                    activeNotesQueue.offer(learnNote);
                }
            } else {
                if (learnNote.handType == currentPlayMode.toInt()) {
                    activeNotesQueue.offer(learnNote);
                }
            }
        }
    }

    public final void clearFallingNoteLines() {
        LinkedList<LineNode> linkedList = this.fallingNoteLines;
        for (LineNode lineNode : linkedList) {
            lineNode.removeFromParent();
        }
        linkedList.clear();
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
