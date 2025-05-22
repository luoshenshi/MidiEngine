package w3;

import com.gamestar.opengl.components.AbsNode;
import com.gamestar.opengl.components.SpriteNode;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;

/* compiled from: NotesManager.java */
/* loaded from: classes.dex */
public final class NotesManager {
    public static NotesManager instance;

    /* renamed from: c, reason: collision with root package name */
    public static NotesManager f32433c;

    /* renamed from: a, reason: collision with root package name */
    public ArrayList<LinkedList<LearnNote>> f32434a;

    public NotesManager(int i10) {
        if (i10 != 1) {
            this.f32434a = new ArrayList<>(88);
            for (int i11 = 0; i11 < 88; i11++) {
                this.f32434a.add(new LinkedList<>());
            }
            return;
        }
        this.f32434a = new ArrayList<>();
    }

    public static void a() {
        NotesManager notesManagerVar = instance;
        if (notesManagerVar != null) {
            int size = notesManagerVar.f32434a.size();
            for (int i10 = 0; i10 < size; i10++) {
                try {
                    Queue<LearnNote> queue = notesManagerVar.f32434a.get(i10);
                    if (queue != null && !queue.isEmpty()) {
                        for (LearnNote learnNoteVar : queue) {
                            learnNoteVar.isProcessed = true;
                            AbsNode absNode = learnNoteVar.noteVisual;
                            if (absNode != null) {
                                absNode.destroy();
                                learnNoteVar.noteVisual = null;
                            }
                        }
                        queue.clear();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            notesManagerVar.f32434a.clear();
            notesManagerVar.f32434a = null;
            instance = null;
        }
    }

    public static NotesManager b() {
        if (f32433c == null) {
            f32433c = new NotesManager(1);
        }
        return f32433c;
    }

    public final void recycleNote(LearnNote learnNoteVar) {
        learnNoteVar.noteVisual.stopAction();
        learnNoteVar.noteVisual.removeFromParent();
        SpriteNode spriteNode = learnNoteVar.noteEffect;
        if (spriteNode != null) {
            spriteNode.removeFromParent();
            learnNoteVar.noteEffect.destroy();
            learnNoteVar.noteEffect = null;
        }
        this.f32434a.get(learnNoteVar.noteIndex).offer(learnNoteVar);
    }
}
