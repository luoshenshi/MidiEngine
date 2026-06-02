package w3;

import com.gamestar.opengl.components.AbsNode;
import com.gamestar.opengl.components.SpriteNode;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;

/**
 * NotesManager manages the allocation, recycling, and lifecycle of Note visual elements.
 * Highly optimized to minimize memory thrashing and Garbage Collection (GC) pressure
 * by reusing LearnNote instances across 88 keys.
 */
public final class NotesManager {

    // Thread-safe singleton instances
    public static volatile NotesManager instance;
    private static volatile NotesManager previewInstance;

    // A pool of recycled notes grouped by their 88-key MIDI indices to prevent object allocations
    private ArrayList<LinkedList<LearnNote>> noteRecyclePool;

    /**
     * Initializes the NotesManager.
     * @param mode If mode is 1, initializes a generic layout manager; otherwise, constructs the 88-key pool.
     */
    public NotesManager(int mode) {
        if (mode != 1) {
            this.noteRecyclePool = new ArrayList<>(88);
            for (int i = 0; i < 88; i++) {
                this.noteRecyclePool.add(new LinkedList<>());
            }
        } else {
            this.noteRecyclePool = new ArrayList<>();
        }
    }

    /**
     * Clears all pooled visual elements and completely releases native rendering resources.
     */
    public static void releaseAll() {
        NotesManager manager = instance;
        if (manager != null) {
            synchronized (NotesManager.class) {
                if (instance != null) {
                    int poolSize = manager.noteRecyclePool.size();
                    for (int i = 0; i < poolSize; i++) {
                        try {
                            Queue<LearnNote> recycledQueue = manager.noteRecyclePool.get(i);
                            if (recycledQueue != null && !recycledQueue.isEmpty()) {
                                for (LearnNote note : recycledQueue) {
                                    note.isProcessed = true;
                                    AbsNode visualNode = note.noteVisual;
                                    if (visualNode != null) {
                                        visualNode.destroy();
                                        note.noteVisual = null;
                                    }
                                }
                                recycledQueue.clear();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    manager.noteRecyclePool.clear();
                    manager.noteRecyclePool = null;
                    instance = null;
                }
            }
        }
    }

    /**
     * Thread-safe retrieval of the auxiliary preview instance.
     */
    public static NotesManager getPreviewInstance() {
        if (previewInstance == null) {
            synchronized (NotesManager.class) {
                if (previewInstance == null) {
                    previewInstance = new NotesManager(1);
                }
            }
        }
        return previewInstance;
    }

    /**
     * Recycles a Note visual node back into the pool.
     * Strips active scene graphs, animations, and child views so it can be cleanly reused later.
     */
    public void recycleNote(LearnNote note) {
        if (note == null) return;

        if (note.noteVisual != null) {
            note.noteVisual.stopAction();
            note.noteVisual.removeFromParent();
        }

        SpriteNode effectNode = note.noteEffect;
        if (effectNode != null) {
            effectNode.removeFromParent();
            effectNode.destroy();
            note.noteEffect = null;
        }

        // Place the note back into its respective pool channel based on its 88-key scale index
        if (note.noteIndex >= 0 && note.noteIndex < this.noteRecyclePool.size()) {
            this.noteRecyclePool.get(note.noteIndex).offer(note);
        }
    }
}