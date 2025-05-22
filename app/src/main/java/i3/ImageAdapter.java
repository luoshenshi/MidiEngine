package i3;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Gallery;
import android.widget.ImageView;

import com.gamestar.perfectpiano.R;
import com.gamestar.perfectpiano.ui.GalleryItemView;

/* compiled from: ImageAdapter.java */
/* loaded from: classes.dex */
public final class ImageAdapter extends BaseAdapter {

    /* renamed from: c, reason: collision with root package name */
    public final Context f28463c;

    /* renamed from: d, reason: collision with root package name */
    public final int[] f28464d;
    public final int[] e;

    /* renamed from: f, reason: collision with root package name */
    public final Bitmap[] f28465f;

    /* renamed from: g, reason: collision with root package name */
    public final int f28466g;

    /* renamed from: h, reason: collision with root package name */
    public final int f28467h;

    /* renamed from: i, reason: collision with root package name */
    public final int f28468i;

    public ImageAdapter(Context context, int[] iArr, int[] iArr2, int dimens) {
        int i10;
        this.f28463c = context;
        this.f28464d = iArr;
        this.e = iArr2;
        this.f28465f = new Bitmap[iArr.length];
        context.getResources().getDimension(R.dimen.nav_item_text);
        float dimension = context.getResources().getDimension(R.dimen.nav_item_space);
        float dimension2 = context.getResources().getDimension(R.dimen.reflection_gap);
        int b = (int) ((dimens - (dimension * 2.0f)) / 2.0f);
        this.f28466g = b;
        this.f28467h = (b / 4) + b + ((int) dimension2);
        if (false) {
            i10 = 40;
        } else {
            i10 = 10;
        }
        this.f28468i = i10;
    }

    @Override // android.widget.Adapter
    public final int getCount() {
        return Integer.MAX_VALUE;
    }

    @Override // android.widget.Adapter
    public final Object getItem(int i10) {
        return Integer.valueOf(i10);
    }

    @Override // android.widget.Adapter
    public final long getItemId(int i10) {
        return i10;
    }

    @Override // android.widget.Adapter
    public final View getView(int i10, View view, ViewGroup viewGroup) {
        GalleryItemView galleryItemView = (GalleryItemView) view;
        if (galleryItemView == null) {
            int[] iArr = this.e;
            int i11 = iArr[i10 % iArr.length];
            Context context = this.f28463c;
            galleryItemView = new GalleryItemView(context, context.getResources().getString(i11));
            galleryItemView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            int i12 = this.f28468i;
            galleryItemView.setPadding(i12, i12, i12, i12);
            galleryItemView.setLayoutParams(new Gallery.LayoutParams(this.f28466g, this.f28467h));
            galleryItemView.setBackgroundResource(R.drawable.ripple_grey_rect_drawable);
        }
        int[] iArr2 = this.f28464d;
        galleryItemView.setImageResource(iArr2[i10 % iArr2.length]);
        return galleryItemView;
    }
}
