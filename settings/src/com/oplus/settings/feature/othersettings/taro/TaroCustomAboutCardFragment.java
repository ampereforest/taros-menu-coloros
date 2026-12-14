package com.oplus.settings.feature.othersettings.taro;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.preference.Preference;
import androidx.preference.PreferenceManager;
import androidx.preference.PreferenceScreen;
import androidx.recyclerview.widget.RecyclerView;
import com.android.settings.dashboard.DashboardFragment;
import com.android.settingslib.core.AbstractPreferenceController;
import com.coui.appcompat.dialog.COUIAlertDialogBuilder;
import com.oplus.settings.NoSearchMenuPreferenceFragment;
import com.oplus.settings.widget.preference.NewAboutCardHelper;
import com.oplus.settings.widget.preference.SettingSwitchPreference;
import com.oplus.settings.widget.preference.SettingsPreferenceCategory;
import com.oplus.settings.widget.preference.SettingsSimpleJumpPreference;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 1:1 Native ColorOS 17 COUI subpage for "Custom about device card" in Settings > Taro's Menu.
 *  - Native frosted collapsing AppBar ("← Custom about device card")
 *  - 1:1 live preview synced with both classic & "New about device card" layouts and the true
 *    stock ColorOS 17 animated orb illustration (ColorOS1506.mp4 + 0x7f080771)
 *  - Unclipped native Sound & vibration COUISeekBar blur slider (0%..100%)
 *  - Smart auto-hide of "Hide Version up to date" when "New about device card" is enabled
 *  - 1:1 native Screen color mode Color Wheel + "Default" pill for live "ColorOS" text/logo color
 *  - Floating bottom Apply ✓ | Cancel × capsule dock
 */
public final class TaroCustomAboutCardFragment extends DashboardFragment
        implements NoSearchMenuPreferenceFragment {
    private static final String TAG = "TaroCustomAbout";
    private static final String PAGE_TITLE = "Custom about device card";
    private static final int REQ_PICK_MEDIA = 0x5441;

    private final Handler mMain = new Handler(Looper.getMainLooper());

    private float mDensity;
    private boolean mNight;

    // Draft state (editable live in preview; persisted ONLY on Apply ✓)
    private String mDraftType = TaroCustomAboutPrefs.TYPE_NONE;
    private File mDraftFile = null;
    private String mDraftName = "";
    private int mDraftBlur = 0;
    private boolean mDraftAudio = false;
    private long mDraftVer = 0L;
    private boolean mNewCardEnabled = false;
    private boolean mDraftHideColorOs = false;
    private boolean mDraftHideVersion = false;
    private boolean mDraftHideUpdate = false;
    private int mDraftColorOsColor = TaroCustomAboutPrefs.DEFAULT_COLOROS_COLOR;
    private boolean mBusy = false;

    private TaroAboutPreviewPreference mPreviewPref;
    private SettingsSimpleJumpPreference mImportPref;
    private SettingSwitchPreference mAudioPref;
    private TaroBlurSeekBarPreference mBlurPref;
    private SettingSwitchPreference mHideColorOsPref;
    private SettingSwitchPreference mHideVersionPref;
    private SettingSwitchPreference mHideUpdatePref;
    private TaroColorWheelPreference mColorWheelPref;
    private FrameLayout mBottomDock;
    private View mApplyBtn;
    private View mCancelBtn;

    public TaroCustomAboutCardFragment() {}

    @Override
    public List<AbstractPreferenceController> createPreferenceControllers(Context ctx) {
        return new ArrayList<>();
    }

    @Override
    public String getLogTag() {
        return TAG;
    }

    @Override
    public int getMetricsCategory() {
        return 0x2e8;
    }

    @Override
    public int getPreferenceScreenResId() {
        return 0;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Activity act = getActivity();
        if (act != null) {
            act.setTitle(PAGE_TITLE);
        }
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        super.onCreatePreferences(savedInstanceState, rootKey);
        PreferenceManager pm = getPreferenceManager();
        Context ctx = getContext();
        if (pm == null || ctx == null) return;

        mDensity = ctx.getResources().getDisplayMetrics().density;
        int uiMode = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        mNight = (uiMode == Configuration.UI_MODE_NIGHT_YES);
        mNewCardEnabled = NewAboutCardHelper.isEnabled(ctx);
        loadInitialDraft(ctx);

        PreferenceScreen screen = pm.createPreferenceScreen(ctx);
        screen.setTitle(PAGE_TITLE);

        // 1. 1:1 Native About Device Preview Card
        mPreviewPref = new TaroAboutPreviewPreference(ctx);
        mPreviewPref.setOrder(10);
        screen.addPreference(mPreviewPref);

        // 2. Card Group 1: Media & Audio
        SettingsPreferenceCategory catMedia = new SettingsPreferenceCategory(ctx);
        catMedia.setKey("taro_cat_media");
        catMedia.setOrder(20);
        screen.addPreference(catMedia);

        mImportPref = new SettingsSimpleJumpPreference(ctx);
        mImportPref.setKey("taro_import_media");
        mImportPref.setPersistent(false);
        mImportPref.setTitle("Import Image/Video");
        mImportPref.setIconSpaceReserved(false);
        mImportPref.setOrder(21);
        mImportPref.setOnPreferenceClickListener(p -> {
            launchMediaPicker();
            return true;
        });
        catMedia.addPreference(mImportPref);

        mAudioPref = new SettingSwitchPreference(ctx);
        mAudioPref.setKey("taro_enable_audio");
        mAudioPref.setPersistent(false);
        mAudioPref.setTitle("Enable audio");
        mAudioPref.setSummary("Play video sound on About device");
        mAudioPref.setIconSpaceReserved(false);
        mAudioPref.setOrder(22);
        mAudioPref.setOnPreferenceChangeListener((p, newVal) -> {
            mDraftAudio = Boolean.TRUE.equals(newVal);
            if (mPreviewPref != null) {
                mPreviewPref.updateAudio(mDraftAudio);
            }
            return true;
        });
        catMedia.addPreference(mAudioPref);

        // 3. Card Group 2: Blur level (unclipped 1:1 native Sound & vibration COUISeekBar)
        SettingsPreferenceCategory catBlur = new SettingsPreferenceCategory(ctx);
        catBlur.setKey("taro_cat_blur");
        catBlur.setOrder(30);
        screen.addPreference(catBlur);

        mBlurPref = new TaroBlurSeekBarPreference(ctx);
        mBlurPref.setOrder(31);
        mBlurPref.setOnBlurChangeListener(blur -> {
            mDraftBlur = blur;
            if (mPreviewPref != null) {
                mPreviewPref.updateBlur(mDraftBlur);
            }
        });
        catBlur.addPreference(mBlurPref);

        // 4. Card Group 3: Card Visibility (3 native COUI switches; smart auto-hide for Hide Version up to date)
        SettingsPreferenceCategory catVis = new SettingsPreferenceCategory(ctx);
        catVis.setKey("taro_cat_visibility");
        catVis.setTitle("Card visibility");
        catVis.setOrder(40);
        screen.addPreference(catVis);

        mHideColorOsPref = new SettingSwitchPreference(ctx);
        mHideColorOsPref.setKey("taro_hide_coloros");
        mHideColorOsPref.setPersistent(false);
        mHideColorOsPref.setTitle("Hide ColorOS");
        mHideColorOsPref.setIconSpaceReserved(false);
        mHideColorOsPref.setOrder(41);
        mHideColorOsPref.setOnPreferenceChangeListener((p, newVal) -> {
            mDraftHideColorOs = Boolean.TRUE.equals(newVal);
            if (mPreviewPref != null) {
                mPreviewPref.updateVisibility(mDraftHideColorOs, mDraftHideVersion, mDraftHideUpdate);
            }
            return true;
        });
        catVis.addPreference(mHideColorOsPref);

        mHideVersionPref = new SettingSwitchPreference(ctx);
        mHideVersionPref.setKey("taro_hide_version");
        mHideVersionPref.setPersistent(false);
        mHideVersionPref.setTitle("Hide version");
        mHideVersionPref.setIconSpaceReserved(false);
        mHideVersionPref.setOrder(42);
        mHideVersionPref.setOnPreferenceChangeListener((p, newVal) -> {
            mDraftHideVersion = Boolean.TRUE.equals(newVal);
            if (mPreviewPref != null) {
                mPreviewPref.updateVisibility(mDraftHideColorOs, mDraftHideVersion, mDraftHideUpdate);
            }
            return true;
        });
        catVis.addPreference(mHideVersionPref);

        mHideUpdatePref = new SettingSwitchPreference(ctx);
        mHideUpdatePref.setKey("taro_hide_update");
        mHideUpdatePref.setPersistent(false);
        mHideUpdatePref.setTitle("Hide Version up to date");
        mHideUpdatePref.setIconSpaceReserved(false);
        mHideUpdatePref.setOrder(43);
        mHideUpdatePref.setVisible(!mNewCardEnabled);
        mHideUpdatePref.setOnPreferenceChangeListener((p, newVal) -> {
            mDraftHideUpdate = Boolean.TRUE.equals(newVal);
            if (mPreviewPref != null) {
                mPreviewPref.updateVisibility(mDraftHideColorOs, mDraftHideVersion, mDraftHideUpdate);
            }
            return true;
        });
        catVis.addPreference(mHideUpdatePref);

        // 5. Card Group 4: 1:1 Native ColorOS Color Wheel directly above Reset to default
        SettingsPreferenceCategory catColor = new SettingsPreferenceCategory(ctx);
        catColor.setKey("taro_cat_color");
        catColor.setTitle("ColorOS text color");
        catColor.setOrder(45);
        screen.addPreference(catColor);

        mColorWheelPref = new TaroColorWheelPreference(ctx);
        mColorWheelPref.setOrder(46);
        mColorWheelPref.setOnColorChangeListener(color -> {
            mDraftColorOsColor = TaroCustomAboutPrefs.normalizeColor(color);
            if (mPreviewPref != null) {
                mPreviewPref.updateColorOsColor(mDraftColorOsColor);
            }
        });
        catColor.addPreference(mColorWheelPref);

        // 6. Card Group 5: Reset to default
        SettingsPreferenceCategory catReset = new SettingsPreferenceCategory(ctx);
        catReset.setKey("taro_cat_reset");
        catReset.setOrder(50);
        screen.addPreference(catReset);

        TaroDangerActionPreference resetPref = new TaroDangerActionPreference(ctx);
        resetPref.setKey("taro_reset_default");
        resetPref.setTitle("Reset to default");
        resetPref.setOrder(51);
        resetPref.setOnPreferenceClickListener(p -> {
            showResetDialog();
            return true;
        });
        catReset.addPreference(resetPref);

        setPreferenceScreen(screen);
        syncUiFromDraft();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Activity act = getActivity();
        if (act != null) {
            act.setTitle(PAGE_TITLE);
        }
        Context ctx = getContext();
        if (ctx == null || view == null) return;

        // Add generous bottom padding so Reset to default clears the floating capsule dock cleanly.
        try {
            RecyclerView rv = getListView();
            if (rv != null) {
                rv.setClipToPadding(false);
                int padBot = rv.getPaddingBottom() + dp(112);
                rv.setPadding(rv.getPaddingLeft(), rv.getPaddingTop(), rv.getPaddingRight(), padBot);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed adjusting RecyclerView padding", t);
        }

        try {
            View contentRaw = (act != null) ? act.findViewById(android.R.id.content) : null;
            ViewGroup host = (contentRaw instanceof FrameLayout)
                    ? (ViewGroup) contentRaw
                    : null;
            if (host != null) {
                removeBottomDock();
                mBottomDock = buildBottomCapsuleDock(ctx);
                mBottomDock.setTag("taro_custom_about_bottom_dock");
                FrameLayout.LayoutParams dockLp = new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
                host.addView(mBottomDock, dockLp);
                mBottomDock.bringToFront();
                mBottomDock.setOnApplyWindowInsetsListener((v, insets) -> {
                    int bot = insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
                    v.setPadding(0, dp(8), 0, bot + dp(18));
                    return insets;
                });
                mBottomDock.requestApplyInsets();
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed attaching bottom capsule dock", t);
        }
    }

    private void removeBottomDock() {
        if (mBottomDock != null) {
            if (mBottomDock.getParent() instanceof ViewGroup) {
                ((ViewGroup) mBottomDock.getParent()).removeView(mBottomDock);
            }
            mBottomDock = null;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Activity act = getActivity();
        if (act != null) {
            act.setTitle(PAGE_TITLE);
        }
        Context ctx = getContext();
        if (ctx != null) {
            boolean nowEnabled = NewAboutCardHelper.isEnabled(ctx);
            if (nowEnabled != mNewCardEnabled) {
                mNewCardEnabled = nowEnabled;
                if (mHideUpdatePref != null) {
                    mHideUpdatePref.setVisible(!mNewCardEnabled);
                }
                if (mPreviewPref != null) {
                    mPreviewPref.updateNewCardMode(mNewCardEnabled);
                }
            }
        }
        if (mPreviewPref != null) {
            mPreviewPref.resumePlayback();
        }
    }

    @Override
    public void onPause() {
        if (mPreviewPref != null) {
            mPreviewPref.pausePlayback();
        }
        super.onPause();
    }

    @Override
    public void onStop() {
        if (mPreviewPref != null) {
            mPreviewPref.releasePlayer();
        }
        super.onStop();
    }

    @Override
    public void onDestroyView() {
        if (mPreviewPref != null) {
            mPreviewPref.releasePlayer();
        }
        removeBottomDock();
        super.onDestroyView();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK_MEDIA && resultCode == Activity.RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                importPickedUri(uri);
            }
        }
    }

    private void loadInitialDraft(Context ctx) {
        TaroCustomAboutPrefs.Config cfg = TaroCustomAboutPrefs.load(ctx);
        if (cfg.isActive()) {
            mDraftType = cfg.type;
            mDraftFile = new File(cfg.path);
            mDraftName = cfg.displayName;
            mDraftBlur = cfg.blurLevel;
            mDraftAudio = cfg.audioEnabled;
            mDraftVer = cfg.version;
        } else {
            mDraftType = TaroCustomAboutPrefs.TYPE_NONE;
            mDraftFile = null;
            mDraftName = "";
            mDraftBlur = cfg.blurLevel;
            mDraftAudio = cfg.audioEnabled;
            mDraftVer = cfg.version;
        }
        mDraftHideColorOs = cfg.hideColorOs;
        mDraftHideVersion = cfg.hideVersion;
        mDraftHideUpdate = cfg.hideUpdate;
        mDraftColorOsColor = cfg.colorOsColor;
    }

    private void syncUiFromDraft() {
        if (mImportPref != null) {
            if (TaroCustomAboutPrefs.TYPE_NONE.equals(mDraftType) || mDraftFile == null) {
                mImportPref.setSummary("Using default ColorOS card");
            } else {
                String kind = TaroCustomAboutPrefs.TYPE_VIDEO.equals(mDraftType) ? "Video" : "Image";
                String name = (mDraftName != null && !mDraftName.isEmpty()) ? mDraftName : mDraftFile.getName();
                mImportPref.setSummary(kind + " \u00b7 " + name);
            }
        }
        if (mAudioPref != null) {
            mAudioPref.setChecked(mDraftAudio);
        }
        if (mBlurPref != null) {
            mBlurPref.setValue(mDraftBlur);
        }
        if (mHideColorOsPref != null) {
            mHideColorOsPref.setChecked(mDraftHideColorOs);
        }
        if (mHideVersionPref != null) {
            mHideVersionPref.setChecked(mDraftHideVersion);
        }
        if (mHideUpdatePref != null) {
            mHideUpdatePref.setVisible(!mNewCardEnabled);
            mHideUpdatePref.setChecked(mDraftHideUpdate);
        }
        if (mColorWheelPref != null) {
            mColorWheelPref.setColor(mDraftColorOsColor, false);
        }
        if (mPreviewPref != null) {
            mPreviewPref.setDraftState(
                    mDraftType, mDraftFile, mDraftBlur, mDraftAudio, mDraftVer,
                    mNewCardEnabled,
                    mDraftHideColorOs, mDraftHideVersion, mDraftHideUpdate,
                    mDraftColorOsColor);
        }
    }

    private void launchMediaPicker() {
        if (mBusy) return;
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
            startActivityForResult(intent, REQ_PICK_MEDIA);
        } catch (Throwable t) {
            Log.w(TAG, "ACTION_OPEN_DOCUMENT failed, trying GET_CONTENT", t);
            try {
                Intent fallback = new Intent(Intent.ACTION_GET_CONTENT);
                fallback.addCategory(Intent.CATEGORY_OPENABLE);
                fallback.setType("*/*");
                fallback.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
                startActivityForResult(fallback, REQ_PICK_MEDIA);
            } catch (Throwable t2) {
                Log.w(TAG, "Media picker failed", t2);
            }
        }
    }

    private void importPickedUri(Uri uri) {
        Context ctx = getContext();
        if (ctx == null || mBusy) return;
        mBusy = true;
        setDockEnabled(false);
        final Context appCtx = ctx.getApplicationContext();
        new Thread(() -> {
            try {
                TaroCustomAboutPrefs.StagedImport imp = TaroCustomAboutPrefs.copyUriToStaging(appCtx, uri);
                mMain.post(() -> {
                    mBusy = false;
                    setDockEnabled(true);
                    if (!isAdded()) return;
                    mDraftType = imp.type;
                    mDraftFile = imp.file;
                    mDraftName = imp.displayName;
                    mDraftVer = System.currentTimeMillis();
                    syncUiFromDraft();
                });
            } catch (Throwable t) {
                Log.w(TAG, "Failed importing picked media", t);
                mMain.post(() -> {
                    mBusy = false;
                    setDockEnabled(true);
                    if (isAdded() && getContext() != null) {
                        Toast.makeText(getContext(), "Unsupported image or video", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }, "TaroAboutImport").start();
    }

    private void showResetDialog() {
        Context ctx = getContext();
        if (ctx == null || mBusy) return;
        try {
            new COUIAlertDialogBuilder(ctx)
                    .setTitle("Reset to default?")
                    .setMessage("Restore the default ColorOS card and clear custom media, blur, audio, text color, and visibility toggles.")
                    .setPositiveButton("Reset", (dialog, which) -> performReset())
                    .setNegativeButton("Cancel", null)
                    .show();
        } catch (Throwable t) {
            Log.w(TAG, "COUIAlertDialogBuilder failed, resetting directly", t);
            performReset();
        }
    }

    private void performReset() {
        Context ctx = getContext();
        if (ctx == null) return;
        TaroCustomAboutPrefs.resetToDefault(ctx);
        mDraftType = TaroCustomAboutPrefs.TYPE_NONE;
        mDraftFile = null;
        mDraftName = "";
        mDraftBlur = 0;
        mDraftAudio = false;
        mDraftHideColorOs = false;
        mDraftHideVersion = false;
        mDraftHideUpdate = false;
        mDraftColorOsColor = TaroCustomAboutPrefs.DEFAULT_COLOROS_COLOR;
        mDraftVer = System.currentTimeMillis();
        syncUiFromDraft();
    }

    private void onApplyClicked() {
        Context ctx = getContext();
        if (ctx == null || mBusy) return;
        mBusy = true;
        setDockEnabled(false);
        final Context appCtx = ctx.getApplicationContext();
        final String type = mDraftType;
        final File file = mDraftFile;
        final String name = mDraftName;
        final int blur = mDraftBlur;
        final boolean audio = mDraftAudio;
        final boolean hideColorOs = mDraftHideColorOs;
        final boolean hideVersion = mDraftHideVersion;
        final boolean hideUpdate = mDraftHideUpdate;
        final int colorOsColor = mDraftColorOsColor;

        new Thread(() -> {
            try {
                TaroCustomAboutPrefs.commit(
                        appCtx, type, file, name, blur, audio,
                        hideColorOs, hideVersion, hideUpdate, colorOsColor);
                mMain.post(() -> {
                    mBusy = false;
                    if (!isAdded()) return;
                    Activity act = getActivity();
                    if (act != null) {
                        act.finish();
                    }
                });
            } catch (Throwable t) {
                Log.w(TAG, "Apply failed", t);
                mMain.post(() -> {
                    mBusy = false;
                    setDockEnabled(true);
                    if (isAdded() && getContext() != null) {
                        Toast.makeText(getContext(), "Failed to save custom card", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }, "TaroAboutCommit").start();
    }

    private void onCancelClicked() {
        if (mBusy) return;
        Context ctx = getContext();
        if (ctx != null) {
            TaroCustomAboutPrefs.cleanupStaging(ctx);
        }
        Activity act = getActivity();
        if (act != null) {
            act.finish();
        }
    }

    private void setDockEnabled(boolean enabled) {
        if (mApplyBtn != null) {
            mApplyBtn.setEnabled(enabled);
            mApplyBtn.setAlpha(enabled ? 1.0f : 0.45f);
        }
        if (mCancelBtn != null) {
            mCancelBtn.setEnabled(enabled);
            mCancelBtn.setAlpha(enabled ? 1.0f : 0.45f);
        }
    }

    private FrameLayout buildBottomCapsuleDock(Context ctx) {
        FrameLayout dock = new FrameLayout(ctx);
        dock.setClipChildren(false);
        dock.setClipToPadding(false);
        dock.setPadding(0, dp(8), 0, dp(24));

        int pillBg = mNight ? 0xFF242426 : 0xFFFFFFFF;
        int borderColor = mNight ? 0x22FFFFFF : 0x14000000;
        int dividerColor = mNight ? 0x1FFFFFFF : 0xFFEBECEF;
        int iconColor = mNight ? 0xFFF5F5F7 : 0xFF1A1A1A;

        LinearLayout pill = new LinearLayout(ctx);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER);
        pill.setElevation(dp(10));
        GradientDrawable pillBgDrawable = new GradientDrawable();
        pillBgDrawable.setColor(pillBg);
        pillBgDrawable.setCornerRadius(dp(28));
        pillBgDrawable.setStroke(Math.max(1, Math.round(mDensity * 0.5f)), borderColor);
        pill.setBackground(pillBgDrawable);

        mApplyBtn = buildCapsuleActionButton(ctx, VectorGlyphDrawable.CHECK, "Apply", iconColor, v -> onApplyClicked());
        View vDiv = new View(ctx);
        vDiv.setBackgroundColor(dividerColor);
        mCancelBtn = buildCapsuleActionButton(ctx, VectorGlyphDrawable.CLOSE, "Cancel", iconColor, v -> onCancelClicked());

        pill.addView(mApplyBtn, new LinearLayout.LayoutParams(dp(112), dp(54)));
        pill.addView(vDiv, new LinearLayout.LayoutParams(Math.max(1, Math.round(mDensity * 0.5f)), dp(22)));
        pill.addView(mCancelBtn, new LinearLayout.LayoutParams(dp(112), dp(54)));

        dock.addView(pill, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        return dock;
    }

    private View buildCapsuleActionButton(Context ctx, int glyphType, String desc, int iconColor, View.OnClickListener l) {
        FrameLayout btn = new FrameLayout(ctx);
        btn.setContentDescription(desc);
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setOnClickListener(l);
        ImageView iv = new ImageView(ctx);
        iv.setImageDrawable(new VectorGlyphDrawable(glyphType, iconColor, mDensity));
        btn.addView(iv, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        return btn;
    }

    private int dp(int v) {
        return Math.round(v * mDensity);
    }

    private static final class VectorGlyphDrawable extends Drawable {
        static final int CHECK = 1;
        static final int CLOSE = 2;

        private final int mType;
        private final Paint mPaint;
        private final Path mPath = new Path();

        VectorGlyphDrawable(int type, int color, float density) {
            mType = type;
            mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            mPaint.setStyle(Paint.Style.STROKE);
            mPaint.setStrokeCap(Paint.Cap.ROUND);
            mPaint.setStrokeJoin(Paint.Join.ROUND);
            mPaint.setStrokeWidth(Math.max(2.0f, 1.9f * density));
            mPaint.setColor(color);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float w = b.width();
            float h = b.height();
            if (w <= 0 || h <= 0) return;
            mPath.reset();
            if (mType == CHECK) {
                mPath.moveTo(b.left + w * 0.18f, b.top + h * 0.52f);
                mPath.lineTo(b.left + w * 0.42f, b.top + h * 0.76f);
                mPath.lineTo(b.left + w * 0.84f, b.top + h * 0.26f);
            } else {
                mPath.moveTo(b.left + w * 0.24f, b.top + h * 0.24f);
                mPath.lineTo(b.left + w * 0.76f, b.top + h * 0.76f);
                mPath.moveTo(b.left + w * 0.76f, b.top + h * 0.24f);
                mPath.lineTo(b.left + w * 0.24f, b.top + h * 0.76f);
            }
            canvas.drawPath(mPath, mPaint);
        }

        @Override public void setAlpha(int alpha) { mPaint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { mPaint.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
