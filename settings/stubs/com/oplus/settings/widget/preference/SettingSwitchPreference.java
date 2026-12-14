package com.oplus.settings.widget.preference;
import android.content.Context;
import androidx.preference.Preference;
public class SettingSwitchPreference extends Preference {
    public SettingSwitchPreference(Context ctx) { super(ctx); }
    public void setChecked(boolean checked) {}
    public boolean isChecked() { return false; }
}
