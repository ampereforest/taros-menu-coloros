package androidx.recyclerview.widget;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
public class RecyclerView extends ViewGroup {
    public static class ViewHolder {
        public View itemView;
    }
    public RecyclerView(Context ctx) { super(ctx); }
    @Override protected void onLayout(boolean c, int l, int t, int r, int b) {}
}
