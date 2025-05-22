package com.chengtao.pianoview.entity;

import android.graphics.Rect;
import android.graphics.drawable.Drawable;

public class PianoKey {
    // 类型[黑键、白键]
    private Piano.PianoKeyType type;
    // 音乐类型[DO, RE, MI, FA, SO, LA, SI]
    private Piano.PianoVoice voice;
    // 所属组
    private int group;
    // 所属组下的位置
    private int positionOfGroup;
    // 图案
    private Drawable keyDrawable;
    // 音乐ID
    private int voiceId;
    // 标志，是否被点击，默认未点击
    private boolean isPressed;
    // 钢琴键的所占区域
    private Rect[] areaOfKey;
    // 音名（针对白键）
    private String letterName;
    // 被点击的手指的下标
    private int fingerID = -1;
    // 是否被滑动离开
    private boolean slidOff = false;

    public Piano.PianoKeyType getType() {
        return type;
    }

    public void setType(Piano.PianoKeyType type) {
        this.type = type;
    }

    public Piano.PianoVoice getVoice() {
        return voice;
    }

    public void setVoice(Piano.PianoVoice voice) {
        this.voice = voice;
    }

    public int getGroup() {
        return group;
    }

    public void setGroup(int group) {
        this.group = group;
    }

    public int getPositionOfGroup() {
        return positionOfGroup;
    }

    public void setPositionOfGroup(int positionOfGroup) {
        this.positionOfGroup = positionOfGroup;
    }

    public Drawable getKeyDrawable() {
        return keyDrawable;
    }

    public void setKeyDrawable(Drawable keyDrawable) {
        this.keyDrawable = keyDrawable;
    }

    public int getVoiceId() {
        return voiceId;
    }

    public void setVoiceId(int voiceId) {
        this.voiceId = voiceId;
    }

    public boolean isPressed() {
        return isPressed;
    }

    public void setPressed(boolean pressed) {
        isPressed = pressed;
    }

    public Rect[] getAreaOfKey() {
        return areaOfKey;
    }

    public void setAreaOfKey(Rect[] areaOfKey) {
        this.areaOfKey = areaOfKey;
    }

    public String getLetterName() {
        return letterName;
    }

    public void setLetterName(String letterName) {
        this.letterName = letterName;
    }

    public boolean contains(int x, int y) {
        for (Rect area : areaOfKey) {
            if (area != null && area.contains(x, y)) {
                return true;
            }
        }
        return false;
    }

    public void resetFingerID() {
        fingerID = -1;
        slidOff = false; // Reset slide-off flag when releasing key
    }

    public void setFingerID(int fingerIndex) {
        this.fingerID = fingerIndex;
    }

    public int getFingerID() {
        return fingerID;
    }

    public boolean isSlidOff() {
        return slidOff;
    }

    public void setSlidOff(boolean slidOff) {
        this.slidOff = slidOff;
    }
}
