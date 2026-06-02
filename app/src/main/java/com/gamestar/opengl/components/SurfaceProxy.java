package com.gamestar.opengl.components;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.BitmapFactory;
import android.view.MotionEvent;
import com.gamestar.opengl.utils.GLUtils;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedList;
import javax.microedition.khronos.opengles.GL10;

/* loaded from: classes.dex */
public final class SurfaceProxy {
    public static final long MSPF = 17;
    private Context mContext;
    private long mLastTime;
    private final Resources mResources;
    private Deque<Scene> mScenes;

    public SurfaceProxy(Context context) {
        Context applicationContext = context.getApplicationContext();
        this.mContext = applicationContext;
        this.mResources = applicationContext.getResources();
        this.mScenes = new LinkedList();
        this.mLastTime = 0L;
    }

    public void destroy() {
        Iterator<Scene> it = this.mScenes.iterator();
        while (it.hasNext()) {
            it.next().destroy();
        }
        this.mScenes.clear();
        this.mScenes = null;
        this.mContext = null;
    }

    public void onDrawFrame(GL10 gl10) {
        float f7;
        long currentTimeMillis = System.currentTimeMillis();
        long j2 = this.mLastTime;
        if (j2 == 0) {
            f7 = 17.0f;
        } else {
            f7 = (float) (currentTimeMillis - j2);
        }
        this.mLastTime = currentTimeMillis;
        Scene peek = this.mScenes.peek();
        if (peek != null) {
            peek.onDrawFrame(gl10, this.mResources, f7);
        }
    }

    public void onSurfaceChanged(float f7, float f10) {
        Iterator<Scene> it = this.mScenes.iterator();
        while (it.hasNext()) {
            it.next().onSurfaceChanged(0.0f, 0.0f, f7, f10);
        }
    }

    public void onSurfaceCreate(GL10 gl10) {
        SpriteImageCache spriteImageCache = SpriteImageCache.getInstance();
        SpriteImageCache.clearTextrueIds();
        if (spriteImageCache != null) {
            try {
                spriteImageCache.setPictureTextureId(GLUtils.loadTexture(gl10, BitmapFactory.decodeStream(this.mResources.getAssets().open(spriteImageCache.getPictureName()))));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        Iterator<Scene> it = this.mScenes.iterator();
        while (it.hasNext()) {
            it.next().onSurfaceCreate(gl10, this.mResources);
        }
    }

    public void onTouch(MotionEvent motionEvent) {
        Scene peek = this.mScenes.peek();
        if (peek != null) {
            peek.onTouch(motionEvent);
        }
    }

    public boolean popScene() {
        if (!this.mScenes.isEmpty()) {
            this.mScenes.poll().destroy();
            return true;
        }
        return false;
    }

    public void pushScene(Scene scene) {
        this.mScenes.push(scene);
    }

    public void replaceScene(Scene scene) {
        if (!this.mScenes.isEmpty()) {
            this.mScenes.poll().destroy();
        }
        this.mScenes.push(scene);
    }
}
