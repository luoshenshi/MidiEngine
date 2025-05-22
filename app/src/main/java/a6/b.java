package a6;

import android.os.Bundle;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/* compiled from: R8$$SyntheticClass */
/* loaded from: classes.dex */
public final /* synthetic */ class b {
    public static /* synthetic */ int a(int i10) {
        if (i10 == 1) {
            return 1;
        }
        if (i10 == 2) {
            return 2;
        }
        if (i10 == 3) {
            return 3;
        }
        if (i10 == 4) {
            return 4;
        }
        throw null;
    }

    public static /* synthetic */ String b(int i10) {
        if (i10 == 1) {
            return "BASE";
        }
        if (i10 == 2) {
            return "REALTIME";
        }
        throw null;
    }

    public static float c(float f7, float f10, float f11, float f12) {
        return ((f7 - f10) * f11) + f12;
    }

    public static int d(int i10, int i11, int i12, int i13) {
        return ((i10 * i11) / i12) + i13;
    }

    public static String e(String str, String str2) {
        return str + str2;
    }

    public static String f(String str, String str2, String str3, String str4) {
        return str + str2 + str3 + str4;
    }

    public static String g(StringBuilder sb2, int i10, String str) {
        sb2.append(i10);
        sb2.append(str);
        return sb2.toString();
    }

    public static String h(StringBuilder sb2, long j2, String str) {
        sb2.append(j2);
        sb2.append(str);
        return sb2.toString();
    }

    public static StringBuilder i(String str) {
        StringBuilder sb2 = new StringBuilder();
        sb2.append(str);
        return sb2;
    }

    public static StringBuilder j(String str, String str2, String str3, String str4, String str5) {
        StringBuilder sb2 = new StringBuilder(str);
        sb2.append(str2);
        sb2.append(str3);
        sb2.append(str4);
        sb2.append(str5);
        return sb2;
    }

    public static HashMap k(String str, String str2) {
        HashMap hashMap = new HashMap();
        hashMap.put(str, str2);
        return hashMap;
    }

    public static HashMap l(String str, String str2, String str3, String str4) {
        HashMap hashMap = new HashMap();
        hashMap.put(str, str2);
        hashMap.put(str3, str4);
        return hashMap;
    }

    public static Map m(HashMap hashMap) {
        return Collections.unmodifiableMap(new HashMap(hashMap));
    }

    public static void n(int i10, HashMap hashMap, String str, int i11, String str2, int i12, String str3, int i13, String str4) {
        hashMap.put(str, Integer.valueOf(i10));
        hashMap.put(str2, Integer.valueOf(i11));
        hashMap.put(str3, Integer.valueOf(i12));
        hashMap.put(str4, Integer.valueOf(i13));
    }

    // Removed Applovin-specific class g and replaced with a generic example
    public static void o(StringBuilder sb2, String str, Bundle bundle, String loggingTag) {
        sb2.append(str); // You can append any other data you need
        sb2.append(bundle);
        // Replace this with your logging or tracking system of choice
        System.out.println(loggingTag + ": " + sb2);
    }

    public static /* bridge */ /* synthetic */ void p(Object obj) {
        throw null;
    }

    public static void q(String str, int i10, String str2) {
        // Replace with your desired logging system
        System.out.println(str + i10 + str2);
    }

    public static void r(String str, String str2, String loggingTag, String str3) {
        // Another example of logging or tracking
        System.out.println(loggingTag + ": " + str + str2 + str3);
    }

    public static /* synthetic */ String s(int i10) {
        if (i10 == 1) {
            return "OK";
        }
        if (i10 == 2) {
            return "TRANSIENT_ERROR";
        }
        if (i10 == 3) {
            return "FATAL_ERROR";
        }
        if (i10 == 4) {
            return "INVALID_PAYLOAD";
        }
        return "null";
    }

    public static /* synthetic */ String t(int i10) {
        if (i10 == 1) {
            return "ATTEMPT_MIGRATION";
        }
        if (i10 == 2) {
            return "NOT_GENERATED";
        }
        if (i10 == 3) {
            return "UNREGISTERED";
        }
        if (i10 == 4) {
            return "REGISTERED";
        }
        if (i10 == 5) {
            return "REGISTER_ERROR";
        }
        return "null";
    }

    public static /* synthetic */ String u(int i10) {
        if (i10 == 1) {
            return "OK";
        }
        if (i10 == 2) {
            return "BAD_CONFIG";
        }
        if (i10 == 3) {
            return "AUTH_ERROR";
        }
        return "null";
    }
}
