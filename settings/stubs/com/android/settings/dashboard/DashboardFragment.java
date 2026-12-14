package com.android.settings.dashboard;
import android.content.Context;
import com.android.settings.SettingsPreferenceFragment;
import com.android.settingslib.core.AbstractPreferenceController;
import java.util.List;
public abstract class DashboardFragment extends SettingsPreferenceFragment {
    public List<AbstractPreferenceController> createPreferenceControllers(Context ctx) { return null; }
    public String getLogTag() { return null; }
    public int getPreferenceScreenResId() { return 0; }
}
