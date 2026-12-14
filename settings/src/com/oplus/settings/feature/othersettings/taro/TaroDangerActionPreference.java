package com.oplus.settings.feature.othersettings.taro;

import android.content.Context;
import android.content.res.Configuration;
import android.view.View;
import android.widget.TextView;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

/**
 * Native COUI Preference row with ColorOS danger red text for "Reset to default".
 */
public final class TaroDangerActionPreference extends Preference {
    public TaroDangerActionPreference(Context ctx) {
        super(ctx);
        setPersistent(false);
        setIconSpaceReserved(false);
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        if (holder == null) return;
        View titleRaw = holder.findViewById(android.R.id.title);
        if (titleRaw instanceof TextView) {
            Context ctx = titleRaw.getContext();
            int uiMode = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            boolean night = (uiMode == Configuration.UI_MODE_NIGHT_YES);
            ((TextView) titleRaw).setTextColor(night ? 0xFFFF5252 : 0xFFE53935);
        }
    }
}
