package com.android.settings;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceScreen;
public abstract class SettingsPreferenceFragment extends PreferenceFragmentCompat {
    public void setPreferenceScreen(PreferenceScreen screen) {}
    public int getMetricsCategory() { return 0; }
}
