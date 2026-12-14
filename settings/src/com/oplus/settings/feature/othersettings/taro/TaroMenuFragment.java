package com.oplus.settings.feature.othersettings.taro;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import androidx.preference.PreferenceManager;
import androidx.preference.PreferenceScreen;
import com.android.settings.dashboard.DashboardFragment;
import com.android.settingslib.core.AbstractPreferenceController;
import com.oplus.settings.NoSearchMenuPreferenceFragment;
import com.oplus.settings.feature.othersettings.development.memkiller.DevMemKillerUi;
import com.oplus.settings.widget.preference.SettingsPreferenceCategory;
import java.util.ArrayList;
import java.util.List;

/**
 * Taro's Menu host fragment under Settings > Additional settings.
 */
public final class TaroMenuFragment extends DashboardFragment
        implements NoSearchMenuPreferenceFragment {

    @Override
    public List<AbstractPreferenceController> createPreferenceControllers(Context context) {
        return new ArrayList<>();
    }

    @Override
    public String getLogTag() {
        return "TaroMenuFragment";
    }

    @Override
    public int getMetricsCategory() {
        return 744;
    }

    @Override
    public int getPreferenceScreenResId() {
        return 0;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Activity activity = getActivity();
        if (activity != null) {
            activity.setTitle("Taro's Menu");
        }
        DevMemKillerUi.install(this);
        TaroNewAboutCardToggle.install(this);
        TaroCustomAboutCardEntry.install(this);
        TaroDirtyFlashWorkaround.install(this);
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        super.onCreatePreferences(savedInstanceState, rootKey);
        PreferenceManager pm = getPreferenceManager();
        Context ctx = getContext();
        if (pm != null && ctx != null) {
            PreferenceScreen screen = pm.createPreferenceScreen(ctx);
            screen.setTitle("Taro's Menu");
            SettingsPreferenceCategory top = new SettingsPreferenceCategory(ctx);
            top.setKey("dev_top");
            top.setOrder(10);
            screen.addPreference(top);
            setPreferenceScreen(screen);
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        DevMemKillerUi.sync(this);
        TaroNewAboutCardToggle.sync(this);
    }

    @Override
    public void onResume() {
        super.onResume();
        DevMemKillerUi.sync(this);
        TaroNewAboutCardToggle.sync(this);
    }

    public boolean useDrawPath() {
        return true;
    }

    public boolean useOplusOSStyle() {
        return true;
    }

    public boolean useSimpleLayout() {
        return true;
    }
}
