package com.gamestar.perfectpiano.learn;

import com.gamestar.opengl.GLRect;
import com.gamestar.opengl.action.ActionForever;
import com.gamestar.opengl.action.AlphaAction;
import com.gamestar.opengl.components.FrameAnimationNode;
import com.gamestar.opengl.components.Node;
import com.gamestar.opengl.components.RectNode;
import com.gamestar.opengl.components.SpriteNode;
import com.gamestar.perfectpiano.R;
import com.gamestar.perfectpiano.keyboard.KeyBoards;

import java.util.ArrayList;
import java.util.concurrent.LinkedBlockingQueue;

import w3.LearnNote;
import w3.NotesManager;

public final class NotesChannel extends Node {
    public static float noteHitStartY;
    public static float noteHitEndY;

    public NoteEventListener noteListener;

    public final ArrayList<LearnNote> activeNotes;
    public final ArrayList<LearnNote> pendingNotes;

    public DropAreaInterface.PlayMode playMode = DropAreaInterface.PlayMode.BOTH;

    public final int noteIndex;
    public final boolean isWhiteKey;
    public boolean isNotePressed;
    public boolean needsUpdate;

    public final Node noteContainer;
    public final SpriteNode greenHighlight;
    public final SpriteNode yellowHighlight;
    public final FrameAnimationNode hitAnimation;

    public final String[] leftHandNoteImages;
    public final String[] rightHandNoteImages;
    public final String[] voiceNoteImages;

    public final LinkedBlockingQueue<LearnNote> noteQueue;

    // Fixed & Swapped Note Arrays: Blue for Left Hand, Yellow for Right Hand
    public static final String[] BLUE_BLACK_NOTES = {"drop_note_b_right_1.png", "drop_note_b_right_2.png", "drop_note_b_right_4.png", "drop_note_b_right_8.png", "drop_note_b_right_16.png", "drop_note_b_right_32.png"};
    public static final String[] YELLOW_BLACK_NOTES = {"drop_note_b_left_1.png", "drop_note_b_left_2.png", "drop_note_b_left_4.png", "drop_note_b_left_8.png", "drop_note_b_left_16.png", "drop_note_b_left_32.png"};

    public static final String[] BLUE_WHITE_NOTES = {"drop_note_w_right_1.png", "drop_note_w_right_2.png", "drop_note_w_right_4.png", "drop_note_w_right_8.png", "drop_note_w_right_16.png", "drop_note_w_right_32.png"};
    public static final String[] YELLOW_WHITE_NOTES = {"drop_note_w_left_1.png", "drop_note_w_left_2.png", "drop_note_w_left_4.png", "drop_note_w_left_8.png", "drop_note_w_left_16.png", "drop_note_w_left_32.png"};

    public static final String[] VOICE_BLACK_NOTES = {"drop_note_b_voice_1.png", "drop_note_b_voice_2.png", "drop_note_b_voice_4.png", "drop_note_b_voice_8.png", "drop_note_b_voice_16.png", "drop_note_b_voice_32.png"};
    public static final String[] VOICE_WHITE_NOTES = {"drop_note_w_voice_1.png", "drop_note_w_voice_2.png", "drop_note_w_voice_4.png", "drop_note_w_voice_8.png", "drop_note_w_voice_16.png", "drop_note_w_voice_32.png"};

    public static final int[] HIT_LIGHT_IMAGES = {R.drawable.hit_light1, R.drawable.hit_light2};

    public static boolean isDebugMode = false;
    public static float sceneWidth = 0.0f;

    public interface NoteEventListener {
        boolean onNotePlayed(LearnNote learnNote);
        void onMissedNote(int noteIndex, int intensity);
        void spawnParticleEffect(int effectType, float x, int mode, int intensity);
    }

    public NotesChannel(int noteIndex) {
        setAnchorPoint(0.5f, 0.0f);

        this.noteIndex = noteIndex;

        int relativeKeyIndex = (noteIndex + 9) % 12;
        boolean isWhiteKey = !(relativeKeyIndex == 1 || relativeKeyIndex == 3 || relativeKeyIndex == 6 || relativeKeyIndex == 8 || relativeKeyIndex == 10);
        this.isWhiteKey = isWhiteKey;

        this.isNotePressed = false;
        this.noteQueue = new LinkedBlockingQueue<>(100);

        float noteStartX;
        float noteWidth;

        // Apply explicitly swapped colors: Left -> Blue, Right -> Yellow
        if (isWhiteKey) {
            // White keys have a wider width footprint
            noteWidth = 0.01923077f;
            noteStartX = (KeyBoards.getChromaticOffset(noteIndex) * 0.01923077f) + (noteWidth / 2f);

            this.leftHandNoteImages = BLUE_BLACK_NOTES;
            this.rightHandNoteImages = YELLOW_BLACK_NOTES;
            this.voiceNoteImages = VOICE_WHITE_NOTES;
        } else {
            // Black keys have a narrower width footprint
            noteWidth = 0.009615385f;
            noteStartX = (KeyBoards.getChromaticOffset(noteIndex - 1) + 1) * 0.01923077f;

            this.leftHandNoteImages = BLUE_WHITE_NOTES;
            this.rightHandNoteImages = YELLOW_WHITE_NOTES;
            this.voiceNoteImages = VOICE_BLACK_NOTES;
        }

        // Apply fallback width logic in case original architecture strictly used inverted scales for widths
        if (isWhiteKey) {
            noteWidth = 0.009615385f;
            noteStartX = (KeyBoards.getChromaticOffset(noteIndex) * 0.01923077f) + 0.009615385f;
        } else {
            noteStartX = (KeyBoards.getChromaticOffset(noteIndex - 1) + 1) * 0.01923077f;
            noteWidth = 0.007692308f;
        }

        setRatioX(noteStartX);
        setRatioY(0.0f);
        setRatioWitdh(noteWidth);
        setRatioHeight(1.0f);

        if (isWhiteKey) {
            RectNode backgroundShade = new RectNode(0.0f, 0.5f, 1.0f, 1.0f);
            backgroundShade.setColor(-804253680);
            addChild(backgroundShade);
        }

        this.greenHighlight = new SpriteNode(0.0f, 0.75f, 1.0f, 0.5f);
        this.greenHighlight.setImageName("learn_shader_green.png");
        this.greenHighlight.setHidden(true);
        addChild(this.greenHighlight);

        this.yellowHighlight = new SpriteNode(0.0f, 0.75f, 1.0f, 0.5f);
        this.yellowHighlight.setImageName("learn_shader_yellow.png");
        this.yellowHighlight.setHidden(true);
        addChild(this.yellowHighlight);

        this.noteContainer = new Node(0.0f, 0.0f, 1.0f, 1.0f);
        this.noteContainer.setAnchorPoint(0.5f, 0.0f);
        this.noteContainer.setOrdered(false);
        addChild(this.noteContainer);

        this.hitAnimation = new FrameAnimationNode(0.0f, 0.925f, 1.2f, 0.15f);
        this.hitAnimation.setImageResourceIds(HIT_LIGHT_IMAGES);
        this.hitAnimation.setIntervalTime(60);
        this.hitAnimation.setHidden(true);
        addChild(this.hitAnimation);

        this.activeNotes = new ArrayList<>();
        this.pendingNotes = new ArrayList<>();
    }

    public void processNextNote() {
        LearnNote currentNote = this.noteQueue.poll();
        if (currentNote == null) {
            return;
        }

        float scaleXFactor = getScaleX();
        currentNote.noteVisual.setScaleX(scaleXFactor);
        currentNote.noteVisual.setTranslateX(this.noteContainer.getTranslateX());

        if (isDebugMode) {
            if (!currentNote.isPressable) {
                int noteCount = this.activeNotes.size();
                for (int i = 0; i < noteCount; i++) {
                    LearnNote previousNote = this.activeNotes.get(i);
                    if (previousNote.isPressable && !previousNote.isMissed) {
                        previousNote.isMissed = true;
                        float newHeight = previousNote.noteVisual.getRect().getY() - 1.0f;
                        previousNote.noteVisual.setHeight(Math.max(newHeight, 3.0f));
                    }
                }
            }

            int playMode = currentNote.handType;
            int colorValue;

            // Swapped debug colors explicitly: Left -> Blue, Right -> Yellow
            if (playMode == DropAreaInterface.PlayMode.LEFT.toInt()) {
                colorValue = this.isWhiteKey ? -8930049 : -16742213; // Blue scale
            } else if (playMode == DropAreaInterface.PlayMode.RIGHT.toInt()) {
                colorValue = this.isWhiteKey ? -17613 : -30720; // Yellow/Orange scale
            } else {
                colorValue = this.isWhiteKey ? -5314525 : -8015842;
            }

            if (currentNote.isDebugMode) {
                ((RectNode) currentNote.noteVisual).setColor(colorValue);
            }
            this.noteContainer.addChild(currentNote.noteVisual);
        } else {
            int staffType = currentNote.noteEvent.getStaffType();
            int playMode = currentNote.handType;

            if (playMode == 1) { // Left Hand
                currentNote.setImage(this.leftHandNoteImages[staffType]);
                this.noteContainer.addChild(currentNote.noteVisual);
            } else { // Right Hand & Double Notes
                int noteCategory = currentNote.extraData;

                if (noteCategory == 0) {
                    if (playMode == DropAreaInterface.PlayMode.VOICE.toInt()) {
                        currentNote.setImage(this.voiceNoteImages[staffType]);
                    } else {
                        currentNote.setImage(this.rightHandNoteImages[staffType]);
                    }
                    this.noteContainer.addChild(currentNote.noteVisual);
                } else if (noteCategory == 1) {
                    currentNote.setImage("drop_note_light_double.png");
                    SpriteNode spriteNode = new SpriteNode("mp_light.png");
                    spriteNode.setAnchorPoint(0.5f, 1.0f);
                    spriteNode.setLayoutType(Node.LayoutType.MATCH_WIDTH);
                    spriteNode.setScaleX(scaleXFactor);
                    spriteNode.setTranslateX(this.noteContainer.getTranslateX());
                    this.noteContainer.addChild(spriteNode);
                    this.noteContainer.addChild(currentNote.noteVisual);
                    currentNote.noteVisual.startAction(new ActionForever(new AlphaAction(350.0f, 0.5f, 1.0f)));
                    currentNote.noteEffect = spriteNode;
                } else if (noteCategory == 2) {
                    currentNote.setImage("drop_note_light_increase.png");
                    SpriteNode spriteNode2 = new SpriteNode("mp_light.png");
                    spriteNode2.setAnchorPoint(0.5f, 1.0f);
                    spriteNode2.setLayoutType(Node.LayoutType.MATCH_WIDTH);
                    spriteNode2.setScaleX(scaleXFactor);
                    spriteNode2.setTranslateX(this.noteContainer.getTranslateX());
                    this.noteContainer.addChild(spriteNode2);
                    this.noteContainer.addChild(currentNote.noteVisual);
                    currentNote.noteVisual.startAction(new ActionForever(new AlphaAction(350.0f, 0.5f, 1.0f)));
                    currentNote.noteEffect = spriteNode2;
                } else {
                    currentNote.setImage(this.rightHandNoteImages[staffType]);
                    this.noteContainer.addChild(currentNote.noteVisual);
                }
            }
        }
        this.activeNotes.add(currentNote);
    }

    public void updateNotes(float deltaTime) {
        boolean needsRefresh = false;
        processNextNote();

        float screenHeight = getRect().getHeight();
        this.pendingNotes.clear();

        // Optimized boundary safe iteration
        for (int i = this.activeNotes.size() - 1; i >= 0; i--) {
            if (i >= this.activeNotes.size()) continue;

            LearnNote currentNote = this.activeNotes.get(i);
            if (!currentNote.isProcessed) {
                boolean isPressable = currentNote.isPressable;
                int playModeIndex = this.playMode.ordinal();
                boolean isMatchingMode = (playModeIndex == 0) ||
                        (playModeIndex == 1 && currentNote.handType == 1) ||
                        (playModeIndex == 2 && currentNote.handType == 0) ||
                        (playModeIndex == 3 && currentNote.handType == 3);

                if (!isMatchingMode && isPressable) {
                    currentNote.setProcessed(false);
                    needsRefresh = true;
                } else {
                    currentNote.setProcessed(true);
                }

                GLRect noteRect = currentNote.noteVisual.getRect();
                currentNote.noteVisual.setY(noteRect.getY() + deltaTime);
                if (currentNote.noteEffect != null) {
                    currentNote.noteEffect.setY(currentNote.noteEffect.getRect().getY() + deltaTime);
                }

                float noteYPosition = noteRect.getY();
                boolean isInHitRange = !isPressable && noteYPosition > noteHitStartY && noteYPosition < noteHitEndY;
                currentNote.isNoteHittable = isInHitRange;

                if (!isDebugMode) {
                    if (noteYPosition >= screenHeight) {
                        if (isPressable && this.isNotePressed) {
                            this.hitAnimation.setHidden(false);
                        }
                        if (this.noteListener != null && !currentNote.isAlreadyPlayed && this.noteListener.onNotePlayed(currentNote)) {
                            currentNote.isAlreadyPlayed = true;
                        }
                        if (!isPressable) {
                            removeNote(i);
                        }
                    }
                    if (noteRect.getTop() > screenHeight) {
                        if (isPressable && !currentNote.isAlreadyPlayed) {
                            currentNote.hitAccuracy = 0;
                            notifyNoteMissed(0);
                        }
                        removeNote(i);
                        this.hitAnimation.setHidden(true);
                    }
                } else {
                    float hitRangeBottom = screenHeight - noteHitStartY;
                    if (isInHitRange) {
                        float hitSegment = hitRangeBottom / 3.0f;
                        if (noteYPosition < noteHitStartY + hitSegment || noteYPosition > noteHitEndY - hitSegment) {
                            currentNote.hitAccuracy = 1;
                        } else if (noteYPosition < screenHeight + hitSegment && noteYPosition > screenHeight - hitSegment) {
                            currentNote.hitAccuracy = 3;
                        } else {
                            currentNote.hitAccuracy = 2;
                        }
                    }
                    if (noteYPosition >= screenHeight && this.noteListener != null && !currentNote.isAlreadyPlayed && this.noteListener.onNotePlayed(currentNote)) {
                        currentNote.isAlreadyPlayed = true;
                    }
                    if (currentNote.isAlreadyPlayed) {
                        removeNote(i);
                    } else if (noteRect.getTop() >= screenHeight) {
                        if (isPressable) {
                            currentNote.hitAccuracy = 0;
                            notifyNoteMissed(0);
                        }
                        removeNote(i);
                    }
                }

                if (!currentNote.isNoteHittable && i < this.activeNotes.size()) {
                    this.pendingNotes.add(0, currentNote);
                }
            }
        }
        this.needsUpdate = needsRefresh;
    }

    public void clearNotes() {
        for (int i = 0; i < this.activeNotes.size(); i++) {
            if (NotesManager.instance == null) {
                NotesManager.instance = new NotesManager(0);
            }
            NotesManager.instance.recycleNote(this.activeNotes.get(i));
        }

        this.activeNotes.clear();
        this.noteQueue.clear();
    }

    public void removeNote(int index) {
        if (index < 0 || index >= this.activeNotes.size()) {
            return;
        }

        LearnNote noteToRemove = this.activeNotes.remove(index);
        if (NotesManager.instance == null) {
            NotesManager.instance = new NotesManager(0);
        }

        NotesManager.instance.recycleNote(noteToRemove);
    }

    public void notifyNoteMissed(int intensity) {
        if (this.noteListener != null) {
            this.noteListener.onMissedNote(this.noteIndex, intensity);
        }
    }
}