package com.gamestar.opengl.utils;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.TypedValue;
import com.gamestar.opengl.GLPoint;
import com.gamestar.opengl.GLRect;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import javax.microedition.khronos.opengles.GL10;

/* loaded from: classes.dex */
public class GLUtils {
    public static FloatBuffer arrayToBuffer(float[] fArr) {
        ByteBuffer allocateDirect = ByteBuffer.allocateDirect(fArr.length * 4);
        allocateDirect.order(ByteOrder.nativeOrder());
        FloatBuffer asFloatBuffer = allocateDirect.asFloatBuffer();
        asFloatBuffer.put(fArr);
        asFloatBuffer.position(0);
        return asFloatBuffer;
    }

    public static Bitmap decodeResource(Resources resources, int i10) {
        TypedValue typedValue = new TypedValue();
        resources.openRawResource(i10, typedValue);
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inTargetDensity = typedValue.density;
        return BitmapFactory.decodeResource(resources, i10, options);
    }

    public static GLPoint getBezierPoint(float f7, GLPoint gLPoint, GLPoint gLPoint2, GLPoint gLPoint3) {
        float f10 = 1.0f - f7;
        float f11 = f10 * f10;
        float f12 = 2.0f * f7 * f10;
        float f13 = f7 * f7;
        return new GLPoint((gLPoint3.f9934x * f13) + (gLPoint2.f9934x * f12) + (gLPoint.f9934x * f11), (f13 * gLPoint3.f9935y) + (f12 * gLPoint2.f9935y) + (f11 * gLPoint.f9935y));
    }

    public static GLRect getRect(Resources resources, int i10) {
        TypedValue typedValue = new TypedValue();
        resources.openRawResource(i10, typedValue);
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        options.inTargetDensity = typedValue.density;
        BitmapFactory.decodeResource(resources, i10, options);
        return new GLRect(0.0f, 0.0f, options.outWidth, options.outHeight);
    }

    public static int intFormat(int i10) {
        int i11 = 2;
        while (i10 > i11) {
            i11 *= 2;
        }
        return i11;
    }

    public static int loadTexture(GL10 gl10, Resources resources, int i10) {
        try {
            Bitmap decodeResource = decodeResource(resources, i10);
            int[] iArr = new int[1];
            gl10.glGenTextures(1, iArr, 0);
            gl10.glBindTexture(3553, iArr[0]);
            gl10.glTexParameterf(3553, 10240, 9729.0f);
            gl10.glTexParameterf(3553, 10241, 9729.0f);
            gl10.glTexParameterf(3553, 10242, 9729.0f);
            gl10.glTexParameterf(3553, 10243, 9729.0f);
            android.opengl.GLUtils.texImage2D(3553, 0, decodeResource, 0);
            decodeResource.recycle();
            return iArr[0];
        } catch (Throwable th) {
            th.printStackTrace();
            return -1;
        }
    }

    public static float[] rectToArray(float f7, float f10, float f11, float f12, boolean z10) {
        float[] fArr = new float[8];
        if (z10) {
            float f13 = f11 + f7;
            fArr[0] = f13;
            fArr[1] = f10;
            fArr[2] = f7;
            fArr[3] = f10;
            fArr[4] = f7;
            float f14 = f10 + f12;
            fArr[5] = f14;
            fArr[6] = f13;
            fArr[7] = f14;
        } else {
            fArr[0] = f7;
            fArr[1] = f10;
            fArr[2] = f7;
            float f15 = f12 + f10;
            fArr[3] = f15;
            float f16 = f7 + f11;
            fArr[4] = f16;
            fArr[5] = f15;
            fArr[6] = f16;
            fArr[7] = f10;
        }
        return fArr;
    }

    public static float[] stringToPoint(String str) {
        float[] fArr = new float[2];
        char[] charArray = str.toCharArray();
        int i10 = 1;
        float f7 = 1.0f;
        float f10 = 0.0f;
        boolean z10 = false;
        for (int length = charArray.length - 1; length >= 0; length--) {
            char c10 = charArray[length];
            if (c10 > '/' && c10 < ':') {
                float numericValue = (Character.getNumericValue(c10) * f7) + f10;
                f7 *= 10.0f;
                f10 = numericValue;
                z10 = true;
            } else {
                if (z10) {
                    if (c10 == '-') {
                        f10 = -f10;
                    }
                    fArr[i10] = f10;
                    i10--;
                    z10 = false;
                }
                f7 = 1.0f;
                f10 = 0.0f;
            }
        }
        return fArr;
    }

    public static float[] stringToSize(String str) {
        float[] fArr = new float[4];
        char[] charArray = str.toCharArray();
        int i10 = 3;
        float f7 = 1.0f;
        float f10 = 0.0f;
        boolean z10 = false;
        for (int length = charArray.length - 1; length >= 0; length--) {
            char c10 = charArray[length];
            if (c10 > '/' && c10 < ':') {
                float numericValue = (Character.getNumericValue(c10) * f7) + f10;
                f7 *= 10.0f;
                f10 = numericValue;
                z10 = true;
            } else {
                if (z10) {
                    if (c10 == '-') {
                        f10 = -f10;
                    }
                    fArr[i10] = f10;
                    i10--;
                    z10 = false;
                }
                f7 = 1.0f;
                f10 = 0.0f;
            }
        }
        return fArr;
    }

    public static void updateBuffer(FloatBuffer floatBuffer, float[] fArr) {
        floatBuffer.clear();
        floatBuffer.put(fArr);
        floatBuffer.position(0);
    }

    public static float[] rectToArray(float f7, float f10, float f11, float f12) {
        return rectToArray(f7, f10, f11, f12, false);
    }

    public static void getBezierPoint(GLPoint gLPoint, float f7, GLPoint gLPoint2, GLPoint gLPoint3, GLPoint gLPoint4) {
        float f10 = 1.0f - f7;
        float f11 = f10 * f10;
        float f12 = 2.0f * f7 * f10;
        float f13 = f7 * f7;
        gLPoint.f9934x = (gLPoint4.f9934x * f13) + (gLPoint3.f9934x * f12) + (gLPoint2.f9934x * f11);
        gLPoint.f9935y = (f13 * gLPoint4.f9935y) + (f12 * gLPoint3.f9935y) + (f11 * gLPoint2.f9935y);
    }

    public static ShortBuffer arrayToBuffer(short[] sArr) {
        ByteBuffer allocateDirect = ByteBuffer.allocateDirect(sArr.length * 2);
        allocateDirect.order(ByteOrder.nativeOrder());
        ShortBuffer asShortBuffer = allocateDirect.asShortBuffer();
        asShortBuffer.put(sArr);
        asShortBuffer.position(0);
        return asShortBuffer;
    }

    public static int loadTexture(GL10 gl10, Bitmap bitmap) {
        try {
            int[] iArr = new int[1];
            gl10.glGenTextures(1, iArr, 0);
            gl10.glBindTexture(3553, iArr[0]);
            gl10.glTexParameterf(3553, 10240, 9729.0f);
            gl10.glTexParameterf(3553, 10241, 9729.0f);
            gl10.glTexParameterf(3553, 10242, 9729.0f);
            gl10.glTexParameterf(3553, 10243, 9729.0f);
            android.opengl.GLUtils.texImage2D(3553, 0, bitmap, 0);
            bitmap.recycle();
            return iArr[0];
        } catch (Throwable th) {
            th.printStackTrace();
            return -1;
        }
    }
}
