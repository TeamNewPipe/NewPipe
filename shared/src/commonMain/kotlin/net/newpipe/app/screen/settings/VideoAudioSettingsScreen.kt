/*
* SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
* SPDX-License-Identifier: GPL-3.0-or-later
*/

package net.newpipe.app.screen.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import net.newpipe.app.composable.ListPreference
import net.newpipe.app.composable.ListPreferenceEntry
import net.newpipe.app.composable.OptionLabel
import net.newpipe.app.composable.PreferenceCategoryTitle
import net.newpipe.app.composable.PreferenceRow
import net.newpipe.app.composable.SettingOption
import net.newpipe.app.composable.SwitchPreference
import net.newpipe.app.composable.TopAppBar
import net.newpipe.app.composable.toEntries
import net.newpipe.app.navigation.Destination
import net.newpipe.app.navigation.LocalNavigator
import net.newpipe.app.navigation.Navigator
import net.newpipe.app.platform.PlayerSettingsSections
import net.newpipe.app.platform.PopupPermissionActions
import net.newpipe.app.preferences.VideoAudioPreferences
import net.newpipe.app.preferences.VideoAudioPreferences.AUDIO_FORMATS
import net.newpipe.app.preferences.VideoAudioPreferences.AUTOPLAY_ALWAYS
import net.newpipe.app.preferences.VideoAudioPreferences.AUTOPLAY_NEVER
import net.newpipe.app.preferences.VideoAudioPreferences.AUTOPLAY_WIFI
import net.newpipe.app.preferences.VideoAudioPreferences.BASE_MOBILE_DATA_RESOLUTIONS
import net.newpipe.app.preferences.VideoAudioPreferences.BASE_RESOLUTIONS
import net.newpipe.app.preferences.VideoAudioPreferences.BEST_RESOLUTION
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_AUDIO_FORMAT
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_AUTOPLAY
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_AUTO_QUEUE
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_CLEAR_QUEUE_CONFIRMATION
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_IGNORE_HARDWARE_MEDIA_BUTTONS
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_LEFT_GESTURE_CONTROL
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_LIMIT_MOBILE_DATA_USAGE
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_MINIMIZE_ON_EXIT
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_POPUP_REMEMBER_SIZE_POS
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_POPUP_RESOLUTION
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_PREFERRED_OPEN_ACTION
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_PREFER_DESCRIPTIVE_AUDIO
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_PREFER_ORIGINAL_AUDIO
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_RESOLUTION
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_RESUME_ON_AUDIO_FOCUS_GAIN
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_RIGHT_GESTURE_CONTROL
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_SEEKBAR_PREVIEW_THUMBNAIL
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_SEEK_DURATION_MS
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_SHOW_HIGHER_RESOLUTIONS
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_SHOW_PLAY_WITH_KODI
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_START_MAIN_PLAYER_FULLSCREEN
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_USE_EXTERNAL_AUDIO_PLAYER
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_USE_EXTERNAL_VIDEO_PLAYER
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_USE_INEXACT_SEEK
import net.newpipe.app.preferences.VideoAudioPreferences.DEFAULT_VIDEO_FORMAT
import net.newpipe.app.preferences.VideoAudioPreferences.GESTURE_BRIGHTNESS
import net.newpipe.app.preferences.VideoAudioPreferences.GESTURE_NONE
import net.newpipe.app.preferences.VideoAudioPreferences.GESTURE_VOLUME
import net.newpipe.app.preferences.VideoAudioPreferences.LIMIT_DATA_USAGE_NONE
import net.newpipe.app.preferences.VideoAudioPreferences.MINIMIZE_ON_EXIT_BACKGROUND
import net.newpipe.app.preferences.VideoAudioPreferences.MINIMIZE_ON_EXIT_NONE
import net.newpipe.app.preferences.VideoAudioPreferences.MINIMIZE_ON_EXIT_POPUP
import net.newpipe.app.preferences.VideoAudioPreferences.OPEN_ACTION_ADD_TO_PLAYLIST
import net.newpipe.app.preferences.VideoAudioPreferences.OPEN_ACTION_ALWAYS_ASK
import net.newpipe.app.preferences.VideoAudioPreferences.OPEN_ACTION_BACKGROUND_PLAYER
import net.newpipe.app.preferences.VideoAudioPreferences.OPEN_ACTION_DOWNLOAD
import net.newpipe.app.preferences.VideoAudioPreferences.OPEN_ACTION_ENQUEUE
import net.newpipe.app.preferences.VideoAudioPreferences.OPEN_ACTION_POPUP_PLAYER
import net.newpipe.app.preferences.VideoAudioPreferences.OPEN_ACTION_SHOW_INFO
import net.newpipe.app.preferences.VideoAudioPreferences.OPEN_ACTION_VIDEO_PLAYER
import net.newpipe.app.preferences.VideoAudioPreferences.SEEKBAR_THUMBNAIL_HIGH_QUALITY
import net.newpipe.app.preferences.VideoAudioPreferences.SEEKBAR_THUMBNAIL_LOW_QUALITY
import net.newpipe.app.preferences.VideoAudioPreferences.SEEKBAR_THUMBNAIL_NONE
import net.newpipe.app.preferences.VideoAudioPreferences.SEEK_DURATIONS_MS
import net.newpipe.app.preferences.VideoAudioPreferences.VIDEO_FORMATS
import net.newpipe.app.preview.ThemePreviewProvider
import net.newpipe.app.viewmodel.settings.VideoAudioSettingsViewModel
import newpipe.shared.generated.resources.Res
import newpipe.shared.generated.resources.add_to_playlist
import newpipe.shared.generated.resources.always
import newpipe.shared.generated.resources.always_ask_open_action
import newpipe.shared.generated.resources.auto_queue_summary
import newpipe.shared.generated.resources.auto_queue_title
import newpipe.shared.generated.resources.autoplay_summary
import newpipe.shared.generated.resources.autoplay_title
import newpipe.shared.generated.resources.background_player
import newpipe.shared.generated.resources.best_resolution
import newpipe.shared.generated.resources.brightness
import newpipe.shared.generated.resources.clear_queue_confirmation_summary
import newpipe.shared.generated.resources.clear_queue_confirmation_title
import newpipe.shared.generated.resources.default_audio_format_title
import newpipe.shared.generated.resources.default_popup_resolution_title
import newpipe.shared.generated.resources.default_resolution_title
import newpipe.shared.generated.resources.default_video_format_title
import newpipe.shared.generated.resources.dont_show
import newpipe.shared.generated.resources.download
import newpipe.shared.generated.resources.enqueue_stream
import newpipe.shared.generated.resources.high_quality_larger
import newpipe.shared.generated.resources.ignore_hardware_media_buttons_summary
import newpipe.shared.generated.resources.ignore_hardware_media_buttons_title
import newpipe.shared.generated.resources.left_gesture_control_summary
import newpipe.shared.generated.resources.left_gesture_control_title
import newpipe.shared.generated.resources.limit_data_usage_none_description
import newpipe.shared.generated.resources.limit_mobile_data_usage_title
import newpipe.shared.generated.resources.low_quality_smaller
import newpipe.shared.generated.resources.minimize_on_exit_background_description
import newpipe.shared.generated.resources.minimize_on_exit_none_description
import newpipe.shared.generated.resources.minimize_on_exit_popup_description
import newpipe.shared.generated.resources.minimize_on_exit_summary
import newpipe.shared.generated.resources.minimize_on_exit_title
import newpipe.shared.generated.resources.never
import newpipe.shared.generated.resources.new_seek_duration_toast
import newpipe.shared.generated.resources.none
import newpipe.shared.generated.resources.ok
import newpipe.shared.generated.resources.permission_display_over_apps
import newpipe.shared.generated.resources.permission_display_over_apps_message
import newpipe.shared.generated.resources.permission_display_over_apps_permission_name
import newpipe.shared.generated.resources.popup_player
import newpipe.shared.generated.resources.popup_remember_size_pos_summary
import newpipe.shared.generated.resources.popup_remember_size_pos_title
import newpipe.shared.generated.resources.prefer_descriptive_audio_summary
import newpipe.shared.generated.resources.prefer_descriptive_audio_title
import newpipe.shared.generated.resources.prefer_original_audio_summary
import newpipe.shared.generated.resources.prefer_original_audio_title
import newpipe.shared.generated.resources.preferred_open_action_settings_summary
import newpipe.shared.generated.resources.preferred_open_action_settings_title
import newpipe.shared.generated.resources.resume_on_audio_focus_gain_summary
import newpipe.shared.generated.resources.resume_on_audio_focus_gain_title
import newpipe.shared.generated.resources.right_gesture_control_summary
import newpipe.shared.generated.resources.right_gesture_control_title
import newpipe.shared.generated.resources.seconds
import newpipe.shared.generated.resources.seek_duration_title
import newpipe.shared.generated.resources.seekbar_preview_thumbnail_title
import newpipe.shared.generated.resources.settings
import newpipe.shared.generated.resources.settings_category_exoplayer_summary
import newpipe.shared.generated.resources.settings_category_exoplayer_title
import newpipe.shared.generated.resources.settings_category_player_behavior_title
import newpipe.shared.generated.resources.settings_category_player_title
import newpipe.shared.generated.resources.settings_category_video_audio_title
import newpipe.shared.generated.resources.show_higher_resolutions_summary
import newpipe.shared.generated.resources.show_higher_resolutions_title
import newpipe.shared.generated.resources.show_info
import newpipe.shared.generated.resources.show_play_with_kodi_summary
import newpipe.shared.generated.resources.show_play_with_kodi_title
import newpipe.shared.generated.resources.start_main_player_fullscreen_summary
import newpipe.shared.generated.resources.start_main_player_fullscreen_title
import newpipe.shared.generated.resources.use_external_audio_player_title
import newpipe.shared.generated.resources.use_external_video_player_summary
import newpipe.shared.generated.resources.use_external_video_player_title
import newpipe.shared.generated.resources.use_inexact_seek_summary
import newpipe.shared.generated.resources.use_inexact_seek_title
import newpipe.shared.generated.resources.video_player
import newpipe.shared.generated.resources.volume
import newpipe.shared.generated.resources.wifi_only
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

internal fun resolutionOptions(values: List<String>) = values.map { value ->
    when (value) {
        BEST_RESOLUTION -> SettingOption(value, Res.string.best_resolution)
        else -> SettingOption(value, OptionLabel.Text(value))
    }
}

internal fun mobileDataOptions(values: List<String>) = values.map { value ->
    when (value) {
        LIMIT_DATA_USAGE_NONE -> SettingOption(value, Res.string.limit_data_usage_none_description)
        else -> SettingOption(value, OptionLabel.Text(value))
    }
}

internal fun seekDurationOptions(valuesMs: List<String>) = valuesMs.map { value ->
    SettingOption(
        value,
        OptionLabel.Plural(
            Res.plurals.seconds,
            VideoAudioPreferences.seekDurationSeconds(value)
        )
    )
}

internal val VIDEO_FORMAT_OPTIONS = VIDEO_FORMATS.map { (value, label) ->
    SettingOption(value, OptionLabel.Text(label))
}

internal val AUDIO_FORMAT_OPTIONS = AUDIO_FORMATS.map { (value, label) ->
    SettingOption(value, OptionLabel.Text(label))
}

internal val SEEKBAR_THUMBNAIL_OPTIONS = listOf(
    SettingOption(SEEKBAR_THUMBNAIL_HIGH_QUALITY, Res.string.high_quality_larger),
    SettingOption(SEEKBAR_THUMBNAIL_LOW_QUALITY, Res.string.low_quality_smaller),
    SettingOption(SEEKBAR_THUMBNAIL_NONE, Res.string.dont_show)
)

internal val OPEN_ACTION_OPTIONS = listOf(
    SettingOption(OPEN_ACTION_SHOW_INFO, Res.string.show_info),
    SettingOption(OPEN_ACTION_VIDEO_PLAYER, Res.string.video_player),
    SettingOption(OPEN_ACTION_BACKGROUND_PLAYER, Res.string.background_player),
    SettingOption(OPEN_ACTION_POPUP_PLAYER, Res.string.popup_player),
    SettingOption(OPEN_ACTION_DOWNLOAD, Res.string.download),
    SettingOption(OPEN_ACTION_ADD_TO_PLAYLIST, Res.string.add_to_playlist),
    SettingOption(OPEN_ACTION_ENQUEUE, Res.string.enqueue_stream),
    SettingOption(OPEN_ACTION_ALWAYS_ASK, Res.string.always_ask_open_action)
)

internal val MINIMIZE_ON_EXIT_OPTIONS = listOf(
    SettingOption(MINIMIZE_ON_EXIT_NONE, Res.string.minimize_on_exit_none_description),
    SettingOption(MINIMIZE_ON_EXIT_BACKGROUND, Res.string.minimize_on_exit_background_description),
    SettingOption(MINIMIZE_ON_EXIT_POPUP, Res.string.minimize_on_exit_popup_description)
)

internal val AUTOPLAY_OPTIONS = listOf(
    SettingOption(AUTOPLAY_ALWAYS, Res.string.always),
    SettingOption(AUTOPLAY_WIFI, Res.string.wifi_only),
    SettingOption(AUTOPLAY_NEVER, Res.string.never)
)

internal val GESTURE_OPTIONS = listOf(
    SettingOption(GESTURE_BRIGHTNESS, Res.string.brightness),
    SettingOption(GESTURE_VOLUME, Res.string.volume),
    SettingOption(GESTURE_NONE, Res.string.none)
)

@Composable
fun VideoAudioSettingsScreen(
    navigator: Navigator = LocalNavigator.current,
    viewModel: VideoAudioSettingsViewModel = koinViewModel(),
    playerSettings: PlayerSettingsSections = koinInject(),
    popupPermissionActions: PopupPermissionActions = koinInject()
) {
    val defaultResolution by viewModel.defaultResolution.collectAsStateWithLifecycle()
    val defaultPopupResolution by viewModel.defaultPopupResolution.collectAsStateWithLifecycle()
    val mobileDataResolution by viewModel.mobileDataResolution.collectAsStateWithLifecycle()
    val showHigherResolutions by viewModel.showHigherResolutions.collectAsStateWithLifecycle()
    val videoFormat by viewModel.videoFormat.collectAsStateWithLifecycle()
    val audioFormat by viewModel.audioFormat.collectAsStateWithLifecycle()
    val preferOriginalAudio by viewModel.preferOriginalAudio.collectAsStateWithLifecycle()
    val preferDescriptiveAudio by viewModel.preferDescriptiveAudio.collectAsStateWithLifecycle()
    val useExternalVideoPlayer by viewModel.useExternalVideoPlayer.collectAsStateWithLifecycle()
    val useExternalAudioPlayer by viewModel.useExternalAudioPlayer.collectAsStateWithLifecycle()
    val showPlayWithKodi by viewModel.showPlayWithKodi.collectAsStateWithLifecycle()
    val seekbarPreviewThumbnail by viewModel.seekbarPreviewThumbnail.collectAsStateWithLifecycle()
    val preferredOpenAction by viewModel.preferredOpenAction.collectAsStateWithLifecycle()
    val minimizeOnExit by viewModel.minimizeOnExit.collectAsStateWithLifecycle()
    val startMainPlayerFullscreen by viewModel.startMainPlayerFullscreen
        .collectAsStateWithLifecycle()
    val autoplay by viewModel.autoplay.collectAsStateWithLifecycle()
    val autoQueue by viewModel.autoQueue.collectAsStateWithLifecycle()
    val resumeOnAudioFocusGain by viewModel.resumeOnAudioFocusGain.collectAsStateWithLifecycle()
    val leftGestureControl by viewModel.leftGestureControl.collectAsStateWithLifecycle()
    val rightGestureControl by viewModel.rightGestureControl.collectAsStateWithLifecycle()
    val popupRememberSizePos by viewModel.popupRememberSizePos.collectAsStateWithLifecycle()
    val useInexactSeek by viewModel.useInexactSeek.collectAsStateWithLifecycle()
    val seekDuration by viewModel.seekDuration.collectAsStateWithLifecycle()
    val clearQueueConfirmation by viewModel.clearQueueConfirmation.collectAsStateWithLifecycle()
    val ignoreHardwareMediaButtons by viewModel.ignoreHardwareMediaButtons
        .collectAsStateWithLifecycle()
    val playerSettingsAvailable = remember { playerSettings.isAvailable }

    // Option lists are pure functions of their toggles, so derive them instead of storing them.
    val resolutionValues = remember(showHigherResolutions) {
        VideoAudioPreferences.resolutions(showHigherResolutions)
    }
    val mobileDataResolutionValues = remember(showHigherResolutions) {
        VideoAudioPreferences.mobileDataResolutions(showHigherResolutions)
    }
    val seekDurationValues = remember(useInexactSeek) {
        VideoAudioPreferences.seekDurationsMs(useInexactSeek)
    }

    VideoAudioSettingsScreenContent(
        defaultResolution = defaultResolution,
        defaultPopupResolution = defaultPopupResolution,
        mobileDataResolution = mobileDataResolution,
        showHigherResolutions = showHigherResolutions,
        resolutionValues = resolutionValues,
        mobileDataResolutionValues = mobileDataResolutionValues,
        videoFormat = videoFormat,
        audioFormat = audioFormat,
        preferOriginalAudio = preferOriginalAudio,
        preferDescriptiveAudio = preferDescriptiveAudio,
        useExternalVideoPlayer = useExternalVideoPlayer,
        useExternalAudioPlayer = useExternalAudioPlayer,
        showPlayWithKodi = showPlayWithKodi,
        seekbarPreviewThumbnail = seekbarPreviewThumbnail,
        preferredOpenAction = preferredOpenAction,
        minimizeOnExit = minimizeOnExit,
        startMainPlayerFullscreen = startMainPlayerFullscreen,
        autoplay = autoplay,
        autoQueue = autoQueue,
        resumeOnAudioFocusGain = resumeOnAudioFocusGain,
        leftGestureControl = leftGestureControl,
        rightGestureControl = rightGestureControl,
        popupRememberSizePos = popupRememberSizePos,
        useInexactSeek = useInexactSeek,
        seekDuration = seekDuration,
        seekDurationValues = seekDurationValues,
        clearQueueConfirmation = clearQueueConfirmation,
        ignoreHardwareMediaButtons = ignoreHardwareMediaButtons,
        onDefaultResolutionChange = viewModel::setDefaultResolution,
        onDefaultPopupResolutionChange = viewModel::setDefaultPopupResolution,
        onMobileDataResolutionChange = viewModel::setMobileDataResolution,
        onShowHigherResolutionsChange = viewModel::setShowHigherResolutions,
        onVideoFormatChange = viewModel::setVideoFormat,
        onAudioFormatChange = viewModel::setAudioFormat,
        onPreferOriginalAudioChange = viewModel::setPreferOriginalAudio,
        onPreferDescriptiveAudioChange = viewModel::setPreferDescriptiveAudio,
        onUseExternalVideoPlayerChange = viewModel::setUseExternalVideoPlayer,
        onUseExternalAudioPlayerChange = viewModel::setUseExternalAudioPlayer,
        onShowPlayWithKodiChange = viewModel::setShowPlayWithKodi,
        onSeekbarPreviewThumbnailChange = viewModel::setSeekbarPreviewThumbnail,
        onPreferredOpenActionChange = viewModel::setPreferredOpenAction,
        onMinimizeOnExitChange = viewModel::setMinimizeOnExit,
        onStartMainPlayerFullscreenChange = viewModel::setStartMainPlayerFullscreen,
        onAutoplayChange = viewModel::setAutoplay,
        onAutoQueueChange = viewModel::setAutoQueue,
        onResumeOnAudioFocusGainChange = viewModel::setResumeOnAudioFocusGain,
        onLeftGestureControlChange = viewModel::setLeftGestureControl,
        onRightGestureControlChange = viewModel::setRightGestureControl,
        onPopupRememberSizePosChange = viewModel::setPopupRememberSizePos,
        onUseInexactSeekChange = viewModel::setUseInexactSeek,
        onSeekDurationChange = viewModel::setSeekDuration,
        onClearQueueConfirmationChange = viewModel::setClearQueueConfirmation,
        onIgnoreHardwareMediaButtonsChange = viewModel::setIgnoreHardwareMediaButtons,
        playerSettingsAvailable = playerSettingsAvailable,
        onOpenPlayerSettings = { navigator.navigateTo(Destination.PlayerSettings) },
        canDrawOverlays = popupPermissionActions::canDrawOverlays,
        needsPopupPermissionGuide = popupPermissionActions.needsPermissionGuide,
        appLabel = popupPermissionActions.appLabel,
        onOpenPopupPermissionSettings = popupPermissionActions::openOverlayPermissionSettings,
        onNavigateUp = { navigator.navigateUp() }
    )
}

@Composable
fun VideoAudioSettingsScreenContent(
    defaultResolution: String = DEFAULT_RESOLUTION,
    defaultPopupResolution: String = DEFAULT_POPUP_RESOLUTION,
    mobileDataResolution: String = DEFAULT_LIMIT_MOBILE_DATA_USAGE,
    showHigherResolutions: Boolean = DEFAULT_SHOW_HIGHER_RESOLUTIONS,
    resolutionValues: List<String> = BASE_RESOLUTIONS,
    mobileDataResolutionValues: List<String> = BASE_MOBILE_DATA_RESOLUTIONS,
    videoFormat: String = DEFAULT_VIDEO_FORMAT,
    audioFormat: String = DEFAULT_AUDIO_FORMAT,
    preferOriginalAudio: Boolean = DEFAULT_PREFER_ORIGINAL_AUDIO,
    preferDescriptiveAudio: Boolean = DEFAULT_PREFER_DESCRIPTIVE_AUDIO,
    useExternalVideoPlayer: Boolean = DEFAULT_USE_EXTERNAL_VIDEO_PLAYER,
    useExternalAudioPlayer: Boolean = DEFAULT_USE_EXTERNAL_AUDIO_PLAYER,
    showPlayWithKodi: Boolean = DEFAULT_SHOW_PLAY_WITH_KODI,
    seekbarPreviewThumbnail: String = DEFAULT_SEEKBAR_PREVIEW_THUMBNAIL,
    preferredOpenAction: String = DEFAULT_PREFERRED_OPEN_ACTION,
    minimizeOnExit: String = DEFAULT_MINIMIZE_ON_EXIT,
    startMainPlayerFullscreen: Boolean = DEFAULT_START_MAIN_PLAYER_FULLSCREEN,
    autoplay: String = DEFAULT_AUTOPLAY,
    autoQueue: Boolean = DEFAULT_AUTO_QUEUE,
    resumeOnAudioFocusGain: Boolean = DEFAULT_RESUME_ON_AUDIO_FOCUS_GAIN,
    leftGestureControl: String = DEFAULT_LEFT_GESTURE_CONTROL,
    rightGestureControl: String = DEFAULT_RIGHT_GESTURE_CONTROL,
    popupRememberSizePos: Boolean = DEFAULT_POPUP_REMEMBER_SIZE_POS,
    useInexactSeek: Boolean = DEFAULT_USE_INEXACT_SEEK,
    seekDuration: String = DEFAULT_SEEK_DURATION_MS,
    seekDurationValues: List<String> = SEEK_DURATIONS_MS,
    clearQueueConfirmation: Boolean = DEFAULT_CLEAR_QUEUE_CONFIRMATION,
    ignoreHardwareMediaButtons: Boolean = DEFAULT_IGNORE_HARDWARE_MEDIA_BUTTONS,
    onDefaultResolutionChange: (String) -> Unit = {},
    onDefaultPopupResolutionChange: (String) -> Unit = {},
    onMobileDataResolutionChange: (String) -> Unit = {},
    onShowHigherResolutionsChange: (Boolean) -> Unit = {},
    onVideoFormatChange: (String) -> Unit = {},
    onAudioFormatChange: (String) -> Unit = {},
    onPreferOriginalAudioChange: (Boolean) -> Unit = {},
    onPreferDescriptiveAudioChange: (Boolean) -> Unit = {},
    onUseExternalVideoPlayerChange: (Boolean) -> Unit = {},
    onUseExternalAudioPlayerChange: (Boolean) -> Unit = {},
    onShowPlayWithKodiChange: (Boolean) -> Unit = {},
    onSeekbarPreviewThumbnailChange: (String) -> Unit = {},
    onPreferredOpenActionChange: (String) -> Unit = {},
    onMinimizeOnExitChange: (String) -> Unit = {},
    onStartMainPlayerFullscreenChange: (Boolean) -> Unit = {},
    onAutoplayChange: (String) -> Unit = {},
    onAutoQueueChange: (Boolean) -> Unit = {},
    onResumeOnAudioFocusGainChange: (Boolean) -> Unit = {},
    onLeftGestureControlChange: (String) -> Unit = {},
    onRightGestureControlChange: (String) -> Unit = {},
    onPopupRememberSizePosChange: (Boolean) -> Unit = {},
    onUseInexactSeekChange: (Boolean) -> Unit = {},
    onSeekDurationChange: (String) -> Unit = {},
    onClearQueueConfirmationChange: (Boolean) -> Unit = {},
    onIgnoreHardwareMediaButtonsChange: (Boolean) -> Unit = {},
    playerSettingsAvailable: Boolean = true,
    onOpenPlayerSettings: () -> Unit = {},
    canDrawOverlays: () -> Boolean = { true },
    needsPopupPermissionGuide: Boolean = false,
    appLabel: String = "",
    onOpenPopupPermissionSettings: () -> Unit = {},
    onNavigateUp: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showPopupPermissionGuide by rememberSaveable { mutableStateOf(false) }

    val bestResolutionLabel = stringResource(Res.string.best_resolution)
    val noLimitLabel = stringResource(Res.string.limit_data_usage_none_description)

    fun selectedTitle(entries: List<ListPreferenceEntry>, value: String) = entries.firstOrNull { it.value == value }?.title.orEmpty()
    val resolutionEntries = resolutionOptions(resolutionValues).toEntries()
    val mobileDataEntries = mobileDataOptions(mobileDataResolutionValues).toEntries()
    val videoFormatEntries = VIDEO_FORMAT_OPTIONS.toEntries()
    val audioFormatEntries = AUDIO_FORMAT_OPTIONS.toEntries()
    val seekbarThumbnailEntries = SEEKBAR_THUMBNAIL_OPTIONS.toEntries()
    val openActionEntries = OPEN_ACTION_OPTIONS.toEntries()
    val minimizeOnExitEntries = MINIMIZE_ON_EXIT_OPTIONS.toEntries()
    val autoplayEntries = AUTOPLAY_OPTIONS.toEntries()
    val gestureEntries = GESTURE_OPTIONS.toEntries()
    val seekDurationEntries = seekDurationOptions(seekDurationValues).toEntries()

    Scaffold(
        topBar = {
            TopAppBar(
                title = stringResource(Res.string.settings_category_video_audio_title),
                onNavigateUp = onNavigateUp
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                .padding(WindowInsets.navigationBars.asPaddingValues())
        ) {
            ListPreference(
                title = stringResource(Res.string.default_resolution_title),
                entries = resolutionEntries,
                selectedValue = defaultResolution,
                onValueSelected = onDefaultResolutionChange
            )
            ListPreference(
                title = stringResource(Res.string.default_popup_resolution_title),
                entries = resolutionEntries,
                selectedValue = defaultPopupResolution,
                onValueSelected = onDefaultPopupResolutionChange
            )
            ListPreference(
                title = stringResource(Res.string.limit_mobile_data_usage_title),
                entries = mobileDataEntries,
                selectedValue = mobileDataResolution,
                onValueSelected = onMobileDataResolutionChange
            )
            SwitchPreference(
                title = stringResource(Res.string.show_higher_resolutions_title),
                summary = stringResource(Res.string.show_higher_resolutions_summary),
                checked = showHigherResolutions,
                onCheckedChange = onShowHigherResolutionsChange
            )
            ListPreference(
                title = stringResource(Res.string.default_video_format_title),
                entries = videoFormatEntries,
                selectedValue = videoFormat,
                onValueSelected = onVideoFormatChange
            )
            ListPreference(
                title = stringResource(Res.string.default_audio_format_title),
                entries = audioFormatEntries,
                selectedValue = audioFormat,
                onValueSelected = onAudioFormatChange
            )
            SwitchPreference(
                title = stringResource(Res.string.prefer_original_audio_title),
                summary = stringResource(Res.string.prefer_original_audio_summary),
                checked = preferOriginalAudio,
                onCheckedChange = onPreferOriginalAudioChange
            )
            SwitchPreference(
                title = stringResource(Res.string.prefer_descriptive_audio_title),
                summary = stringResource(Res.string.prefer_descriptive_audio_summary),
                checked = preferDescriptiveAudio,
                onCheckedChange = onPreferDescriptiveAudioChange
            )

            if (playerSettingsAvailable) {
                PreferenceRow(
                    title = stringResource(Res.string.settings_category_exoplayer_title),
                    summary = stringResource(Res.string.settings_category_exoplayer_summary),
                    onClick = onOpenPlayerSettings
                )
            }

            PreferenceCategoryTitle(
                title = stringResource(Res.string.settings_category_player_title)
            )
            SwitchPreference(
                title = stringResource(Res.string.use_external_video_player_title),
                summary = stringResource(Res.string.use_external_video_player_summary),
                checked = useExternalVideoPlayer,
                onCheckedChange = onUseExternalVideoPlayerChange
            )
            SwitchPreference(
                title = stringResource(Res.string.use_external_audio_player_title),
                checked = useExternalAudioPlayer,
                onCheckedChange = onUseExternalAudioPlayerChange
            )
            SwitchPreference(
                title = stringResource(Res.string.show_play_with_kodi_title),
                summary = stringResource(Res.string.show_play_with_kodi_summary),
                checked = showPlayWithKodi,
                onCheckedChange = onShowPlayWithKodiChange
            )
            ListPreference(
                title = stringResource(Res.string.seekbar_preview_thumbnail_title),
                entries = seekbarThumbnailEntries,
                selectedValue = seekbarPreviewThumbnail,
                onValueSelected = onSeekbarPreviewThumbnailChange
            )

            PreferenceCategoryTitle(
                title = stringResource(Res.string.settings_category_player_behavior_title)
            )
            ListPreference(
                title = stringResource(Res.string.preferred_open_action_settings_title),
                entries = openActionEntries,
                selectedValue = preferredOpenAction,
                onValueSelected = onPreferredOpenActionChange,
                summary = stringResource(
                    Res.string.preferred_open_action_settings_summary,
                    selectedTitle(openActionEntries, preferredOpenAction)
                )
            )
            ListPreference(
                title = stringResource(Res.string.minimize_on_exit_title),
                entries = minimizeOnExitEntries,
                selectedValue = minimizeOnExit,
                onValueSelected = { value ->
                    onMinimizeOnExitChange(value)
                    if (value == MINIMIZE_ON_EXIT_POPUP && !canDrawOverlays()) {
                        scope.launch {
                            val result = snackbarHostState.showSnackbar(
                                message = getString(Res.string.permission_display_over_apps),
                                actionLabel = getString(Res.string.settings),
                                duration = SnackbarDuration.Long
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                if (needsPopupPermissionGuide) {
                                    showPopupPermissionGuide = true
                                } else {
                                    onOpenPopupPermissionSettings()
                                }
                            }
                        }
                    }
                },
                summary = stringResource(
                    Res.string.minimize_on_exit_summary,
                    selectedTitle(minimizeOnExitEntries, minimizeOnExit)
                )
            )
            SwitchPreference(
                title = stringResource(Res.string.start_main_player_fullscreen_title),
                summary = stringResource(Res.string.start_main_player_fullscreen_summary),
                checked = startMainPlayerFullscreen,
                onCheckedChange = onStartMainPlayerFullscreenChange
            )
            ListPreference(
                title = stringResource(Res.string.autoplay_title),
                entries = autoplayEntries,
                selectedValue = autoplay,
                onValueSelected = onAutoplayChange,
                summary = stringResource(
                    Res.string.autoplay_summary,
                    selectedTitle(autoplayEntries, autoplay)
                )
            )
            SwitchPreference(
                title = stringResource(Res.string.auto_queue_title),
                summary = stringResource(Res.string.auto_queue_summary),
                checked = autoQueue,
                onCheckedChange = onAutoQueueChange
            )
            SwitchPreference(
                title = stringResource(Res.string.resume_on_audio_focus_gain_title),
                summary = stringResource(Res.string.resume_on_audio_focus_gain_summary),
                checked = resumeOnAudioFocusGain,
                onCheckedChange = onResumeOnAudioFocusGainChange
            )
            ListPreference(
                title = stringResource(Res.string.left_gesture_control_title),
                entries = gestureEntries,
                selectedValue = leftGestureControl,
                onValueSelected = onLeftGestureControlChange,
                summary = stringResource(Res.string.left_gesture_control_summary)
            )
            ListPreference(
                title = stringResource(Res.string.right_gesture_control_title),
                entries = gestureEntries,
                selectedValue = rightGestureControl,
                onValueSelected = onRightGestureControlChange,
                summary = stringResource(Res.string.right_gesture_control_summary)
            )
            SwitchPreference(
                title = stringResource(Res.string.popup_remember_size_pos_title),
                summary = stringResource(Res.string.popup_remember_size_pos_summary),
                checked = popupRememberSizePos,
                onCheckedChange = onPopupRememberSizePosChange
            )
            SwitchPreference(
                title = stringResource(Res.string.use_inexact_seek_title),
                summary = stringResource(Res.string.use_inexact_seek_summary),
                checked = useInexactSeek,
                onCheckedChange = { checked ->
                    VideoAudioPreferences.adjustedSeekDurationMs(seekDuration, checked)
                        ?.let { adjustedMs ->
                            val newSeconds = VideoAudioPreferences.seekDurationSeconds(adjustedMs)
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    getString(Res.string.new_seek_duration_toast, newSeconds)
                                )
                            }
                        }
                    onUseInexactSeekChange(checked)
                }
            )
            ListPreference(
                title = stringResource(Res.string.seek_duration_title),
                entries = seekDurationEntries,
                selectedValue = seekDuration,
                onValueSelected = onSeekDurationChange
            )
            SwitchPreference(
                title = stringResource(Res.string.clear_queue_confirmation_title),
                summary = stringResource(Res.string.clear_queue_confirmation_summary),
                checked = clearQueueConfirmation,
                onCheckedChange = onClearQueueConfirmationChange
            )
            SwitchPreference(
                title = stringResource(Res.string.ignore_hardware_media_buttons_title),
                summary = stringResource(Res.string.ignore_hardware_media_buttons_summary),
                checked = ignoreHardwareMediaButtons,
                onCheckedChange = onIgnoreHardwareMediaButtonsChange
            )
        }
    }
    if (showPopupPermissionGuide) {
        PopupPermissionGuideDialog(
            appLabel = appLabel,
            onConfirm = {
                showPopupPermissionGuide = false
                onOpenPopupPermissionSettings()
            },
            onDismiss = { showPopupPermissionGuide = false }
        )
    }
}

@Composable
private fun PopupPermissionGuideDialog(
    appLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val permissionName = stringResource(Res.string.permission_display_over_apps_permission_name)
    val message = stringResource(
        Res.string.permission_display_over_apps_message,
        appLabel,
        permissionName
    )
    val styledMessage = remember(message, appLabel, permissionName) {
        buildAnnotatedString {
            append(message)
            listOf(appLabel, permissionName).forEach { name ->
                val start = message.indexOf(name)
                if (name.isNotEmpty() && start >= 0) {
                    addStyle(SpanStyle(fontStyle = FontStyle.Italic), start, start + name.length)
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(Res.string.permission_display_over_apps)) },
        text = { Text(text = styledMessage) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = stringResource(Res.string.ok))
            }
        }
    )
}

@PreviewWrapper(ThemePreviewProvider::class)
@PreviewLightDark
@Composable
private fun VideoAudioSettingsScreenPreview() {
    VideoAudioSettingsScreenContent()
}
