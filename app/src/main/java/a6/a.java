package a6;


import android.os.RemoteException;
import android.widget.Toast;

import androidx.fragment.app.FragmentActivity;

import java.util.HashMap;


/* compiled from: R8$$SyntheticClass */
/* loaded from: classes.dex */
public final /* synthetic */ class a {

    public static int a(String str, int i10, int i11) {
        return (str.hashCode() + i10) * i11;
    }

    public static RemoteException b(String str, Throwable th) {
        return new RemoteException();
    }


    public static String d(String str, int i10, String str2) {
        return str + i10 + str2;
    }

    public static String e(String str, long j2) {
        return str + j2;
    }

    public static String f(String str, String str2, String str3) {
        return str + str2 + str3;
    }

    public static String g(StringBuilder sb2, String str, String str2) {
        sb2.append(str);
        sb2.append(str2);
        return sb2.toString();
    }

    public static StringBuilder h(String str, String str2, String str3) {
        StringBuilder sb2 = new StringBuilder(str);
        sb2.append(str2);
        sb2.append(str3);
        return sb2;
    }


    public static void j(FragmentActivity fragmentActivity, int i10, FragmentActivity fragmentActivity2, int i11) {
        Toast.makeText(fragmentActivity2, fragmentActivity.getResources().getString(i10), i11).show();
    }

    public static /* synthetic */ void k(Object obj) {
        if (obj == null) {
        } else {
            throw new ClassCastException();
        }
    }


    public static /* synthetic */ String n(int i10) {
        if (i10 == 1) {
            return "NOT_REQUIRED";
        }
        if (i10 == 2) {
            return "CONNECTED";
        }
        if (i10 == 3) {
            return "UNMETERED";
        }
        if (i10 == 4) {
            return "NOT_ROAMING";
        }
        if (i10 == 5) {
            return "METERED";
        }
        if (i10 == 6) {
            return "TEMPORARILY_UNMETERED";
        }
        return "null";
    }

    public static /* synthetic */ String o(int i10) {
        if (i10 == 1) {
            return "OK";
        }
        if (i10 == 2) {
            return "BAD_CONFIG";
        }
        return "null";
    }
}
