package w3;

import com.gamestar.opengl.components.AbsNode;
import com.gamestar.opengl.components.Node;
import com.gamestar.opengl.components.RectNode;
import com.gamestar.opengl.components.SpriteNode;
import com.gamestar.perfectpiano.learn.NotesChannel;
import com.gamestar.perfectpiano.midiengine.event.NoteEvent;

/* compiled from: LearnNote.java */
/* loaded from: classes.dex */
public final class LearnNote {

    public NoteEvent noteEvent;  // MIDI note event
    public boolean isNoteHittable; // Indicates if the note is in the hit zone
    public boolean isAlreadyPlayed; // Marks whether the note has already been played
    public boolean isPressable; // Determines if a note can be pressed
    public int noteIndex; // The MIDI note index
    public int handType; // Indicates left/right hand
    public AbsNode noteVisual; // Graphical representation of the note
    public final boolean isDebugMode; // Debug mode flag
    public SpriteNode noteEffect; // Note effect sprite (if applicable)
    public int hitAccuracy = -1; // Accuracy of note hit (-1 = not hit yet)
    public boolean isMissed = false; // Indicates if the note was missed
    public int extraData = 0; // Additional tracking variable
    public boolean isProcessed = false; // Flag for processing state

    public LearnNote(NoteEvent noteEvent) {
        this.isDebugMode = NotesChannel.isDebugMode;

        if (isDebugMode) {
            this.noteVisual = new RectNode(0.0f, 0.0f, 1.0f, 2.0f);
        } else {
            SpriteNode spriteNode = new SpriteNode(0.0f, 0.0f, 1.0f, 1.0f);
            this.noteVisual = spriteNode;
            spriteNode.setLayoutType(Node.LayoutType.MATCH_WIDTH);
        }

        this.noteVisual.setAnchorPoint(0.5f, 1.0f);
        initializeNote(noteEvent);
    }

    public void initializeNote(NoteEvent noteEvent) {
        this.noteEvent = noteEvent;
        this.isPressable = noteEvent.getType() == 9;
        this.noteIndex = noteEvent._noteIndex;
        this.handType = noteEvent._diffHand;

        this.noteVisual.setHidden(!isPressable);
        this.noteVisual.stopAction();
        this.noteVisual.setAlpha(1.0f);

        this.isNoteHittable = false;
        this.isAlreadyPlayed = false;
        this.hitAccuracy = -1;
        this.isMissed = false;
        this.extraData = 0;
    }

    public void setProcessed(boolean processed) {
        this.noteVisual.setHidden(processed);
        if (this.noteEffect != null) {
            this.noteEffect.setHidden(processed);
        }
    }

    public void setImage(String imageName) {
        if (!this.isDebugMode) {
            ((SpriteNode) this.noteVisual).setImageName(imageName);
        }
    }
}
