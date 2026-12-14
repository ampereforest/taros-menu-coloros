package com.oplus.settings.widget.preference;

import android.content.Context;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import com.oplus.settings.feature.othersettings.taro.CustomAboutMediaView;
import com.oplus.settings.feature.othersettings.taro.TaroCustomAboutPrefs;
import java.lang.ref.WeakReference;

/**
 * Wires Taro's Custom About Device Card (media/blur/audio) into AboutDeviceOtaUpdatePreference.
 * Visibility flags & ColorOS color tint are applied uniformly by NewAboutCardHelper.
 */
public final class CustomAboutBannerController {
    private static final String TAG = "TaroCustomAbout";
    private static final String LAYER_TAG = "taro_custom_about_layer";
    private static final int VIDEO_CLIP_CONTAINER_ID = 0x7f0b001e;
    private static final int TOP_BG_IMAGE_ID = 0x7f0b001a;
    private static final int TOP_VIDEO_BG_ID = 0x7f0b001b;
    private static final int TOP_VIDEO_MASK_ID = 0x7f0b001d;

    private static WeakReference<CustomAboutMediaView> sActiveView = new WeakReference<>(null);

    private CustomAboutBannerController() {}

    public static boolean isCustomActive(Context ctx) {
        return TaroCustomAboutPrefs.hasCustomMedia(ctx);
    }

    public static void apply(Context ctx, View itemView) {
        if (ctx == null || itemView == null) return;
        try {
            TaroCustomAboutPrefs.Config cfg = TaroCustomAboutPrefs.load(ctx);

            View clipRaw = itemView.findViewById(VIDEO_CLIP_CONTAINER_ID);
            if (!(clipRaw instanceof ViewGroup)) return;
            ViewGroup clipContainer = (ViewGroup) clipRaw;

            View stockBg = itemView.findViewById(TOP_BG_IMAGE_ID);
            View stockVideo = itemView.findViewById(TOP_VIDEO_BG_ID);
            View stockMask = itemView.findViewById(TOP_VIDEO_MASK_ID);
            View existing = clipContainer.findViewWithTag(LAYER_TAG);

            if (!cfg.isActive()) {
                if (existing instanceof CustomAboutMediaView) {
                    ((CustomAboutMediaView) existing).releasePlayer();
                    clipContainer.removeView(existing);
                }
                if (stockBg != null) stockBg.setVisibility(View.VISIBLE);
                if (stockVideo != null) stockVideo.setVisibility(View.VISIBLE);
                sActiveView = new WeakReference<>(null);
                return;
            }

            if (stockBg != null) stockBg.setVisibility(View.GONE);
            if (stockVideo != null) stockVideo.setVisibility(View.GONE);
            if (stockMask != null) stockMask.setVisibility(View.GONE);

            CustomAboutMediaView mediaView;
            if (existing instanceof CustomAboutMediaView) {
                mediaView = (CustomAboutMediaView) existing;
            } else {
                if (existing != null) clipContainer.removeView(existing);
                mediaView = new CustomAboutMediaView(ctx, false);
                mediaView.setTag(LAYER_TAG);
                ViewGroup.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT);
                clipContainer.addView(mediaView, lp);
            }
            mediaView.setVisibility(View.VISIBLE);
            mediaView.bindConfig(cfg);
            sActiveView = new WeakReference<>(mediaView);
        } catch (Throwable t) {
            Log.w(TAG, "CustomAboutBannerController.apply failed", t);
        }
    }

    public static void pauseActive() {
        CustomAboutMediaView v = sActiveView.get();
        if (v != null) v.pausePlayback();
    }

    public static void resumeActive() {
        CustomAboutMediaView v = sActiveView.get();
        if (v != null) v.resumePlayback();
    }

    public static void releaseActive() {
        CustomAboutMediaView v = sActiveView.get();
        if (v != null) v.releasePlayer();
        sActiveView = new WeakReference<>(null);
    }
}
