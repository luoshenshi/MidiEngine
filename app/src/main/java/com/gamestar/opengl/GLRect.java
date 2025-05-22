package com.gamestar.opengl;

/* loaded from: classes.dex */
public class GLRect {
    private GLPoint mAnchorPoint;
    public GLPoint mOrigin;
    public GLSize mSize;

    public GLRect() {
        this.mOrigin = new GLPoint();
        this.mSize = new GLSize();
        this.mAnchorPoint = new GLPoint();
    }

    public boolean contains(float f7, float f10) {
        float left = getLeft();
        float top = getTop();
        GLSize gLSize = this.mSize;
        float f11 = gLSize.width + left;
        float f12 = gLSize.height + top;
        if (left < f11 && top < f12 && f7 >= left && f7 < f11 && f10 >= top && f10 < f12) {
            return true;
        }
        return false;
    }

    public GLPoint getAnchorPoint() {
        return this.mAnchorPoint;
    }

    public float getAnchorPointX() {
        return this.mAnchorPoint.f9934x;
    }

    public float getAnchorPointY() {
        return this.mAnchorPoint.f9935y;
    }

    public float getHeight() {
        return this.mSize.height;
    }

    public float getLeft() {
        return this.mOrigin.f9934x - (this.mAnchorPoint.f9934x * this.mSize.width);
    }

    public GLPoint getOrigin() {
        return this.mOrigin;
    }

    public GLSize getSize() {
        return this.mSize;
    }

    public float getTop() {
        return this.mOrigin.f9935y - (this.mAnchorPoint.f9935y * this.mSize.height);
    }

    public float getWidth() {
        return this.mSize.width;
    }

    public float getX() {
        return this.mOrigin.f9934x;
    }

    public float getY() {
        return this.mOrigin.f9935y;
    }

    public void setAnchorPoint(GLPoint gLPoint) {
        this.mAnchorPoint.setPoint(gLPoint.f9934x, gLPoint.f9935y);
    }

    public void setHeight(float f7) {
        this.mSize.height = f7;
    }

    public void setOrigin(float f7, float f10) {
        this.mOrigin.setPoint(f7, f10);
    }

    public void setRect(float f7, float f10, float f11, float f12) {
        this.mOrigin.setPoint(f7, f10);
        this.mSize.setSize(f11, f12);
    }

    public void setSize(GLSize gLSize) {
        this.mSize.setSize(gLSize.width, gLSize.height);
    }

    public void setWidth(float f7) {
        this.mSize.width = f7;
    }

    public void setX(float f7) {
        this.mOrigin.f9934x = f7;
    }

    public void setY(float f7) {
        this.mOrigin.f9935y = f7;
    }

    public void setAnchorPoint(float f7, float f10) {
        this.mAnchorPoint.setPoint(f7, f10);
    }

    public void setOrigin(GLPoint gLPoint) {
        this.mOrigin.setPoint(gLPoint.f9934x, gLPoint.f9935y);
    }

    public void setSize(float f7, float f10) {
        this.mSize.setSize(f7, f10);
    }

    public GLRect(float f7, float f10) {
        this.mOrigin = new GLPoint();
        this.mSize = new GLSize();
        this.mAnchorPoint = new GLPoint(f7, f10);
    }

    public GLRect(float f7, float f10, float f11, float f12) {
        this.mOrigin = new GLPoint(f7, f10);
        this.mSize = new GLSize(f11, f12);
        this.mAnchorPoint = new GLPoint();
    }
}
