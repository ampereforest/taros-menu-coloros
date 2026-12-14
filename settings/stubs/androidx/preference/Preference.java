package androidx.preference;
import android.content.Context;
public class Preference {
    public interface OnPreferenceClickListener { boolean onPreferenceClick(Preference p); }
    public interface OnPreferenceChangeListener { boolean onPreferenceChange(Preference p, Object newValue); }
    public Preference(Context ctx) {}
    public Context getContext() { return null; }
    public void setKey(String key) {}
    public void setTitle(CharSequence title) {}
    public void setSummary(CharSequence summary) {}
    public void setPersistent(boolean p) {}
    public void setSelectable(boolean s) {}
    public void setVisible(boolean v) {}
    public boolean isVisible() { return true; }
    public void setOrder(int order) {}
    public void setIconSpaceReserved(boolean r) {}
    public void setFragment(String f) {}
    public void setLayoutResource(int resId) {}
    public void setOnPreferenceClickListener(OnPreferenceClickListener l) {}
    public void setOnPreferenceChangeListener(OnPreferenceChangeListener l) {}
    public void onBindViewHolder(PreferenceViewHolder holder) {}
    protected void notifyChanged() {}

    public PreferenceGroup getParent() { return null; }
    public void setEnabled(boolean enabled) {}
    public void setIntent(android.content.Intent intent) {}

    public boolean isEnabled() { return true; }

    public String getKey() { return null; }
    public int getOrder() { return Integer.MAX_VALUE; }
}
