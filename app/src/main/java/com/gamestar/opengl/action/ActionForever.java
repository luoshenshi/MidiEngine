package com.gamestar.opengl.action;

import android.view.animation.Interpolator;
import com.gamestar.opengl.components.Node;

/* loaded from: classes.dex */
public class ActionForever implements IAction {
    private Action mAction;
    private float mDuration;
    private Interpolator mInterpolator;
    private boolean mIsFinished = false;
    private float mFactor = 0.0f;
    private boolean mThresholdFlag = false;

    public ActionForever(Action action) {
        this.mAction = action;
    }

    @Override // com.gamestar.opengl.action.IAction
    public boolean isFinished() {
        return this.mIsFinished;
    }

    @Override // com.gamestar.opengl.action.IAction
    public void onEndAction(Node node) {
        this.mIsFinished = true;
        this.mAction.onEndAction(node);
        this.mAction = null;
    }

    @Override // com.gamestar.opengl.action.IAction
    public void onStartAction(Node node) {
        this.mIsFinished = false;
        this.mInterpolator = this.mAction.getInterpolator();
        this.mDuration = this.mAction.getDuration();
        this.mThresholdFlag = false;
        this.mAction.onStartAction(node);
    }

    @Override // com.gamestar.opengl.action.IAction
    public void onUpdateDraw(Node node, float f7) {
        float f10;
        float f11 = this.mDuration / f7;
        if (f11 > 0.0f) {
            f10 = 1.0f / f11;
        } else {
            f10 = 0.0f;
        }
        float f12 = this.mFactor;
        if (f12 == 1.0f) {
            this.mThresholdFlag = true;
        } else if (f12 == 0.0f) {
            this.mThresholdFlag = false;
        }
        if (this.mThresholdFlag) {
            float f13 = f12 - f10;
            this.mFactor = f13;
            if (f13 < 0.0f) {
                this.mFactor = 0.0f;
            }
        } else {
            float f14 = f12 + f10;
            this.mFactor = f14;
            if (f14 > 1.0f) {
                this.mFactor = 1.0f;
            }
        }
        Interpolator interpolator = this.mInterpolator;
        if (interpolator != null) {
            this.mAction.onUpdate(node, interpolator.getInterpolation(this.mFactor));
        } else {
            this.mAction.onUpdate(node, this.mFactor);
        }
    }

    @Override // com.gamestar.opengl.action.IAction
    public void setDuration(float f7) {
        this.mAction.setDuration(f7);
    }

    @Override // com.gamestar.opengl.action.IAction
    public void setInterpolator(Interpolator interpolator) {
        this.mAction.setInterpolator(interpolator);
    }

    @Override // com.gamestar.opengl.action.IAction
    public void setActionListener(ActionListener actionListener) {
    }
}
