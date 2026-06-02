package com.gamestar.opengl.components;

import android.content.Context;
import android.content.res.Resources;
import android.util.SparseIntArray;
import com.gamestar.opengl.utils.GLUtils;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import javax.microedition.khronos.opengles.GL10;
import javax.xml.parsers.SAXParserFactory;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

/* loaded from: classes.dex */
public class SpriteImageCache extends DefaultHandler {
    private static SpriteImageCache mSpriteImageCache;
    private static final SparseIntArray mTextureIds = new SparseIntArray();
    private int mFramesFlag;
    private Image mImage;
    private Map<String, Image> mImagesMap;
    private String mKeyFlag;
    private boolean mKeyOpen;
    private String mPictureName = null;
    private float[] mPictureSize;
    private boolean mRotatedFlag;
    private boolean mStringOpen;

    private SpriteImageCache() {
    }

    public static void addImageCache(Context context, String str) {
        try {
            if (mSpriteImageCache != null) {
                return;
            }
            mSpriteImageCache = new SpriteImageCache();
            SAXParserFactory.newInstance().newSAXParser().parse(context.getAssets().open(str), mSpriteImageCache);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void clearTextrueIds() {
        SparseIntArray sparseIntArray = mTextureIds;
        if (sparseIntArray != null) {
            sparseIntArray.clear();
        }
    }

    public static void destroy() {
        SpriteImageCache spriteImageCache = mSpriteImageCache;
        if (spriteImageCache != null) {
            spriteImageCache.release();
            mSpriteImageCache = null;
        }
        clearTextrueIds();
    }

    public static SpriteImageCache getInstance() {
        return mSpriteImageCache;
    }

    public static int getTextureId(int i10) {
        return mTextureIds.get(i10);
    }

    private void release() {
        this.mImagesMap.clear();
        this.mImagesMap = null;
    }

    @Override // org.xml.sax.helpers.DefaultHandler, org.xml.sax.ContentHandler
    public void characters(char[] cArr, int i10, int i11) throws SAXException {
        if (!this.mKeyOpen && !this.mStringOpen) {
            return;
        }
        String str = new String(cArr, i10, i11);
        if ("frames".equals(str)) {
            this.mFramesFlag = 0;
        } else if ("metadata".equals(str)) {
            this.mFramesFlag = 1;
        }
        int i12 = this.mFramesFlag;
        if (i12 == 0) {
            if (str.endsWith(".png")) {
                Image image = this.mImage;
                if (image != null) {
                    this.mImagesMap.put(image.getName(), this.mImage);
                }
                this.mImage = new Image(str);
                this.mKeyFlag = null;
            } else if ("frame".equals(this.mKeyFlag)) {
                this.mImage.setFrame(GLUtils.stringToSize(str));
            } else if ("offset".equals(this.mKeyFlag)) {
                this.mImage.setOffset(GLUtils.stringToPoint(str));
            } else if ("rotated".equals(str)) {
                this.mRotatedFlag = true;
            } else if ("sourceColorRect".equals(this.mKeyFlag)) {
                this.mImage.setSourceColorRect(GLUtils.stringToSize(str));
            } else if ("sourceSize".equals(this.mKeyFlag)) {
                this.mImage.setSourceSize(GLUtils.stringToPoint(str));
            }
        } else if (i12 == 1) {
            Image image2 = this.mImage;
            if (image2 != null) {
                this.mImagesMap.put(image2.getName(), this.mImage);
                this.mImage = null;
            }
            if ("realTextureFileName".equals(this.mKeyFlag)) {
                this.mPictureName = str;
            } else if ("size".equals(this.mKeyFlag)) {
                this.mPictureSize = GLUtils.stringToPoint(str);
                this.mFramesFlag = -1;
            }
        } else {
            return;
        }
        this.mKeyFlag = str;
    }

    @Override // org.xml.sax.helpers.DefaultHandler, org.xml.sax.ContentHandler
    public void endDocument() throws SAXException {
        this.mImage = null;
    }

    @Override // org.xml.sax.helpers.DefaultHandler, org.xml.sax.ContentHandler
    public void endElement(String str, String str2, String str3) throws SAXException {
        if ("key".equals(str2)) {
            this.mKeyOpen = false;
        }
        if ("string".equals(str2)) {
            this.mStringOpen = false;
        }
    }

    public Image getImageForName(String str) {
        return this.mImagesMap.get(str);
    }

    public String getPictureName() {
        return this.mPictureName;
    }

    public float[] getPictureSize() {
        return this.mPictureSize;
    }

    public void setPictureTextureId(int i10) {
        Iterator<Map.Entry<String, Image>> it = this.mImagesMap.entrySet().iterator();
        while (it.hasNext()) {
            it.next().getValue().setTextureId(i10);
        }
    }

    @Override // org.xml.sax.helpers.DefaultHandler, org.xml.sax.ContentHandler
    public void startDocument() throws SAXException {
        Map<String, Image> map = this.mImagesMap;
        if (map != null) {
            if (!map.isEmpty()) {
                this.mImagesMap.clear();
            }
        } else {
            this.mImagesMap = new HashMap();
        }
        this.mKeyFlag = null;
        this.mFramesFlag = 0;
        this.mRotatedFlag = false;
        this.mPictureName = null;
    }

    @Override // org.xml.sax.helpers.DefaultHandler, org.xml.sax.ContentHandler
    public void startElement(String str, String str2, String str3, Attributes attributes) throws SAXException {
        if ("key".equals(str2)) {
            this.mKeyOpen = true;
        }
        if ("string".equals(str2)) {
            this.mStringOpen = true;
        }
        if (this.mRotatedFlag) {
            this.mImage.setRotated(Boolean.valueOf(str2).booleanValue());
            this.mRotatedFlag = false;
        }
    }

    public static int getTextureId(GL10 gl10, Resources resources, int i10) {
        int i11 = mTextureIds.get(i10);
        if (i11 != 0) {
            return i11;
        }
        int loadTexture = GLUtils.loadTexture(gl10, resources, i10);
        mTextureIds.put(i10, loadTexture);
        return loadTexture;
    }
}
