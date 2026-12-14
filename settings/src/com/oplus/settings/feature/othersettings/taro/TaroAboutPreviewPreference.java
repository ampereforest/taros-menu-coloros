package com.oplus.settings.feature.othersettings.taro;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;
import com.oplus.settings.utils.CustomizeFeatureUtils;
import com.oplus.settings.utils.OplusDeviceInfoUtils;
import com.oplus.settings.widget.preference.NewAboutCardHelper;
import java.io.File;

/**
 * 1:1 native live preview of Settings > About device card:
 *  - Inflates Settings.apk's exact about_device_ota_item_phone (0x7f0e0030)
 *  - Renders exact native ColorOS 17 default animated orb banner (ColorOS1506.mp4 + 0x7f080771)
 *    whenever no custom media is active (zero hand-drawn static gradients!)
 *  - Shares NewAboutCardHelper.applyCardPresentation() 1:1 for BOTH classic and
 *    "New about device card" layouts, hide toggles, and live ColorOS text/logo color tint.
 */
public final class TaroAboutPreviewPreference extends Preference {
    private static final String TAG = "TaroCustomAbout";
    private static final String LAYER_TAG = "taro_preview_media_layer";

    private static final int LAYOUT_ABOUT_OTA_PHONE = 0x7f0e0030;
    private static final int ID_VIDEO_CLIP_CONTAINER = 0x7f0b001e;
    private static final int ID_TOP_BG = 0x7f0b001a;
    private static final int ID_TOP_VIDEO_BG = 0x7f0b001b;
    private static final int ID_EASTER_EGG_VIDEO = 0x7f0b0017;
    private static final int ID_TOP_ANIM_BG = 0x7f0b0019;
    private static final int ID_TOP_VIDEO_MASK = 0x7f0b001d;
    private static final int ID_EASTER_EGG_LOGO = 0x7f0b0372;
    private static final int ID_COLOROS_LOGO = 0x7f0b0373;
    private static final int ID_VERSION_ROW = 0x7f0b0476;
    private static final int ID_VERSION_TEXT = 0x7f0b0971;
    private static final int ID_AI_TEXT = 0x7f0b0970;
    private static final int ID_UPDATE_TXT = 0x7f0b1069;
    private static final int ID_UPDATE_FIND = 0x7f0b1068;

    private static final int STR_VERSION_UP_TO_DATE = 0x7f15006b;
    private static final int COLOR_PILL_TEXT = 0x7f0600ca;

    private static final int PHONE_CARD_HEIGHT_DP = 328;
    private static final int PHONE_LOGO_MARGIN_TOP_DP = 104;
    private static final int BUILD_NUMBER_MARGIN_TOP_DP = -10;
    private static final int PHONE_UPDATE_BOTTOM_MARGIN_DP = 40;

    private String mType = TaroCustomAboutPrefs.TYPE_NONE;
    private File mFile = null;
    private int mBlur = 0;
    private boolean mAudio = false;
    private long mVer = 0L;
    private boolean mNewCardEnabled = false;
    private boolean mHideColorOs = false;
    private boolean mHideVersion = false;
    private boolean mHideUpdate = false;
    private int mColorOsColor = TaroCustomAboutPrefs.DEFAULT_COLOROS_COLOR;

    private View mBoundItemView;
    private CustomAboutMediaView mMediaView;
    private Button mUpdatePillBtn;
    private TextView mUpdateTxtView;

    public TaroAboutPreviewPreference(Context ctx) {
        super(ctx);
        setKey("taro_custom_about_preview");
        setPersistent(false);
        setSelectable(false);
        setIconSpaceReserved(false);
        setLayoutResource(LAYOUT_ABOUT_OTA_PHONE);
    }

    public void setDraftState(String type, File file, int blur, boolean audio, long ver,
                              boolean newCardEnabled,
                              boolean hideColorOs, boolean hideVersion, boolean hideUpdate,
                              int colorOsColor) {
        mType = type != null ? type : TaroCustomAboutPrefs.TYPE_NONE;
        mFile = file;
        mBlur = TaroCustomAboutPrefs.clampBlur(blur);
        mAudio = audio;
        mVer = ver;
        mNewCardEnabled = newCardEnabled;
        mHideColorOs = hideColorOs;
        mHideVersion = hideVersion;
        mHideUpdate = hideUpdate;
        mColorOsColor = TaroCustomAboutPrefs.normalizeColor(colorOsColor);
        applyMediaToBoundView();
        applyPresentationToBoundViews();
    }

    public void updateBlur(int blur) {
        mBlur = TaroCustomAboutPrefs.clampBlur(blur);
        if (mMediaView != null) {
            mMediaView.setBlurLevel(mBlur);
        }
    }

    public void updateAudio(boolean audio) {
        mAudio = audio;
        if (mMediaView != null) {
            mMediaView.setAudioEnabled(mAudio);
        }
    }

    public void updateVisibility(boolean hideColorOs, boolean hideVersion, boolean hideUpdate) {
        mHideColorOs = hideColorOs;
        mHideVersion = hideVersion;
        mHideUpdate = hideUpdate;
        applyPresentationToBoundViews();
    }

    public void updateNewCardMode(boolean newCardEnabled) {
        mNewCardEnabled = newCardEnabled;
        applyPresentationToBoundViews();
    }

    public void updateColorOsColor(int color) {
        mColorOsColor = TaroCustomAboutPrefs.normalizeColor(color);
        applyPresentationToBoundViews();
    }

    public void resumePlayback() {
        if (mMediaView != null) mMediaView.resumePlayback();
    }

    public void pausePlayback() {
        if (mMediaView != null) mMediaView.pausePlayback();
    }

    public void releasePlayer() {
        if (mMediaView != null) mMediaView.releasePlayer();
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        if (holder == null || holder.itemView == null) return;
        try {
            View itemView = holder.itemView;
            mBoundItemView = itemView;
            Context ctx = itemView.getContext();
            float d = ctx.getResources().getDisplayMetrics().density;

            // 1. Exact 328dp card height matching AboutDeviceOtaUpdatePreference on phones
            ViewGroup.LayoutParams rootLp = itemView.getLayoutParams();
            if (rootLp != null) {
                rootLp.height = Math.round(PHONE_CARD_HEIGHT_DP * d);
                itemView.setLayoutParams(rootLp);
            }
            itemView.setClickable(false);
            itemView.setFocusable(false);

            // 2. Suppress stock unused layers inside about_device_ota_item_phone
            hideView(itemView.findViewById(ID_TOP_BG));
            hideView(itemView.findViewById(ID_TOP_VIDEO_BG));
            hideView(itemView.findViewById(ID_EASTER_EGG_VIDEO));
            hideView(itemView.findViewById(ID_TOP_ANIM_BG));
            hideView(itemView.findViewById(ID_TOP_VIDEO_MASK));
            hideView(itemView.findViewById(ID_EASTER_EGG_LOGO));
            hideView(itemView.findViewById(ID_AI_TEXT));

            // 3. Mount CustomAboutMediaView inside native mVideoClipContainer (0x7f0b001e)
            View clipRaw = itemView.findViewById(ID_VIDEO_CLIP_CONTAINER);
            if (clipRaw instanceof ViewGroup) {
                ViewGroup clip = (ViewGroup) clipRaw;
                View existing = clip.findViewWithTag(LAYER_TAG);
                if (existing instanceof CustomAboutMediaView) {
                    mMediaView = (CustomAboutMediaView) existing;
                } else {
                    if (existing != null) clip.removeView(existing);
                    mMediaView = new CustomAboutMediaView(ctx, true);
                    mMediaView.setTag(LAYER_TAG);
                    clip.addView(mMediaView, new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT));
                }
            }

            // 4. Exact ColorOS logo metrics (0x7f0b0373, marginTop=104dp, official @0x7f080800)
            View logoView = itemView.findViewById(ID_COLOROS_LOGO);
            if (logoView != null && logoView.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) logoView.getLayoutParams();
                mlp.topMargin = Math.round(PHONE_LOGO_MARGIN_TOP_DP * d);
                logoView.setLayoutParams(mlp);
            }

            // 5. Exact OS version metrics (0x7f0b0476 topMargin=-10dp, 0x7f0b0971 textSize=16dp)
            View verRow = itemView.findViewById(ID_VERSION_ROW);
            if (verRow != null && verRow.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) verRow.getLayoutParams();
                mlp.topMargin = Math.round(BUILD_NUMBER_MARGIN_TOP_DP * d);
                verRow.setLayoutParams(mlp);
            }
            View verRaw = itemView.findViewById(ID_VERSION_TEXT);
            if (verRaw instanceof TextView) {
                TextView tv = (TextView) verRaw;
                tv.setText(resolveOsVersion());
                tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, 16.0f * d);
                if (tv.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) tv.getLayoutParams();
                    mlp.topMargin = 0;
                    tv.setLayoutParams(mlp);
                }
            }

            // 6. Exact native "Version up to date" glass pill (COUIButton 0x7f0b1068)
            View updTxtRaw = itemView.findViewById(ID_UPDATE_TXT);
            mUpdateTxtView = (updTxtRaw instanceof TextView) ? (TextView) updTxtRaw : null;
            if (mUpdateTxtView != null) {
                mUpdateTxtView.setVisibility(View.GONE);
            }
            View pillRaw = itemView.findViewById(ID_UPDATE_FIND);
            if (pillRaw instanceof Button) {
                mUpdatePillBtn = (Button) pillRaw;
                try {
                    mUpdatePillBtn.setText(ctx.getString(STR_VERSION_UP_TO_DATE));
                } catch (Throwable ignored) {
                    mUpdatePillBtn.setText("Version up to date");
                }
                try {
                    mUpdatePillBtn.setTextColor(ctx.getColor(COLOR_PILL_TEXT));
                } catch (Throwable ignored) {
                    mUpdatePillBtn.setTextColor(0xFFFFFFFF);
                }
                mUpdatePillBtn.setCompoundDrawablesRelative(null, null, null, null);
                int padH = Math.round(16.0f * d);
                mUpdatePillBtn.setPadding(padH, mUpdatePillBtn.getPaddingTop(), padH, mUpdatePillBtn.getPaddingBottom());
                if (mUpdatePillBtn.getLayoutParams() instanceof RelativeLayout.LayoutParams) {
                    RelativeLayout.LayoutParams rlp = (RelativeLayout.LayoutParams) mUpdatePillBtn.getLayoutParams();
                    rlp.removeRule(RelativeLayout.BELOW);
                    rlp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
                    rlp.addRule(RelativeLayout.CENTER_HORIZONTAL);
                    rlp.topMargin = 0;
                    rlp.bottomMargin = Math.round(PHONE_UPDATE_BOTTOM_MARGIN_DP * d);
                    mUpdatePillBtn.setLayoutParams(rlp);
                }
                mUpdatePillBtn.setClickable(false);
                mUpdatePillBtn.setFocusable(false);
            }

            applyMediaToBoundView();
            applyPresentationToBoundViews();
        } catch (Throwable t) {
            Log.w(TAG, "TaroAboutPreviewPreference.onBindViewHolder failed", t);
        }
    }

    private void applyMediaToBoundView() {
        if (mMediaView == null) return;
        if (TaroCustomAboutPrefs.TYPE_NONE.equals(mType) || mFile == null || !mFile.isFile()) {
            mMediaView.setBlurLevel(mBlur);
            mMediaView.bindStockDefaultBanner();
        } else {
            Bitmap pre = null;
            Context ctx = mMediaView.getContext();
            TaroCustomAboutPrefs.Config saved = TaroCustomAboutPrefs.load(ctx);
            if (saved.isActive() && saved.path.equals(mFile.getAbsolutePath())) {
                pre = TaroCustomAboutPrefs.getCachedThumbnail(ctx, saved);
            }
            mMediaView.bindMedia(mType, mFile.getAbsolutePath(), "", mBlur, mAudio, mVer, pre);
        }
    }

    private void applyPresentationToBoundViews() {
        if (mBoundItemView == null) return;
        NewAboutCardHelper.applyCardPresentation(
                mBoundItemView,
                mNewCardEnabled,
                mHideColorOs,
                mHideVersion,
                mHideUpdate,
                mColorOsColor,
                mUpdateTxtView,
                mUpdatePillBtn,
                true);
    }

    private static void hideView(View v) {
        if (v != null) v.setVisibility(View.GONE);
    }

    private static String resolveOsVersion() {
        try {
            String v = CustomizeFeatureUtils.isShowFirstNameOfOsVersion()
                    ? OplusDeviceInfoUtils.getFirstNameOfOsVersion()
                    : OplusDeviceInfoUtils.getOplusOSVersion();
            if (v != null && !v.isEmpty()) return v;
        } catch (Throwable ignored) {}
        return "17.0.1";
    }
}
