package com.gamestar.perfectpiano.keyboard;

import android.os.Handler;
import android.os.Message;

public final class KeyboardAnimator {

    public KeyboardAnimationListener animationListener;

    public final float startScale;
    public final float endScale;
    public float animationProgress;
    public boolean isAnimationComplete = true;
    public float animationStep = (float) (47.12388980384689d / 400.0f);

    public static final int ANIMATION_UPDATE = 101;

    public static final double ANIMATION_END_THRESHOLD = 4.71238898038469d;

    public final AnimationHandler animationHandler = new AnimationHandler();

    public interface KeyboardAnimationListener {
    }

    public class AnimationHandler extends Handler {
        @Override
        public void handleMessage(Message message) {
            if (message.what == ANIMATION_UPDATE) {
                processAnimationFrame();
            }
        }
    }

    public KeyboardAnimator(float startScale, float endScale) {
        this.startScale = startScale;
        this.endScale = endScale;
    }

    public void processAnimationFrame() {
        if (!isAnimationComplete) {
            animationProgress += animationStep;
            float scaleFactor = (float) (Math.cos(animationProgress) + 1.0d);
            float interpolatedScale = interpolateScale(endScale, startScale, scaleFactor);

            if (animationProgress >= ANIMATION_END_THRESHOLD) {
                finalizeAnimation();
            } else {
                updateKeyboardAnimation(interpolatedScale);
                animationHandler.sendEmptyMessageDelayed(ANIMATION_UPDATE, 15L);
            }
        }
    }

    public float interpolateScale(float start, float end, float factor) {
        return a6.b.c(start, end, factor, end);
    }

    public void finalizeAnimation() {
        animationProgress = (float) Math.PI;
        isAnimationComplete = true;

        if (animationListener != null) {
            KeyBoards keyboard = (KeyBoards) animationListener;
            keyboard.postInvalidate();
        }
    }

    public void updateKeyboardAnimation(float scaleFactor) {
        if (animationListener != null) {
            KeyBoards keyboard = (KeyBoards) animationListener;
            keyboard.offsetX = scaleFactor;
            keyboard.postInvalidate();

            KeyBoardsInterface.KeyboardMovedListener overviewBar = keyboard.keyboardMovedListener;
            if (overviewBar != null) {
                ((OverviewBar) overviewBar).scrollToPosition(scaleFactor);
            }

            KeyBoardsInterface.KeyPressListener keyboardListener = keyboard.keyPressListener;
            if (keyboardListener != null) {
                keyboardListener.onZoom(scaleFactor, keyboard.visibleWhiteKeys);
            }
        }
    }
}
