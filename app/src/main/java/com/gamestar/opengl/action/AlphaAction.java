package com.gamestar.opengl.action;

import android.view.animation.Interpolator;
import com.gamestar.opengl.components.Node;

/* loaded from: classes.dex */
public class AlphaAction extends Action {
    private float mDurAlpha;
    private final float mEndAlpha;
    private final float mStartAlpha;

    public AlphaAction(float f7, float f10) {
        this.mStartAlpha = f7;
        this.mEndAlpha = f10;
    }

    @Override // com.gamestar.opengl.action.Action, com.gamestar.opengl.action.IAction
    public void onStartAction(Node node) {
        super.onStartAction(node);
        this.mDurAlpha = this.mEndAlpha - this.mStartAlpha;
    }

    @Override // com.gamestar.opengl.action.Action
    public void onUpdate(Node node, float f7) {
        node.setAlpha((this.mDurAlpha * f7) + this.mStartAlpha);
    }

    public AlphaAction(float f7, float f10, float f11) {
        super(f7);
        this.mStartAlpha = f10;
        this.mEndAlpha = f11;
    }

    public AlphaAction(float f7, Interpolator interpolator, float f10, float f11) {
        super(f7, interpolator);
        this.mStartAlpha = f10;
        this.mEndAlpha = f11;
    }
}
