package com.oplus.settings.widget.preference;

import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.provider.Settings;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.preference.PreferenceViewHolder;
import com.oplus.settings.feature.othersettings.taro.TaroCustomAboutPrefs;

/**
 * Shared 1:1 layout, visibility, and ColorOS text/logo color renderer for BOTH
 * Settings > About device (AboutDeviceOtaUpdatePreference) AND the live preview
 * inside Custom about device card (TaroAboutPreviewPreference).
 */
public final class NewAboutCardHelper {
    public static final String KEY_NEW_ABOUT_CARD = "cos17_new_about_info_card";
    private static final String TAG = "NewAboutCardHelper";
    private static final String OVERLAY_TAG = "taro_new_about_overlay";
    private static final String TAG_NEW_VER = "taro_new_about_ver";
    private static final String TAG_NEW_BRAND = "taro_new_about_brand";
    private static final int CLASSIC_LOGO_CONTAINER_ID = 0x7f0b089e;
    private static final int EASTER_EGG_LOGO_ID = 0x7f0b0372;
    private static final int COLOROS_LOGO_ID = 0x7f0b0373;
    private static final int VERSION_TEXT_ID = 0x7f0b0971;

    private NewAboutCardHelper() {}

    public static boolean isEnabled(Context ctx) {
        if (ctx == null) return false;
        try {
            return Settings.Global.getInt(ctx.getContentResolver(), KEY_NEW_ABOUT_CARD, 0) == 1;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public static boolean hideButtonsIfEnabled(Context ctx, TextView updateTxt, Button updateFind) {
        if (!isEnabled(ctx) && !TaroCustomAboutPrefs.isHideUpdate(ctx)) return false;
        if (updateTxt != null) updateTxt.setVisibility(View.GONE);
        if (updateFind != null) updateFind.setVisibility(View.GONE);
        return true;
    }

    public static boolean hideEasterEggLogoIfEnabled(Context ctx, ImageView easterEggLogo) {
        if (!isEnabled(ctx)) return false;
        if (easterEggLogo != null) {
            easterEggLogo.clearAnimation();
            easterEggLogo.setAlpha(0.0f);
            easterEggLogo.setVisibility(View.GONE);
        }
        return true;
    }

    /**
     * Exact 1:1 presentation logic shared between Settings > About device and
     * TaroAboutPreviewPreference (classic OR New about device card, hide toggles,
     * and custom ColorOS logo/text color).
     */
    public static void applyCardPresentation(
            View itemView,
            boolean newCardEnabled,
            boolean hideColorOs,
            boolean hideVersion,
            boolean hideUpdate,
            int colorOsColor,
            TextView updateTxt,
            Button updateFind,
            boolean isLivePreview) {
        if (itemView == null) return;
        Context ctx = itemView.getContext();
        if (ctx == null) return;
        int normColor = TaroCustomAboutPrefs.normalizeColor(colorOsColor);
        boolean isDefaultWhite = (normColor == TaroCustomAboutPrefs.DEFAULT_COLOROS_COLOR);

        View classicBlock = itemView.findViewById(CLASSIC_LOGO_CONTAINER_ID);
        View easterEggLogo = itemView.findViewById(EASTER_EGG_LOGO_ID);
        View existingOverlay = itemView.findViewWithTag(OVERLAY_TAG);

        // Apply classic logo/version visibility & ColorOS logo tint
        View classicLogo = itemView.findViewById(COLOROS_LOGO_ID);
        if (classicLogo != null) {
            classicLogo.setVisibility(hideColorOs ? View.INVISIBLE : View.VISIBLE);
            if (classicLogo instanceof ImageView) {
                ImageView iv = (ImageView) classicLogo;
                if (isDefaultWhite) {
                    iv.clearColorFilter();
                } else {
                    iv.setColorFilter(normColor, PorterDuff.Mode.SRC_IN);
                }
            }
        }
        View classicVersion = itemView.findViewById(VERSION_TEXT_ID);
        if (classicVersion != null) {
            classicVersion.setVisibility(hideVersion ? View.INVISIBLE : View.VISIBLE);
        }

        if (!newCardEnabled) {
            if (existingOverlay != null) {
                existingOverlay.setVisibility(View.GONE);
            }
            if (classicBlock != null) {
                classicBlock.setVisibility(View.VISIBLE);
            }
            if (easterEggLogo != null && !isLivePreview) {
                easterEggLogo.setAlpha(1.0f);
            }
            if (isLivePreview) {
                if (updateTxt != null) updateTxt.setVisibility(View.GONE);
                if (updateFind != null) updateFind.setVisibility(hideUpdate ? View.GONE : View.VISIBLE);
            } else if (hideUpdate) {
                if (updateTxt != null) updateTxt.setVisibility(View.GONE);
                if (updateFind != null) updateFind.setVisibility(View.GONE);
            }
            return;
        }

        // New about device card ENABLED (1:1 large 17 + ColorOS upper-right, no update pill)
        if (classicBlock != null) classicBlock.setVisibility(View.GONE);
        if (updateTxt != null) updateTxt.setVisibility(View.GONE);
        if (updateFind != null) updateFind.setVisibility(View.GONE);
        if (easterEggLogo != null) {
            easterEggLogo.clearAnimation();
            easterEggLogo.setAlpha(0.0f);
            easterEggLogo.setVisibility(View.GONE);
        }

        int brandColor = isDefaultWhite ? 0xF5FFFFFF : normColor;
        if (existingOverlay == null && itemView instanceof RelativeLayout) {
            float d = ctx.getResources().getDisplayMetrics().density;

            LinearLayout overlay = new LinearLayout(ctx);
            overlay.setTag(OVERLAY_TAG);
            overlay.setOrientation(LinearLayout.VERTICAL);
            overlay.setGravity(Gravity.CENTER_HORIZONTAL);
            overlay.setClickable(false);
            overlay.setFocusable(false);
            overlay.setElevation(12.0f * d);
            overlay.setClipChildren(false);
            overlay.setClipToPadding(false);

            RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
                    RelativeLayout.LayoutParams.WRAP_CONTENT,
                    RelativeLayout.LayoutParams.WRAP_CONTENT);
            lp.addRule(RelativeLayout.ALIGN_PARENT_TOP);
            lp.addRule(RelativeLayout.ALIGN_PARENT_END);
            lp.topMargin = Math.round(1.0f * d);
            lp.setMarginEnd(Math.round(25.0f * d));

            TextView tv17 = new TextView(ctx);
            tv17.setTag(TAG_NEW_VER);
            tv17.setText("17");
            tv17.setTextColor(0xFFFFFFFF);
            tv17.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 128.0f);
            tv17.setTypeface(Typeface.create(Typeface.SANS_SERIF, 600, false));
            tv17.setIncludeFontPadding(false);
            tv17.setLetterSpacing(-0.05f);
            tv17.setLineSpacing(0.0f, 0.85f);
            tv17.setGravity(Gravity.CENTER_HORIZONTAL);
            tv17.setShadowLayer(8.0f * d, 0.0f, 2.0f * d, 0x33000000);
            tv17.setVisibility(hideVersion ? View.INVISIBLE : View.VISIBLE);
            overlay.addView(tv17, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));

            TextView tvBrand = new TextView(ctx);
            tvBrand.setTag(TAG_NEW_BRAND);
            tvBrand.setText("ColorOS");
            tvBrand.setTextColor(brandColor);
            tvBrand.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 28.5f);
            tvBrand.setTypeface(Typeface.create(Typeface.SANS_SERIF, 500, false));
            tvBrand.setIncludeFontPadding(false);
            tvBrand.setLetterSpacing(0.0f);
            tvBrand.setGravity(Gravity.CENTER_HORIZONTAL);
            tvBrand.setShadowLayer(6.0f * d, 0.0f, 1.5f * d, 0x33000000);
            tvBrand.setVisibility(hideColorOs ? View.INVISIBLE : View.VISIBLE);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            blp.topMargin = Math.round(-24.0f * d);
            overlay.addView(tvBrand, blp);

            ((RelativeLayout) itemView).addView(overlay, lp);
        } else if (existingOverlay != null) {
            existingOverlay.setVisibility(View.VISIBLE);
            View tv17 = existingOverlay.findViewWithTag(TAG_NEW_VER);
            View tvBrand = existingOverlay.findViewWithTag(TAG_NEW_BRAND);
            if (tv17 != null) {
                tv17.setVisibility(hideVersion ? View.INVISIBLE : View.VISIBLE);
            }
            if (tvBrand instanceof TextView) {
                tvBrand.setVisibility(hideColorOs ? View.INVISIBLE : View.VISIBLE);
                ((TextView) tvBrand).setTextColor(brandColor);
            }
            existingOverlay.bringToFront();
        }
    }

    public static void apply(
            AboutDeviceOtaUpdatePreference pref,
            PreferenceViewHolder holder,
            TextView updateTxt,
            Button updateFind) {
        if (pref == null || holder == null || holder.itemView == null) return;
        try {
            View itemView = holder.itemView;
            Context ctx = itemView.getContext();
            if (ctx == null) return;

            // Apply Custom About Device Card media/blur/audio
            CustomAboutBannerController.apply(ctx, itemView);

            TaroCustomAboutPrefs.Config cfg = TaroCustomAboutPrefs.load(ctx);
            boolean enabled = isEnabled(ctx);

            applyCardPresentation(
                    itemView, enabled,
                    cfg.hideColorOs, cfg.hideVersion, cfg.hideUpdate, cfg.colorOsColor,
                    updateTxt, updateFind, false);

            if (!enabled) {
                itemView.setOnClickListener(null);
                itemView.setOnTouchListener(null);
                itemView.animate().cancel();
                itemView.setScaleX(1.0f);
                itemView.setScaleY(1.0f);
                return;
            }

            itemView.setClickable(true);
            itemView.setFocusable(true);
            itemView.setOnClickListener(new g(pref));
            itemView.setOnTouchListener(new BouncyTouchListener());
        } catch (RuntimeException | LinkageError e) {
            Log.w(TAG, "Failed to apply New about device card", e);
        }
    }

    public static final class BouncyTouchListener implements View.OnTouchListener {
        private static final DecelerateInterpolator sDownInterp = new DecelerateInterpolator();
        private static final OvershootInterpolator sUpInterp = new OvershootInterpolator(2.2f);

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            if (v == null || event == null) return false;
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                v.animate().cancel();
                v.animate()
                        .scaleX(0.96f)
                        .scaleY(0.96f)
                        .setDuration(120L)
                        .setInterpolator(sDownInterp)
                        .start();
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                v.animate().cancel();
                v.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(260L)
                        .setInterpolator(sUpInterp)
                        .start();
            }
            return false;
        }
    }
}
