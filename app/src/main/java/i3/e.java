package i3;

import java.io.File;
import java.util.Comparator;

/* compiled from: FileOperationHelper.java */
/* loaded from: classes.dex */
public final class e implements Comparator<File> {
    @Override // java.util.Comparator
    public final int compare(File file, File file2) {
        long lastModified = file.lastModified();
        long lastModified2 = file2.lastModified();
        if (lastModified < lastModified2) {
            return 1;
        }
        if (lastModified > lastModified2) {
            return -1;
        }
        return 0;
    }
}
