package com.gamestar.perfectpiano;

import android.content.Context;
import android.graphics.Camera;
import android.graphics.Matrix;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Transformation;
import android.widget.Gallery;
import android.widget.ImageView;

/* loaded from: classes.dex */
public class GalleryFlow extends Gallery {

    private final Camera camera;
    private int maxRotationAngle;
    private int galleryCenter;

    public GalleryFlow(Context context) {
        super(context);
        this.camera = new Camera();
        this.maxRotationAngle = 60;
        setStaticTransformationsEnabled(true);
    }

    private int getGalleryCenter() {
        return getPaddingLeft() + (((getWidth() - getPaddingLeft()) - getPaddingRight()) / 2);
    }

    private void apply3DTransformation(ImageView imageView, Transformation transformation, int rotationAngle) {
        camera.save();
        Matrix matrix = transformation.getMatrix();

        int height = imageView.getLayoutParams().height;
        int width = imageView.getLayoutParams().width;

        camera.translate(0.0f, 0.0f, Math.abs(rotationAngle));
        camera.getMatrix(matrix);

        matrix.preTranslate(-(width / 2.0f), -(height / 2.0f));
        matrix.postTranslate(width / 2.0f, height / 2.0f);

        camera.restore();
    }

    @Override
    public final boolean getChildStaticTransformation(View view, Transformation transformation) {
        int childCenter = (view.getWidth() / 2) + view.getLeft();
        int childWidth = view.getWidth();
        transformation.clear();
        transformation.setTransformationType(Transformation.TYPE_BOTH);
        int rotation = (int) ((((this.galleryCenter - childCenter) * 3.0f) / childWidth) * this.maxRotationAngle);
        apply3DTransformation((ImageView) view, transformation, (childCenter == this.galleryCenter) ? 0 : rotation);
        return true;
    }

    public int getMaxRotationAngle() {
        return this.maxRotationAngle;
    }

    @Override
    public final void onAttachedToWindow() {
        super.onAttachedToWindow();
    }

    @Override
    public final boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
        return super.onFling(e1, e2, velocityX / 4.0f, velocityY);
    }

    @Override
    public final void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        this.galleryCenter = getGalleryCenter();
        super.onSizeChanged(width, height, oldWidth, oldHeight);
    }

    public void setMaxRotationAngle(int angle) {
        this.maxRotationAngle = angle;
    }

    public GalleryFlow(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.camera = new Camera();
        this.maxRotationAngle = 60;
        setStaticTransformationsEnabled(true);
    }
}
