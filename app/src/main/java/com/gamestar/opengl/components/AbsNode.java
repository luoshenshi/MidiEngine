package com.gamestar.opengl.components;

import com.gamestar.opengl.utils.GLUtils;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

/* loaded from: classes.dex */
public abstract class AbsNode extends Node {
    static final short[] INDICES = {0, 1, 2, 0, 2, 3};
    ShortBuffer mIndices;
    FloatBuffer mVertexs;
    float[] mVertexsArray;

    public AbsNode() {
        init();
    }

    private void init() {
        this.mVertexsArray = new float[12];
        this.mIndices = GLUtils.arrayToBuffer(INDICES);
    }

    private void setVertexs(float f7, float f10, float f11, float f12) {
        float[] fArr = this.mVertexsArray;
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
        ShortBuffer shortBuffer = this.mIndices;
        if (shortBuffer != null) {
            shortBuffer.clear();
            this.mIndices = null;
        }
    }

    @Override // com.gamestar.opengl.components.Node
    public void onSurfaceChanged(float f7, float f10, float f11, float f12) {
        super.onSurfaceChanged(f7, f10, f11, f12);
        setVertexs(this.mOriginRect.getLeft(), this.mOriginRect.getTop(), this.mOriginRect.getWidth(), this.mOriginRect.getHeight());
    }

    public AbsNode(float f7, float f10, float f11, float f12) {
        super(f7, f10, f11, f12);
        init();
    }
}
