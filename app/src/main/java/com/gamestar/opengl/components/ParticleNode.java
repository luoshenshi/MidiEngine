package com.gamestar.opengl.components;

import android.content.res.Resources;
import android.view.animation.Interpolator;
import javax.microedition.khronos.opengles.GL10;

/* loaded from: classes.dex */
public abstract class ParticleNode extends Node {
    protected double angleRange;
    protected float duration;
    protected float endAlpha;
    protected float endAlphaVar;
    protected float endScale;
    protected float endScaleVar;
    protected boolean hasStarted;
    protected int imageId;
    protected String imageName;
    protected boolean isAutoRemove;
    private float mFactor;
    private Interpolator mInterpolator;
    protected int maxParticleCount;
    protected int particleCount;
    protected float startAlpha;
    protected float startAlphaVar;
    protected float startRangeX;
    protected float startRangeY;
    protected float startScale;
    protected float startScaleVar;

    public ParticleNode() {
        this.hasStarted = false;
        this.isAutoRemove = true;
        init();
    }

    private void init() {
        this.maxParticleCount = -1;
        this.particleCount = 0;
        this.duration = 0.0f;
        this.mFactor = 0.0f;
        this.hasStarted = false;
        this.isAutoRemove = true;
    }

    public double getAngleRange() {
        return this.angleRange;
    }

    public float getDuration() {
        return this.duration;
    }

    public float getEndAlpha() {
        return this.endAlpha;
    }

    public float getEndAlphaVar() {
        return this.endAlphaVar;
    }

    public float getEndScale() {
        return this.endScale;
    }

    public float getEndScaleVar() {
        return this.endScaleVar;
    }

    public int getImageId() {
        return this.imageId;
    }

    public int getMaxParticleCount() {
        return this.maxParticleCount;
    }

    public int getParticleCount() {
        return this.particleCount;
    }

    public float getStartAlpha() {
        return this.startAlpha;
    }

    public float getStartAlphaVar() {
        return this.startAlphaVar;
    }

    public float getStartRangeX() {
        return this.startRangeX;
    }

    public float getStartRangeY() {
        return this.startRangeY;
    }

    public float getStartScale() {
        return this.startScale;
    }

    public float getStartScaleVar() {
        return this.startScaleVar;
    }

    public boolean isAutoRemove() {
        return this.isAutoRemove;
    }

    @Override // com.gamestar.opengl.components.Node
    public final void onDrawFrame(GL10 gl10, Resources resources, float f7) {
        if (this.mHidden) {
            return;
        }
        super.onDrawFrame(gl10, resources, f7);
        float f10 = this.duration / f7;
        float f11 = 0.0f;
        if (f10 > 0.0f) {
            f11 = 1.0f / f10;
        }
        float f12 = this.mFactor + f11;
        this.mFactor = f12;
        if (f12 >= 1.0f) {
            this.mFactor = 1.0f;
        }
        Interpolator interpolator = this.mInterpolator;
        if (interpolator != null) {
            onUpdate(interpolator.getInterpolation(this.mFactor));
        } else {
            onUpdate(this.mFactor);
        }
        if (this.mFactor == 1.0f) {
            this.mHidden = true;
            onFinshed();
        }
    }

    public abstract void onFinshed();

    public abstract void onUpdate(float f7);

    public double randomDouble(double d3) {
        return Math.random() * d3 * randomT();
    }

    public double randomDoubleAbs(double d3) {
        return Math.random() * d3;
    }

    public float randomFloat(float f7) {
        return (float) randomDouble(f7);
    }

    public float randomFloatAbs(float f7) {
        return (float) randomDoubleAbs(f7);
    }

    public int randomIntAbs(int i10) {
        return (int) (Math.random() * i10);
    }

    public int randomT() {
        if (randomIntAbs(2) == 0) {
            return -1;
        }
        return 1;
    }

    public void restart() {
        this.mHidden = false;
        this.mFactor = 0.0f;
    }

    public void setAngleRange(double d3) {
        this.angleRange = d3;
    }

    public void setAutoRemove(boolean z10) {
        this.isAutoRemove = z10;
    }

    public void setDuration(float f7) {
        this.duration = f7;
    }

    public void setEndAlpha(float f7) {
        this.endAlpha = f7;
    }

    public void setEndAlphaVar(float f7) {
        this.endAlphaVar = f7;
    }

    public void setEndScale(float f7) {
        this.endScale = f7;
    }

    public void setEndScaleVar(float f7) {
        this.endScaleVar = f7;
    }

    public void setImageId(int i10) {
        this.imageId = i10;
    }

    public void setImageName(String str) {
        this.imageName = str;
    }

    public void setInterpolator(Interpolator interpolator) {
        this.mInterpolator = interpolator;
    }

    public void setMaxParticleCount(int i10) {
        this.maxParticleCount = i10;
    }

    public void setParticleCount(int i10) {
        this.particleCount = i10;
    }

    public void setStartAlpha(float f7) {
        this.startAlpha = f7;
    }

    public void setStartAlphaVar(float f7) {
        this.startAlphaVar = f7;
    }

    public void setStartRangeX(float f7) {
        this.startRangeX = f7;
    }

    public void setStartRangeY(float f7) {
        this.startRangeY = f7;
    }

    public void setStartScale(float f7) {
        this.startScale = f7;
    }

    public void setStartScaleVar(float f7) {
        this.startScaleVar = f7;
    }

    public void start() {
        if (this.maxParticleCount == -1) {
            this.maxParticleCount = this.particleCount;
        }
        this.hasStarted = true;
        this.mHidden = false;
        this.mFactor = 0.0f;
    }

    public ParticleNode(float f7, float f10, float f11, float f12) {
        super(f7, f10, f11, f12);
        this.hasStarted = false;
        this.isAutoRemove = true;
        init();
    }
}
