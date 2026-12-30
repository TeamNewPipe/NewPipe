/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.screen.settings

import net.newpipe.app.composable.SettingOption
import net.newpipe.app.navigation.Destination
import net.newpipe.app.preferences.AppearancePreferences
import net.newpipe.app.preferences.ContentPreferences
import net.newpipe.app.preferences.VideoAudioPreferences
import net.newpipe.app.screen.settings.model.SearchableSetting
import newpipe.shared.generated.resources.Res
import newpipe.shared.generated.resources.app_language_name
import newpipe.shared.generated.resources.app_language_title
import newpipe.shared.generated.resources.auto_queue_summary
import newpipe.shared.generated.resources.auto_queue_title
import newpipe.shared.generated.resources.autoplay_summary
import newpipe.shared.generated.resources.autoplay_title
import newpipe.shared.generated.resources.caption_setting_description
import newpipe.shared.generated.resources.caption_setting_title
import newpipe.shared.generated.resources.channels
import newpipe.shared.generated.resources.check_for_updates
import newpipe.shared.generated.resources.check_new_streams
import newpipe.shared.generated.resources.clear_cookie_summary
import newpipe.shared.generated.resources.clear_cookie_title
import newpipe.shared.generated.resources.clear_playback_states_summary
import newpipe.shared.generated.resources.clear_playback_states_title
import newpipe.shared.generated.resources.clear_queue_confirmation_summary
import newpipe.shared.generated.resources.clear_queue_confirmation_title
import newpipe.shared.generated.resources.clear_search_history_summary
import newpipe.shared.generated.resources.clear_search_history_title
import newpipe.shared.generated.resources.clear_views_history_summary
import newpipe.shared.generated.resources.clear_views_history_title
import newpipe.shared.generated.resources.content
import newpipe.shared.generated.resources.content_language_title
import newpipe.shared.generated.resources.country_names
import newpipe.shared.generated.resources.crash_the_app
import newpipe.shared.generated.resources.create_error_notification
import newpipe.shared.generated.resources.default_audio_format_title
import newpipe.shared.generated.resources.default_content_country_title
import newpipe.shared.generated.resources.default_popup_resolution_title
import newpipe.shared.generated.resources.default_resolution_title
import newpipe.shared.generated.resources.default_video_format_title
import newpipe.shared.generated.resources.download_path_audio_summary
import newpipe.shared.generated.resources.download_path_audio_title
import newpipe.shared.generated.resources.download_path_summary
import newpipe.shared.generated.resources.download_path_title
import newpipe.shared.generated.resources.downloads_storage_ask_summary
import newpipe.shared.generated.resources.downloads_storage_ask_title
import newpipe.shared.generated.resources.downloads_storage_use_saf_summary
import newpipe.shared.generated.resources.downloads_storage_use_saf_title
import newpipe.shared.generated.resources.enable_disposed_exceptions_summary
import newpipe.shared.generated.resources.enable_disposed_exceptions_title
import newpipe.shared.generated.resources.enable_leak_canary_summary
import newpipe.shared.generated.resources.enable_playback_resume_summary
import newpipe.shared.generated.resources.enable_playback_resume_title
import newpipe.shared.generated.resources.enable_playback_state_lists_summary
import newpipe.shared.generated.resources.enable_playback_state_lists_title
import newpipe.shared.generated.resources.enable_queue_limit
import newpipe.shared.generated.resources.enable_queue_limit_desc
import newpipe.shared.generated.resources.enable_search_history_summary
import newpipe.shared.generated.resources.enable_search_history_title
import newpipe.shared.generated.resources.enable_streams_notifications_summary
import newpipe.shared.generated.resources.enable_streams_notifications_title
import newpipe.shared.generated.resources.enable_watch_history_summary
import newpipe.shared.generated.resources.enable_watch_history_title
import newpipe.shared.generated.resources.export_data_summary
import newpipe.shared.generated.resources.export_data_title
import newpipe.shared.generated.resources.export_subscriptions_summary
import newpipe.shared.generated.resources.export_subscriptions_title
import newpipe.shared.generated.resources.feed_fetch_channel_tabs
import newpipe.shared.generated.resources.feed_fetch_channel_tabs_summary
import newpipe.shared.generated.resources.feed_update_threshold_summary
import newpipe.shared.generated.resources.feed_update_threshold_title
import newpipe.shared.generated.resources.feed_use_dedicated_fetch_method_summary
import newpipe.shared.generated.resources.feed_use_dedicated_fetch_method_title
import newpipe.shared.generated.resources.ignore_hardware_media_buttons_summary
import newpipe.shared.generated.resources.ignore_hardware_media_buttons_title
import newpipe.shared.generated.resources.image_quality_summary
import newpipe.shared.generated.resources.image_quality_title
import newpipe.shared.generated.resources.import_data_summary
import newpipe.shared.generated.resources.import_data_title
import newpipe.shared.generated.resources.import_subscriptions_summary
import newpipe.shared.generated.resources.import_subscriptions_title
import newpipe.shared.generated.resources.language_names
import newpipe.shared.generated.resources.leakcanary
import newpipe.shared.generated.resources.left_gesture_control_summary
import newpipe.shared.generated.resources.left_gesture_control_title
import newpipe.shared.generated.resources.limit_mobile_data_usage_title
import newpipe.shared.generated.resources.list_view_mode
import newpipe.shared.generated.resources.main_page_content
import newpipe.shared.generated.resources.main_page_content_summary
import newpipe.shared.generated.resources.main_tabs_position_summary
import newpipe.shared.generated.resources.main_tabs_position_title
import newpipe.shared.generated.resources.manual_update_description
import newpipe.shared.generated.resources.max_retry_desc
import newpipe.shared.generated.resources.max_retry_msg
import newpipe.shared.generated.resources.metadata_cache_wipe_summary
import newpipe.shared.generated.resources.metadata_cache_wipe_title
import newpipe.shared.generated.resources.minimize_on_exit_summary
import newpipe.shared.generated.resources.minimize_on_exit_title
import newpipe.shared.generated.resources.night_theme_summary
import newpipe.shared.generated.resources.night_theme_title
import newpipe.shared.generated.resources.notification_colorize_summary
import newpipe.shared.generated.resources.notification_colorize_title
import newpipe.shared.generated.resources.notification_scale_to_square_image_summary
import newpipe.shared.generated.resources.notification_scale_to_square_image_title
import newpipe.shared.generated.resources.notifications
import newpipe.shared.generated.resources.pause_downloads_on_mobile
import newpipe.shared.generated.resources.pause_downloads_on_mobile_desc
import newpipe.shared.generated.resources.peertube_instance_url_summary
import newpipe.shared.generated.resources.peertube_instance_url_title
import newpipe.shared.generated.resources.popup_remember_size_pos_summary
import newpipe.shared.generated.resources.popup_remember_size_pos_title
import newpipe.shared.generated.resources.prefer_descriptive_audio_summary
import newpipe.shared.generated.resources.prefer_descriptive_audio_title
import newpipe.shared.generated.resources.prefer_original_audio_summary
import newpipe.shared.generated.resources.prefer_original_audio_title
import newpipe.shared.generated.resources.preferred_open_action_settings_summary
import newpipe.shared.generated.resources.preferred_open_action_settings_title
import newpipe.shared.generated.resources.reset_settings_summary
import newpipe.shared.generated.resources.reset_settings_title
import newpipe.shared.generated.resources.resume_on_audio_focus_gain_summary
import newpipe.shared.generated.resources.resume_on_audio_focus_gain_title
import newpipe.shared.generated.resources.right_gesture_control_summary
import newpipe.shared.generated.resources.right_gesture_control_title
import newpipe.shared.generated.resources.seek_duration_title
import newpipe.shared.generated.resources.seekbar_preview_thumbnail_title
import newpipe.shared.generated.resources.settings_category_appearance_title
import newpipe.shared.generated.resources.settings_category_backup_restore_title
import newpipe.shared.generated.resources.settings_category_clear_data_title
import newpipe.shared.generated.resources.settings_category_debug_title
import newpipe.shared.generated.resources.settings_category_downloads_title
import newpipe.shared.generated.resources.settings_category_feed_title
import newpipe.shared.generated.resources.settings_category_history_title
import newpipe.shared.generated.resources.settings_category_player_behavior_title
import newpipe.shared.generated.resources.settings_category_player_notification_summary
import newpipe.shared.generated.resources.settings_category_player_notification_title
import newpipe.shared.generated.resources.settings_category_player_title
import newpipe.shared.generated.resources.settings_category_updates_title
import newpipe.shared.generated.resources.settings_category_video_audio_title
import newpipe.shared.generated.resources.settings_file_charset_title
import newpipe.shared.generated.resources.settings_file_replacement_character_summary
import newpipe.shared.generated.resources.settings_file_replacement_character_title
import newpipe.shared.generated.resources.show_age_restricted_content_summary
import newpipe.shared.generated.resources.show_age_restricted_content_title
import newpipe.shared.generated.resources.show_channel_tabs
import newpipe.shared.generated.resources.show_channel_tabs_summary
import newpipe.shared.generated.resources.show_comments_summary
import newpipe.shared.generated.resources.show_comments_title
import newpipe.shared.generated.resources.show_crash_the_player_summary
import newpipe.shared.generated.resources.show_crash_the_player_title
import newpipe.shared.generated.resources.show_description_summary
import newpipe.shared.generated.resources.show_description_title
import newpipe.shared.generated.resources.show_error_snackbar
import newpipe.shared.generated.resources.show_higher_resolutions_summary
import newpipe.shared.generated.resources.show_higher_resolutions_title
import newpipe.shared.generated.resources.show_hold_to_append_summary
import newpipe.shared.generated.resources.show_hold_to_append_title
import newpipe.shared.generated.resources.show_memory_leaks
import newpipe.shared.generated.resources.show_meta_info_summary
import newpipe.shared.generated.resources.show_meta_info_title
import newpipe.shared.generated.resources.show_next_and_similar_title
import newpipe.shared.generated.resources.show_original_time_ago_summary
import newpipe.shared.generated.resources.show_original_time_ago_title
import newpipe.shared.generated.resources.show_play_with_kodi_summary
import newpipe.shared.generated.resources.show_play_with_kodi_title
import newpipe.shared.generated.resources.show_search_suggestions_summary
import newpipe.shared.generated.resources.show_search_suggestions_title
import newpipe.shared.generated.resources.show_thumbnail_summary
import newpipe.shared.generated.resources.show_thumbnail_title
import newpipe.shared.generated.resources.start_main_player_fullscreen_summary
import newpipe.shared.generated.resources.start_main_player_fullscreen_title
import newpipe.shared.generated.resources.streams_notifications_interval_title
import newpipe.shared.generated.resources.streams_notifications_network_title
import newpipe.shared.generated.resources.tablet_mode_title
import newpipe.shared.generated.resources.theme_title
import newpipe.shared.generated.resources.updates_setting_description
import newpipe.shared.generated.resources.updates_setting_title
import newpipe.shared.generated.resources.use_external_audio_player_title
import newpipe.shared.generated.resources.use_external_video_player_summary
import newpipe.shared.generated.resources.use_external_video_player_title
import newpipe.shared.generated.resources.use_inexact_seek_summary
import newpipe.shared.generated.resources.use_inexact_seek_title
import newpipe.shared.generated.resources.youtube_restricted_mode_enabled_summary
import newpipe.shared.generated.resources.youtube_restricted_mode_enabled_title
import org.jetbrains.compose.resources.StringArrayResource
import org.jetbrains.compose.resources.StringResource

/*
 * Every row the settings search can find, screen by screen in the order of the legacy search.
 * A new or renamed row on one of these screens needs its entry here too.
 */

/**
 * The searchable settings of the screens that are shown on this build
 *
 * @param isReleaseApk Whether the updates screen is shown
 * @param isDebug Whether the debug screen is shown
 * @param playerSettings The platform's player settings rows, see PlayerSettingsSections
 */
internal fun searchableSettings(
    isReleaseApk: Boolean,
    isDebug: Boolean,
    playerSettings: List<SearchableSetting>
): List<SearchableSetting> = buildList {
    addAll(APPEARANCE_SETTINGS)
    addAll(CONTENT_SETTINGS)
    if (isDebug) addAll(DEBUG_SETTINGS)
    addAll(DOWNLOAD_SETTINGS)
    addAll(HISTORY_SETTINGS)
    addAll(NOTIFICATION_SETTINGS)
    addAll(PLAYER_NOTIFICATION_SETTINGS)
    if (isReleaseApk) addAll(UPDATE_SETTINGS)
    addAll(VIDEO_AUDIO_SETTINGS)
    addAll(playerSettings)
    addAll(BACKUP_RESTORE_SETTINGS)
}

/**
 * Settings of one screen, all with the same [breadcrumbs] unless they give their own
 */
private class ScreenSettings(
    val destination: Destination,
    val breadcrumbs: List<StringResource>
) {
    val settings = mutableListOf<SearchableSetting>()

    fun setting(
        title: StringResource,
        summary: StringResource? = null,
        breadcrumbs: List<StringResource> = this.breadcrumbs,
        options: List<SettingOption> = emptyList(),
        optionNames: StringArrayResource? = null,
        valueKey: String? = null,
        defaultValue: String? = null
    ) {
        settings += SearchableSetting(
            title = title,
            destination = destination,
            breadcrumbs = breadcrumbs,
            summary = summary,
            options = options,
            optionNames = optionNames,
            valueKey = valueKey,
            defaultValue = defaultValue
        )
    }
}

private fun screen(
    destination: Destination,
    title: StringResource,
    block: ScreenSettings.() -> Unit
): List<SearchableSetting> = ScreenSettings(destination, listOf(title)).apply(block).settings

private val APPEARANCE_SETTINGS = screen(
    Destination.AppearanceSettings,
    Res.string.settings_category_appearance_title
) {
    setting(Res.string.theme_title, options = THEME_OPTIONS)
    setting(
        Res.string.night_theme_title,
        Res.string.night_theme_summary,
        options = NIGHT_THEME_OPTIONS,
        valueKey = AppearancePreferences.KEY_NIGHT_THEME,
        defaultValue = AppearancePreferences.DEFAULT_NIGHT_THEME
    )
    setting(Res.string.show_hold_to_append_title, Res.string.show_hold_to_append_summary)
    setting(Res.string.tablet_mode_title, options = TABLET_MODE_OPTIONS)
    setting(Res.string.list_view_mode, options = LIST_VIEW_MODE_OPTIONS)
    setting(Res.string.caption_setting_title, Res.string.caption_setting_description)
    setting(Res.string.main_tabs_position_title, Res.string.main_tabs_position_summary)
}

private val CONTENT_SETTINGS = screen(Destination.ContentSettings, Res.string.content) {
    val feed = breadcrumbs + Res.string.settings_category_feed_title

    setting(Res.string.app_language_title, optionNames = Res.array.app_language_name)
    setting(
        Res.string.content_language_title,
        optionNames = Res.array.language_names
    )
    setting(
        Res.string.default_content_country_title,
        optionNames = Res.array.country_names
    )
    setting(Res.string.main_page_content, Res.string.main_page_content_summary)
    setting(
        Res.string.show_channel_tabs,
        Res.string.show_channel_tabs_summary,
        options = CHANNEL_TAB_OPTIONS
    )
    setting(Res.string.peertube_instance_url_title, Res.string.peertube_instance_url_summary)
    setting(
        Res.string.show_age_restricted_content_title,
        Res.string.show_age_restricted_content_summary
    )
    setting(
        Res.string.youtube_restricted_mode_enabled_title,
        Res.string.youtube_restricted_mode_enabled_summary
    )
    setting(
        Res.string.show_search_suggestions_title,
        Res.string.show_search_suggestions_summary,
        options = SEARCH_SUGGESTION_OPTIONS
    )
    setting(
        Res.string.image_quality_title,
        Res.string.image_quality_summary,
        options = IMAGE_QUALITY_OPTIONS,
        valueKey = ContentPreferences.KEY_IMAGE_QUALITY,
        defaultValue = ContentPreferences.DEFAULT_IMAGE_QUALITY
    )
    setting(Res.string.show_comments_title, Res.string.show_comments_summary)
    setting(Res.string.show_next_and_similar_title)
    setting(Res.string.show_description_title, Res.string.show_description_summary)
    setting(Res.string.show_meta_info_title, Res.string.show_meta_info_summary)
    setting(
        Res.string.feed_update_threshold_title,
        Res.string.feed_update_threshold_summary,
        feed,
        options = FEED_UPDATE_THRESHOLD_OPTIONS,
        valueKey = ContentPreferences.KEY_FEED_UPDATE_THRESHOLD,
        defaultValue = ContentPreferences.DEFAULT_FEED_UPDATE_THRESHOLD
    )
    setting(
        Res.string.feed_use_dedicated_fetch_method_title,
        Res.string.feed_use_dedicated_fetch_method_summary,
        feed
    )
    setting(
        Res.string.feed_fetch_channel_tabs,
        Res.string.feed_fetch_channel_tabs_summary,
        feed,
        options = FEED_FETCH_CHANNEL_TAB_OPTIONS
    )
}

private val DEBUG_SETTINGS = screen(Destination.DebugSettings, Res.string.settings_category_debug_title) {
    // The legacy search also finds the screen itself
    setting(Res.string.settings_category_debug_title, breadcrumbs = emptyList())
    setting(Res.string.leakcanary, Res.string.enable_leak_canary_summary)
    setting(Res.string.show_memory_leaks)
    setting(Res.string.enable_disposed_exceptions_title, Res.string.enable_disposed_exceptions_summary)
    setting(Res.string.show_original_time_ago_title, Res.string.show_original_time_ago_summary)
    setting(Res.string.show_crash_the_player_title, Res.string.show_crash_the_player_summary)
    setting(Res.string.check_new_streams)
    setting(Res.string.crash_the_app)
    setting(Res.string.show_error_snackbar)
    setting(Res.string.create_error_notification)
}

private val DOWNLOAD_SETTINGS = screen(
    Destination.DownloadSettings,
    Res.string.settings_category_downloads_title
) {
    setting(Res.string.downloads_storage_ask_title, Res.string.downloads_storage_ask_summary)
    setting(Res.string.downloads_storage_use_saf_title, Res.string.downloads_storage_use_saf_summary)
    setting(Res.string.download_path_title, Res.string.download_path_summary)
    setting(Res.string.download_path_audio_title, Res.string.download_path_audio_summary)
    setting(Res.string.settings_file_charset_title, options = FILE_CHARSET_OPTIONS)
    setting(
        Res.string.settings_file_replacement_character_title,
        Res.string.settings_file_replacement_character_summary
    )
    setting(
        Res.string.max_retry_msg,
        Res.string.max_retry_desc,
        options = MAXIMUM_RETRY_OPTIONS
    )
    setting(Res.string.pause_downloads_on_mobile, Res.string.pause_downloads_on_mobile_desc)
    setting(Res.string.enable_queue_limit, Res.string.enable_queue_limit_desc)
}

private val HISTORY_SETTINGS = screen(
    Destination.HistorySettings,
    Res.string.settings_category_history_title
) {
    val clearData = breadcrumbs + Res.string.settings_category_clear_data_title

    // The legacy search also finds the screen itself
    setting(Res.string.settings_category_history_title, breadcrumbs = emptyList())
    setting(Res.string.enable_watch_history_title, Res.string.enable_watch_history_summary)
    setting(Res.string.enable_playback_resume_title, Res.string.enable_playback_resume_summary)
    setting(Res.string.enable_playback_state_lists_title, Res.string.enable_playback_state_lists_summary)
    setting(Res.string.enable_search_history_title, Res.string.enable_search_history_summary)
    setting(Res.string.metadata_cache_wipe_title, Res.string.metadata_cache_wipe_summary, clearData)
    setting(Res.string.clear_views_history_title, Res.string.clear_views_history_summary, clearData)
    setting(Res.string.clear_playback_states_title, Res.string.clear_playback_states_summary, clearData)
    setting(Res.string.clear_search_history_title, Res.string.clear_search_history_summary, clearData)
    setting(Res.string.clear_cookie_title, Res.string.clear_cookie_summary, clearData)
}

private val NOTIFICATION_SETTINGS = screen(Destination.NotificationSettings, Res.string.notifications) {
    // The legacy search also finds the screen itself
    setting(Res.string.notifications, breadcrumbs = emptyList())
    setting(
        Res.string.settings_category_player_notification_title,
        Res.string.settings_category_player_notification_summary
    )
    setting(
        Res.string.enable_streams_notifications_title,
        Res.string.enable_streams_notifications_summary
    )
    setting(
        Res.string.streams_notifications_interval_title,
        options = STREAMS_NOTIFICATIONS_INTERVAL_OPTIONS
    )
    setting(
        Res.string.streams_notifications_network_title,
        options = STREAMS_NOTIFICATIONS_NETWORK_OPTIONS
    )
    setting(Res.string.channels)
}

private val PLAYER_NOTIFICATION_SETTINGS = screen(
    Destination.PlayerNotificationSettings,
    Res.string.settings_category_player_notification_title
) {
    setting(
        Res.string.notification_scale_to_square_image_title,
        Res.string.notification_scale_to_square_image_summary
    )
    setting(Res.string.notification_colorize_title, Res.string.notification_colorize_summary)
    setting(Res.string.show_thumbnail_title, Res.string.show_thumbnail_summary)
}

private val UPDATE_SETTINGS = screen(Destination.UpdateSettings, Res.string.settings_category_updates_title) {
    setting(Res.string.updates_setting_title, Res.string.updates_setting_description)
    setting(Res.string.check_for_updates, Res.string.manual_update_description)
}

private val VIDEO_AUDIO_SETTINGS = screen(
    Destination.VideoAudioSettings,
    Res.string.settings_category_video_audio_title
) {
    val player = breadcrumbs + Res.string.settings_category_player_title
    val behavior = breadcrumbs + Res.string.settings_category_player_behavior_title

    setting(
        Res.string.default_resolution_title,
        options = resolutionOptions(VideoAudioPreferences.resolutions(showHigher = true))
    )
    setting(
        Res.string.default_popup_resolution_title,
        options = resolutionOptions(VideoAudioPreferences.resolutions(showHigher = true))
    )
    setting(
        Res.string.limit_mobile_data_usage_title,
        options = mobileDataOptions(VideoAudioPreferences.mobileDataResolutions(showHigher = true))
    )
    setting(Res.string.show_higher_resolutions_title, Res.string.show_higher_resolutions_summary)
    setting(Res.string.default_video_format_title, options = VIDEO_FORMAT_OPTIONS)
    setting(Res.string.default_audio_format_title, options = AUDIO_FORMAT_OPTIONS)
    setting(Res.string.prefer_original_audio_title, Res.string.prefer_original_audio_summary)
    setting(Res.string.prefer_descriptive_audio_title, Res.string.prefer_descriptive_audio_summary)
    setting(
        Res.string.use_external_video_player_title,
        Res.string.use_external_video_player_summary,
        player
    )
    setting(Res.string.use_external_audio_player_title, breadcrumbs = player)
    setting(Res.string.show_play_with_kodi_title, Res.string.show_play_with_kodi_summary, player)
    setting(
        Res.string.seekbar_preview_thumbnail_title,
        breadcrumbs = player,
        options = SEEKBAR_THUMBNAIL_OPTIONS
    )
    setting(
        Res.string.preferred_open_action_settings_title,
        Res.string.preferred_open_action_settings_summary,
        behavior,
        options = OPEN_ACTION_OPTIONS,
        valueKey = VideoAudioPreferences.KEY_PREFERRED_OPEN_ACTION,
        defaultValue = VideoAudioPreferences.DEFAULT_PREFERRED_OPEN_ACTION
    )
    setting(
        Res.string.minimize_on_exit_title,
        Res.string.minimize_on_exit_summary,
        behavior,
        options = MINIMIZE_ON_EXIT_OPTIONS,
        valueKey = VideoAudioPreferences.KEY_MINIMIZE_ON_EXIT,
        defaultValue = VideoAudioPreferences.DEFAULT_MINIMIZE_ON_EXIT
    )
    setting(
        Res.string.start_main_player_fullscreen_title,
        Res.string.start_main_player_fullscreen_summary,
        behavior
    )
    setting(
        Res.string.autoplay_title,
        Res.string.autoplay_summary,
        behavior,
        options = AUTOPLAY_OPTIONS,
        valueKey = VideoAudioPreferences.KEY_AUTOPLAY,
        defaultValue = VideoAudioPreferences.DEFAULT_AUTOPLAY
    )
    setting(Res.string.auto_queue_title, Res.string.auto_queue_summary, behavior)
    setting(
        Res.string.resume_on_audio_focus_gain_title,
        Res.string.resume_on_audio_focus_gain_summary,
        behavior
    )
    setting(
        Res.string.left_gesture_control_title,
        Res.string.left_gesture_control_summary,
        behavior,
        options = GESTURE_OPTIONS
    )
    setting(
        Res.string.right_gesture_control_title,
        Res.string.right_gesture_control_summary,
        behavior,
        options = GESTURE_OPTIONS
    )
    setting(Res.string.popup_remember_size_pos_title, Res.string.popup_remember_size_pos_summary, behavior)
    setting(Res.string.use_inexact_seek_title, Res.string.use_inexact_seek_summary, behavior)
    setting(
        Res.string.seek_duration_title,
        breadcrumbs = behavior,
        options = seekDurationOptions(VideoAudioPreferences.SEEK_DURATIONS_MS)
    )
    setting(
        Res.string.clear_queue_confirmation_title,
        Res.string.clear_queue_confirmation_summary,
        behavior
    )
    setting(
        Res.string.ignore_hardware_media_buttons_title,
        Res.string.ignore_hardware_media_buttons_summary,
        behavior
    )
}

private val BACKUP_RESTORE_SETTINGS = screen(
    Destination.BackupRestoreSettings,
    Res.string.settings_category_backup_restore_title
) {
    setting(Res.string.import_data_title, Res.string.import_data_summary)
    setting(Res.string.export_data_title, Res.string.export_data_summary)
    setting(Res.string.reset_settings_title, Res.string.reset_settings_summary)
    setting(Res.string.export_subscriptions_title, Res.string.export_subscriptions_summary)
    setting(Res.string.import_subscriptions_title, Res.string.import_subscriptions_summary)
}
