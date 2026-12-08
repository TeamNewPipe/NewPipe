package org.schabi.newpipe.local.bookmark;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.StringRes;
import androidx.preference.PreferenceManager;

import org.schabi.newpipe.R;

public enum PlaylistSortMode {
    NAME("name", R.string.name),
    LOCAL_FIRST("local_first", R.string.sort_local_first),
    CUSTOM("custom", R.string.sort_custom);

    public static final String PREFERENCE_KEY = "playlist_sort_mode";

    private final String preferenceValue;

    @StringRes
    private final int labelRes;

    PlaylistSortMode(final String preferenceValue, @StringRes final int labelRes) {
        this.preferenceValue = preferenceValue;
        this.labelRes = labelRes;
    }

    public static PlaylistSortMode fromPreferences(final Context context) {
        final SharedPreferences preferences =
                PreferenceManager.getDefaultSharedPreferences(context);
        final String value = preferences.getString(PREFERENCE_KEY, CUSTOM.preferenceValue);
        for (final PlaylistSortMode mode : values()) {
            if (mode.preferenceValue.equals(value)) {
                return mode;
            }
        }
        return CUSTOM;
    }

    @StringRes
    public int getLabelRes() {
        return labelRes;
    }

    /**
     * Whether the user may reorder the playlists by dragging them.
     *
     * <p>Only the {@link #CUSTOM} order is persisted, so it is the only order in which a
     * reorder can be saved; {@link #NAME} and {@link #LOCAL_FIRST} are derived views.</p>
     *
     * @return true only for {@link #CUSTOM}
     */
    public boolean allowsManualReorder() {
        return this == CUSTOM;
    }

    public void save(final Context context) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit()
                .putString(PREFERENCE_KEY, preferenceValue)
                .apply();
    }
}
