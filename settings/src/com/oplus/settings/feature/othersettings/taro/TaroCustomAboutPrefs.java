package com.oplus.settings.feature.othersettings.taro;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaDataSource;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.provider.Settings;
import android.util.Log;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.lang.ref.SoftReference;
import java.util.Locale;

/**
 * Persistent storage, thumbnail cache, 3 card visibility flags, and custom ColorOS text/logo
 * color for Taro's Custom About Device Card.
 * Zero background daemons, zero polling loops, zero sepolicy edits (in-process FileMediaDataSource).
 */
public final class TaroCustomAboutPrefs {
    private static final String TAG = "TaroCustomAbout";

    public static final String TYPE_NONE = "none";
    public static final String TYPE_IMAGE = "image";
    public static final String TYPE_VIDEO = "video";

    public static final int DEFAULT_COLOROS_COLOR = 0xFFFFFFFF;

    public static final String KEY_TYPE = "cos17_custom_about_type";
    public static final String KEY_PATH = "cos17_custom_about_path";
    public static final String KEY_THUMB = "cos17_custom_about_thumb";
    public static final String KEY_NAME = "cos17_custom_about_name";
    public static final String KEY_BLUR = "cos17_custom_about_blur";
    public static final String KEY_AUDIO = "cos17_custom_about_audio";
    public static final String KEY_VER = "cos17_custom_about_ver";
    public static final String KEY_HIDE_COLOROS = "cos17_custom_about_hide_coloros";
    public static final String KEY_HIDE_VERSION = "cos17_custom_about_hide_version";
    public static final String KEY_HIDE_UPDATE = "cos17_custom_about_hide_update";
    public static final String KEY_COLOROS_COLOR = "cos17_custom_about_coloros_color";

    private static volatile long sCachedVer = -1L;
    private static volatile String sCachedThumbPath = null;
    private static volatile SoftReference<Bitmap> sCachedThumb = null;

    private TaroCustomAboutPrefs() {}

    public static final class Config {
        public final String type;
        public final String path;
        public final String thumbPath;
        public final String displayName;
        public final int blurLevel;
        public final boolean audioEnabled;
        public final long version;
        public final boolean hideColorOs;
        public final boolean hideVersion;
        public final boolean hideUpdate;
        public final int colorOsColor;

        public Config(String type, String path, String thumbPath, String displayName,
                      int blurLevel, boolean audioEnabled, long version,
                      boolean hideColorOs, boolean hideVersion, boolean hideUpdate,
                      int colorOsColor) {
            this.type = type != null ? type : TYPE_NONE;
            this.path = path != null ? path : "";
            this.thumbPath = thumbPath != null ? thumbPath : "";
            this.displayName = displayName != null ? displayName : "";
            this.blurLevel = clampBlur(blurLevel);
            this.audioEnabled = audioEnabled;
            this.version = version;
            this.hideColorOs = hideColorOs;
            this.hideVersion = hideVersion;
            this.hideUpdate = hideUpdate;
            this.colorOsColor = normalizeColor(colorOsColor);
        }

        public boolean isActive() {
            if (TYPE_NONE.equals(type) || path.isEmpty()) return false;
            File f = new File(path);
            return f.isFile() && f.length() > 0L;
        }
    }

    public static int clampBlur(int v) {
        if (v < 0) return 0;
        if (v > 100) return 100;
        return v;
    }

    public static int normalizeColor(int argb) {
        if (argb == 0) return DEFAULT_COLOROS_COLOR;
        return 0xFF000000 | (argb & 0x00FFFFFF);
    }

    public static File getStorageDir(Context ctx) {
        Context base = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        Context storageCtx = base;
        try {
            Context de = base.createDeviceProtectedStorageContext();
            if (de != null && de.getFilesDir() != null) {
                storageCtx = de;
            }
        } catch (Throwable ignored) {}
        File dir = new File(storageCtx.getFilesDir(), "taro_custom_about");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    public static Config load(Context ctx) {
        if (ctx == null) {
            return new Config(TYPE_NONE, "", "", "", 0, false, 0L, false, false, false, DEFAULT_COLOROS_COLOR);
        }
        try {
            ContentResolver cr = ctx.getContentResolver();
            String type = Settings.Global.getString(cr, KEY_TYPE);
            String path = Settings.Global.getString(cr, KEY_PATH);
            String thumb = Settings.Global.getString(cr, KEY_THUMB);
            String name = Settings.Global.getString(cr, KEY_NAME);
            int blur = Settings.Global.getInt(cr, KEY_BLUR, 0);
            boolean audio = Settings.Global.getInt(cr, KEY_AUDIO, 0) == 1;
            long ver = Settings.Global.getLong(cr, KEY_VER, 0L);
            boolean hideColorOs = Settings.Global.getInt(cr, KEY_HIDE_COLOROS, 0) == 1;
            boolean hideVersion = Settings.Global.getInt(cr, KEY_HIDE_VERSION, 0) == 1;
            boolean hideUpdate = Settings.Global.getInt(cr, KEY_HIDE_UPDATE, 0) == 1;
            int color = Settings.Global.getInt(cr, KEY_COLOROS_COLOR, DEFAULT_COLOROS_COLOR);
            return new Config(type, path, thumb, name, blur, audio, ver, hideColorOs, hideVersion, hideUpdate, color);
        } catch (Throwable t) {
            Log.w(TAG, "load failed", t);
            return new Config(TYPE_NONE, "", "", "", 0, false, 0L, false, false, false, DEFAULT_COLOROS_COLOR);
        }
    }

    public static boolean hasCustomMedia(Context ctx) {
        return load(ctx).isActive();
    }

    public static boolean isHideColorOs(Context ctx) {
        if (ctx == null) return false;
        try {
            return Settings.Global.getInt(ctx.getContentResolver(), KEY_HIDE_COLOROS, 0) == 1;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isHideVersion(Context ctx) {
        if (ctx == null) return false;
        try {
            return Settings.Global.getInt(ctx.getContentResolver(), KEY_HIDE_VERSION, 0) == 1;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isHideUpdate(Context ctx) {
        if (ctx == null) return false;
        try {
            return Settings.Global.getInt(ctx.getContentResolver(), KEY_HIDE_UPDATE, 0) == 1;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static int getColorOsColor(Context ctx) {
        if (ctx == null) return DEFAULT_COLOROS_COLOR;
        try {
            return normalizeColor(Settings.Global.getInt(
                    ctx.getContentResolver(), KEY_COLOROS_COLOR, DEFAULT_COLOROS_COLOR));
        } catch (Throwable ignored) {
            return DEFAULT_COLOROS_COLOR;
        }
    }

    public static Bitmap getCachedThumbnail(Context ctx, Config cfg) {
        if (cfg == null || !cfg.isActive()) return null;
        String srcPath = (!cfg.thumbPath.isEmpty() && new File(cfg.thumbPath).isFile())
                ? cfg.thumbPath
                : (TYPE_IMAGE.equals(cfg.type) ? cfg.path : "");
        if (srcPath.isEmpty()) return null;

        SoftReference<Bitmap> ref = sCachedThumb;
        Bitmap cached = ref != null ? ref.get() : null;
        if (cached != null && !cached.isRecycled()
                && sCachedVer == cfg.version && srcPath.equals(sCachedThumbPath)) {
            return cached;
        }
        Bitmap bmp = decodeSampledBitmap(srcPath, 1080);
        if (bmp != null) {
            sCachedVer = cfg.version;
            sCachedThumbPath = srcPath;
            sCachedThumb = new SoftReference<>(bmp);
        }
        return bmp;
    }

    public static void primeThumbnailCache(long ver, String thumbPath, Bitmap bmp) {
        if (bmp != null && !bmp.isRecycled() && thumbPath != null) {
            sCachedVer = ver;
            sCachedThumbPath = thumbPath;
            sCachedThumb = new SoftReference<>(bmp);
        }
    }

    public static void clearThumbnailCache() {
        sCachedVer = -1L;
        sCachedThumbPath = null;
        sCachedThumb = null;
    }

    public static final class StagedImport {
        public final String type;
        public final File file;
        public final String displayName;
        public final String ext;

        public StagedImport(String type, File file, String displayName, String ext) {
            this.type = type;
            this.file = file;
            this.displayName = displayName;
            this.ext = ext;
        }
    }

    public static StagedImport copyUriToStaging(Context ctx, Uri uri) throws Exception {
        ContentResolver cr = ctx.getContentResolver();
        String mime = cr.getType(uri);
        String name = queryDisplayName(cr, uri);
        if (name == null || name.isEmpty()) {
            String last = uri.getLastPathSegment();
            name = (last != null && !last.isEmpty()) ? last : "custom_media";
            int slash = name.lastIndexOf('/');
            if (slash >= 0 && slash + 1 < name.length()) {
                name = name.substring(slash + 1);
            }
        }

        String ext = extractExt(name, mime);
        String type = detectMediaType(mime, ext);
        if (TYPE_NONE.equals(type)) {
            throw new IllegalArgumentException("Unsupported media format: mime=" + mime + " name=" + name);
        }

        File dir = getStorageDir(ctx);
        cleanupStaging(ctx);
        File staged = new File(dir, "staging_" + System.currentTimeMillis() + "." + ext);
        try (InputStream in = cr.openInputStream(uri);
             FileOutputStream out = new FileOutputStream(staged)) {
            if (in == null) {
                throw new IllegalStateException("openInputStream returned null for " + uri);
            }
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            out.flush();
        }
        Log.i(TAG, "Staged import: type=" + type + " name=" + name + " bytes=" + staged.length());
        return new StagedImport(type, staged, name, ext);
    }

    public static Config commit(Context ctx, String type, File stagedOrExistingFile,
                                String displayName, int blurLevel, boolean audioEnabled,
                                boolean hideColorOs, boolean hideVersion, boolean hideUpdate,
                                int colorOsColor) throws Exception {
        ContentResolver cr = ctx.getContentResolver();
        File dir = getStorageDir(ctx);
        long ver = System.currentTimeMillis();
        int normColor = normalizeColor(colorOsColor);

        if (TYPE_NONE.equals(type) || stagedOrExistingFile == null || !stagedOrExistingFile.isFile()) {
            Settings.Global.putString(cr, KEY_TYPE, TYPE_NONE);
            Settings.Global.putString(cr, KEY_PATH, "");
            Settings.Global.putString(cr, KEY_THUMB, "");
            Settings.Global.putString(cr, KEY_NAME, "");
            Settings.Global.putInt(cr, KEY_BLUR, clampBlur(blurLevel));
            Settings.Global.putInt(cr, KEY_AUDIO, audioEnabled ? 1 : 0);
            Settings.Global.putInt(cr, KEY_HIDE_COLOROS, hideColorOs ? 1 : 0);
            Settings.Global.putInt(cr, KEY_HIDE_VERSION, hideVersion ? 1 : 0);
            Settings.Global.putInt(cr, KEY_HIDE_UPDATE, hideUpdate ? 1 : 0);
            Settings.Global.putInt(cr, KEY_COLOROS_COLOR, normColor);
            Settings.Global.putLong(cr, KEY_VER, ver);
            clearThumbnailCache();
            File[] all = dir.listFiles();
            if (all != null) {
                for (File f : all) {
                    f.delete();
                }
            }
            Log.i(TAG, "Committed stock card settings: hideColorOs=" + hideColorOs
                    + " hideVersion=" + hideVersion + " hideUpdate=" + hideUpdate
                    + " color=#" + Integer.toHexString(normColor));
            return load(ctx);
        }

        String ext = extractExt(stagedOrExistingFile.getName(), null);
        if (ext.isEmpty()) {
            ext = TYPE_VIDEO.equals(type) ? "mp4" : "jpg";
        }
        File target = new File(dir, "active_" + ver + "." + ext);
        if (!stagedOrExistingFile.getAbsolutePath().equals(target.getAbsolutePath())) {
            if (stagedOrExistingFile.getName().startsWith("staging_")) {
                if (!stagedOrExistingFile.renameTo(target)) {
                    copyFile(stagedOrExistingFile, target);
                    stagedOrExistingFile.delete();
                }
            } else {
                copyFile(stagedOrExistingFile, target);
            }
        }

        File thumbFile = new File(dir, "thumb_" + ver + ".jpg");
        Bitmap thumbBmp = extractThumbnail(target, type);
        String thumbPath = "";
        if (thumbBmp != null) {
            try (FileOutputStream fos = new FileOutputStream(thumbFile)) {
                thumbBmp.compress(Bitmap.CompressFormat.JPEG, 90, fos);
                fos.flush();
                thumbPath = thumbFile.getAbsolutePath();
            } catch (Throwable t) {
                Log.w(TAG, "Failed writing thumb.jpg", t);
            }
        }

        int clampedBlur = clampBlur(blurLevel);
        Settings.Global.putString(cr, KEY_TYPE, type);
        Settings.Global.putString(cr, KEY_PATH, target.getAbsolutePath());
        Settings.Global.putString(cr, KEY_THUMB, thumbPath);
        Settings.Global.putString(cr, KEY_NAME, displayName != null ? displayName : target.getName());
        Settings.Global.putInt(cr, KEY_BLUR, clampedBlur);
        Settings.Global.putInt(cr, KEY_AUDIO, audioEnabled ? 1 : 0);
        Settings.Global.putInt(cr, KEY_HIDE_COLOROS, hideColorOs ? 1 : 0);
        Settings.Global.putInt(cr, KEY_HIDE_VERSION, hideVersion ? 1 : 0);
        Settings.Global.putInt(cr, KEY_HIDE_UPDATE, hideUpdate ? 1 : 0);
        Settings.Global.putInt(cr, KEY_COLOROS_COLOR, normColor);
        Settings.Global.putLong(cr, KEY_VER, ver);

        if (thumbBmp != null && !thumbPath.isEmpty()) {
            primeThumbnailCache(ver, thumbPath, thumbBmp);
        } else {
            clearThumbnailCache();
        }

        File[] all = dir.listFiles();
        if (all != null) {
            for (File f : all) {
                String fn = f.getName();
                if (!fn.equals(target.getName()) && !fn.equals(thumbFile.getName())) {
                    f.delete();
                }
            }
        }

        Log.i(TAG, "Committed custom about card: type=" + type + " file=" + target.getName()
                + " thumb=" + (!thumbPath.isEmpty()) + " blur=" + clampedBlur + " audio=" + audioEnabled
                + " hideColorOs=" + hideColorOs + " hideVersion=" + hideVersion + " hideUpdate=" + hideUpdate
                + " color=#" + Integer.toHexString(normColor));
        return load(ctx);
    }

    public static void resetToDefault(Context ctx) {
        if (ctx == null) return;
        try {
            ContentResolver cr = ctx.getContentResolver();
            Settings.Global.putString(cr, KEY_TYPE, TYPE_NONE);
            Settings.Global.putString(cr, KEY_PATH, "");
            Settings.Global.putString(cr, KEY_THUMB, "");
            Settings.Global.putString(cr, KEY_NAME, "");
            Settings.Global.putInt(cr, KEY_BLUR, 0);
            Settings.Global.putInt(cr, KEY_AUDIO, 0);
            Settings.Global.putInt(cr, KEY_HIDE_COLOROS, 0);
            Settings.Global.putInt(cr, KEY_HIDE_VERSION, 0);
            Settings.Global.putInt(cr, KEY_HIDE_UPDATE, 0);
            Settings.Global.putInt(cr, KEY_COLOROS_COLOR, DEFAULT_COLOROS_COLOR);
            Settings.Global.putLong(cr, KEY_VER, System.currentTimeMillis());
            clearThumbnailCache();
            File dir = getStorageDir(ctx);
            File[] all = dir.listFiles();
            if (all != null) {
                for (File f : all) {
                    f.delete();
                }
            }
            Log.i(TAG, "Reset custom about card, visibility toggles & ColorOS color to stock default");
        } catch (Throwable t) {
            Log.w(TAG, "resetToDefault failed", t);
        }
    }

    public static void cleanupStaging(Context ctx) {
        if (ctx == null) return;
        try {
            File dir = getStorageDir(ctx);
            File[] all = dir.listFiles();
            if (all != null) {
                for (File f : all) {
                    if (f.getName().startsWith("staging_")) {
                        f.delete();
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    public static Bitmap extractThumbnail(File mediaFile, String type) {
        if (mediaFile == null || !mediaFile.isFile()) return null;
        if (TYPE_IMAGE.equals(type)) {
            return decodeSampledBitmap(mediaFile.getAbsolutePath(), 1080);
        }
        MediaMetadataRetriever mmr = new MediaMetadataRetriever();
        try (FileMediaDataSource ds = new FileMediaDataSource(mediaFile)) {
            mmr.setDataSource(ds);
            Bitmap frame = null;
            try {
                frame = mmr.getScaledFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, 1080, 1080);
            } catch (Throwable ignored) {}
            if (frame == null) {
                frame = mmr.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
            }
            if (frame == null) {
                frame = mmr.getFrameAtTime(-1L);
            }
            if (frame != null) {
                int w = frame.getWidth();
                int h = frame.getHeight();
                int maxDim = Math.max(w, h);
                if (maxDim > 1080) {
                    float scale = 1080.0f / maxDim;
                    Bitmap scaled = Bitmap.createScaledBitmap(
                            frame, Math.max(1, Math.round(w * scale)), Math.max(1, Math.round(h * scale)), true);
                    if (scaled != frame) {
                        frame.recycle();
                        frame = scaled;
                    }
                }
            }
            return frame;
        } catch (Throwable t) {
            Log.w(TAG, "extractThumbnail failed for " + mediaFile.getName(), t);
            return null;
        } finally {
            try {
                mmr.release();
            } catch (Throwable ignored) {}
        }
    }

    public static Bitmap decodeSampledBitmap(String path, int reqMaxDim) {
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, opts);
            if (opts.outWidth <= 0 || opts.outHeight <= 0) return null;
            int inSample = 1;
            int maxDim = Math.max(opts.outWidth, opts.outHeight);
            while (maxDim / (inSample * 2) >= reqMaxDim) {
                inSample *= 2;
            }
            opts.inJustDecodeBounds = false;
            opts.inSampleSize = inSample;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            return BitmapFactory.decodeFile(path, opts);
        } catch (Throwable t) {
            Log.w(TAG, "decodeSampledBitmap failed: " + path, t);
            return null;
        }
    }

    public static boolean isAnimatedImageFile(String path) {
        if (path == null) return false;
        String lower = path.toLowerCase(Locale.US);
        return lower.endsWith(".gif") || lower.endsWith(".webp");
    }

    private static String queryDisplayName(ContentResolver cr, Uri uri) {
        try (Cursor c = cr.query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                return c.getString(0);
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static String extractExt(String name, String mime) {
        if (name != null) {
            int dot = name.lastIndexOf('.');
            if (dot >= 0 && dot + 1 < name.length()) {
                String e = name.substring(dot + 1).toLowerCase(Locale.US);
                if (e.length() <= 6 && e.matches("[a-z0-9]+")) {
                    return e;
                }
            }
        }
        if (mime != null) {
            String m = mime.toLowerCase(Locale.US);
            if (m.contains("webm")) return "webm";
            if (m.contains("matroska") || m.contains("mkv")) return "mkv";
            if (m.contains("mp4")) return "mp4";
            if (m.contains("gif")) return "gif";
            if (m.contains("webp")) return "webp";
            if (m.contains("png")) return "png";
            if (m.contains("jpeg") || m.contains("jpg")) return "jpg";
        }
        return "";
    }

    private static String detectMediaType(String mime, String ext) {
        if (mime != null) {
            String m = mime.toLowerCase(Locale.US);
            if (m.startsWith("video/")) return TYPE_VIDEO;
            if (m.startsWith("image/")) return TYPE_IMAGE;
        }
        if (ext != null) {
            switch (ext.toLowerCase(Locale.US)) {
                case "mp4":
                case "webm":
                case "mkv":
                case "mov":
                case "m4v":
                case "3gp":
                    return TYPE_VIDEO;
                case "png":
                case "jpg":
                case "jpeg":
                case "webp":
                case "gif":
                case "bmp":
                case "heic":
                case "heif":
                    return TYPE_IMAGE;
            }
        }
        return TYPE_NONE;
    }

    private static void copyFile(File src, File dst) throws Exception {
        try (FileInputStream in = new FileInputStream(src);
             FileOutputStream out = new FileOutputStream(dst)) {
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            out.flush();
        }
    }

    public static final class FileMediaDataSource extends MediaDataSource {
        private RandomAccessFile mRaf;
        private final long mLength;

        public FileMediaDataSource(File file) throws IOException {
            mRaf = new RandomAccessFile(file, "r");
            mLength = mRaf.length();
        }

        @Override
        public synchronized int readAt(long position, byte[] buffer, int offset, int size) throws IOException {
            if (mRaf == null || position < 0L || position >= mLength) return -1;
            if (size <= 0) return 0;
            int toRead = (int) Math.min(size, mLength - position);
            mRaf.seek(position);
            return mRaf.read(buffer, offset, toRead);
        }

        @Override
        public long getSize() {
            return mLength;
        }

        @Override
        public synchronized void close() throws IOException {
            RandomAccessFile raf = mRaf;
            mRaf = null;
            if (raf != null) {
                raf.close();
            }
        }
    }
}
