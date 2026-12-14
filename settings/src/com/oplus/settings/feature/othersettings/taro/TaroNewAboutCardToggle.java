package com.oplus.settings.feature.othersettings.taro;

import android.content.ContentResolver;
import android.content.Context;
import android.provider.Settings;
import android.util.Log;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceGroup;
import com.oplus.settings.widget.preference.SettingSwitchPreference;

/**
 * Installs the "New about device card" toggle inside Settings > System & update > Taro's Menu.
 */
public final class TaroNewAboutCardToggle {
    public static final String KEY_NEW_ABOUT_CARD = "cos17_new_about_info_card";
    private static final String TAG = "TaroNewAboutCardToggle";

    private TaroNewAboutCardToggle() {}

    public static void install(PreferenceFragmentCompat frag) {
        if (frag == null) return;
        try {
            Preference existing = frag.findPreference(KEY_NEW_ABOUT_CARD);
            if (existing != null) {
                sync(frag);
                return;
            }
            Preference topPref = frag.findPreference("dev_top");
            PreferenceGroup parent = (topPref instanceof PreferenceGroup)
                    ? (PreferenceGroup) topPref
                    : frag.getPreferenceScreen();
            if (parent == null) return;

            Context ctx = parent.getContext();
            if (ctx == null) return;
            ContentResolver cr = ctx.getContentResolver();
            boolean enabled = readEnabled(cr);

            SettingSwitchPreference sw = new SettingSwitchPreference(ctx);
            sw.setKey(KEY_NEW_ABOUT_CARD);
            sw.setPersistent(false);
            sw.setTitle("New about device card");
            sw.setIconSpaceReserved(false);
            sw.setOrder(100);
            sw.setChecked(enabled);
            sw.setOnPreferenceChangeListener(new ToggleListener(cr, sw));
            parent.addPreference(sw);
        } catch (RuntimeException | LinkageError e) {
            Log.w(TAG, "Failed to install New about device card toggle", e);
        }
    }

    public static void sync(PreferenceFragmentCompat frag) {
        if (frag == null) return;
        try {
            Preference p = frag.findPreference(KEY_NEW_ABOUT_CARD);
            if (p instanceof SettingSwitchPreference) {
                SettingSwitchPreference sw = (SettingSwitchPreference) p;
                Context ctx = sw.getContext();
                if (ctx != null) {
                    sw.setChecked(readEnabled(ctx.getContentResolver()));
                }
            }
        } catch (RuntimeException | LinkageError e) {
            Log.w(TAG, "Failed to sync New about device card toggle", e);
        }
    }

    private static boolean readEnabled(ContentResolver cr) {
        if (cr == null) return false;
        try {
            return Settings.Global.getInt(cr, KEY_NEW_ABOUT_CARD, 0) == 1;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public static final class ToggleListener implements Preference.OnPreferenceChangeListener {
        private final ContentResolver mCr;
        private final SettingSwitchPreference mSw;

        public ToggleListener(ContentResolver cr, SettingSwitchPreference sw) {
            mCr = cr;
            mSw = sw;
        }

        @Override
        public boolean onPreferenceChange(Preference preference, Object newValue) {
            if (!(newValue instanceof Boolean)) return false;
            boolean checked = (Boolean) newValue;
            try {
                Settings.Global.putInt(mCr, KEY_NEW_ABOUT_CARD, checked ? 1 : 0);
            } catch (RuntimeException e) {
                Log.w(TAG, "Failed to write cos17_new_about_info_card", e);
            }
            mSw.setChecked(checked);
            return true;
        }
    }
}
