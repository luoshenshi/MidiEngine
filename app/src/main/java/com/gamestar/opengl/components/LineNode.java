package com.gamestar.opengl.components;

import android.content.res.Resources;
import com.gamestar.opengl.utils.GLUtils;
import java.nio.FloatBuffer;
import javax.microedition.khronos.opengles.GL10;

/* loaded from: classes.dex */
public class LineNode extends Node {
    private float[] mColors;
    private FloatBuffer mVertexs;
    private float[] mVertexsArray;

    public LineNode(float f7, float f10, float f11, float f12) {
        super(f7, f10, f11 - f7, f12 - f10);
        init();
    }

    private void init() {
        setAnchorPoint(0.0f, 0.0f);
        this.mColors = new float[4];
        this.mVertexsArray = new float[6];
    }

    private void setVertexs(float f7, float f10, float f11, float f12) {
        float[] fArr = this.mVertexsArray;
        fArr[0] = f7;
        fArr[1] = f10;
        fArr[2] = 0.0f;
        fArr[3] = f7 + f11;
        fArr[4] = f10 + f12;
        fArr[5] = 0.0f;
        FloatBuffer floatBuffer = this.mVertexs;
        if (floatBuffer != null) {
            GLUtils.updateBuffer(floatBuffer, fArr);
        } else {
            this.mVertexs = GLUtils.arrayToBuffer(fArr);
        }
    }

    @Override // com.gamestar.opengl.components.Node
    public void destroy() {
        super.destroy();
        this.mVertexsArray = null;
        FloatBuffer floatBuffer = this.mVertexs;
        if (floatBuffer != null) {
            floatBuffer.clear();
            this.mVertexs = null;
        }
        this.mColors = null;
    }

    @Override // com.gamestar.opengl.components.Node
    public void onDrawFrame(GL10 gl10, Resources resources, float f7) {
        float[] fArr = this.mColors;
        if (this.mHidden || fArr == null || this.mVertexs == null) {
            return;
        }
        gl10.glPushMatrix();
        gl10.glTranslatef(this.mTranslateX, this.mTranslateY, 0.0f);
        gl10.glScalef(this.mScaleX, this.mScaleY, 0.0f);
        gl10.glTranslatef(this.mOriginRect.getX() * ((1.0f / this.mScaleX) - 1.0f), this.mOriginRect.getY() * ((1.0f / this.mScaleY) - 1.0f), 0.0f);
        gl10.glEnableClientState(32884);
        gl10.glVertexPointer(3, 5126, 0, this.mVertexs);
        gl10.glColor4f(fArr[0], fArr[1], fArr[2], fArr[3]);
        gl10.glDrawArrays(1, 0, 2);
        gl10.glPopMatrix();
        gl10.glDisableClientState(32884);
        super.onDrawFrame(gl10, resources, f7);
    }

    @Override // com.gamestar.opengl.components.Node
    public void onSurfaceChanged(float f7, float f10, float f11, float f12) {
        super.onSurfaceChanged(f7, f10, f11, f12);
        setVertexs(this.mOriginRect.getLeft(), this.mOriginRect.getTop(), this.mOriginRect.getWidth(), this.mOriginRect.getHeight());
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
        fArr[0] = ((i10 >>> 16) & 255) / 255.0f;
        fArr[1] = ((i10 >>> 8) & 255) / 255.0f;
        fArr[2] = (i10 & 255) / 255.0f;
        int i11 = (i10 >>> 24) & 255;
        if (i11 > 0) {
            f7 = i11 / 255.0f;
        } else {
            f7 = this.mAlpha;
        }
        fArr[3] = f7;
    }
}
