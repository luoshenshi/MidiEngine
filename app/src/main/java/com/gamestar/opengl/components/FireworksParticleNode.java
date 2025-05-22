package com.gamestar.opengl.components;

import com.gamestar.opengl.GLPoint;
import com.gamestar.opengl.GLSize;
import com.gamestar.opengl.components.Node;
import com.gamestar.opengl.utils.GLUtils;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class FireworksParticleNode extends ParticleNode {
    private ArrayList<Cell> mCells;

    /* loaded from: classes.dex */
    public class Cell {
        float endAlpha;
        float endScale;
        SpriteNode node;
        float startAlpha;
        float startScale;
        GLPoint point = new GLPoint();
        GLPoint startPoint = new GLPoint();
        GLPoint centerPoint = new GLPoint();
        GLPoint endPoint = new GLPoint();

        public Cell(SpriteNode spriteNode) {
            this.node = spriteNode;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void forceUpdate() {
            this.node.setAlpha(this.startAlpha);
            this.node.setScale(this.startScale);
            this.node.setX(this.startPoint.f9934x);
            this.node.setY(this.startPoint.f9935y);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void onUpdate(float f7) {
            SpriteNode spriteNode = this.node;
            float f10 = this.startAlpha;
            spriteNode.setAlpha(((this.endAlpha - f10) * f7) + f10);
            SpriteNode spriteNode2 = this.node;
            float f11 = this.startScale;
            spriteNode2.setScale(((this.endScale - f11) * f7) + f11);
            GLUtils.getBezierPoint(this.point, f7, this.startPoint, this.centerPoint, this.endPoint);
            this.node.setX(this.point.f9934x);
            this.node.setY(this.point.f9935y);
        }
    }

    public FireworksParticleNode() {
        init();
    }

    private void calculate() {
        boolean z10;
        GLSize size = this.mRect.getSize();
        float f7 = size.width;
        float f10 = size.height;
        float sqrt = ((float) Math.sqrt((f10 * f10) + (f7 * f7))) / 3.0f;
        float left = (f7 / 2.0f) + this.mRect.getLeft();
        float top = this.mRect.getTop() + f10;
        for (int i10 = 0; i10 < this.maxParticleCount; i10++) {
            Cell cell = this.mCells.get(i10);
            SpriteNode spriteNode = cell.node;
            if (i10 > this.particleCount - 1) {
                z10 = true;
            } else {
                z10 = false;
            }
            spriteNode.setHidden(z10);
            cell.startAlpha = randomFloat(this.startAlphaVar) + this.startAlpha;
            cell.endAlpha = randomFloat(this.endAlphaVar) + this.endAlpha;
            cell.startScale = randomFloat(this.startScaleVar) + this.startScale;
            cell.endScale = randomFloatAbs(this.endScaleVar) + this.endScale;
            cell.startPoint.f9934x = randomFloat(this.startRangeX) + left;
            cell.startPoint.f9935y = randomFloat(this.startRangeY) + top;
            double randomDoubleAbs = randomDoubleAbs(this.angleRange);
            float randomFloat = randomFloat(sqrt);
            double cos = (float) (Math.cos(randomDoubleAbs) * (randomFloat + (0.75f * sqrt)));
            float sin = (float) (Math.sin(randomDoubleAbs) * cos);
            float cos2 = (float) (Math.cos(randomDoubleAbs) * cos);
            if (randomT() == 1) {
                float f11 = left + sin;
                cell.endPoint.f9934x = f11;
                cell.centerPoint.f9934x = f11 - (sin / 2.0f);
            } else {
                float f12 = left - sin;
                cell.endPoint.f9934x = f12;
                cell.centerPoint.f9934x = (sin / 2.0f) + f12;
            }
            float f13 = top - cos2;
            cell.endPoint.f9935y = f13;
            cell.centerPoint.f9935y = f13 - (cos2 * 0.36f);
            cell.forceUpdate();
        }
    }

    private void init() {
        setAnchorPoint(0.5f, 1.0f);
        this.mCells = new ArrayList<>();
        this.startAlpha = 1.0f;
        this.startAlphaVar = 0.0f;
        this.endAlpha = 0.75f;
        this.endAlphaVar = 0.0f;
        this.startScale = 1.0f;
        this.startScaleVar = 0.0f;
        this.endScale = 0.01f;
        this.endScaleVar = 0.3f;
        this.startRangeX = 0.0f;
        this.startRangeY = 0.0f;
        this.angleRange = 1.5707963267948966d;
        this.maxParticleCount = 9;
        this.particleCount = 9;
        this.duration = 600.0f;
    }

    @Override // com.gamestar.opengl.components.ParticleNode
    public void onFinshed() {
        for (int i10 = 0; i10 < this.particleCount; i10++) {
            this.mCells.get(i10).node.setHidden(true);
        }
        if (this.isAutoRemove) {
            removeFromParent();
        }
    }

    @Override // com.gamestar.opengl.components.ParticleNode
    public void onUpdate(float f7) {
        float size = this.mCells.size();
        for (int i10 = 0; i10 < size; i10++) {
            Cell cell = this.mCells.get(i10);
            if (!cell.node.isHidden()) {
                cell.onUpdate(f7);
            }
        }
    }

    @Override // com.gamestar.opengl.components.ParticleNode
    public void restart() {
        super.restart();
        calculate();
    }

    @Override // com.gamestar.opengl.components.ParticleNode
    public void setImageId(int i10) {
        if (i10 == this.imageId) {
            return;
        }
        super.setImageId(i10);
        float size = this.mCells.size();
        for (int i11 = 0; i11 < size; i11++) {
            this.mCells.get(i11).node.setImageResource(i10);
        }
    }

    @Override // com.gamestar.opengl.components.ParticleNode
    public void setImageName(String str) {
        if (str.equals(this.imageName)) {
            return;
        }
        super.setImageName(str);
        float size = this.mCells.size();
        for (int i10 = 0; i10 < size; i10++) {
            this.mCells.get(i10).node.setImageName(str);
        }
    }

    @Override // com.gamestar.opengl.components.Node
    public void setScale(float f7) {
        super.setScale(f7);
        if (f7 > this.endScale) {
            this.startScale = f7;
        }
    }

    @Override // com.gamestar.opengl.components.ParticleNode
    public void start() {
        SpriteNode spriteNode;
        if (this.hasStarted) {
            restart();
            return;
        }
        super.start();
        for (int i10 = 0; i10 < this.maxParticleCount; i10++) {
            String str = this.imageName;
            if (str != null) {
                spriteNode = new SpriteNode(str);
            } else {
                spriteNode = new SpriteNode(this.imageId);
            }
            spriteNode.setAnchorPoint(0.5f, 1.0f);
            spriteNode.setLayoutType(LayoutType.MATCH_WIDTH);
            spriteNode.setRatioWitdh(0.236f);
            spriteNode.setRatioX(0.5f);
            spriteNode.setRatioY(1.0f);
            spriteNode.updateNode(this);
            addChild(spriteNode);
            this.mCells.add(new Cell(spriteNode));
        }
        calculate();
    }

    public FireworksParticleNode(float f7, float f10, float f11, float f12) {
        super(f7, f10, f11, f12);
        init();
    }
}
