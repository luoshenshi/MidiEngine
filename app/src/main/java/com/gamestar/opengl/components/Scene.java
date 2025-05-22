package com.gamestar.opengl.components;

import android.content.res.Resources;
import android.view.MotionEvent;
import javax.microedition.khronos.opengles.GL10;

/* loaded from: classes.dex */
public class Scene extends RectNode {
    public Scene() {
        super(0.0f, 0.0f, 1.0f, 1.0f);
        setAnchorPoint(0.0f, 0.0f);
        setColor(-16777216);
    }

    @Override // com.gamestar.opengl.components.RectNode, com.gamestar.opengl.components.Node
    public void onDrawFrame(GL10 gl10, Resources resources, float f7) {
        super.onDrawFrame(gl10, resources, f7);
        updateScene(f7);
    }

    @Override // com.gamestar.opengl.components.AbsNode, com.gamestar.opengl.components.Node
    public void onSurfaceChanged(float f7, float f10, float f11, float f12) {
        super.onSurfaceChanged(f7, f10, f11, f12);
        onViewChanged(f11, f12);
    }

    @Override // com.gamestar.opengl.components.Node
    public void onSurfaceCreate(GL10 gl10, Resources resources) {
        super.onSurfaceCreate(gl10, resources);
        onViewCreated();
    }

    public void onViewCreated() {
    }

    public void onTouch(MotionEvent motionEvent) {
    }

    public void updateScene(float f7) {
    }

    public void onViewChanged(float f7, float f10) {
    }
}
