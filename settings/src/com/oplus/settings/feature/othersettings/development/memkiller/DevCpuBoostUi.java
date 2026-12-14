package com.oplus.settings.feature.othersettings.development.memkiller;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.util.Log;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceGroup;
import com.oplus.settings.widget.preference.SettingSwitchPreference;
import com.oplus.settings.widget.preference.SettingsSimpleJumpPreference;

/** Inserts "Enable CPU boost", "Enable Oplus Camera", and "ANGLE graphics driver" in Taro's Menu. */
public final class DevCpuBoostUi {
    private static final String TAG = "DevCpuBoostUi";
    private static final String KEY_DEV_TOP = "dev_top";
    private static final String KEY_MEMORY = "memory";
    public static final String KEY_CPU_BOOST = "cos17_cpu_boost_enable";
    public static final String KEY_OPLUS_CAM = "cos17_oplus_camera_enable";
    public static final String KEY_ANGLE = "cos17_angle_graphics_driver";
    private static final String PKG_OPLUS_CAM = "com.oplus.camera";

    private DevCpuBoostUi() {}

    private static boolean readCpuBoostEnabled(ContentResolver cr) {
        try {
            return Settings.Global.getInt(cr, KEY_CPU_BOOST, 0) == 1;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private static boolean isOplusCamInstalled(Context ctx) {
        try {
            ctx.getPackageManager().getPackageInfo(PKG_OPLUS_CAM, PackageManager.MATCH_DISABLED_COMPONENTS);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private static boolean isOplusCamEnabled(Context ctx) {
        try {
            int state = ctx.getPackageManager().getApplicationEnabledSetting(PKG_OPLUS_CAM);
            return state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
                    || state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
        } catch (Exception ignored) {
            return false;
        }
    }

    private static boolean setOplusCamEnabled(Context ctx, boolean enabled) {
        try {
            int state = enabled
                    ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    : PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER;
            ctx.getPackageManager().setApplicationEnabledSetting(PKG_OPLUS_CAM, state, 0);
            Settings.Global.putInt(ctx.getContentResolver(), KEY_OPLUS_CAM, enabled ? 1 : 0);
            return true;
        } catch (Exception e) {
            Log.w(TAG, "Failed to toggle OplusCamera enabled=" + enabled, e);
            return false;
        }
    }

    private static boolean isCustomKey(String key) {
        return KEY_MEMORY.equals(key)
                || DevMemKillerUi.KEY_DISABLE_MEM_KILLER.equals(key)
                || MemKillerSliderPreference.KEY_MIN_FREE_MB.equals(key)
                || DevCutoutUi.KEY_DISABLE_CUTOUT.equals(key)
                || KEY_CPU_BOOST.equals(key)
                || KEY_OPLUS_CAM.equals(key)
                || KEY_ANGLE.equals(key);
    }

    private static void shiftFollowingOrders(PreferenceGroup parent, int minOrder, int delta) {
        int count = parent.getPreferenceCount();
        for (int i = 0; i < count; i++) {
            Preference p = parent.getPreference(i);
            if (p != null && !isCustomKey(p.getKey()) && p.getOrder() >= minOrder) {
                p.setOrder(p.getOrder() + delta);
            }
        }
    }

    public static void install(PreferenceFragmentCompat fragment) {
        if (fragment == null) return;
        try {
            Preference topRaw = fragment.findPreference(KEY_DEV_TOP);
            Preference memPref = fragment.findPreference(KEY_MEMORY);
            PreferenceGroup parent = (topRaw instanceof PreferenceGroup) ? (PreferenceGroup) topRaw : null;
            if (parent == null && memPref != null) parent = memPref.getParent();
            if (parent == null) parent = fragment.getPreferenceScreen();
            if (parent == null) return;

            int baseOrder = (memPref != null && memPref.getOrder() != Integer.MAX_VALUE) ? memPref.getOrder() : -85;
            if (fragment.findPreference(KEY_CPU_BOOST) != null) {
                sync(fragment);
                installOplusCamAndAngle(fragment, parent, baseOrder);
                return;
            }

            final Context ctx = parent.getContext();
            final ContentResolver cr = ctx.getContentResolver();
            final SettingSwitchPreference sw = new SettingSwitchPreference(ctx);
            sw.setKey(KEY_CPU_BOOST);
            sw.setPersistent(false);
            sw.setTitle("Enable CPU boost");
            sw.setChecked(readCpuBoostEnabled(cr));
            sw.setOrder(baseOrder + 4);
            sw.setOnPreferenceChangeListener((pref, newValue) -> {
                if (!(newValue instanceof Boolean)) return false;
                boolean en = (Boolean) newValue;
                try {
                    Settings.Global.putInt(cr, KEY_CPU_BOOST, en ? 1 : 0);
                } catch (RuntimeException ignored) {}
                sw.setChecked(en);
                return true;
            });
            parent.addPreference(sw);
            installOplusCamAndAngle(fragment, parent, baseOrder);
        } catch (RuntimeException | LinkageError e) {
            Log.w(TAG, "Failed to install DevCpuBoostUi / OplusCam / ANGLE UI", e);
        }
    }

    private static void installOplusCamAndAngle(
            PreferenceFragmentCompat fragment, PreferenceGroup parent, int baseOrder) {
        final Context ctx = parent.getContext();
        shiftFollowingOrders(parent, baseOrder + 5, 10);

        if (fragment.findPreference(KEY_OPLUS_CAM) == null) {
            final SettingSwitchPreference camSw = new SettingSwitchPreference(ctx);
            camSw.setKey(KEY_OPLUS_CAM);
            camSw.setPersistent(false);
            camSw.setTitle("Enable Oplus Camera");
            boolean installed = isOplusCamInstalled(ctx);
            camSw.setEnabled(installed);
            camSw.setChecked(installed && isOplusCamEnabled(ctx));
            camSw.setOrder(baseOrder + 5);
            camSw.setOnPreferenceChangeListener((pref, newValue) -> {
                if (!(newValue instanceof Boolean)) return false;
                boolean ok = setOplusCamEnabled(ctx, (Boolean) newValue);
                camSw.setChecked(isOplusCamEnabled(ctx));
                return ok;
            });
            parent.addPreference(camSw);
        }

        if (fragment.findPreference(KEY_ANGLE) == null) {
            SettingsSimpleJumpPreference anglePref = new SettingsSimpleJumpPreference(ctx);
            anglePref.setKey(KEY_ANGLE);
            anglePref.setPersistent(false);
            anglePref.setTitle("ANGLE graphics driver");
            anglePref.setSummary("Switch OpenGL apps to ANGLE (Vulkan)");
            anglePref.setOrder(baseOrder + 6);
            Intent intent = new Intent("com.dada.coloros.angle.ACTION_MANAGE_ANGLE");
            intent.setComponent(new ComponentName(
                    "com.dada.coloros.angle", "com.dada.coloros.angle.MainActivity"));
            anglePref.setIntent(intent);
            parent.addPreference(anglePref);
        }
    }

    public static void sync(PreferenceFragmentCompat fragment) {
        if (fragment == null) return;
        try {
            Preference pCpu = fragment.findPreference(KEY_CPU_BOOST);
            if (pCpu instanceof SettingSwitchPreference) {
                Context ctx = pCpu.getContext();
                if (ctx != null) {
                    ((SettingSwitchPreference) pCpu).setChecked(readCpuBoostEnabled(ctx.getContentResolver()));
                }
            }
            Preference pCam = fragment.findPreference(KEY_OPLUS_CAM);
            if (pCam instanceof SettingSwitchPreference) {
                Context ctx = pCam.getContext();
                if (ctx != null) {
                    boolean installed = isOplusCamInstalled(ctx);
                    pCam.setEnabled(installed);
                    ((SettingSwitchPreference) pCam).setChecked(installed && isOplusCamEnabled(ctx));
                }
            }
        } catch (RuntimeException | LinkageError e) {
            Log.w(TAG, "Failed to sync DevCpuBoostUi / OplusCam UI", e);
        }
    }
}
