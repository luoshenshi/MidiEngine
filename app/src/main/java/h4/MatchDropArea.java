package h4;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.TextView;

import com.chengtao.pianoview.view.PianoView;
import com.gamestar.opengl.action.ActionListener;
import com.gamestar.opengl.action.ActionQueue;
import com.gamestar.opengl.action.AlphaAction;
import com.gamestar.opengl.action.ScaleAction;
import com.gamestar.opengl.action.TranslateAction;
import com.gamestar.opengl.components.Node;
import com.gamestar.opengl.components.SpriteNode;
import com.gamestar.perfectpiano.keyboard.KeyBoards;
import com.gamestar.perfectpiano.keyboard.KeyBoardsInterface;
import com.gamestar.perfectpiano.learn.DropProgressBar;
import com.gamestar.perfectpiano.learn.DropScene;
import com.gamestar.perfectpiano.learn.NotesChannel;
import com.gamestar.perfectpiano.midiengine.event.NoteEvent;

import n4.Score;
import w3.LearnNote;
import w3.LearnNoteHelper;

/* compiled from: MatchDropArea.java */
/* loaded from: classes.dex */
public final class MatchDropArea extends DropScene {
    public static final String[] H0 = {"match_miss.png", "match_good.png", "match_great.png", "match_perfect.png", "match_error.png"};
    public static final String[] I0 = {"mp_increase_20.png", "mp_increase_35.png", "mp_increase_50.png"};
    public static final int[] J0 = {0, 4, 5, 6, -2};
    public static final int[] K0 = {5, 7, 10};
    public static final int[] L0 = {20, 35, 50};
    public final c A0;
    public boolean B0;
    public SpriteNode C0;
    public SpriteNode D0;
    public SpriteNode E0;
    public final a F0;
    public final b G0;
    public final Score T;
    public int U;
    public final float V;
    public int W;
    public int X;
    public int Y;
    public int Z;

    /* renamed from: u0, reason: collision with root package name */
    public boolean f28225u0;

    /* renamed from: v0, reason: collision with root package name */
    public TextView f28226v0;

    /* renamed from: w0, reason: collision with root package name */
    public View f28227w0;

    /* renamed from: x0, reason: collision with root package name */
    public View f28228x0;

    /* renamed from: y0, reason: collision with root package name */
    public ObjectAnimator f28229y0;

    /* renamed from: z0, reason: collision with root package name */
    public boolean f28230z0;

    /* compiled from: MatchDropArea.java */
    /* loaded from: classes.dex */

    public class b implements Runnable {
        public b() {
        }

        @Override // java.lang.Runnable
        public void run() {
            MatchDropArea matchDropAreaVar = MatchDropArea.this;
            Handler handler = matchDropAreaVar.handler;
            if (handler == null) {
                return;
            }
            int i10 = matchDropAreaVar.Z;
            if (i10 == 0) {
                matchDropAreaVar.f28225u0 = false;
                matchDropAreaVar.f28226v0.setVisibility(View.GONE);
                matchDropAreaVar.f28227w0.setVisibility(View.GONE);
                matchDropAreaVar.f28228x0.setVisibility(View.GONE);
                ObjectAnimator objectAnimator = matchDropAreaVar.f28229y0;
                if (objectAnimator != null) {
                    objectAnimator.cancel();
                    return;
                }
                return;
            }
            matchDropAreaVar.Z = i10 - 1;
            handler.postDelayed(matchDropAreaVar.G0, 1000L);
            matchDropAreaVar.f28226v0.setText("00:0" + matchDropAreaVar.Z);
        }
    }

    /* compiled from: MatchDropArea.java */
    /* loaded from: classes.dex */
    public interface c {
    }

    public MatchDropArea(Context context, LearnNoteHelper learnNoteHelperVar, c cVar, PianoView pianoView) {
        super(context, learnNoteHelperVar, cVar != null, pianoView); // Fixing incorrect boolean assignment

        this.T = new Score();
        this.W = 0;
        this.X = 180;
        this.Y = 80;
        this.Z = 0;
        this.f28225u0 = false;
        this.f28230z0 = false;
        this.B0 = false;

        // Properly defining F0 and G0 with correct types
        this.F0 = new a() {
            @Override
            public void onActionEnd(Node node) {
                node.setHidden(true);
            }

            @Override
            public void onActionStart(Node node) {
            }
        };

        this.G0 = new b() {
            @Override
            public void run() {
                if (handler == null) return;

                if (Z == 0) {
                    f28225u0 = false;
                    f28226v0.setVisibility(View.GONE);
                    f28227w0.setVisibility(View.GONE);
                    f28228x0.setVisibility(View.GONE);

                    if (f28229y0 != null) {
                        f28229y0.cancel();
                    }
                    return;
                }

                Z -= 1;
                handler.postDelayed(G0, 1000L);
                f28226v0.setText("00:0" + Z);
            }
        };

        NotesChannel.isDebugMode = false;
        this.V = context.getResources().getDisplayMetrics().density;
        this.A0 = cVar;
    }


    public final void C() {
        Handler handler = this.handler;
        if (handler != null) {
            Message obtainMessage = handler.obtainMessage(3);
            Score scoreVar = this.T;
            obtainMessage.arg1 = scoreVar.b - scoreVar.f29523a;
            this.handler.sendMessage(obtainMessage);
        }
    }

    @Override // com.gamestar.perfectpiano.learn.f
    public final void seekTo(long j2) {
        DropProgressBar dropProgressBarVar = this.dropProgressBar;
        if (dropProgressBarVar != null) {
            dropProgressBarVar.maxProgress = j2;
            dropProgressBarVar.setProgress(0.0d);
        }
        this.isPlaybackStopped = false;
        this.currentPlayTime = 0.0d;
        if (!this.isInteractiveMode) {
            Score scoreVar = this.T;
            scoreVar.b = scoreVar.f29523a + 0;
            this.U = 0;
        }
        C();
    }

    @Override
    public void updateMarkerPosition(Marker markerVar) {

    }


    @Override
    public final boolean onNotePlayed(LearnNote learnNote) {
        int noteIndex = learnNote.noteIndex;
        midiQueue.poll(); // Polling queue

        KeyBoardsInterface keyboard = keyBoardsInterface;
        if (keyboard != null) {
            if (B0) {
                ((KeyBoards) keyboard).p(learnNote.noteEvent);
                return true;
            }

            int mappedIndex = ((KeyBoards) keyboard).getScrollDirection(noteIndex);
            if (!f28230z0) {
                if (mappedIndex != 0) {
                    ((KeyBoards) keyboard).p(learnNote.noteEvent);
                    return true;
                }
            } else {
                if (mappedIndex != 0 || (learnNote.handType != 0 && learnNote.handType != 3)) {
//                    ((KeyBoards) keyboard).r(qVar.f32420a);
                    return true;
                }
            }
        }

        Integer nextNote = midiQueue.peek();
        if (keyBoardsInterface != null && handler != null) {
            if (nextNote == null) {
                handler.sendEmptyMessage(0);
                return false;
            }

            int nextMappedIndex = ((KeyBoards) keyBoardsInterface).getScrollDirection(nextNote);
            if (nextMappedIndex == 0) {
                handler.sendEmptyMessage(0);
            } else if (nextMappedIndex < 0) {
                handler.sendEmptyMessage(1);
            } else {
                handler.sendEmptyMessage(2);
            }
        }

        return false;
    }


    @Override // com.gamestar.perfectpiano.learn.w.a
    public final void onMissedNote(int noteIndex, int intensity) {
        if (!this.B0 && ((KeyBoards) this.keyBoardsInterface).getScrollDirection(noteIndex) == 0) {
            boolean z10 = this.f28225u0;
            int[] iArr = J0;
            Score scoreVar = this.T;
            if (!z10) {
                scoreVar.b += iArr[intensity];
            } else {
                scoreVar.b += iArr[intensity] * 2;
            }
            if (intensity == 3) {
                this.U++;
            } else {
                this.U = 0;
            }
            int i12 = this.U;
            float f7 = this.V;
            if (i12 > 2) {
                scoreVar.b += 2;
                SpriteNode spriteNode = this.D0;
                if (spriteNode == null) {
                    SpriteNode spriteNode2 = new SpriteNode("match_plus_2_image.png");
                    this.D0 = spriteNode2;
                    spriteNode2.setLayoutType(LayoutType.WRAP_CONTENT);
                    this.D0.updateNode(this);
                    this.D0.setScale(f7 / 2.0f);
                    this.D0.setX(getRect().getWidth() / 2.0f);
                    addChild(this.D0);
                } else {
                    spriteNode.stopAction();
                }
                this.D0.setY((getRect().getHeight() / 2.0f) - (18.0f * f7));
                this.D0.setAlpha(1.0f);
                ActionQueue actionQueue = new ActionQueue();
                actionQueue.addAction(new TranslateAction(300.0f, new AccelerateDecelerateInterpolator(), 0.0f, -(30.0f * f7)));
                actionQueue.addAction(new AlphaAction(100.0f, 1.0f, 0.0f));
                this.D0.startAction(actionQueue);
            }
            int i13 = scoreVar.b;
            int i14 = scoreVar.f29523a;
            if (i13 - i14 < 0) {
                scoreVar.b = 0 + i14;
            }
            C();
            if (!this.notesChannels.isEmpty()) {
                float f10 = f7 * 0.68f;
                SpriteNode spriteNode3 = this.C0;
                String[] strArr = H0;
                if (spriteNode3 == null) {
                    SpriteNode spriteNode4 = new SpriteNode(strArr[intensity]);
                    this.C0 = spriteNode4;
                    spriteNode4.setLayoutType(LayoutType.WRAP_CONTENT);
                    this.C0.updateNode(this);
                    this.C0.setX(getRect().getWidth() / 2.0f);
                    this.C0.setY(getRect().getHeight() / 2.0f);
                    addChild(this.C0);
                } else {
                    spriteNode3.stopAction();
                    this.C0.setImageName(strArr[intensity]);
                }
                this.C0.setScale(0.6f * f10);
                this.C0.setAlpha(1.0f);
                ActionQueue actionQueue2 = new ActionQueue();
                actionQueue2.addAction(new ScaleAction(250.0f, f10, f10));
                actionQueue2.addAction(new AlphaAction(200.0f, 1.0f, 0.0f));
                this.C0.startAction(actionQueue2);
            }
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

    @Override // com.gamestar.perfectpiano.learn.h, com.gamestar.perfectpiano.learn.w.a
    public final void spawnParticleEffect(int effectType, float x, int mode, int intensity) {
        super.spawnParticleEffect(effectType, x, mode, intensity);
        if (intensity == 0) {
            return;
        }
        if (intensity == 1) {
            this.Z += K0[effectType - 1];
            this.f28225u0 = true;
            this.f28226v0.setText("00:0" + this.Z);
            this.f28226v0.setVisibility(View.VISIBLE);
            this.f28227w0.setVisibility(View.VISIBLE);
            this.f28228x0.setVisibility(View.VISIBLE);
            this.handler.postDelayed(this.G0, 1000L);
            if (this.f28229y0 == null) {
                ObjectAnimator ofFloat = ObjectAnimator.ofFloat(this.f28228x0, "rotation", -15.0f, 15.0f);
                ofFloat.setDuration(300L);
                ofFloat.setRepeatMode(ValueAnimator.REVERSE);
                ofFloat.setRepeatCount(100);
                this.f28229y0 = ofFloat;
            }
            if (!this.f28229y0.isRunning()) {
                this.f28229y0.start();
                return;
            }
            return;
        }
        if (intensity == 2) {
            int i13 = effectType - 1;
            float f10 = this.V * 0.68f;
            SpriteNode spriteNode = this.E0;
            String[] strArr = I0;
            if (spriteNode == null) {
                SpriteNode spriteNode2 = new SpriteNode(strArr[i13]);
                this.E0 = spriteNode2;
                spriteNode2.setLayoutType(LayoutType.WRAP_CONTENT);
                this.E0.updateNode(this);
                this.E0.setY(getRect().getHeight() / 2.0f);
                addChild(this.E0);
            } else {
                spriteNode.stopAction();
                this.E0.setImageName(strArr[i13]);
            }
            this.E0.setX(x);
            this.E0.setScale(0.2f * f10);
            this.E0.setAlpha(1.0f);
            this.E0.setHidden(false);
            ActionQueue actionQueue = new ActionQueue();
            float f11 = 1.1f * f10;
            actionQueue.addAction(new ScaleAction(350.0f, f11, f11));
            actionQueue.addAction(new ScaleAction(150.0f, f10, f10));
            actionQueue.addAction(new AlphaAction(300.0f, 1.0f, 0.0f));
            this.E0.startAction(actionQueue);
            actionQueue.setActionListener(this.F0);
            this.T.b += L0[i13];
            C();
        }
    }

    @Override // com.gamestar.perfectpiano.learn.h, com.gamestar.perfectpiano.learn.f
    public final void release() {
        super.release();
        Handler handler = this.handler;
        if (handler != null) {
            handler.removeCallbacks(this.G0);
        }
        ObjectAnimator objectAnimator = this.f28229y0;
        if (objectAnimator != null) {
            objectAnimator.cancel();
        }
        this.Z = 0;
    }

    @Override
    public int getNoteVelocity(NoteEvent noteEvent) {
        int i10;
        int i11 = 0;
        if (noteEvent.getType() == 9 && ((i10 = noteEvent._diffHand) == 0 || i10 == 3)) {
            int i12 = this.W;
            int i13 = this.X;
            if (i12 == i13) {
                this.X = i13 + 220;
                i11 = 1;
            } else {
                int i14 = this.Y;
                if (i12 == i14) {
                    this.Y = i14 + 180;
                    i11 = 2;
                }
            }
            this.W = i12 + 1;
        }
        return i11;
    }

    @Override // com.gamestar.perfectpiano.learn.h
    public final DropProgressBar createProgressBar() {
        return new DropProgressBar(this.context);
    }

    @Override // com.gamestar.perfectpiano.learn.h
    public final boolean shouldEnableSurfaceRendering() {
        return false;
    }

    @Override // com.gamestar.perfectpiano.learn.h
    public final boolean shouldAutoScrollNotes() {
        return this.f28230z0;
    }

    @Override // com.gamestar.perfectpiano.learn.h
    public final void setupSceneDefaults() {
    }

    /* compiled from: MatchDropArea.java */
    /* loaded from: classes.dex */
    public class a implements ActionListener {
        @Override // com.gamestar.opengl.action.ActionListener
        public void onActionEnd(Node node) {
            node.setHidden(true);
        }

        @Override // com.gamestar.opengl.action.ActionListener
        public void onActionStart(Node node) {
        }
    }
}
