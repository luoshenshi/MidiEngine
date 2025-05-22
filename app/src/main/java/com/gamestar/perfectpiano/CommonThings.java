package com.gamestar.perfectpiano;

public class CommonThings {
    public static float VISIBLE_KEYS;
    public static float KEY_WIDTH;
    public static float LEFT_WHITE_KEY_NUM;
    private static OnCommonThingsChanged listener; // Store the listener

    public interface OnCommonThingsChanged {
        void ChangesPlus();

        void ChangesMinus();
    }

    // Setter for the listener
    public static void setOnCommonThingsChanged(OnCommonThingsChanged newListener) {
        listener = newListener;
    }

    // Methods to increase and decrease keys safely
    public static void increaseKeys() {
        if (VISIBLE_KEYS < 52) {
            VISIBLE_KEYS++;
            if (listener != null) {
                listener.ChangesPlus();
            }
        }
    }

    public static void decreaseKeys() {
        if (VISIBLE_KEYS > 6) {
            VISIBLE_KEYS--;
            if (listener != null) {
                listener.ChangesMinus();
            }
        }
    }
}
