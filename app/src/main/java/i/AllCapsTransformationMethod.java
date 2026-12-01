package i;

import android.content.Context;
import android.graphics.Rect;
import android.text.method.TransformationMethod;
import android.view.View;
import java.util.Locale;

/**
 * @param f28415c renamed from: c, reason: collision with root package name
 */ /* compiled from: AllCapsTransformationMethod.java */
/* loaded from: classes.dex */
public final class AllCapsTransformationMethod implements TransformationMethod {

    private final Locale f28415c;

    public AllCapsTransformationMethod(Context f28415c) {
        this.f28415c = f28415c.getResources().getConfiguration().locale;
    }

    @Override // android.text.method.TransformationMethod
    public CharSequence getTransformation(CharSequence charSequence, View view) {
        if (charSequence != null) {
            return charSequence.toString().toUpperCase(this.f28415c);
        }
        return null;
    }

    @Override // android.text.method.TransformationMethod
    public void onFocusChanged(View view, CharSequence charSequence, boolean z10, int i10, Rect rect) {
    }
}
