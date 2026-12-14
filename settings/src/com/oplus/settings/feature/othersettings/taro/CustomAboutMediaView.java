package com.oplus.settings.feature.othersettings.taro;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.graphics.Matrix;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.SurfaceTexture;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import java.io.File;

/**
 * Pure native Android MediaPlayer + TextureView + ImageView card background renderer.
 * Zero third-party libraries, zero polling loops, hardware MediaCodec decode (c2.qti.*),
 * exact native ColorOS 17 default animated orb banner (ColorOS1506.mp4 + 0x7f080771)
 * when no custom media is set, real-time GPU RenderEffect blur, and leak-proof release.
 */
public final class CustomAboutMediaView extends FrameLayout implements TextureView.SurfaceTextureListener {
    private static final String TAG = "TaroCustomAbout";

    private static final String TYPE_STOCK_DEFAULT = "stock_default";
    private static final int DRAWABLE_STOCK_ORB_LAST_FRAME_17 = 0x7f080771;
    private static final String STOCK_ORB_VIDEO_MASK =
            "/my_product/decouping_wallpaper/common/wallpaper_group/00_ColorOS15/ColorOS15006_with_mask.mp4";
    private static final String STOCK_ORB_VIDEO_PLAIN =
            "/my_product/decouping_wallpaper/common/wallpaper_group/00_ColorOS15/ColorOS1506.mp4";

    private final ImageView mImageView;
    private final TextureView mTextureView;
    private final View mScrimView;
    private final Handler mMain = new Handler(Looper.getMainLooper());

    private String mMediaType = TaroCustomAboutPrefs.TYPE_NONE;
    private String mMediaPath = "";
    private String mThumbPath = "";
    private long mVersion = -1L;
    private int mBlurLevel = 0;
    private boolean mAudioEnabled = false;
    private boolean mShowStockDefault = false;

    private MediaPlayer mPlayer;
    private TaroCustomAboutPrefs.FileMediaDataSource mDataSource;
    private Surface mSurface;
    private SurfaceTexture mAvailableTexture;
    private int mVideoWidth = 0;
    private int mVideoHeight = 0;
    private boolean mPlayerPrepared = false;
    private boolean mPausedByLifecycle = false;
    private long mPrepareStartMs = 0L;
    private AnimatedImageDrawable mAnimDrawable;

    public CustomAboutMediaView(Context ctx, boolean showStockDefault) {
        super(ctx);
        mShowStockDefault = showStockDefault;
        setClickable(false);
        setFocusable(false);

        mImageView = new ImageView(ctx);
        mImageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        addView(mImageView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        mTextureView = new TextureView(ctx);
        mTextureView.setOpaque(false);
        mTextureView.setAlpha(0.0f);
        mTextureView.setVisibility(View.GONE);
        mTextureView.setSurfaceTextureListener(this);
        addView(mTextureView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        // Subtle scrim keeps white/tinted ColorOS text legible over bright custom user media
        // (hidden when rendering the untouched native ColorOS 17 orb banner).
        mScrimView = new View(ctx);
        mScrimView.setBackgroundColor(0x22000000);
        mScrimView.setVisibility(View.GONE);
        addView(mScrimView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        if (mShowStockDefault) {
            bindStockDefaultBanner();
        }
    }

    private static String resolveStockOrbVideoPath() {
        File fMask = new File(STOCK_ORB_VIDEO_MASK);
        if (fMask.isFile() && fMask.length() > 0L) return fMask.getAbsolutePath();
        File fPlain = new File(STOCK_ORB_VIDEO_PLAIN);
        if (fPlain.isFile() && fPlain.length() > 0L) return fPlain.getAbsolutePath();
        return "";
    }

    /**
     * Binds the exact native ColorOS 17 animated orb illustration from Settings > About device
     * (about_device_top_video_last_frame_17.webp + ColorOS1506.mp4) with zero hand-drawn gradients.
     */
    public void bindStockDefaultBanner() {
        String stockPath = resolveStockOrbVideoPath();
        boolean alreadyStock = TYPE_STOCK_DEFAULT.equals(mMediaType) && stockPath.equals(mMediaPath);
        mScrimView.setVisibility(View.GONE);
        applyBlurEffect();
        if (alreadyStock) {
            if (!stockPath.isEmpty() && mPlayer == null && mAvailableTexture != null && !mPausedByLifecycle) {
                startVideoOnSurface(mAvailableTexture);
            }
            return;
        }

        releasePlayer();
        stopAnimatedDrawable();
        mMediaType = TYPE_STOCK_DEFAULT;
        mMediaPath = stockPath;
        mThumbPath = "";
        mVersion = -2L;
        mVideoWidth = 0;
        mVideoHeight = 0;
        mPausedByLifecycle = false;

        try {
            mImageView.setImageResource(DRAWABLE_STOCK_ORB_LAST_FRAME_17);
        } catch (Throwable t) {
            Log.w(TAG, "Failed loading stock orb drawable 0x7f080771", t);
        }
        mImageView.setVisibility(View.VISIBLE);

        if (!stockPath.isEmpty()) {
            mTextureView.setAlpha(0.0f);
            mTextureView.setVisibility(View.VISIBLE);
            applyBlurEffect();
            if (mTextureView.isAvailable()) {
                mAvailableTexture = mTextureView.getSurfaceTexture();
                startVideoOnSurface(mAvailableTexture);
            }
        } else {
            mTextureView.setVisibility(View.GONE);
            mTextureView.setAlpha(0.0f);
            applyBlurEffect();
        }
    }

    public void bindConfig(TaroCustomAboutPrefs.Config cfg) {
        if (cfg == null || !cfg.isActive()) {
            if (mShowStockDefault) {
                mBlurLevel = cfg != null ? cfg.blurLevel : 0;
                bindStockDefaultBanner();
            } else {
                releasePlayer();
                stopAnimatedDrawable();
                mMediaType = TaroCustomAboutPrefs.TYPE_NONE;
                mMediaPath = "";
                mScrimView.setVisibility(View.GONE);
            }
            return;
        }
        Bitmap cached = TaroCustomAboutPrefs.getCachedThumbnail(getContext(), cfg);
        bindMedia(cfg.type, cfg.path, cfg.thumbPath, cfg.blurLevel, cfg.audioEnabled, cfg.version, cached);
    }

    public void bindMedia(String type, String path, String thumbPath, int blurLevel,
                          boolean audioEnabled, long version, Bitmap preloadedThumb) {
        boolean sameSource = type.equals(mMediaType)
                && path.equals(mMediaPath)
                && version == mVersion;

        mBlurLevel = TaroCustomAboutPrefs.clampBlur(blurLevel);
        mAudioEnabled = audioEnabled;
        applyBlurEffect();
        updatePlayerVolume();

        if (sameSource) {
            if (isVideoPlayingType(mMediaType)
                    && mPlayer == null && mAvailableTexture != null && !mPausedByLifecycle) {
                startVideoOnSurface(mAvailableTexture);
            }
            return;
        }

        releasePlayer();
        stopAnimatedDrawable();
        mMediaType = type != null ? type : TaroCustomAboutPrefs.TYPE_NONE;
        mMediaPath = path != null ? path : "";
        mThumbPath = thumbPath != null ? thumbPath : "";
        mVersion = version;
        mVideoWidth = 0;
        mVideoHeight = 0;
        mPausedByLifecycle = false;

        if (TaroCustomAboutPrefs.TYPE_NONE.equals(mMediaType) || mMediaPath.isEmpty()) {
            if (mShowStockDefault) {
                bindStockDefaultBanner();
            } else {
                mTextureView.setVisibility(View.GONE);
                mScrimView.setVisibility(View.GONE);
            }
            return;
        }

        mScrimView.setVisibility(View.VISIBLE);

        if (TaroCustomAboutPrefs.TYPE_IMAGE.equals(mMediaType)) {
            mTextureView.setVisibility(View.GONE);
            mTextureView.setAlpha(0.0f);
            mImageView.setVisibility(View.VISIBLE);
            if (TaroCustomAboutPrefs.isAnimatedImageFile(mMediaPath)) {
                loadAnimatedOrStaticImage(mMediaPath, preloadedThumb);
            } else if (preloadedThumb != null && !preloadedThumb.isRecycled()) {
                mImageView.setImageBitmap(preloadedThumb);
            } else {
                Bitmap bmp = TaroCustomAboutPrefs.decodeSampledBitmap(mMediaPath, 1080);
                if (bmp != null) {
                    mImageView.setImageBitmap(bmp);
                } else if (mShowStockDefault) {
                    bindStockDefaultBanner();
                }
            }
            applyBlurEffect();
            return;
        }

        // Video mode: bind instant 0ms frame-0 thumbnail FIRST, then prepare MediaPlayer asynchronously
        mImageView.setVisibility(View.VISIBLE);
        if (preloadedThumb != null && !preloadedThumb.isRecycled()) {
            mImageView.setImageBitmap(preloadedThumb);
        } else if (!mThumbPath.isEmpty() && new File(mThumbPath).isFile()) {
            Bitmap bmp = TaroCustomAboutPrefs.decodeSampledBitmap(mThumbPath, 1080);
            if (bmp != null) {
                mImageView.setImageBitmap(bmp);
            }
        } else {
            final String pCopy = mMediaPath;
            final long vCopy = mVersion;
            new Thread(() -> {
                Bitmap b = TaroCustomAboutPrefs.extractThumbnail(new File(pCopy), TaroCustomAboutPrefs.TYPE_VIDEO);
                if (b != null) {
                    mMain.post(() -> {
                        if (vCopy == mVersion && pCopy.equals(mMediaPath)) {
                            mImageView.setImageBitmap(b);
                        }
                    });
                }
            }, "TaroThumbExtract").start();
        }

        mTextureView.setAlpha(0.0f);
        mTextureView.setVisibility(View.VISIBLE);
        applyBlurEffect();
        if (mTextureView.isAvailable()) {
            mAvailableTexture = mTextureView.getSurfaceTexture();
            startVideoOnSurface(mAvailableTexture);
        }
    }

    private static boolean isVideoPlayingType(String t) {
        return TaroCustomAboutPrefs.TYPE_VIDEO.equals(t) || TYPE_STOCK_DEFAULT.equals(t);
    }

    private void loadAnimatedOrStaticImage(String path, Bitmap fallback) {
        try {
            File f = new File(path);
            ImageDecoder.Source src = ImageDecoder.createSource(f);
            Drawable d = ImageDecoder.decodeDrawable(src, (decoder, info, s) -> {
                int w = info.getSize().getWidth();
                int h = info.getSize().getHeight();
                int max = Math.max(w, h);
                if (max > 1080) {
                    float scale = 1080.0f / max;
                    decoder.setTargetSize(Math.max(1, Math.round(w * scale)), Math.max(1, Math.round(h * scale)));
                }
            });
            mImageView.setImageDrawable(d);
            if (d instanceof AnimatedImageDrawable) {
                mAnimDrawable = (AnimatedImageDrawable) d;
                mAnimDrawable.setRepeatCount(AnimatedImageDrawable.REPEAT_INFINITE);
                mAnimDrawable.start();
            }
            return;
        } catch (Throwable t) {
            Log.w(TAG, "ImageDecoder failed, falling back to BitmapFactory: " + t.getMessage());
        }
        if (fallback != null && !fallback.isRecycled()) {
            mImageView.setImageBitmap(fallback);
        } else {
            Bitmap bmp = TaroCustomAboutPrefs.decodeSampledBitmap(path, 1080);
            if (bmp != null) mImageView.setImageBitmap(bmp);
        }
    }

    private void stopAnimatedDrawable() {
        if (mAnimDrawable != null) {
            try {
                mAnimDrawable.stop();
            } catch (Throwable ignored) {}
            mAnimDrawable = null;
        }
    }

    public void setBlurLevel(int blurLevel) {
        int clamped = TaroCustomAboutPrefs.clampBlur(blurLevel);
        if (clamped == mBlurLevel) return;
        mBlurLevel = clamped;
        applyBlurEffect();
    }

    public void setAudioEnabled(boolean enabled) {
        mAudioEnabled = enabled;
        updatePlayerVolume();
    }

    private void applyBlurEffect() {
        try {
            if (mBlurLevel <= 0) {
                mImageView.setRenderEffect(null);
                mTextureView.setRenderEffect(null);
            } else {
                float d = getResources().getDisplayMetrics().density;
                float radiusPx = Math.max(1.0f, (mBlurLevel / 100.0f) * 28.0f * d);
                RenderEffect fx = RenderEffect.createBlurEffect(radiusPx, radiusPx, Shader.TileMode.CLAMP);
                mImageView.setRenderEffect(fx);
                mTextureView.setRenderEffect(fx);
            }
        } catch (Throwable t) {
            Log.w(TAG, "applyBlurEffect failed", t);
        }
    }

    private void updatePlayerVolume() {
        MediaPlayer mp = mPlayer;
        if (mp != null) {
            try {
                float vol = (!TYPE_STOCK_DEFAULT.equals(mMediaType) && mAudioEnabled) ? 1.0f : 0.0f;
                mp.setVolume(vol, vol);
                Log.i(TAG, "MediaPlayer setVolume=" + vol + " audioEnabled=" + mAudioEnabled);
            } catch (Throwable ignored) {}
        }
    }

    private void startVideoOnSurface(SurfaceTexture st) {
        if (st == null || !isVideoPlayingType(mMediaType) || mMediaPath.isEmpty()) {
            return;
        }
        File f = new File(mMediaPath);
        if (!f.isFile() || f.length() <= 0L) {
            return;
        }
        releasePlayer();
        try {
            mPrepareStartMs = SystemClock.uptimeMillis();
            final MediaPlayer mp = new MediaPlayer();
            mPlayer = mp;
            mPlayerPrepared = false;
            mSurface = new Surface(st);
            mp.setSurface(mSurface);
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                    .build());
            mDataSource = new TaroCustomAboutPrefs.FileMediaDataSource(f);
            mp.setDataSource(mDataSource);
            mp.setLooping(true);
            final boolean isStock = TYPE_STOCK_DEFAULT.equals(mMediaType);
            float vol = (!isStock && mAudioEnabled) ? 1.0f : 0.0f;
            mp.setVolume(vol, vol);
            mp.setOnVideoSizeChangedListener((player, width, height) -> {
                if (player != mPlayer) return;
                mVideoWidth = width;
                mVideoHeight = height;
                applyVideoTransform();
            });
            mp.setOnInfoListener((player, what, extra) -> {
                if (player != mPlayer) return false;
                if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                    long dt = SystemClock.uptimeMillis() - mPrepareStartMs;
                    Log.i(TAG, "MEDIA_INFO_VIDEO_RENDERING_START firstFrameMs=" + dt
                            + " size=" + mVideoWidth + "x" + mVideoHeight
                            + " stock=" + isStock + " blur=" + mBlurLevel + " audio=" + mAudioEnabled);
                    applyVideoTransform();
                    mTextureView.setAlpha(1.0f);
                    return true;
                }
                return false;
            });
            mp.setOnPreparedListener(player -> {
                if (player != mPlayer) return;
                mPlayerPrepared = true;
                mVideoWidth = player.getVideoWidth();
                mVideoHeight = player.getVideoHeight();
                applyVideoTransform();
                float v = (!TYPE_STOCK_DEFAULT.equals(mMediaType) && mAudioEnabled) ? 1.0f : 0.0f;
                try {
                    player.setVolume(v, v);
                    if (!mPausedByLifecycle && getWindowVisibility() == View.VISIBLE) {
                        player.start();
                        Log.i(TAG, "MediaPlayer started: file=" + f.getName()
                                + " size=" + mVideoWidth + "x" + mVideoHeight
                                + " stock=" + isStock + " blur=" + mBlurLevel + " audio=" + mAudioEnabled);
                        mMain.postDelayed(() -> {
                            if (mPlayer == player && mPlayerPrepared && mTextureView.getAlpha() < 0.99f) {
                                mTextureView.setAlpha(1.0f);
                            }
                        }, 150L);
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "MediaPlayer start failed", t);
                }
            });
            mp.setOnErrorListener((player, what, extra) -> {
                Log.w(TAG, "MediaPlayer error what=" + what + " extra=" + extra + " file=" + f.getName());
                if (player == mPlayer) {
                    releasePlayer();
                }
                return true;
            });
            mp.prepareAsync();
        } catch (Throwable t) {
            Log.w(TAG, "startVideoOnSurface failed for " + mMediaPath, t);
            releasePlayer();
        }
    }

    private void applyVideoTransform() {
        int viewW = mTextureView.getWidth();
        int viewH = mTextureView.getHeight();
        if (viewW <= 0 || viewH <= 0 || mVideoWidth <= 0 || mVideoHeight <= 0) return;
        // Match AboutDeviceOtaUpdatePreference exact identity matrix for native ColorOS1506.mp4
        // when aspect ratio is close; otherwise center-crop cleanly.
        if (TYPE_STOCK_DEFAULT.equals(mMediaType)) {
            mTextureView.setTransform(new Matrix());
            return;
        }
        float viewRatio = (float) viewW / (float) viewH;
        float videoRatio = (float) mVideoWidth / (float) mVideoHeight;
        float scaleX = 1.0f;
        float scaleY = 1.0f;
        if (videoRatio > viewRatio) {
            scaleX = videoRatio / viewRatio;
        } else {
            scaleY = viewRatio / videoRatio;
        }
        Matrix m = new Matrix();
        m.setScale(scaleX, scaleY, viewW * 0.5f, viewH * 0.5f);
        mTextureView.setTransform(m);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0) {
            applyVideoTransform();
        }
    }

    @Override
    public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
        mAvailableTexture = surface;
        if (isVideoPlayingType(mMediaType) && !mPausedByLifecycle) {
            startVideoOnSurface(surface);
        }
    }

    @Override
    public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
        applyVideoTransform();
    }

    @Override
    public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
        mAvailableTexture = null;
        releasePlayer();
        return true;
    }

    @Override
    public void onSurfaceTextureUpdated(SurfaceTexture surface) {
        if (mTextureView.getAlpha() < 0.99f && mPlayerPrepared) {
            mTextureView.setAlpha(1.0f);
        }
    }

    public void pausePlayback() {
        mPausedByLifecycle = true;
        if (mAnimDrawable != null) {
            try { mAnimDrawable.stop(); } catch (Throwable ignored) {}
        }
        MediaPlayer mp = mPlayer;
        if (mp != null && mPlayerPrepared) {
            try {
                if (mp.isPlaying()) mp.pause();
            } catch (Throwable ignored) {}
        }
    }

    public void resumePlayback() {
        mPausedByLifecycle = false;
        if (mAnimDrawable != null) {
            try { mAnimDrawable.start(); } catch (Throwable ignored) {}
        }
        if (isVideoPlayingType(mMediaType)) {
            if (mPlayer != null && mPlayerPrepared) {
                try {
                    updatePlayerVolume();
                    if (!mPlayer.isPlaying()) mPlayer.start();
                } catch (Throwable ignored) {}
            } else if (mAvailableTexture != null) {
                startVideoOnSurface(mAvailableTexture);
            }
        }
    }

    public void releasePlayer() {
        mPlayerPrepared = false;
        MediaPlayer mp = mPlayer;
        mPlayer = null;
        if (mp != null) {
            try { mp.setOnPreparedListener(null); } catch (Throwable ignored) {}
            try { mp.setOnInfoListener(null); } catch (Throwable ignored) {}
            try { mp.setOnErrorListener(null); } catch (Throwable ignored) {}
            try { mp.setOnVideoSizeChangedListener(null); } catch (Throwable ignored) {}
            try { if (mp.isPlaying()) mp.stop(); } catch (Throwable ignored) {}
            try { mp.setSurface(null); } catch (Throwable ignored) {}
            try { mp.release(); } catch (Throwable ignored) {}
            Log.i(TAG, "MediaPlayer released cleanly");
        }
        Surface s = mSurface;
        mSurface = null;
        if (s != null) {
            try { s.release(); } catch (Throwable ignored) {}
        }
        TaroCustomAboutPrefs.FileMediaDataSource ds = mDataSource;
        mDataSource = null;
        if (ds != null) {
            try { ds.close(); } catch (Throwable ignored) {}
        }
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility != View.VISIBLE) {
            mPausedByLifecycle = true;
            releasePlayer();
            if (mAnimDrawable != null) {
                try { mAnimDrawable.stop(); } catch (Throwable ignored) {}
            }
        } else {
            resumePlayback();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        releasePlayer();
        stopAnimatedDrawable();
        super.onDetachedFromWindow();
    }
}
