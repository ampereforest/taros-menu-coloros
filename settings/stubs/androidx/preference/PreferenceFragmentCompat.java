package androidx.preference;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
public abstract class PreferenceFragmentCompat extends Fragment {
    public Preference findPreference(CharSequence key) { return null; }
    public PreferenceScreen getPreferenceScreen() { return null; }
    public PreferenceManager getPreferenceManager() { return null; }
    public RecyclerView getListView() { return null; }
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {}
}
