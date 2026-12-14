package androidx.preference;
import android.content.Context;
public class PreferenceGroup extends Preference {
    public PreferenceGroup(Context ctx) { super(ctx); }
    public boolean addPreference(Preference p) { return false; }

    public int getPreferenceCount() { return 0; }
    public Preference getPreference(int index) { return null; }
}
