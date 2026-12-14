package androidx.fragment.app;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

public class Fragment {
    public void onCreate(Bundle savedInstanceState) {}
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) { return null; }
    public void onViewCreated(View view, Bundle savedInstanceState) {}
    public void onStart() {}
    public void onResume() {}
    public void onPause() {}
    public void onStop() {}
    public void onDestroyView() {}
    public void onDestroy() {}
    public Context getContext() { return null; }
    public Context requireContext() { return null; }
    public FragmentActivity getActivity() { return null; }
    public Bundle getArguments() { return null; }
    public final boolean isAdded() { return true; }
    public void startActivityForResult(Intent intent, int requestCode) {}
    public void onActivityResult(int requestCode, int resultCode, Intent data) {}
}
