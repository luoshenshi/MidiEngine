package com.gamestar.opengl;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.opengl.GLU;
import android.view.MotionEvent;
import com.gamestar.opengl.components.SpriteImageCache;
import com.gamestar.opengl.components.SurfaceProxy;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/* loaded from: classes.dex */
public class GameSurfaceView extends GLSurfaceView {
    SurfaceProxy mSurfaceProxy;

    /* loaded from: classes.dex */
    public final class GLRenderer implements Renderer {
        public GLRenderer() {
        }

        @Override // android.opengl.GLSurfaceView.Renderer
        public void onDrawFrame(GL10 gl10) {
            gl10.glClear(16640);
            gl10.glMatrixMode(5888);
            gl10.glLoadIdentity();
            SurfaceProxy surfaceProxy = GameSurfaceView.this.mSurfaceProxy;
            if (surfaceProxy != null) {
                surfaceProxy.onDrawFrame(gl10);
            }
        }

        @Override // android.opengl.GLSurfaceView.Renderer
        public void onSurfaceChanged(GL10 gl10, int i10, int i11) {
            gl10.glViewport(0, 0, i10, i11);
            gl10.glMatrixMode(5889);
            gl10.glLoadIdentity();
            float f7 = i10;
            float f10 = i11;
            GLU.gluOrtho2D(gl10, 0.0f, f7, f10, 0.0f);
            SurfaceProxy surfaceProxy = GameSurfaceView.this.mSurfaceProxy;
            if (surfaceProxy != null) {
                surfaceProxy.onSurfaceChanged(f7, f10);
            }
        }

        @Override // android.opengl.GLSurfaceView.Renderer
        public void onSurfaceCreated(GL10 gl10, EGLConfig eGLConfig) {
            gl10.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
            gl10.glHint(3152, 4354);
            gl10.glDisable(2929);
            gl10.glEnable(3042);
            gl10.glBlendFunc(1, 771);
            gl10.glDisable(2896);
            SurfaceProxy surfaceProxy = GameSurfaceView.this.mSurfaceProxy;
            if (surfaceProxy != null) {
                surfaceProxy.onSurfaceCreate(gl10);
            }
        }
    }

    public GameSurfaceView(Context context) {
        super(context);
        setRenderer(new GLRenderer());
        setClickable(true);
    }

    public void destroy() {
        SurfaceProxy surfaceProxy = this.mSurfaceProxy;
        if (surfaceProxy != null) {
            surfaceProxy.destroy();
            this.mSurfaceProxy = null;
        }
        SpriteImageCache.destroy();
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        SurfaceProxy surfaceProxy = this.mSurfaceProxy;
        if (surfaceProxy != null) {
            surfaceProxy.onTouch(motionEvent);
            return true;
        }
        return true;
    }

    public void setProxy(SurfaceProxy surfaceProxy) {
        this.mSurfaceProxy = surfaceProxy;
    }
}
