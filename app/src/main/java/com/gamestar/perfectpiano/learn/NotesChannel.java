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

    public static final String[] LEFT_HAND_BLACK_NOTES = {"drop_note_b_left_1.png", "drop_note_b_left_2.png", "drop_note_b_left_4.png", "drop_note_b_left_8.png", "drop_note_b_left_16.png", "drop_note_b_left_32.png"};

    public static final String[] RIGHT_HAND_BLACK_NOTES = {"drop_note_b_right_1.png", "drop_note_b_right_2.png", "drop_note_b_right_4.png", "drop_note_b_right_8.png", "drop_note_b_right_16.png", "drop_note_b_right_32.png"};

    public static final String[] VOICE_BLACK_NOTES = {"drop_note_b_voice_1.png", "drop_note_b_voice_2.png", "drop_note_b_voice_4.png", "drop_note_b_voice_8.png", "drop_note_b_voice_16.png", "drop_note_b_voice_32.png"};

    public static final String[] LEFT_HAND_WHITE_NOTES = {"drop_note_w_left_1.png", "drop_note_w_left_2.png", "drop_note_w_left_4.png", "drop_note_w_left_8.png", "drop_note_w_left_16.png", "drop_note_w_left_32.png"};

    public static final String[] RIGHT_HAND_WHITE_NOTES = {"drop_note_w_right_1.png", "drop_note_w_right_2.png", "drop_note_w_right_4.png", "drop_note_w_right_8.png", "drop_note_w_right_16.png", "drop_note_w_right_32.png"};

    public static final String[] VOICE_WHITE_NOTES = {"drop_note_w_voice_1.png", "drop_note_w_voice_2.png", "drop_note_w_voice_4.png", "drop_note_w_voice_8.png", "drop_note_w_voice_16.png", "drop_note_w_voice_32.png"};

    public static final int[] HIT_LIGHT_IMAGES = {R.drawable.hit_light1, R.drawable.hit_light2};

    public static boolean isDebugMode = false;
    public static float sceneWidth = 0.0f;

    public interface NoteEventListener {
        boolean onNotePlayed(LearnNote learnNote);

        void onMissedNote(int noteIndex, int intensity);

        void spawnParticleEffect(int i10, float f7, int i11, int i12);
    }

    public NotesChannel(int noteIndex) {
        setAnchorPoint(0.5f, 0.0f); // Center the anchor point at the top

        this.noteIndex = noteIndex;

        // Determine if the note is a white or black key
        int relativeKeyIndex = (noteIndex + 9) % 12;
        boolean isWhiteKey = !(relativeKeyIndex == 1 || relativeKeyIndex == 3 || relativeKeyIndex == 6 || relativeKeyIndex == 8 || relativeKeyIndex == 10);
        this.isWhiteKey = isWhiteKey;

        this.isNotePressed = false;
        this.noteQueue = new LinkedBlockingQueue<>(100);

        float noteStartX;
        float noteWidth;

        // Set up note graphics and positioning
        if (isWhiteKey) {
            noteWidth = 0.009615385f;
            noteStartX = (KeyBoards.g(noteIndex) * 0.01923077f) + 0.009615385f;

            this.leftHandNoteImages = LEFT_HAND_BLACK_NOTES;
            this.rightHandNoteImages = RIGHT_HAND_BLACK_NOTES;
            this.voiceNoteImages = VOICE_BLACK_NOTES;

        } else {
            noteStartX = (KeyBoards.g(noteIndex - 1) + 1) * 0.01923077f;

            this.leftHandNoteImages = LEFT_HAND_WHITE_NOTES;
            this.rightHandNoteImages = RIGHT_HAND_WHITE_NOTES;
            this.voiceNoteImages = VOICE_WHITE_NOTES;

            noteWidth = 0.007692308f;
        }

        setRatioX(noteStartX);
        setRatioY(0.0f);
        setRatioWitdh(noteWidth);
        setRatioHeight(1.0f);

        // Background shading for white keys
        if (isWhiteKey) {
            RectNode backgroundShade = new RectNode(0.0f, 0.5f, 1.0f, 1.0f);
            backgroundShade.setColor(-804253680);
            addChild(backgroundShade);
        }

        // Green highlight (for correct note hits)
        this.greenHighlight = new SpriteNode(0.0f, 0.75f, 1.0f, 0.5f);
        greenHighlight.setImageName("learn_shader_green.png");
        greenHighlight.setHidden(true);
        addChild(greenHighlight);

        // Yellow highlight (for selected notes)
        this.yellowHighlight = new SpriteNode(0.0f, 0.75f, 1.0f, 0.5f);
        yellowHighlight.setImageName("learn_shader_yellow.png");
        yellowHighlight.setHidden(true);
        addChild(yellowHighlight);

        // Container for falling notes
        this.noteContainer = new Node(0.0f, 0.0f, 1.0f, 1.0f);
        noteContainer.setAnchorPoint(0.5f, 0.0f);
        noteContainer.setOrdered(false);
        addChild(noteContainer);

        // Hit effect animation (for note hits)
        this.hitAnimation = new FrameAnimationNode(0.0f, 0.925f, 1.2f, 0.15f);
        hitAnimation.setImageResourceIds(HIT_LIGHT_IMAGES);
        hitAnimation.setIntervalTime(60);
        hitAnimation.setHidden(true);
        addChild(hitAnimation);

        // Note tracking lists
        this.activeNotes = new ArrayList<>();
        this.pendingNotes = new ArrayList<>();
    }


    public void processNextNote() {
        int colorValue;

        LearnNote currentNote = this.noteQueue.poll();
        if (currentNote == null) {
            return;
        }

        float scaleXFactor = getScaleX();
        currentNote.noteVisual.setScaleX(scaleXFactor);
        Node container = this.noteContainer;
        currentNote.noteVisual.setTranslateX(container.getTranslateX());

        boolean isDebugModeEnabled = isDebugMode;
        ArrayList<LearnNote> activeNoteList = this.activeNotes;

        if (isDebugModeEnabled) {
            if (!currentNote.isPressable) {
                int noteCount = activeNoteList.size();
                for (int i = 0; i < noteCount; i++) {
                    LearnNote previousNote = activeNoteList.get(i);
                    if (previousNote.isPressable && !previousNote.isMissed) {
                        previousNote.isMissed = true;
                        float newHeight = previousNote.noteVisual.getRect().getY() - 1.0f;
                        previousNote.noteVisual.setHeight(Math.max(newHeight, 3.0f));
                    }
                }
            }

            int playMode = currentNote.handType;
            boolean isHighlighted = currentNote.isDebugMode;
            boolean isWhiteKey = this.isWhiteKey;

            if (playMode == DropAreaInterface.PlayMode.RIGHT.toInt()) {
                colorValue = isWhiteKey ? -17613 : -30720;
            } else if (playMode == DropAreaInterface.PlayMode.LEFT.toInt()) {
                colorValue = isWhiteKey ? -8930049 : -16742213;
            } else {
                colorValue = isWhiteKey ? -5314525 : -8015842;
            }

            if (isHighlighted) {
                ((RectNode) currentNote.noteVisual).setColor(colorValue);
            }

            container.addChild(currentNote.noteVisual);
        } else {
            int staffType = currentNote.noteEvent.getStaffType();
            int playMode = currentNote.handType;

            if (playMode == 1) {
                currentNote.setImage(this.leftHandNoteImages[staffType]);
                container.addChild(currentNote.noteVisual);
            } else {
                int noteCategory = currentNote.extraData;
                String[] rightHandImages = this.rightHandNoteImages;

                if (noteCategory == 0) {
                    if (playMode == DropAreaInterface.PlayMode.VOICE.toInt()) {
                        currentNote.setImage(this.voiceNoteImages[staffType]);
                    } else {
                        currentNote.setImage(rightHandImages[staffType]);
                    }
                    container.addChild(currentNote.noteVisual);
                } else if (noteCategory == 1) {
                    currentNote.setImage("drop_note_light_double.png");
                    SpriteNode spriteNode = new SpriteNode("mp_light.png");
                    spriteNode.setAnchorPoint(0.5f, 1.0f);
                    spriteNode.setLayoutType(Node.LayoutType.MATCH_WIDTH);
                    spriteNode.setScaleX(scaleXFactor);
                    spriteNode.setTranslateX(container.getTranslateX());
                    container.addChild(spriteNode);
                    container.addChild(currentNote.noteVisual);
                    currentNote.noteVisual.startAction(new ActionForever(new AlphaAction(350.0f, 0.5f, 1.0f)));
                    currentNote.noteEffect = spriteNode;
                } else if (noteCategory == 2) {
                    currentNote.setImage("drop_note_light_increase.png");
                    SpriteNode spriteNode2 = new SpriteNode("mp_light.png");
                    spriteNode2.setAnchorPoint(0.5f, 1.0f);
                    spriteNode2.setLayoutType(Node.LayoutType.MATCH_WIDTH);
                    spriteNode2.setScaleX(scaleXFactor);
                    spriteNode2.setTranslateX(container.getTranslateX());
                    container.addChild(spriteNode2);
                    container.addChild(currentNote.noteVisual);
                    currentNote.noteVisual.startAction(new ActionForever(new AlphaAction(350.0f, 0.5f, 1.0f)));
                    currentNote.noteEffect = spriteNode2;
                } else {
                    currentNote.setImage(rightHandImages[staffType]);
                    container.addChild(currentNote.noteVisual);
                }
            }
        }

        activeNoteList.add(currentNote);
    }

    public final void updateNotes(float deltaTime) {
        boolean needsRefresh = false;
        SpriteNode noteLightEffect;
        NoteEventListener eventListener;

        try {
            processNextNote();
            float screenHeight = getRect().getHeight();
            ArrayList<LearnNote> activeNotesList = this.activeNotes;
            int noteCount = activeNotesList.size();
            ArrayList<LearnNote> pendingNotesList = this.pendingNotes;
            pendingNotesList.clear();

            for (int i = noteCount - 1; i >= 0; i--) {
                LearnNote currentNote = activeNotesList.get(i);
                if (!currentNote.isProcessed) {
                    boolean isProcessed = currentNote.isPressable;
                    int playModeIndex = this.playMode.ordinal();
                    boolean isMatchingMode = false;

                    if (playModeIndex == 0) {
                        isMatchingMode = true;
                    } else if (playModeIndex == 1 && currentNote.handType == 1) {
                        isMatchingMode = true;
                    } else if (playModeIndex == 2 && currentNote.handType == 0) {
                        isMatchingMode = true;
                    } else if (playModeIndex == 3 && currentNote.handType == 3) {
                        isMatchingMode = true;
                    }

                    if (!isMatchingMode && isProcessed) {
                        currentNote.setProcessed(false);
                        needsRefresh = true;
                    } else {
                        currentNote.setProcessed(true);
                    }

                    GLRect noteRect = currentNote.noteVisual.getRect();
                    currentNote.noteVisual.setY(noteRect.getY() + deltaTime);
                    noteLightEffect = currentNote.noteEffect;
                    if (noteLightEffect != null) {
                        noteLightEffect.setY(noteLightEffect.getRect().getY() + deltaTime);
                    }

                    float noteYPosition = noteRect.getY();
                    boolean isInHitRange = !isProcessed && noteYPosition > noteHitStartY && noteYPosition < noteHitEndY;
                    currentNote.isNoteHittable = isInHitRange;

                    if (!isDebugMode) {
                        FrameAnimationNode hitEffect = this.hitAnimation;
                        if (noteYPosition >= screenHeight) {
                            if (isProcessed && this.isNotePressed) {
                                hitEffect.setHidden(false);
                            }
                            eventListener = this.noteListener;
                            if (eventListener != null && !currentNote.isAlreadyPlayed && eventListener.onNotePlayed(currentNote)) {
                                currentNote.isAlreadyPlayed = true;
                            }
                            if (!isProcessed) {
                                removeNote(i);
                            }
                        }
                        if (noteRect.getTop() > screenHeight) {
                            if (isProcessed && !currentNote.isAlreadyPlayed) {
                                currentNote.hitAccuracy = 0;
                                notifyNoteMissed(0);
                            }
                            removeNote(i);
                            hitEffect.setHidden(true);
                        }
                    } else {
                        float hitRangeBottom = screenHeight - noteHitStartY;
                        if (isInHitRange) {
                            float hitSegment = hitRangeBottom / 3.0f;
                            if (noteYPosition < noteHitStartY + hitSegment) {
                                currentNote.hitAccuracy = 1;
                            } else if (noteYPosition > noteHitEndY - hitSegment) {
                                currentNote.hitAccuracy = 1;
                            } else if (noteYPosition < screenHeight + hitSegment && noteYPosition > screenHeight - hitSegment) {
                                currentNote.hitAccuracy = 3;
                            } else {
                                currentNote.hitAccuracy = 2;
                            }
                        }
                        if (noteYPosition >= screenHeight && (eventListener = this.noteListener) != null && !currentNote.isAlreadyPlayed && eventListener.onNotePlayed(currentNote)) {
                            currentNote.isAlreadyPlayed = true;
                        }
                        if (currentNote.isAlreadyPlayed) {
                            removeNote(i);
                        } else if (noteRect.getTop() >= screenHeight) {
                            if (isProcessed) {
                                currentNote.hitAccuracy = 0;
                                notifyNoteMissed(0);
                            }
                            removeNote(i);
                        }
                    }
                    if (!currentNote.isNoteHittable) {
                        pendingNotesList.add(0, currentNote);
                    }
                }
            }
            this.needsUpdate = needsRefresh;
        } catch (IndexOutOfBoundsException e) {
            e.printStackTrace();
        }
    }


    public final void clearNotes() {
        float noteCount = this.activeNotes.size();

        for (int i = 0; i < noteCount; i++) {
            if (NotesManager.instance == null) {
                NotesManager.instance = new NotesManager(0);
            }
            NotesManager.instance.recycleNote(this.activeNotes.get(i));
        }

        this.activeNotes.clear();
        this.noteQueue.clear();
    }

    public void removeNote(int index) {
        if (this.activeNotes.isEmpty()) {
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
