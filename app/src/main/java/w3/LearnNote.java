package w3;

import com.gamestar.opengl.components.AbsNode;
import com.gamestar.opengl.components.Node;
import com.gamestar.opengl.components.RectNode;
import com.gamestar.opengl.components.SpriteNode;
import com.gamestar.perfectpiano.learn.NotesChannel;
import com.gamestar.perfectpiano.midiengine.event.NoteEvent;

/**
 * LearnNote represents a single musical note falling down the screen.
 * Encapsulates both the physics/engine state and the graphical representation.
 */
public final class LearnNote {

    public NoteEvent noteEvent;       // Underlying MIDI event
    public boolean isNoteHittable;    // True if note resides within active hit boundaries
    public boolean isAlreadyPlayed;   // True if user successfully hit or missed this note
    public boolean isPressable;       // True if this is a NoteOn (Type 9) event
    public int noteIndex;             // MIDI note index (relative to 88 keys)
    public int handType;              // Left hand (Blue) or Right hand (Yellow)
    public AbsNode noteVisual;        // Renderable Node (SpriteNode for release, RectNode for debug)
    public final boolean isDebugMode; // Local cache of rendering mode
    public SpriteNode noteEffect;     // Floating particle / burst visual attachment
    public int hitAccuracy = -1;      // Score: -1 = unprocessed, 0 = miss, 1/2/3 = accurate hits
    public boolean isMissed = false;  // Marked if note fell off the screen without user action
    public int extraData = 0;         // Custom velocity or channel properties
    public boolean isProcessed = false; // Internal visual processing state

    /**
     * Constructs a new LearnNote using the target MIDI event metadata.
     */
    public LearnNote(NoteEvent noteEvent) {
        this.isDebugMode = NotesChannel.isDebugMode;

        if (this.isDebugMode) {
            this.noteVisual = new RectNode(0.0f, 0.0f, 1.0f, 2.0f);
        } else {
            SpriteNode spriteNode = new SpriteNode(0.0f, 0.0f, 1.0f, 1.0f);
            this.noteVisual = spriteNode;
            spriteNode.setLayoutType(Node.LayoutType.MATCH_WIDTH);
        }

        this.noteVisual.setAnchorPoint(0.5f, 1.0f);
        initializeNote(noteEvent);
    }

    /**
     * Recycles the internal properties of this instance using new MIDI event metadata.
     * Essential for highly optimized pooling inside NotesManager.
     */
    public void initializeNote(NoteEvent noteEvent) {
        this.noteEvent = noteEvent;
        this.isPressable = (noteEvent.getType() == 9);
        this.noteIndex = noteEvent._noteIndex;
        this.handType = noteEvent._diffHand;

        this.noteVisual.setHidden(!this.isPressable);
        this.noteVisual.stopAction();
        this.noteVisual.setAlpha(1.0f);

        this.isNoteHittable = false;
        this.isAlreadyPlayed = false;
        this.hitAccuracy = -1;
        this.isMissed = false;
        this.extraData = 0;
    }

    /**
     * Updates visibility states based on whether the note has finished processing.
     */
    public void setProcessed(boolean processed) {
        this.noteVisual.setHidden(processed);
        if (this.noteEffect != null) {
            this.noteEffect.setHidden(processed);
        }
    }

    /**
     * Sets the falling graphical texture (Color / Sprite image asset).
     */
    public void setImage(String imageName) {
        if (!this.isDebugMode && this.noteVisual instanceof SpriteNode) {
            ((SpriteNode) this.noteVisual).setImageName(imageName);
        }
    }
}