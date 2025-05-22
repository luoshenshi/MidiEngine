package com.gamestar.perfectpiano.keyboard;

import android.os.Handler;
import android.os.Message;

/**
 * Handles the animation of the keyboard, such as smooth scaling effects.
 */
public final class KeyboardAnimator {

    // Listener for keyboard updates
    public KeyboardAnimationListener animationListener;

    // Animation control parameters
    public final float startScale;
    public final float endScale;
    public float animationProgress;
    public boolean isAnimationComplete = true;
    public float animationStep = (float) (47.12388980384689d / 400.0f); // Predefined step value

    // Animation message ID
    public static final int ANIMATION_UPDATE = 101;

    // Animation completion threshold (close to 3π/2)
    public static final double ANIMATION_END_THRESHOLD = 4.71238898038469d;

    // Handler for animation updates
    public final AnimationHandler animationHandler = new AnimationHandler();

    /**
     * Interface for handling animation updates.
     */
    public interface KeyboardAnimationListener {
    }

    /**
     * Handles animation updates for smooth transitions.
     */
    public class AnimationHandler extends Handler {
        @Override
        public void handleMessage(Message message) {
            if (message.what == ANIMATION_UPDATE) {
                processAnimationFrame();
            }
        }
    }

    /**
     * Constructor for initializing the keyboard animator.
     *
     * @param startScale Initial scale value
     * @param endScale   Final scale value
     */
    public KeyboardAnimator(float startScale, float endScale) {
        this.startScale = startScale;
        this.endScale = endScale;
    }

    /**
     * Processes the next animation frame.
     */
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

    /**
     * Interpolates between two scale values.
     */
    public float interpolateScale(float start, float end, float factor) {
        return a6.b.c(start, end, factor, end);  // Assuming `a6.b.c()` is a scaling interpolation function.
    }

    /**
     * Finalizes the animation process.
     */
    public void finalizeAnimation() {
        animationProgress = (float) Math.PI; // Set to π
        isAnimationComplete = true;

        if (animationListener != null) {
            KeyBoards keyboard = (KeyBoards) animationListener;
            keyboard.postInvalidate();
        }
    }

    /**
     * Updates the keyboard scale animation.
     */
    public void updateKeyboardAnimation(float scaleFactor) {
        if (animationListener != null) {
            KeyBoards keyboard = (KeyBoards) animationListener;
            keyboard.B = scaleFactor;
            keyboard.postInvalidate();

            KeyBoardsInterface.KeyboardMovedListener overviewBar = keyboard.A;
            if (overviewBar != null) {
                ((OverviewBar) overviewBar).scrollToPosition(scaleFactor);
            }

            KeyBoardsInterface.KeyPressListener keyboardListener = keyboard.D;
            if (keyboardListener != null) {
                keyboardListener.onZoom(scaleFactor, keyboard.f10083n);
            }
        }
    }
}
