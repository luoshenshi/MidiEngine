package com.gamestar.opengl.components;

import android.content.res.Resources;
import javax.microedition.khronos.opengles.GL10;

/* loaded from: classes.dex */
public class RectNode extends AbsNode {
    static final int COLOR_FILTER = 255;
    private float[] mColors;

    public RectNode() {
        init();
    }

    private void init() {
        this.mColors = new float[4];
    }

    @Override // com.gamestar.opengl.components.AbsNode, com.gamestar.opengl.components.Node
    public void destroy() {
        super.destroy();
        this.mColors = null;
    }

    @Override // com.gamestar.opengl.components.Node
    public void onDrawFrame(GL10 gl10, Resources resources, float f7) {
        float[] fArr = this.mColors;
        if (this.mHidden || fArr == null || this.mVertexs == null || this.mIndices == null) {
            return;
        }
        gl10.glPushMatrix();
        gl10.glTranslatef(this.mTranslateX, this.mTranslateY, 0.0f);
        gl10.glScalef(this.mScaleX, this.mScaleY, 0.0f);
        gl10.glTranslatef(this.mOriginRect.getX() * ((1.0f / this.mScaleX) - 1.0f), this.mOriginRect.getY() * ((1.0f / this.mScaleY) - 1.0f), 0.0f);
        gl10.glEnableClientState(32884);
        gl10.glColor4f(fArr[0], fArr[1], fArr[2], fArr[3]);
        gl10.glVertexPointer(3, 5126, 0, this.mVertexs);
        gl10.glDrawElements(4, AbsNode.INDICES.length, 5123, this.mIndices);
        gl10.glPopMatrix();
        gl10.glDisableClientState(32884);
        super.onDrawFrame(gl10, resources, f7);
    }

    @Override // com.gamestar.opengl.components.Node
    public void setAlpha(float f7) {
        super.setAlpha(f7);
        if (this.mColors != null) {
            this.mColors[3] = this.mAlpha;
        }
    }

    public void setColor(int i10) {
        float f7;
        float[] fArr = this.mColors;
        if (fArr == null) {
            return;
        }
        fArr[0] = ((i10 >>> 16) & COLOR_FILTER) / 255.0f;
        fArr[1] = ((i10 >>> 8) & COLOR_FILTER) / 255.0f;
        fArr[2] = (i10 & COLOR_FILTER) / 255.0f;
        int i11 = (i10 >>> 24) & COLOR_FILTER;
        if (i11 > 0) {
            f7 = i11 / 255.0f;
        } else {
            f7 = this.mAlpha;
        }
        fArr[3] = f7;
    }

    public RectNode(float f7, float f10, float f11, float f12) {
        super(f7, f10, f11, f12);
        init();
    }
}
