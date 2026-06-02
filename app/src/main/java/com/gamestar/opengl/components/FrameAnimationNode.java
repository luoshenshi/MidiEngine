package com.gamestar.opengl.components;

import android.content.res.Resources;
import com.gamestar.opengl.GLRect;
import com.gamestar.opengl.components.Node;
import com.gamestar.opengl.utils.GLUtils;
import java.nio.FloatBuffer;
import javax.microedition.khronos.opengles.GL10;

/* loaded from: classes.dex */
public class FrameAnimationNode extends AbsNode {
    private int mFrameCount;
    private int mFrameIndex;
    private int[] mImageIds;
    private int mInterval;
    private FloatBuffer mTextureCoords;
    private int[] mTextureIds;

    public FrameAnimationNode(int[] iArr) {
        this.mImageIds = iArr;
        this.mInterval = 10;
        this.mFrameCount = 0;
    }

    private void initTextures(GL10 gl10, Resources resources) {
        this.mTextureCoords = GLUtils.arrayToBuffer(SpriteNode.TEXTURE_COORDS);
        if (this.mLayoutType == LayoutType.WRAP_CONTENT) {
            GLRect rect = GLUtils.getRect(resources, this.mImageIds[0]);
            if (this.mOriginRect.getWidth() == 0.0f) {
                setOriginWidth(rect.getWidth());
            }
            if (this.mOriginRect.getHeight() == 0.0f) {
                setOriginHeight(rect.getHeight());
            }
        }
        int length = this.mImageIds.length;
        this.mTextureIds = new int[length];
        for (int i10 = 0; i10 < length; i10++) {
            this.mTextureIds[i10] = SpriteImageCache.getTextureId(gl10, resources, this.mImageIds[i10]);
        }
        Node node = this.mParentNode;
        if (node != null) {
            GLRect originRect = node.getOriginRect();
            onSurfaceChanged(originRect.getX(), originRect.getY(), originRect.getWidth(), originRect.getHeight());
        }
    }

    @Override // com.gamestar.opengl.components.AbsNode, com.gamestar.opengl.components.Node
    public void destroy() {
        super.destroy();
        FloatBuffer floatBuffer = this.mTextureCoords;
        if (floatBuffer != null) {
            floatBuffer.clear();
            this.mTextureCoords = null;
        }
        this.mImageIds = null;
        this.mTextureIds = null;
    }

    @Override // com.gamestar.opengl.components.Node
    public final void onDrawFrame(GL10 gl10, Resources resources, float f7) {
        if (this.mTextureCoords == null) {
            initTextures(gl10, resources);
        }
        if (this.mHidden || this.mTextureIds == null || this.mVertexs == null || this.mIndices == null) {
            return;
        }
        if (this.mFrameCount > 1000) {
            this.mFrameCount = 0;
        }
        gl10.glPushMatrix();
        gl10.glTranslatef(this.mTranslateX, this.mTranslateY, 0.0f);
        gl10.glScalef(this.mScaleX, this.mScaleY, 0.0f);
        gl10.glTranslatef(this.mOriginRect.getX() * ((1.0f / this.mScaleX) - 1.0f), this.mOriginRect.getY() * ((1.0f / this.mScaleY) - 1.0f), 0.0f);
        gl10.glEnable(3553);
        gl10.glEnableClientState(32884);
        gl10.glEnableClientState(32888);
        gl10.glVertexPointer(3, 5126, 0, this.mVertexs);
        gl10.glTexCoordPointer(2, 5126, 0, this.mTextureCoords);
        gl10.glBindTexture(3553, this.mTextureIds[this.mFrameIndex]);
        float f10 = this.mAlpha;
        gl10.glColor4f(f10, f10, f10, f10);
        gl10.glDrawElements(4, AbsNode.INDICES.length, 5123, this.mIndices);
        gl10.glDisableClientState(32888);
        gl10.glDisable(3553);
        gl10.glPopMatrix();
        gl10.glDisableClientState(32884);
        int i10 = this.mFrameCount + 1;
        this.mFrameCount = i10;
        if (i10 % this.mInterval == 0) {
            int i11 = this.mFrameIndex + 1;
            this.mFrameIndex = i11;
            if (i11 == this.mImageIds.length) {
                this.mFrameIndex = 0;
            }
        }
        super.onDrawFrame(gl10, resources, f7);
    }

    @Override // com.gamestar.opengl.components.Node
    public void onSurfaceCreate(GL10 gl10, Resources resources) {
        super.onSurfaceCreate(gl10, resources);
        initTextures(gl10, resources);
        this.mFrameIndex = 0;
    }

    public void setImageResourceIds(int[] iArr) {
        this.mImageIds = iArr;
    }

    public void setIntervalTime(int i10) {
        int i11 = i10 / 17;
        if (i11 > 0) {
            this.mInterval = i11;
            return;
        }
        throw new RuntimeException("间隔时间不能小于帧率");
    }

    public FrameAnimationNode(float f7, float f10, float f11, float f12) {
        super(f7, f10, f11, f12);
        this.mImageIds = null;
        this.mInterval = 10;
        this.mFrameCount = 0;
    }
}
