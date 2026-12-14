package com.oplus.settings.feature.othersettings.taro;

import android.content.Context;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;
import com.coui.appcompat.cardlist.COUICardListHelper;
import com.coui.appcompat.chip.COUIChip;

/**
 * 1:1 Native ColorOS Color Wheel preference card for "ColorOS" text/logo color,
 * directly inflating Settings.apk's screen_color_temperature_ball_layout (0x7f0e0583)
 * and reusing the exact native ColorOS wheel + ring bitmaps and native COUIChip "Default" pill.
 */
public final class TaroColorWheelPreference extends Preference {
    private static final String TAG = "TaroCustomAbout";
    private static final String WHEEL_TAG = "taro_color_wheel_view";

    // Exact Settings.apk IDs from res/layout/screen_color_temperature_ball_layout.xml (0x7f0e0583)
    private static final int LAYOUT_COLOR_WHEEL_CARD = 0x7f0e0583;
    private static final int ID_NATIVE_BALL = 0x7f0b0cc7;
    private static final int ID_OPTION_ROW = 0x7f0b0cc8;
    private static final int ID_CHIP_COOL = 0x7f0b0cd9;
    private static final int ID_CHIP_DEFAULT = 0x7f0b0cc9;
    private static final int ID_CHIP_WARM = 0x7f0b0cc6;
    private static final int STR_DEFAULT = 0x7f152ccf;

    public interface OnColorChangeListener {
        void onColorChanged(int argb);
    }

    private int mColor = TaroCustomAboutPrefs.DEFAULT_COLOROS_COLOR;
    private OnColorChangeListener mListener;
    private TaroColorWheelView mWheelView;
    private COUIChip mDefaultChip;

    public TaroColorWheelPreference(Context ctx) {
        super(ctx);
        setKey("taro_custom_about_color_wheel");
        setPersistent(false);
        setSelectable(false);
        setIconSpaceReserved(false);
        setLayoutResource(LAYOUT_COLOR_WHEEL_CARD);
    }

    public void setOnColorChangeListener(OnColorChangeListener listener) {
        mListener = listener;
    }

    public void setColor(int argb, boolean animate) {
        mColor = TaroCustomAboutPrefs.normalizeColor(argb);
        if (mWheelView != null) {
            mWheelView.setColor(mColor, animate);
        }
        syncDefaultChip();
    }

    private void syncDefaultChip() {
        if (mDefaultChip != null) {
            boolean isDef = (mColor == TaroCustomAboutPrefs.DEFAULT_COLOROS_COLOR);
            mDefaultChip.setChecked(isDef);
        }
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        if (holder == null || holder.itemView == null) return;
        try {
            View itemView = holder.itemView;
            Context ctx = itemView.getContext();

            // Exact native COUI rounded card background matching ScreenColorTemperateBallPreference
            try {
                int pos = COUICardListHelper.getPositionInGroup(this);
                COUICardListHelper.setItemCardBackground(itemView, pos);
            } catch (Throwable ignored) {}

            // Swap native ScreenColorTemperateBall in-place with our non-Settings.System-mutating
            // TaroColorWheelView (pixel-identical native wheel & ring bitmaps, exact 250dp metrics)
            View existingWheel = itemView.findViewWithTag(WHEEL_TAG);
            if (existingWheel instanceof TaroColorWheelView) {
                mWheelView = (TaroColorWheelView) existingWheel;
            } else {
                View origBall = itemView.findViewById(ID_NATIVE_BALL);
                if (origBall != null && origBall.getParent() instanceof ViewGroup) {
                    ViewGroup parent = (ViewGroup) origBall.getParent();
                    int idx = parent.indexOfChild(origBall);
                    ViewGroup.LayoutParams lp = origBall.getLayoutParams();
                    parent.removeViewAt(idx);
                    mWheelView = new TaroColorWheelView(ctx);
                    mWheelView.setTag(WHEEL_TAG);
                    mWheelView.setId(ID_NATIVE_BALL);
                    parent.addView(mWheelView, idx, lp);
                }
            }

            if (mWheelView != null) {
                mWheelView.setColor(mColor, false);
                mWheelView.setOnColorSelectedListener((argb, fromUser) -> {
                    mColor = TaroCustomAboutPrefs.normalizeColor(argb);
                    syncDefaultChip();
                    if (mListener != null) {
                        mListener.onColorChanged(mColor);
                    }
                });
            }

            // Show ONLY the native "Default" COUIChip pill centered underneath the color wheel
            View row = itemView.findViewById(ID_OPTION_ROW);
            if (row instanceof LinearLayout) {
                ((LinearLayout) row).setGravity(Gravity.CENTER_HORIZONTAL);
            }
            View cool = itemView.findViewById(ID_CHIP_COOL);
            if (cool != null) cool.setVisibility(View.GONE);
            View warm = itemView.findViewById(ID_CHIP_WARM);
            if (warm != null) warm.setVisibility(View.GONE);

            View defRaw = itemView.findViewById(ID_CHIP_DEFAULT);
            if (defRaw instanceof COUIChip) {
                mDefaultChip = (COUIChip) defRaw;
                mDefaultChip.setVisibility(View.VISIBLE);
                try {
                    mDefaultChip.setText(ctx.getString(STR_DEFAULT));
                } catch (Throwable ignored) {
                    mDefaultChip.setText("Default");
                }
                if (mDefaultChip.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) mDefaultChip.getLayoutParams();
                    mlp.width = ViewGroup.LayoutParams.WRAP_CONTENT;
                    mlp.setMarginStart(0);
                    mlp.setMarginEnd(0);
                    mDefaultChip.setLayoutParams(mlp);
                }
                syncDefaultChip();
                mDefaultChip.setOnClickListener(v -> {
                    mColor = TaroCustomAboutPrefs.DEFAULT_COLOROS_COLOR;
                    if (mWheelView != null) {
                        mWheelView.setColor(mColor, true);
                    }
                    syncDefaultChip();
                    if (mListener != null) {
                        mListener.onColorChanged(mColor);
                    }
                });
            }
        } catch (Throwable t) {
            Log.w(TAG, "TaroColorWheelPreference.onBindViewHolder failed", t);
        }
    }
}
