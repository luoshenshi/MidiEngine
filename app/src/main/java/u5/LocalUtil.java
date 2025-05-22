package u5;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.os.LocaleList;
import android.util.DisplayMetrics;
import com.gamestar.perfectpiano.BaseInstrumentActivity;
import java.util.Locale;

/* compiled from: LocalUtil.java */
/* loaded from: classes.dex */
public final class LocalUtil {
    public static int a(Context context) {
        if (context instanceof BaseInstrumentActivity) {
            DisplayMetrics displayMetrics = new DisplayMetrics();
            ((Activity) context).getWindowManager().getDefaultDisplay().getRealMetrics(displayMetrics);
            return displayMetrics.heightPixels;
        }
        return context.getResources().getDisplayMetrics().heightPixels;
    }

    public static int b(Context context) {
        if (context instanceof BaseInstrumentActivity) {
            DisplayMetrics displayMetrics = new DisplayMetrics();
            ((Activity) context).getWindowManager().getDefaultDisplay().getRealMetrics(displayMetrics);
            return displayMetrics.widthPixels;
        }
        return context.getResources().getDisplayMetrics().widthPixels;
    }

    public static DisplayMetrics c(Activity activity) {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        activity.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        return displayMetrics;
    }

    public static Locale d() {
        LocaleList locales;
        int size;
        LocaleList locales2;
        Locale locale;
        locales = Resources.getSystem().getConfiguration().getLocales();
        size = locales.size();
        if (size > 0) {
            locales2 = Resources.getSystem().getConfiguration().getLocales();
            locale = locales2.get(0);
            return locale;
        }
        return null;
    }

    public static boolean e() {
        return "zh".equalsIgnoreCase(Locale.getDefault().getLanguage());
    }

    public static boolean f() {
        return "zh".equals(Locale.getDefault().getLanguage());
    }
}
