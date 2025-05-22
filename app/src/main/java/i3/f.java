package i3;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;
import android.os.Environment;

import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.function.ToLongFunction;

/* compiled from: FileOperationHelper.java */
@SuppressLint({"UnknownNullness"})
/* loaded from: classes.dex */
public final class f {

    /* renamed from: a, reason: collision with root package name */
    public static File f28462a;

    public static String a() {
        File externalStorageDirectory;
        if (t()) {
            externalStorageDirectory = f28462a;
        } else {
            externalStorageDirectory = Environment.getExternalStorageDirectory();
        }
        if (externalStorageDirectory != null && externalStorageDirectory.canWrite()) {
            StringBuilder sb2 = new StringBuilder();
            sb2.append(externalStorageDirectory.getAbsolutePath());
            String str = File.separator;
            String g8 = a6.a.g(sb2, str, "PerfectPiano");
            File file = new File(g8);
            if (!file.exists()) {
                file.mkdir();
            }
            File file2 = new File(g8, str + ".nomedia");

            if (!file2.exists()) {
                try {
                    file2.createNewFile();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            return g8;
        }
        return null;
    }

    public static String b() {
        String a10 = a();
        if (a10 == null) {
            return null;
        }
        String g8 = a6.a.g(a6.b.i(a10), File.separator, "temp");
        File file = new File(g8);
        if (!file.exists()) {
            file.mkdir();
        }
        return g8;
    }

    public static String c() {
        String a10 = a();
        if (a10 == null) {
            return null;
        }
        String g8 = a6.a.g(a6.b.i(a10), File.separator, "skin");
        File file = new File(g8);
        if (!file.exists()) {
            file.mkdir();
        }
        return g8;
    }

    public static File d(Context context) {
        if (context != null) {
            if (context.getApplicationContext().getApplicationInfo().targetSdkVersion >= 30) {
                if (t()) {
                    return f28462a;
                }
                return Environment.getExternalStorageDirectory();
            }
            return Environment.getExternalStorageDirectory();
        }
        return Environment.getExternalStorageDirectory();
    }

    public static String e() {
        String a10 = a();
        if (a10 != null) {
            String g8 = a6.a.g(a6.b.i(a10), File.separator, "Keyboards");
            File file = new File(g8);
            if (!file.exists()) {
                file.mkdir();
            }
            return g8;
        }
        return null;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:25:0x00be  */
    /* JADX WARN: Removed duplicated region for block: B:40:0x00cd A[Catch: IOException -> 0x00c9, TRY_LEAVE, TryCatch #0 {IOException -> 0x00c9, blocks: (B:48:0x00c5, B:40:0x00cd), top: B:47:0x00c5 }] */
    /* JADX WARN: Removed duplicated region for block: B:47:0x00c5 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Type inference failed for: r2v10 */
    /* JADX WARN: Type inference failed for: r2v3 */
    /* JADX WARN: Type inference failed for: r2v5 */
    /* JADX WARN: Type inference failed for: r2v6, types: [java.io.OutputStream] */
    /* JADX WARN: Type inference failed for: r2v7, types: [java.io.OutputStream] */
    /* JADX WARN: Type inference failed for: r2v9 */
    /* JADX WARN: Type inference failed for: r3v6, types: [java.io.OutputStream, java.io.BufferedOutputStream] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static String f(Context r8) {
        /*
            Method dump skipped, instructions count: 215
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: i3.f.f(android.content.Context):java.lang.String");
    }

    public static String g() {
        String a10 = a();
        if (a10 == null) {
            return null;
        }
        String g8 = a6.a.g(a6.b.i(a10), File.separator, "Learnmode");
        File file = new File(g8);
        if (!file.exists()) {
            file.mkdir();
        }
        return g8;
    }

    public static String h() {
        String a10 = a();
        if (a10 == null) {
            return null;
        }
        String g8 = a6.a.g(a6.b.i(a10), File.separator, "Learning");
        File file = new File(g8);
        if (!file.exists()) {
            file.mkdir();
        }
        return g8;
    }

    public static String i(Context context) {
        File externalCacheDir = context.getExternalCacheDir();
        if (externalCacheDir == null) {
            return null;
        }
        StringBuilder sb2 = new StringBuilder();
        sb2.append(externalCacheDir.getAbsolutePath());
        String g8 = a6.a.g(sb2, File.separator, "cache");
        File file = new File(g8);
        if (!file.exists()) {
            file.mkdir();
        }
        return g8;
    }

    public static String j(Context context) {
        File externalFilesDir = context.getExternalFilesDir(null);
        if (externalFilesDir == null) {
            return null;
        }
        StringBuilder sb2 = new StringBuilder();
        sb2.append(externalFilesDir.getAbsolutePath());
        String g8 = a6.a.g(sb2, File.separator, "MpSongs");
        File file = new File(g8);
        if (!file.exists()) {
            file.mkdir();
        }
        return g8;
    }

    public static String k(Context context) {
        File externalCacheDir = context.getExternalCacheDir();
        if (externalCacheDir == null) {
            return null;
        }
        StringBuilder sb2 = new StringBuilder();
        sb2.append(externalCacheDir.getAbsolutePath());
        String g8 = a6.a.g(sb2, File.separator, "snscache");
        File file = new File(g8);
        if (!file.exists()) {
            file.mkdir();
        }
        return g8;
    }

    public static String l(Context context) {
        String g8 = a6.a.g(a6.b.i(context.getFilesDir().getAbsolutePath()), File.separator, "Learning");
        File file = new File(g8);
        if (!file.exists()) {
            file.mkdir();
        }
        return g8;
    }

    public static String m() {
        String a10 = a();
        if (a10 != null) {
            StringBuilder i10 = a6.b.i(a10);
            String str = File.separator;
            String e = new File(i10 + File.separator + str + File.separator + "Soundbank" + File.separator + str).getAbsolutePath();
            File file = new File(e);
            if (!file.exists()) {
                file.mkdir();
            }
            return e;
        }
        return null;
    }

    public static String n(Context context) {
        File externalCacheDir = context.getExternalCacheDir();
        if (externalCacheDir == null) {
            return null;
        }
        StringBuilder sb2 = new StringBuilder();
        sb2.append(externalCacheDir.getAbsolutePath());
        String g8 = a6.a.g(sb2, File.separator, "PzPhoto");
        File file = new File(g8);
        if (!file.exists()) {
            file.mkdir();
        }
        return g8;
    }

    public static String o(Context context) {
        File externalCacheDir = context.getExternalCacheDir();
        if (externalCacheDir == null) {
            return null;
        }
        StringBuilder sb2 = new StringBuilder();
        sb2.append(externalCacheDir.getAbsolutePath());
        String g8 = a6.a.g(sb2, File.separator, "RecordVideo");
        File file = new File(g8);
        if (!file.exists()) {
            file.mkdir();
        }
        return g8;
    }

    public static String p() {
        String a10 = a();
        if (a10 != null) {
            String g8 = a6.a.g(a6.b.i(a10), File.separator, "Sheets");
            File file = new File(g8);
            if (!file.exists()) {
                file.mkdir();
            }
            return g8;
        }
        return null;
    }

    public static boolean q(String str) {
        String h10 = h();
        if (h10 == null) {
            return false;
        }
        return new File(h10, str).exists();
    }

    public static boolean r(Context context, String str) {
        String j2 = j(context);
        if (j2 == null) {
            return false;
        }
        return new File(j2, str).exists();
    }

    public static boolean s(Context context, String str) {
        return new File(l(context), str).exists();
    }

    public static boolean t() {
        if (Build.VERSION.SDK_INT >= 30) {
            return true;
        }
        return false;
    }

    /* JADX WARN: Type inference failed for: r3v3, types: [i3.d] */
    public static void u(ArrayList arrayList, String str, final String str2) {
        Comparator comparingLong;
        Comparator reversed;
        if (str == null || a() == null) {
            return;
        }
        File file = new File(str);
        if (!file.isDirectory()) {
            System.out.println("The provided path is not a directory.");
            return;
        }
        File[] listFiles = file.listFiles(new FilenameFilter() { // from class: i3.c
            @Override // java.io.FilenameFilter
            public final boolean accept(File file2, String str3) {
                return str3.endsWith(str2);
            }
        });
        if (listFiles == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 24) {
            comparingLong = Comparator.comparingLong(new ToLongFunction() { // from class: i3.d
                @Override // java.util.function.ToLongFunction
                public final long applyAsLong(Object obj) {
                    return ((File) obj).lastModified();
                }
            });
            reversed = comparingLong.reversed();
            Arrays.sort(listFiles, reversed);
        } else {
            Arrays.sort(listFiles, new e());
        }
        arrayList.addAll(Arrays.asList(listFiles));
    }
}
