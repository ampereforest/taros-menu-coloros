package com.coui.appcompat.seekbar;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import com.coui.appcompat.seekbar.core.SeekBarState;

public class COUISeekBar extends View {
    public interface OnSeekBarChangeListener {
        void onStartTrackingTouch(COUISeekBar seekBar);
        void onProgressChanged(COUISeekBar seekBar, int progress, boolean fromUser);
        void onStopTrackingTouch(COUISeekBar seekBar);
    }

    public COUISeekBar(Context context) { super(context); }
    public void setMax(int max) {}
    public void setMin(int min) {}
    public void setProgress(int progress) {}
    public void setProgress(int progress, boolean isAnim) {}
    public void setProgress(int progress, boolean isAnim, boolean fromUser) {}
    public int getProgress() { return 0; }
    public void setIncrement(int inc) {}
    public void setMoveType(int t) {}
    public void setProgressContentDescription(String desc) {}
    public void setOnSeekBarChangeListener(OnSeekBarChangeListener l) {}
    public boolean useDragTransitionAnimation() { return true; }
    public void startClickTransitionAnim(MotionEvent event) {}
    protected float getTouchPrimaryCoordinate(MotionEvent event) { return 0f; }
    protected float getSeekBarLength() { return 0f; }
    protected boolean isVertical() { return false; }
    protected float getProgressStart() { return 0f; }
    protected float primaryToHorizontalAbsoluteScale(float coord, float len) { return 0f; }
    protected float interactionFloorScale() { return 0f; }
    protected SeekBarState getMState() { return new SeekBarState(); }
    protected int effectiveLowerBound() { return 0; }
}
