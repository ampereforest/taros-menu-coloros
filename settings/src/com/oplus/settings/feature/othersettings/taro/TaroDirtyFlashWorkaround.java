package com.oplus.settings.feature.othersettings.taro;

import android.content.Context;
import android.content.DialogInterface;
import android.os.PowerManager;
import android.util.Log;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceGroup;
import com.coui.appcompat.dialog.COUIAlertDialogBuilder;
import com.oplus.settings.widget.preference.SettingsSimpleJumpPreference;
import java.lang.reflect.Method;

public final class TaroDirtyFlashWorkaround {
    public static final String KEY_DIRTY_FLASH = "cos17_dirty_flash_workaround";
    private static final String PROP_CLEAN = "persist.sys.cos17.dirty_flash_clean";
    private static final String TAG = "TaroDirtyFlash";

    private TaroDirtyFlashWorkaround() {}

    public static void install(PreferenceFragmentCompat frag) {
        if (frag == null) return;
        try {
            if (frag.findPreference(KEY_DIRTY_FLASH) != null) return;
            Preference topPref = frag.findPreference("dev_top");
            PreferenceGroup parent = (topPref instanceof PreferenceGroup)
                    ? (PreferenceGroup) topPref
                    : frag.getPreferenceScreen();
            if (parent == null) return;

            Context ctx = parent.getContext();
            if (ctx == null) return;

            SettingsSimpleJumpPreference pref = new SettingsSimpleJumpPreference(ctx);
            pref.setKey(KEY_DIRTY_FLASH);
            pref.setPersistent(false);
            pref.setTitle("Dirty flash workaround");
            pref.setIconSpaceReserved(false);
            pref.setOrder(110);
            pref.setOnPreferenceClickListener(new ClickHandler(ctx));
            parent.addPreference(pref);
        } catch (RuntimeException | LinkageError e) {
            Log.w(TAG, "Failed to install Dirty flash workaround item", e);
        }
    }

    static void setSystemProp(String key, String val) {
        try {
            Class<?> sp = Class.forName("android.os.SystemProperties");
            Method m = sp.getMethod("set", String.class, String.class);
            m.invoke(null, key, val);
        } catch (Throwable t) {
            Log.w(TAG, "SystemProperties.set failed for " + key, t);
        }
    }

    static void triggerCleanAndReboot(Context ctx) {
        setSystemProp(PROP_CLEAN, "1");
        try {
            PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                pm.reboot("dirty_flash_clean");
                return;
            }
        } catch (Throwable t) {
            Log.w(TAG, "PowerManager.reboot failed, falling back to sys.powerctl", t);
        }
        setSystemProp("sys.powerctl", "reboot,dirty_flash_clean");
    }

    public static final class ClickHandler implements Preference.OnPreferenceClickListener {
        private final Context mCtx;

        public ClickHandler(Context ctx) {
            mCtx = ctx;
        }

        @Override
        public boolean onPreferenceClick(Preference preference) {
            try {
                COUIAlertDialogBuilder b = new COUIAlertDialogBuilder(mCtx);
                b.setTitle("Dirty flash workaround");
                b.setMessage("This will take a while");
                b.setCancelable(true);
                b.setPositiveButton("Continue", new ConfirmHandler(mCtx));
                b.setNegativeButton("Cancel", null);
                b.show();
            } catch (Throwable t) {
                Log.w(TAG, "Failed to show Dirty flash workaround dialog", t);
            }
            return true;
        }
    }

    public static final class ConfirmHandler implements DialogInterface.OnClickListener {
        private final Context mCtx;

        public ConfirmHandler(Context ctx) {
            mCtx = ctx;
        }

        @Override
        public void onClick(DialogInterface dialog, int which) {
            triggerCleanAndReboot(mCtx);
        }
    }
}
