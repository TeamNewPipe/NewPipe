package org.schabi.newpipe.local.bookmark;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.StringRes;
import androidx.preference.PreferenceManager;

import org.schabi.newpipe.R;

public enum PlaylistSortMode {
    NAME("name", R.string.name),
    TYPE("type", R.string.sort_type),
    CUSTOM("custom", R.string.sort_custom);

    public static final String PREFERENCE_KEY = "playlist_sort_mode";
    public static final String REVERSE_PREFERENCE_KEY = "playlist_sort_reverse";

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
     * reorder can be saved; {@link #NAME} and {@link #TYPE} are derived views.</p>
     *
     * @return true only for {@link #CUSTOM}
     */
    public boolean allowsManualReorder() {
        return this == CUSTOM;
    }

    /**
     * Whether the order can be reversed with the A-Z / Z-A toggle.
     *
     * <p>{@link #CUSTOM} has its own stored order and is left untouched.</p>
     *
     * @return true for {@link #NAME} and {@link #TYPE}
     */
    public boolean supportsReverseOrder() {
        return this != CUSTOM;
    }

    public static boolean isReversed(final Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getBoolean(REVERSE_PREFERENCE_KEY, false);
    }

    public static void setReversed(final Context context, final boolean reversed) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit()
                .putBoolean(REVERSE_PREFERENCE_KEY, reversed)
                .apply();
    }

    public void save(final Context context) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit()
                .putString(PREFERENCE_KEY, preferenceValue)
                .apply();
    }
}
