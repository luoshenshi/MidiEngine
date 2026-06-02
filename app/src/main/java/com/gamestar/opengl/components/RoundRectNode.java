package com.gamestar.opengl.components;

import android.content.res.Resources;
import com.gamestar.opengl.utils.GLUtils;
import java.lang.reflect.Array;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import javax.microedition.khronos.opengles.GL10;

/* loaded from: classes.dex */
public class RoundRectNode extends Node {
    private static final int POINTS_COUNT = 12;
    private static final int TRIANGLE_COUNT = 10;
    private FloatBuffer mBottomLeftVertexs;
    private FloatBuffer mBottomRightVertexs;
    private FloatBuffer mCenterVertexs;
    private float[] mColors;
    private ShortBuffer mIndices;
    private FloatBuffer mLeftVertexs;
    private float mRadius;
    private float[] mRectVertexs;
    private FloatBuffer mRightVertexs;
    private float[][] mRoundArray;
    private float[] mRoundVertexs;
    private FloatBuffer mTopLeftVertexs;
    private FloatBuffer mTopRightVertexs;
    private static final short[] INDICES = {0, 1, 2, 0, 2, 3};
    private static final short[] ROUND_INDICES = {0, 1, 2, 0, 2, 3};

    public RoundRectNode(float f7) {
        init(f7);
    }

    private void calculateRoundVertexs() {
        double d3 = 0.0d;
        for (int i10 = 0; i10 < 10; i10++) {
            this.mRoundArray[i10][0] = (float) (Math.sin(d3) * this.mRadius);
            this.mRoundArray[i10][1] = (float) (Math.cos(d3) * this.mRadius);
            d3 += 0.15707963267948966d;
        }
    }

    private void init(float f7) {
        this.mRadius = f7;
        this.mColors = new float[4];
        this.mRectVertexs = new float[12];
        this.mRoundArray = (float[][]) Array.newInstance(Float.TYPE, 10, 2);
        this.mRoundVertexs = new float[36];
        calculateRoundVertexs();
        this.mIndices = GLUtils.arrayToBuffer(INDICES);
    }

    private void initRectVertexs(float f7, float f10, float f11, float f12) {
        float[] fArr = this.mRectVertexs;
        fArr[0] = f7;
        fArr[1] = f10;
        fArr[2] = 0.0f;
        fArr[3] = f7;
        float f13 = f12 + f10;
        fArr[4] = f13;
        fArr[5] = 0.0f;
        float f14 = f7 + f11;
        fArr[6] = f14;
        fArr[7] = f13;
        fArr[8] = 0.0f;
        fArr[9] = f14;
        fArr[10] = f10;
        fArr[11] = 0.0f;
    }

    private void setRectVertexs(float f7, float f10, float f11, float f12) {
        float f13 = this.mRadius;
        float f14 = 2.0f * f13;
        initRectVertexs(f7 + f13, f10, f11 - f14, f12);
        FloatBuffer floatBuffer = this.mCenterVertexs;
        if (floatBuffer != null) {
            GLUtils.updateBuffer(floatBuffer, this.mRectVertexs);
        } else {
            this.mCenterVertexs = GLUtils.arrayToBuffer(this.mRectVertexs);
        }
        float f15 = f10 + f13;
        float f16 = f12 - f14;
        initRectVertexs(f7, f15, f13, f16);
        FloatBuffer floatBuffer2 = this.mLeftVertexs;
        if (floatBuffer2 != null) {
            GLUtils.updateBuffer(floatBuffer2, this.mRectVertexs);
        } else {
            this.mLeftVertexs = GLUtils.arrayToBuffer(this.mRectVertexs);
        }
        initRectVertexs((f7 + f11) - f13, f15, f13, f16);
        FloatBuffer floatBuffer3 = this.mRightVertexs;
        if (floatBuffer3 != null) {
            GLUtils.updateBuffer(floatBuffer3, this.mRectVertexs);
        } else {
            this.mRightVertexs = GLUtils.arrayToBuffer(this.mRectVertexs);
        }
    }

    private void setRoundVertexs(float f7, float f10, float f11, float f12) {
        int i10;
        float f13 = this.mRadius;
        float f14 = f7 + f13;
        float f15 = f11 - f13;
        float f16 = f10 + f13;
        float f17 = f12 - f13;
        float[] fArr = this.mRoundVertexs;
        int length = fArr.length;
        fArr[0] = f14;
        fArr[1] = f16;
        float f18 = 0.0f;
        fArr[2] = 0.0f;
        int i11 = 0;
        while (true) {
            if (i11 >= 10) {
                break;
            }
            int i12 = i11 + 1;
            int i13 = i12 * 3;
            float[] fArr2 = this.mRoundVertexs;
            float[] fArr3 = this.mRoundArray[i11];
            fArr2[i13] = f14 - fArr3[0];
            fArr2[i13 + 1] = f16 - fArr3[1];
            fArr2[i13 + 2] = 0.0f;
            i11 = i12;
        }
        float[] fArr4 = this.mRoundVertexs;
        int i14 = length - 3;
        fArr4[i14] = f7;
        int i15 = length - 2;
        fArr4[i15] = f16;
        int i16 = length - 1;
        fArr4[i16] = 0.0f;
        FloatBuffer floatBuffer = this.mTopLeftVertexs;
        if (floatBuffer == null) {
            this.mTopLeftVertexs = GLUtils.arrayToBuffer(fArr4);
        } else {
            GLUtils.updateBuffer(floatBuffer, fArr4);
        }
        float[] fArr5 = this.mRoundVertexs;
        fArr5[0] = f15;
        fArr5[1] = f16;
        fArr5[2] = 0.0f;
        int i17 = 0;
        for (i10 = 10; i17 < i10; i10 = 10) {
            int i18 = i17 + 1;
            int i19 = i18 * 3;
            float[] fArr6 = this.mRoundVertexs;
            float[] fArr7 = this.mRoundArray[i17];
            fArr6[i19] = fArr7[0] + f15;
            fArr6[i19 + 1] = f16 - fArr7[1];
            fArr6[i19 + 2] = 0.0f;
            f18 = 0.0f;
            i17 = i18;
        }
        float f19 = f18;
        float[] fArr8 = this.mRoundVertexs;
        fArr8[i14] = f11;
        fArr8[i15] = f16;
        fArr8[i16] = f19;
        FloatBuffer floatBuffer2 = this.mTopRightVertexs;
        if (floatBuffer2 == null) {
            this.mTopRightVertexs = GLUtils.arrayToBuffer(fArr8);
        } else {
            GLUtils.updateBuffer(floatBuffer2, fArr8);
        }
        float[] fArr9 = this.mRoundVertexs;
        fArr9[0] = f14;
        fArr9[1] = f17;
        fArr9[2] = f19;
        int i20 = 0;
        while (i20 < 10) {
            int i21 = i20 + 1;
            int i22 = i21 * 3;
            float[] fArr10 = this.mRoundVertexs;
            float[] fArr11 = this.mRoundArray[i20];
            fArr10[i22] = f14 - fArr11[0];
            fArr10[i22 + 1] = fArr11[1] + f17;
            fArr10[i22 + 2] = 0.0f;
            i20 = i21;
        }
        float[] fArr12 = this.mRoundVertexs;
        fArr12[i14] = f7;
        fArr12[i15] = f17;
        fArr12[i16] = 0.0f;
        FloatBuffer floatBuffer3 = this.mBottomLeftVertexs;
        if (floatBuffer3 == null) {
            this.mBottomLeftVertexs = GLUtils.arrayToBuffer(fArr12);
        } else {
            GLUtils.updateBuffer(floatBuffer3, fArr12);
        }
        float[] fArr13 = this.mRoundVertexs;
        fArr13[0] = f15;
        fArr13[1] = f17;
        fArr13[2] = 0.0f;
        int i23 = 0;
        while (i23 < 10) {
            int i24 = i23 + 1;
            int i25 = i24 * 3;
            float[] fArr14 = this.mRoundVertexs;
            float[] fArr15 = this.mRoundArray[i23];
            fArr14[i25] = fArr15[0] + f15;
            fArr14[i25 + 1] = fArr15[1] + f17;
            fArr14[i25 + 2] = 0.0f;
            i23 = i24;
        }
        float[] fArr16 = this.mRoundVertexs;
        fArr16[i14] = f11;
        fArr16[i15] = f17;
        fArr16[i16] = 0.0f;
        FloatBuffer floatBuffer4 = this.mBottomRightVertexs;
        if (floatBuffer4 == null) {
            this.mBottomRightVertexs = GLUtils.arrayToBuffer(fArr16);
        } else {
            GLUtils.updateBuffer(floatBuffer4, fArr16);
        }
    }

    private void setVertexs(float f7, float f10, float f11, float f12) {
        setRectVertexs(f7, f10, f11, f12);
        setRoundVertexs(f7, f10, f11 + f7, f12 + f10);
    }

    @Override // com.gamestar.opengl.components.Node
    public void destroy() {
        super.destroy();
        this.mRectVertexs = null;
        this.mRoundArray = null;
        this.mRoundVertexs = null;
        this.mIndices.clear();
        this.mIndices = null;
        this.mColors = null;
        if (this.mCenterVertexs == null) {
            return;
        }
        this.mTopLeftVertexs.clear();
        this.mTopLeftVertexs = null;
        this.mTopRightVertexs.clear();
        this.mTopRightVertexs = null;
        this.mBottomLeftVertexs.clear();
        this.mBottomLeftVertexs = null;
        this.mBottomRightVertexs.clear();
        this.mBottomRightVertexs = null;
        this.mCenterVertexs.clear();
        this.mCenterVertexs = null;
        this.mLeftVertexs.clear();
        this.mLeftVertexs = null;
        this.mRightVertexs.clear();
        this.mRightVertexs = null;
    }

    @Override // com.gamestar.opengl.components.Node
    public void onDrawFrame(GL10 gl10, Resources resources, float f7) {
        float[] fArr = this.mColors;
        if (this.mHidden || fArr == null || this.mCenterVertexs == null || this.mIndices == null) {
            return;
        }
        gl10.glPushMatrix();
        gl10.glTranslatef(this.mTranslateX, this.mTranslateY, 0.0f);
        gl10.glScalef(this.mScaleX, this.mScaleY, 0.0f);
        gl10.glTranslatef(this.mOriginRect.getX() * ((1.0f / this.mScaleX) - 1.0f), this.mOriginRect.getY() * ((1.0f / this.mScaleY) - 1.0f), 0.0f);
        gl10.glEnableClientState(32884);
        gl10.glColor4f(fArr[0], fArr[1], fArr[2], fArr[3]);
        gl10.glVertexPointer(3, 5126, 0, this.mCenterVertexs);
        short[] sArr = INDICES;
        gl10.glDrawElements(4, sArr.length, 5123, this.mIndices);
        if (this.mLeftVertexs != null) {
            gl10.glVertexPointer(3, 5126, 0, this.mLeftVertexs);
            gl10.glDrawElements(4, sArr.length, 5123, this.mIndices);
        }
        if (this.mRightVertexs != null) {
            gl10.glVertexPointer(3, 5126, 0, this.mRightVertexs);
            gl10.glDrawElements(4, sArr.length, 5123, this.mIndices);
        }
        if (this.mTopLeftVertexs != null) {
            gl10.glVertexPointer(3, 5126, 0, this.mTopLeftVertexs);
            gl10.glDrawArrays(6, 0, 12);
        }
        if (this.mTopRightVertexs != null) {
            gl10.glVertexPointer(3, 5126, 0, this.mTopRightVertexs);
            gl10.glDrawArrays(6, 0, 12);
        }
        if (this.mBottomLeftVertexs != null) {
            gl10.glVertexPointer(3, 5126, 0, this.mBottomLeftVertexs);
            gl10.glDrawArrays(6, 0, 12);
        }
        if (this.mBottomRightVertexs != null) {
            gl10.glVertexPointer(3, 5126, 0, this.mBottomRightVertexs);
            gl10.glDrawArrays(6, 0, 12);
        }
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

    public RoundRectNode(float f7, float f10, float f11, float f12, float f13) {
        super(f10, f11, f12, f13);
        init(f7);
    }
}
