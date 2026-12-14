package com.oplus.settings.feature.othersettings.development.memkiller;

import android.content.ContentResolver;
import android.content.Context;
import android.provider.Settings;
import android.util.Log;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceGroup;
import com.oplus.settings.widget.preference.SettingSwitchPreference;

/** Inserts "Disable cutout" switch in Taro's Menu and chains DevCpuBoostUi. */
public final class DevCutoutUi {
    private static final String TAG = "DevCutoutUi";
    private static final String KEY_DEV_TOP = "dev_top";
    private static final String KEY_MEMORY = "memory";
    public static final String KEY_DISABLE_CUTOUT = "cos17_cutout_disable";
    public static final String SETTING_DISABLE_CUTOUT = "cos17_disable_cutout";

    private DevCutoutUi() {}

    private static boolean readEnabled(ContentResolver cr) {
        try {
            return Settings.Global.getInt(cr, SETTING_DISABLE_CUTOUT, 0) == 1;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    public static void install(PreferenceFragmentCompat fragment) {
        if (fragment == null) return;
        try {
            if (fragment.findPreference(KEY_DISABLE_CUTOUT) != null) {
                sync(fragment);
                DevCpuBoostUi.install(fragment);
                return;
            }
            Preference topRaw = fragment.findPreference(KEY_DEV_TOP);
            Preference memPref = fragment.findPreference(KEY_MEMORY);
            PreferenceGroup parent = (topRaw instanceof PreferenceGroup) ? (PreferenceGroup) topRaw : null;
            if (parent == null && memPref != null) parent = memPref.getParent();
            if (parent == null) parent = fragment.getPreferenceScreen();
            if (parent == null) return;

            final Context ctx = parent.getContext();
            final ContentResolver cr = ctx.getContentResolver();
            int baseOrder = (memPref != null && memPref.getOrder() != Integer.MAX_VALUE) ? memPref.getOrder() : -85;

            final SettingSwitchPreference sw = new SettingSwitchPreference(ctx);
            sw.setKey(KEY_DISABLE_CUTOUT);
            sw.setPersistent(false);
            sw.setTitle("Disable cutout");
            sw.setChecked(readEnabled(cr));
            sw.setOrder(baseOrder + 3);
            sw.setOnPreferenceChangeListener((pref, newValue) -> {
                if (!(newValue instanceof Boolean)) return false;
                boolean en = (Boolean) newValue;
                try {
                    Settings.Global.putInt(cr, SETTING_DISABLE_CUTOUT, en ? 1 : 0);
                } catch (RuntimeException ignored) {}
                sw.setChecked(en);
                return true;
            });
            parent.addPreference(sw);
            DevCpuBoostUi.install(fragment);
        } catch (RuntimeException | LinkageError e) {
            Log.w(TAG, "Failed to install Disable cutout UI", e);
        }
    }

    public static void sync(PreferenceFragmentCompat fragment) {
        if (fragment == null) return;
        try {
            Preference p = fragment.findPreference(KEY_DISABLE_CUTOUT);
            if (p instanceof SettingSwitchPreference) {
                Context ctx = p.getContext();
                if (ctx != null) {
                    ((SettingSwitchPreference) p).setChecked(readEnabled(ctx.getContentResolver()));
                }
            }
            DevCpuBoostUi.sync(fragment);
        } catch (RuntimeException | LinkageError e) {
            Log.w(TAG, "Failed to sync Disable cutout UI", e);
        }
    }
}
