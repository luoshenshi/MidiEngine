package com.gamestar.opengl.action;

import android.view.animation.Interpolator;
import com.gamestar.opengl.components.Node;

/* loaded from: classes.dex */
public interface IAction {
    boolean isFinished();

    void onEndAction(Node node);

    void onStartAction(Node node);

    void onUpdateDraw(Node node, float f7);

    void setActionListener(ActionListener actionListener);

    void setDuration(float f7);

    void setInterpolator(Interpolator interpolator);
}
