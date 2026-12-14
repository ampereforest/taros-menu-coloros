package com.oplus.settings.feature.othersettings.taro;

import android.content.Context;
import android.util.Log;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceGroup;
import com.oplus.settings.widget.preference.SettingsSimpleJumpPreference;

/**
 * Installs the "Custom about device card" COUI chevron preference directly below
 * "New about device card" (order=100) and above "Dirty flash workaround" (order=110)
 * inside Settings > System & update > Taro's Menu.
 */
public final class TaroCustomAboutCardEntry {
    public static final String KEY_CUSTOM_ABOUT_CARD = "cos17_custom_about_info_card";
    public static final String FRAGMENT_NAME =
            "com.oplus.settings.feature.othersettings.taro.TaroCustomAboutCardFragment";
    private static final String TAG = "TaroCustomAbout";

    private TaroCustomAboutCardEntry() {}

    public static void install(PreferenceFragmentCompat frag) {
        if (frag == null) return;
        try {
            if (frag.findPreference(KEY_CUSTOM_ABOUT_CARD) != null) return;
            Preference topPref = frag.findPreference("dev_top");
            PreferenceGroup parent = (topPref instanceof PreferenceGroup)
                    ? (PreferenceGroup) topPref
                    : frag.getPreferenceScreen();
            if (parent == null) return;

            Context ctx = parent.getContext();
            if (ctx == null) return;

            SettingsSimpleJumpPreference pref = new SettingsSimpleJumpPreference(ctx);
            pref.setKey(KEY_CUSTOM_ABOUT_CARD);
            pref.setPersistent(false);
            pref.setTitle("Custom about device card");
            pref.setIconSpaceReserved(false);
            pref.setOrder(105);
            pref.setFragment(FRAGMENT_NAME);
            parent.addPreference(pref);
        } catch (RuntimeException | LinkageError e) {
            Log.w(TAG, "Failed to install Custom about device card entry", e);
        }
    }
}
