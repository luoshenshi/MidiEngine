package com.gamestar.opengl.components;

import android.content.res.Resources;
import android.util.Log;
import android.util.SparseArray;
import com.gamestar.opengl.GLPoint;
import com.gamestar.opengl.GLRect;
import com.gamestar.opengl.action.IAction;
import javax.microedition.khronos.opengles.GL10;

/* loaded from: classes.dex */
public class Node {
    private static final int ARRAY_CAPACITY_INCREMENT = 12;
    private static final int ARRAY_INITIAL_CAPACITY = 12;
    public static final int INVALID_ID = -1;
    private IAction mAction;
    float mAlpha;
    private SparseArray<Node> mChildMap;
    private Node[] mChildren;
    private int mChildrenCount;
    boolean mHidden;
    private int mId;
    private boolean mIsFinishedAction;
    LayoutType mLayoutType;
    private boolean mOrdered;
    GLRect mOriginRect;
    Node mParentNode;
    float mRatioHeight;
    float mRatioWidth;
    float mRatioX;
    float mRatioY;
    GLRect mRect;
    float mScaleX;
    float mScaleY;
    float mTranslateX;
    float mTranslateY;

    /* renamed from: com.gamestar.opengl.components.Node$1, reason: invalid class name */
    /* loaded from: classes.dex */
    public static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$gamestar$opengl$components$Node$LayoutType;

        static {
            int[] iArr = new int[LayoutType.values().length];
            $SwitchMap$com$gamestar$opengl$components$Node$LayoutType = iArr;
            try {
                iArr[LayoutType.MATCH_WIDTH.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$gamestar$opengl$components$Node$LayoutType[LayoutType.MATCH_HEIGHT.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$gamestar$opengl$components$Node$LayoutType[LayoutType.MATCH_PARENT.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$gamestar$opengl$components$Node$LayoutType[LayoutType.WRAP_CONTENT.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
        }
    }

    /* loaded from: classes.dex */
    public enum LayoutType {
        MATCH_WIDTH,
        MATCH_HEIGHT,
        WRAP_CONTENT,
        MATCH_PARENT
    }

    public Node() {
        this(0.0f, 0.0f, 1.0f, 1.0f);
    }

    private void removeChild(Node node) {
        int indexOfChild = indexOfChild(node);
        if (indexOfChild != -1) {
            removeChild(indexOfChild);
            this.mChildMap.remove(node.getId());
        }
    }

    private void updateRect() {
        this.mRect.setWidth(this.mOriginRect.getWidth() * this.mScaleX);
        this.mRect.setHeight(this.mOriginRect.getHeight() * this.mScaleY);
        this.mRect.setOrigin(this.mOriginRect.getX() + this.mTranslateX, this.mOriginRect.getY() + this.mTranslateY);
    }

    public void addChild(Node node) {
        if (node.mParentNode == null) {
            node.mParentNode = this;
            Node[] nodeArr = this.mChildren;
            int i10 = this.mChildrenCount;
            int length = nodeArr.length;
            if (i10 == length) {
                Node[] nodeArr2 = new Node[length + 12];
                this.mChildren = nodeArr2;
                System.arraycopy(nodeArr, 0, nodeArr2, 0, length);
                nodeArr = this.mChildren;
            }
            int i11 = this.mChildrenCount;
            this.mChildrenCount = i11 + 1;
            nodeArr[i11] = node;
            if (node.getId() != -1) {
                int id2 = node.getId();
                if (this.mChildMap.get(id2) == null) {
                    this.mChildMap.put(id2, node);
                    return;
                }
                throw new RuntimeException("子节点ID不能重复");
            }
            return;
        }
        throw new RuntimeException("此节点已经被添加到其它父元素了");
    }

    public void clearAction() {
        this.mTranslateX = 0.0f;
        this.mTranslateY = 0.0f;
        this.mScaleX = 1.0f;
        this.mScaleY = 1.0f;
        this.mAlpha = 1.0f;
    }

    public void destroy() {
        int i10 = this.mChildrenCount;
        Node[] nodeArr = this.mChildren;
        for (int i11 = 0; i11 < i10; i11++) {
            Node node = nodeArr[i11];
            if (node == null) {
                break;
            }
            node.mParentNode = null;
            node.destroy();
            nodeArr[i11] = null;
        }
        this.mChildrenCount = 0;
        this.mChildMap.clear();
    }

    public int getId() {
        return this.mId;
    }

    public GLPoint getOriginPoint() {
        return this.mOriginRect.getOrigin();
    }

    public final GLRect getOriginRect() {
        return this.mOriginRect;
    }

    public float getOriginX() {
        return this.mOriginRect.getX();
    }

    public float getOriginY() {
        return this.mOriginRect.getY();
    }

    public Node getParent() {
        return this.mParentNode;
    }

    public final GLRect getRect() {
        return this.mRect;
    }

    public float getScaleX() {
        return this.mScaleX;
    }

    public float getScaleY() {
        return this.mScaleY;
    }

    public float getTranslateX() {
        return this.mTranslateX;
    }

    public float getTranslateY() {
        return this.mTranslateY;
    }

    public int indexOfChild(Node node) {
        int i10 = this.mChildrenCount;
        Node[] nodeArr = this.mChildren;
        for (int i11 = 0; i11 < i10; i11++) {
            if (nodeArr[i11] == node) {
                return i11;
            }
        }
        return -1;
    }

    public boolean isFinishedAction() {
        if (this.mAction == null) {
            return true;
        }
        return false;
    }

    public boolean isHidden() {
        return this.mHidden;
    }

    public boolean isOrdered() {
        return this.mOrdered;
    }

    public void onDrawFrame(GL10 gl10, Resources resources, float f7) {
        if (this.mHidden) {
            return;
        }
        if (!this.mIsFinishedAction) {
            IAction iAction = this.mAction;
            if (iAction != null) {
                iAction.onUpdateDraw(this, f7);
                if (this.mAction.isFinished()) {
                    this.mIsFinishedAction = true;
                    this.mAction = null;
                }
            }
        } else {
            IAction iAction2 = this.mAction;
            if (iAction2 != null) {
                iAction2.onEndAction(this);
                this.mAction = null;
            }
        }
        int i10 = this.mChildrenCount;
        Node[] nodeArr = this.mChildren;
        if (this.mOrdered) {
            for (int i11 = 0; i11 < i10; i11++) {
                Node node = nodeArr[i11];
                if (node != null) {
                    node.onDrawFrame(gl10, resources, f7);
                } else {
                    return;
                }
            }
            return;
        }
        for (int i12 = i10 - 1; i12 >= 0; i12--) {
            Node node2 = nodeArr[i12];
            if (node2 != null) {
                node2.onDrawFrame(gl10, resources, f7);
            } else {
                return;
            }
        }
    }

    public void onSurfaceChanged(float x, float y, float width, float height) {
        float newX = x + (this.mRatioX * width);
        float newY = y + (this.mRatioY * height);
        float newWidth = 0;
        float newHeight = 0;
    
        switch (this.mLayoutType) {
            case MATCH_WIDTH:
                newWidth = this.mRatioWidth * width;
                newHeight = newWidth; // Assuming a square-like aspect ratio
                break;
            case MATCH_HEIGHT:
                newHeight = this.mRatioHeight * height;
                newWidth = newHeight; // Assuming a square-like aspect ratio
                break;
            case MATCH_PARENT:
                newWidth = width * this.mRatioWidth;
                newHeight = height * this.mRatioHeight;
                break;
            case WRAP_CONTENT:
                newWidth = this.mOriginRect.getWidth();
                newHeight = this.mOriginRect.getHeight();
                break;
            default:
                newWidth = 0;
                newHeight = 0;
                break;
        }
    
        this.mOriginRect.setRect(newX, newY, newWidth, newHeight);
        this.updateRect();
    
        for (int i = 0; i < this.mChildrenCount; i++) {
            Node child = this.mChildren[i];
            if (child != null) {
                child.onSurfaceChanged(newX, newY, newWidth, newHeight);
            }
        }
    }
    

    public void onSurfaceCreate(GL10 gl10, Resources resources) {
        int i10 = this.mChildrenCount;
        Node[] nodeArr = this.mChildren;
        for (int i11 = 0; i11 < i10; i11++) {
            Node node = nodeArr[i11];
            if (node != null) {
                node.onSurfaceCreate(gl10, resources);
            } else {
                return;
            }
        }
    }

    public void removeFromParent() {
        Node node = this.mParentNode;
        if (node != null) {
            node.removeChild(this);
            this.mParentNode = null;
        }
    }

    public void restore() {
        this.mScaleX = 1.0f;
        this.mScaleY = 1.0f;
        this.mTranslateX = 0.0f;
        this.mTranslateY = 0.0f;
        int i10 = this.mChildrenCount;
        Node[] nodeArr = this.mChildren;
        for (int i11 = 0; i11 < i10; i11++) {
            nodeArr[i11].restore();
        }
    }

    public void restoreScaleX() {
        this.mScaleX = 1.0f;
        int i10 = this.mChildrenCount;
        Node[] nodeArr = this.mChildren;
        for (int i11 = 0; i11 < i10; i11++) {
            nodeArr[i11].restoreScaleX();
        }
    }

    public void restoreScaleY() {
        this.mScaleY = 1.0f;
        int i10 = this.mChildrenCount;
        Node[] nodeArr = this.mChildren;
        for (int i11 = 0; i11 < i10; i11++) {
            nodeArr[i11].restoreScaleY();
        }
    }

    public void restoreTranslateX() {
        this.mTranslateX = 0.0f;
        int i10 = this.mChildrenCount;
        Node[] nodeArr = this.mChildren;
        for (int i11 = 0; i11 < i10; i11++) {
            nodeArr[i11].restoreTranslateX();
        }
    }

    public void restoreTranslateY() {
        this.mTranslateY = 0.0f;
        int i10 = this.mChildrenCount;
        Node[] nodeArr = this.mChildren;
        for (int i11 = 0; i11 < i10; i11++) {
            nodeArr[i11].restoreTranslateY();
        }
    }

    public void setAlpha(float f7) {
        if (f7 <= 1.0d && f7 >= 0.0f) {
            this.mAlpha = f7;
            return;
        }
        throw new RuntimeException("透明度取值范围只能在 0~1.0 之间");
    }

    public void setAnchorPoint(float f7, float f10) {
        this.mOriginRect.setAnchorPoint(f7, f10);
        this.mRect.setAnchorPoint(f7, f10);
    }

    public void setHeight(float f7) {
        setScaleY(f7 / this.mOriginRect.getHeight());
    }

    public void setHidden(boolean z10) {
        this.mHidden = z10;
    }

    public void setId(int i10) {
        this.mId = i10;
    }

    public void setLayoutType(LayoutType layoutType) {
        this.mLayoutType = layoutType;
    }

    public void setOrdered(boolean z10) {
        this.mOrdered = z10;
    }

    public final void setOriginHeight(float f7) {
        if (this.mLayoutType == LayoutType.WRAP_CONTENT) {
            this.mOriginRect.setHeight(f7);
        }
    }

    public final void setOriginWidth(float f7) {
        if (this.mLayoutType == LayoutType.WRAP_CONTENT) {
            this.mOriginRect.setWidth(f7);
        }
    }

    public void setRatioHeight(float f7) {
        this.mRatioHeight = f7;
    }

    public void setRatioWitdh(float f7) {
        this.mRatioWidth = f7;
    }

    public void setRatioX(float f7) {
        this.mRatioX = f7;
    }

    public void setRatioY(float f7) {
        this.mRatioY = f7;
    }

    public void setScale(float f7) {
        float f10 = f7 / this.mScaleX;
        float f11 = f7 / this.mScaleY;
        int i10 = this.mChildrenCount;
        Node[] nodeArr = this.mChildren;
        for (int i11 = 0; i11 < i10; i11++) {
            Node node = nodeArr[i11];
            if (node == null) {
                break;
            }
            node.setScaleX(node.getScaleX() * f10);
            node.setScaleY(node.getScaleY() * f11);
            float originX = ((node.getOriginX() + node.mTranslateX) - getOriginX()) - this.mTranslateX;
            node.setTranslateX((node.mTranslateX + (originX * f10)) - originX);
            float originY = ((node.getOriginY() + node.mTranslateY) - getOriginY()) - this.mTranslateY;
            node.setTranslateY((node.mTranslateY + (originY * f11)) - originY);
        }
        this.mScaleX = f7;
        this.mScaleY = f7;
        updateRect();
    }

    public void setScaleX(float f7) {
        float f10 = f7 / this.mScaleX;
        int i10 = this.mChildrenCount;
        Node[] nodeArr = this.mChildren;
        for (int i11 = 0; i11 < i10; i11++) {
            Node node = nodeArr[i11];
            if (node == null) {
                break;
            }
            node.setScaleX(node.getScaleX() * f10);
            float originX = ((node.getOriginX() + node.mTranslateX) - getOriginX()) - this.mTranslateX;
            node.setTranslateX((node.mTranslateX + (originX * f10)) - originX);
        }
        this.mScaleX = f7;
        updateRect();
        if (this.mLayoutType == LayoutType.MATCH_WIDTH) {
            setScaleY(f7);
        }
    }

    public void setScaleY(float f7) {
        float f10 = f7 / this.mScaleY;
        int i10 = this.mChildrenCount;
        Node[] nodeArr = this.mChildren;
        for (int i11 = 0; i11 < i10; i11++) {
            Node node = nodeArr[i11];
            if (node == null) {
                break;
            }
            node.setScaleY(node.getScaleY() * f10);
            float originY = ((node.getOriginY() + node.mTranslateY) - getOriginY()) - this.mTranslateY;
            node.setTranslateY((node.mTranslateY + (originY * f10)) - originY);
        }
        this.mScaleY = f7;
        updateRect();
        if (this.mLayoutType == LayoutType.MATCH_HEIGHT) {
            setScaleX(f7);
        }
    }

    public void setTranslateX(float f7) {
        float f10 = f7 - this.mTranslateX;
        int i10 = this.mChildrenCount;
        Node[] nodeArr = this.mChildren;
        for (int i11 = 0; i11 < i10; i11++) {
            Node node = nodeArr[i11];
            if (node == null) {
                break;
            }
            node.setTranslateX(node.mTranslateX + f10);
        }
        this.mTranslateX = f7;
        updateRect();
    }

    public void setTranslateY(float f7) {
        float f10 = f7 - this.mTranslateY;
        int i10 = this.mChildrenCount;
        Node[] nodeArr = this.mChildren;
        for (int i11 = 0; i11 < i10; i11++) {
            Node node = nodeArr[i11];
            if (node == null) {
                break;
            }
            node.setTranslateY(node.mTranslateY + f10);
        }
        this.mTranslateY = f7;
        updateRect();
    }

    public void setWidth(float f7) {
        setScaleX(f7 / this.mOriginRect.getWidth());
    }

    public void setX(float f7) {
        setTranslateX(f7 - this.mOriginRect.getX());
    }

    public void setY(float f7) {
        setTranslateY(f7 - this.mOriginRect.getY());
    }

    public void startAction(IAction iAction) {
        this.mIsFinishedAction = false;
        this.mAction = iAction;
        iAction.onStartAction(this);
    }

    public void stopAction() {
        this.mIsFinishedAction = true;
    }

    public void updateNode(Node node) {
        GLRect originRect = node.getOriginRect();
        onSurfaceChanged(originRect.getX(), originRect.getY(), originRect.getWidth(), originRect.getHeight());
    }

    public Node(float f7, float f10, float f11, float f12) {
        this.mRatioX = f7;
        this.mRatioY = f10;
        this.mRatioWidth = f11;
        this.mRatioHeight = f12;
        this.mScaleX = 1.0f;
        this.mScaleY = 1.0f;
        this.mTranslateX = 0.0f;
        this.mTranslateY = 0.0f;
        this.mAlpha = 1.0f;
        this.mChildren = new Node[12];
        this.mChildrenCount = 0;
        this.mChildMap = new SparseArray<>();
        this.mId = -1;
        this.mOriginRect = new GLRect(0.5f, 0.5f);
        this.mRect = new GLRect(0.5f, 0.5f);
        this.mLayoutType = LayoutType.MATCH_PARENT;
        this.mHidden = false;
        this.mOrdered = true;
        this.mIsFinishedAction = true;
    }

    public void setAnchorPoint(GLPoint gLPoint) {
        this.mOriginRect.setAnchorPoint(gLPoint);
        this.mRect.setAnchorPoint(gLPoint);
    }

    private void removeChild(int i10) {
        Node[] nodeArr = this.mChildren;
        int i11 = this.mChildrenCount;
        int length = nodeArr.length;
        if (i10 == i11 - 1) {
            int i12 = i11 - 1;
            this.mChildrenCount = i12;
            nodeArr[i12] = null;
        } else {
            if (i10 >= 0 && i10 < i11) {
                System.arraycopy(nodeArr, i10 + 1, nodeArr, i10, (i11 - i10) - 1);
                int i13 = this.mChildrenCount - 1;
                this.mChildrenCount = i13;
                nodeArr[i13] = null;
                return;
            }
            Log.e("OpenGL", "IndexOutOfBoundsException: size = " + i11 + ", index = " + i10);
        }
    }
}
