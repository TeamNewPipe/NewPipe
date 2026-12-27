package org.schabi.newpipe.player.helper;

import android.content.Context;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import org.schabi.newpipe.R;
import org.schabi.newpipe.player.SleepTimer;

/**
 * Lets the user choose when playback should be paused by the {@link SleepTimer}.
 */
public final class SleepTimerDialog {
    private static final int[] MINUTES = {10, 15, 20, 30, 45, 60};

    // the choices are: off, then all of the minutes above, then end of video
    private static final int OFF_INDEX = 0;
    private static final int END_OF_VIDEO_INDEX = MINUTES.length + 1;

    private SleepTimerDialog() {
    }

    /**
     * @param context    the context of an activity
     * @param sleepTimer the timer to show and change
     */
    public static void show(@NonNull final Context context, @NonNull final SleepTimer sleepTimer) {
        final long remainingMillis = sleepTimer.getRemainingMillis();
        final String title = remainingMillis > 0
                ? context.getString(R.string.sleep_timer_time_left,
                        PlayerHelper.getTimeString(remainingMillis))
                : context.getString(R.string.sleep_timer);

        new AlertDialog.Builder(context)
                .setTitle(title)
                .setSingleChoiceItems(getChoices(context), getSelectedIndex(sleepTimer),
                        (dialog, index) -> {
                            onChosen(context, sleepTimer, index);
                            dialog.dismiss();
                        })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @NonNull
    private static String[] getChoices(@NonNull final Context context) {
        final String[] choices = new String[MINUTES.length + 2];
        choices[OFF_INDEX] = context.getString(R.string.off);
        for (int i = 0; i < MINUTES.length; i++) {
            choices[i + 1] = getMinutesString(context, MINUTES[i]);
        }
        choices[END_OF_VIDEO_INDEX] = context.getString(R.string.sleep_timer_end_of_video);
        return choices;
    }

    private static int getSelectedIndex(@NonNull final SleepTimer sleepTimer) {
        if (sleepTimer.isEndOfVideo()) {
            return END_OF_VIDEO_INDEX;
        }
        for (int i = 0; i < MINUTES.length; i++) {
            if (MINUTES[i] == sleepTimer.getSelectedMinutes()) {
                return i + 1;
            }
        }
        return OFF_INDEX;
    }

    private static void onChosen(@NonNull final Context context,
                                 @NonNull final SleepTimer sleepTimer,
                                 final int index) {
        final String message;
        if (index == OFF_INDEX) {
            if (!sleepTimer.isActive()) {
                return;
            }
            sleepTimer.cancel();
            message = context.getString(R.string.sleep_timer_turned_off);
        } else if (index == END_OF_VIDEO_INDEX) {
            sleepTimer.startEndOfVideo();
            message = context.getString(R.string.sleep_timer_set_end_of_video);
        } else {
            final int minutes = MINUTES[index - 1];
            sleepTimer.startMinutes(minutes);
            message = context.getString(R.string.sleep_timer_set,
                    getMinutesString(context, minutes));
        }
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    @NonNull
    private static String getMinutesString(@NonNull final Context context, final int minutes) {
        return context.getResources().getQuantityString(R.plurals.minutes, minutes, minutes);
    }
}
