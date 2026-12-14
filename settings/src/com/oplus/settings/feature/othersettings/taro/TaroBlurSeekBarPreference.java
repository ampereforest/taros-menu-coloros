package com.oplus.settings.feature.othersettings.taro;

import android.content.Context;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;
import com.coui.appcompat.cardlist.COUICardListHelper;
import com.coui.appcompat.seekbar.COUISeekBar;
import com.oplus.settings.widget.SettingsSeekBar;

/**
 * 1:1 native COUI Blur Level slider directly inflating Settings > Sound & vibration's
 * exact volume_preference_layout (0x7f0e07ab) with SuperVolumeSeekbar / COUISeekBar,
 * matching SettingsVolumeSeekBarPreference card styling and ensuring zero edge clipping
 * during COUI elastic overscroll bounce at 0% and 100%.
 */
public final class TaroBlurSeekBarPreference extends Preference {
    private static final String TAG = "TaroCustomAbout";

    private static final int LAYOUT_VOLUME_PREF = 0x7f0e07ab;
    private static final int ID_CONTENT_VOLUME = 0x7f0b039e;
    private static final int ID_TITLE = 0x7f0b10cf;
    private static final int ID_PERCENT = 0x7f0b10ce;
    private static final int ID_ICON = 0x7f0b0890;
    private static final int ID_SEEKBAR = 0x7f0b0d2f;

    public interface OnBlurChangeListener {
        void onBlurChanged(int blurLevel);
    }

    private int mValue = 0;
    private OnBlurChangeListener mListener;
    private TextView mPercentTv;
    private SettingsSeekBar mSeekBar;

    public TaroBlurSeekBarPreference(Context ctx) {
        super(ctx);
        setKey("taro_custom_about_blur");
        setPersistent(false);
        setSelectable(false);
        setIconSpaceReserved(false);
        setLayoutResource(LAYOUT_VOLUME_PREF);
    }

    public void setOnBlurChangeListener(OnBlurChangeListener listener) {
        mListener = listener;
    }

    public void setValue(int value) {
        mValue = TaroCustomAboutPrefs.clampBlur(value);
        if (mPercentTv != null) {
            mPercentTv.setText(mValue + "%");
        }
        if (mSeekBar != null) {
            mSeekBar.setOnSeekBarChangeListener(null);
            mSeekBar.setProgressMax(100);
            mSeekBar.setSeekBarProgress(mValue);
            attachListener(mSeekBar);
        }
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        if (holder == null || holder.itemView == null) return;
        try {
            View itemView = holder.itemView;
            float d = itemView.getContext().getResources().getDisplayMetrics().density;

            // Match SettingsVolumeSeekBarPreference exact COUI card background & vertical padding
            try {
                int pos = COUICardListHelper.getPositionInGroup(this);
                COUICardListHelper.setItemCardBackground(itemView, pos);
            } catch (Throwable ignored) {}

            int padV = Math.round(16.0f * d);
            itemView.setPadding(itemView.getPaddingLeft(), padV, itemView.getPaddingRight(), padV);
            if (itemView instanceof ViewGroup) {
                ((ViewGroup) itemView).setClipChildren(false);
                ((ViewGroup) itemView).setClipToPadding(false);
            }

            View content = itemView.findViewById(ID_CONTENT_VOLUME);
            if (content instanceof ViewGroup) {
                ViewGroup cg = (ViewGroup) content;
                cg.setClipChildren(false);
                cg.setClipToPadding(false);
                cg.setPadding(0, 0, 0, 0);
            }

            View titleRaw = itemView.findViewById(ID_TITLE);
            if (titleRaw instanceof TextView) {
                ((TextView) titleRaw).setText("Blur level");
            }

            View pctRaw = itemView.findViewById(ID_PERCENT);
            if (pctRaw instanceof TextView) {
                mPercentTv = (TextView) pctRaw;
                mPercentTv.setVisibility(View.VISIBLE);
                mPercentTv.setText(mValue + "%");
            }

            View icon = itemView.findViewById(ID_ICON);
            if (icon != null) {
                icon.setVisibility(View.GONE);
            }

            View sbRaw = itemView.findViewById(ID_SEEKBAR);
            if (sbRaw instanceof SettingsSeekBar) {
                mSeekBar = (SettingsSeekBar) sbRaw;
                if (mSeekBar.getLayoutParams() instanceof RelativeLayout.LayoutParams) {
                    RelativeLayout.LayoutParams rlp = (RelativeLayout.LayoutParams) mSeekBar.getLayoutParams();
                    rlp.removeRule(RelativeLayout.END_OF);
                    rlp.addRule(RelativeLayout.ALIGN_PARENT_START);
                    rlp.addRule(RelativeLayout.ALIGN_PARENT_END);
                    rlp.setMarginStart(0);
                    rlp.setMarginEnd(0);
                    rlp.topMargin = Math.round(6.0f * d);
                    mSeekBar.setLayoutParams(rlp);
                }
                mSeekBar.setOnSeekBarChangeListener(null);
                mSeekBar.setProgressMax(100);
                mSeekBar.setSeekBarProgress(mValue);
                attachListener(mSeekBar);
            }
        } catch (Throwable t) {
            Log.w(TAG, "TaroBlurSeekBarPreference.onBindViewHolder failed", t);
        }
    }

    private void attachListener(SettingsSeekBar sb) {
        sb.setOnSeekBarChangeListener(new COUISeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(COUISeekBar seekBar, int progress, boolean fromUser) {
                int clamped = TaroCustomAboutPrefs.clampBlur(progress);
                if (clamped == mValue) return;
                mValue = clamped;
                if (mPercentTv != null) {
                    mPercentTv.setText(mValue + "%");
                }
                if (mListener != null) {
                    mListener.onBlurChanged(mValue);
                }
            }

            @Override
            public void onStartTrackingTouch(COUISeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(COUISeekBar seekBar) {}
        });
    }
}
