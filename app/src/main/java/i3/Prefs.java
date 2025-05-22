package i3;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.util.DisplayMetrics;

/**
 * Manages shared preferences for the application.
 */
@SuppressLint({"UnknownNullness"})
public final class Prefs {

    public static SharedPreferences sharedPreferences;

    public static void initialize(Context context) {
        if (sharedPreferences == null) {
            sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext());
        }
    }

    public static int getAutoPlayS1(Context context) {
        initialize(context);
        return Integer.parseInt(sharedPreferences.getString("AUTOPLAY_S1", "0"));
    }

    public static boolean isMetronomeEnabled(Context context) {
        initialize(context);
        return sharedPreferences.getBoolean("OPEN_METRONOME", false);
    }

    public static int getIntPreference(Context context, String key) {
        initialize(context);
        return switch (key) {
            case "fd_time" -> getFadeOutTime(context);
            case "reverb_va" -> getReverbValue(context);
            case "METRONOME_BMP" -> getMetronomeBPM(context);
            case "KEYSNUMBER" -> getKeysNumber(context);
            default -> 0;
        };
    }

    public static int getDefaultKeyCount(Context context) {
        char screenCategory;
        int screenWidth;

        // Retrieve screen size in inches
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        double maxScreenSize = Math.max(
                displayMetrics.widthPixels / displayMetrics.xdpi,
                displayMetrics.heightPixels / displayMetrics.ydpi
        );

        // Categorize screen size
        if (maxScreenSize < 3.0) {
            screenCategory = 0;
        } else if (maxScreenSize >= 3.7 && (screenWidth = displayMetrics.widthPixels) > 800) {
            if (maxScreenSize >= 5.1 && screenWidth > 1200) {
                screenCategory = (char) ((maxScreenSize < 6.0) ? 3 : 4);
            } else {
                screenCategory = 2;
            }
        } else {
            screenCategory = 1;
        }

        // Determine default key count based on category
        return switch (screenCategory) {
            case 0 -> 8;
            case 1 -> 9;
            case 4 -> 11;
            default -> 10;
        };
    }


    public static float getPressureRatio(Context context) {
        initialize(context);
        return sharedPreferences.getFloat("PRESSURERATIO", 0.19f);
    }

    public static boolean isReverbEnabled(Context context) {
        initialize(context);
        return sharedPreferences.getBoolean("reverb", true);
    }

    public static int getReverbValue(Context context) {
        initialize(context);
        return sharedPreferences.getInt("reverb_va", 90);
    }

    public static int getReportUI(Context context) {
        initialize(context);
        return sharedPreferences.getInt("report_ui", 0);
    }

    public static boolean isSheetKeyboardLocked(Context context) {
        initialize(context);
        return sharedPreferences.getBoolean("sheet_keyboard_lock", true);
    }

    public static int getSheetKeysNumber(Context context) {
        initialize(context);
        return sharedPreferences.getInt("KEYSNUMBERSHEET", 52);
    }

    public static int getFadeOutTime(Context context) {
        initialize(context);
        return sharedPreferences.getInt("fd_time", 85);
    }

    public static boolean isVibratorEnabled(Context context) {
        initialize(context);
        return sharedPreferences.getBoolean("VIBRATOR_STATE", false);
    }

    public static boolean isSheetVerticalScrollEnabled(Context context) {
        initialize(context);
        return sharedPreferences.getBoolean("sheet_ver_scroll", true);
    }

    public static boolean isMenuAssistLineVisible(Context context) {
        initialize(context);
        return sharedPreferences.getBoolean("menu_show_assist_line", true);
    }

    public static boolean isSheetMusicEnabled(Context context) {
        initialize(context);
        return sharedPreferences.getBoolean("sheet_music", false);
    }

    public static boolean isAdsRemoved(Context context) {
        initialize(context);
        return sharedPreferences.getBoolean("rm_ad", false);
    }

    public static void setSkinName(Context context, String skinName) {
        initialize(context);
        sharedPreferences.edit().putString("skin_name_current_used", skinName).apply();
    }

    public static void setDropRectangleEnabled(Context context, boolean isEnabled) {
        initialize(context);
        sharedPreferences.edit().putBoolean("DROP_RECT", isEnabled).apply();
    }

    public static void setKeyboardLock(Context context, boolean isLocked) {
        initialize(context);
        sharedPreferences.edit().putBoolean("keyboard_lock", isLocked).apply();
    }

    public static void setKeysNumber(int keysNumber, Context context) {
        initialize(context);
        sharedPreferences.edit().putInt("KEYSNUMBER", keysNumber).apply();
    }

    public static void setKeysNumberForLearningMode(int keysNumber, Context context) {
        initialize(context);
        sharedPreferences.edit().putInt("KEYSNUMBERLM", keysNumber).apply();
    }

    public static int getKeysNumberForLearningMode(Context context) {
        initialize(context);
        return sharedPreferences.getInt("KEYSNUMBERLM", getDefaultKeyCount(context));
    }

    public static void setReportUser1(Context context, String report) {
        initialize(context);
        sharedPreferences.edit().putString("report_u1", report).apply();
    }

    public static void setReportUser2(Context context, String report) {
        initialize(context);
        sharedPreferences.edit().putString("report_u2", report).apply();
    }

    public static void setReportUser3(Context context, String report) {
        initialize(context);
        sharedPreferences.edit().putString("report_u3", report).apply();
    }

    public static void registerPreferenceChangeListener(Context context, SharedPreferences.OnSharedPreferenceChangeListener listener) {
        initialize(context);
        sharedPreferences.registerOnSharedPreferenceChangeListener(listener);
    }

    public static float getFXDBW(Context context) {
        initialize(context);
        return sharedPreferences.getFloat("fx_d_b_w", 2400.0f);
    }

    public static float getFXDLP(Context context) {
        initialize(context);
        return sharedPreferences.getFloat("fx_d_l_p", 8000.0f);
    }

    public static float getFXED(Context context) {
        initialize(context);
        return sharedPreferences.getFloat("fx_e_d", 350.0f);
    }

    public static float getFXEF(Context context) {
        initialize(context);
        return sharedPreferences.getFloat("fx_e_f", 15.0f);
    }

    public static float getFXRHF(Context context) {
        initialize(context);
        return sharedPreferences.getFloat("fx_r_h_f", 0.001f);
    }

    public static float getFXRT(Context context) {
        initialize(context);
        return sharedPreferences.getFloat("fx_r_t", 1000.0f);
    }

    public static boolean isAutoSlideEnabled(Context context) {
        initialize(context);
        return sharedPreferences.getBoolean("auto_slide_switch", false);
    }

    public static int getKeysNumber(Context context) {
        initialize(context);
        return sharedPreferences.getInt("KEYSNUMBER", getDefaultKeysNumber(context));
    }

    public static int getDefaultKeysNumber(Context context) {
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        double screenSize = Math.max(displayMetrics.widthPixels / displayMetrics.xdpi, displayMetrics.heightPixels / displayMetrics.ydpi);

        if (screenSize < 3.0d) {
            return 8;
        } else if (screenSize >= 3.7d && displayMetrics.widthPixels > 800) {
            return screenSize >= 5.1d && displayMetrics.widthPixels > 1200 ? (screenSize < 6.0d ? 10 : 11) : 9;
        } else {
            return 9;
        }
    }

    public static int getMetronomeBPM(Context context) {
        initialize(context);
        return sharedPreferences.getInt("METRONOME_BMP", 88);
    }

    public static String getMetronomeMode(Context context) {
        initialize(context);
        return sharedPreferences.getString("METRONOME_MODE", "4");
    }

    public static String getLoginType(Context context) {
        initialize(context);
        return sharedPreferences.getString("mp_login_type", null);
    }

    public static int getDrawLabelType(Context context) {
        initialize(context);
        return Integer.parseInt(sharedPreferences.getString("DRAWLABELTYPE", "0"));
    }
}
