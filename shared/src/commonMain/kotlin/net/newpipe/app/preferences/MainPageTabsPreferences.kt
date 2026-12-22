/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.preferences

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import net.newpipe.app.model.MainPageTab

/**
 * Preference key, defaults and the stored JSON format of the main page tabs, matching the legacy
 * TabsJsonHelper so both screens read each other's tabs
 */
object MainPageTabsPreferences {
    const val KEY_SAVED_TABS = "saved_tabs_key"

    val DEFAULT_TABS: List<MainPageTab> = listOf(
        MainPageTab.DefaultKiosk,
        MainPageTab.Feed,
        MainPageTab.Subscriptions,
        MainPageTab.Bookmarks
    )

    private const val JSON_TABS = "tabs"
    private const val JSON_TAB_ID = "tab_id"
    private const val JSON_KIOSK_SERVICE_ID = "service_id"
    private const val JSON_KIOSK_ID = "kiosk_id"
    private const val JSON_CHANNEL_SERVICE_ID = "channel_service_id"
    private const val JSON_CHANNEL_URL = "channel_url"
    private const val JSON_CHANNEL_NAME = "channel_name"
    private const val JSON_PLAYLIST_SERVICE_ID = "playlist_service_id"
    private const val JSON_PLAYLIST_URL = "playlist_url"
    private const val JSON_PLAYLIST_NAME = "playlist_name"
    private const val JSON_PLAYLIST_ID = "playlist_id"
    private const val JSON_PLAYLIST_TYPE = "playlist_type"
    private const val JSON_FEED_GROUP_ID = "feed_group_id"
    private const val JSON_FEED_GROUP_NAME = "feed_group_name"
    private const val JSON_FEED_GROUP_ICON = "feed_group_icon"

    private const val PLAYLIST_TYPE_LOCAL = "PLAYLIST_LOCAL_ITEM"
    private const val PLAYLIST_TYPE_REMOTE = "PLAYLIST_REMOTE_ITEM"

    // Placeholders the legacy tabs use for missing fields
    private const val NO_ID = "<no-id>"
    private const val NO_URL = "<no-url>"
    private const val NO_NAME = "<no-name>"
    private const val NO_SERVICE = -1
    private const val NO_LOCAL_ID = -1L

    // Ids of the legacy Tab.Type entries
    private const val ID_BLANK = 0
    private const val ID_SUBSCRIPTIONS = 1
    private const val ID_FEED = 2
    private const val ID_BOOKMARKS = 3
    private const val ID_HISTORY = 4
    private const val ID_KIOSK = 5
    private const val ID_CHANNEL = 6
    private const val ID_DEFAULT_KIOSK = 7
    private const val ID_PLAYLIST = 8
    private const val ID_FEED_GROUP = 9

    fun decodeTabs(json: Json, value: String?): List<MainPageTab>? {
        if (value.isNullOrEmpty()) {
            return DEFAULT_TABS
        }
        val root = runCatching { json.parseToJsonElement(value) }.getOrNull() as? JsonObject
            ?: return null
        val tabs = root[JSON_TABS] as? JsonArray ?: return null
        return tabs.filterIsInstance<JsonObject>().mapNotNull(::decodeTab).ifEmpty { DEFAULT_TABS }
    }

    fun encodeTabs(json: Json, tabs: List<MainPageTab>): String = json.encodeToString(
        JsonObject.serializer(),
        buildJsonObject {
            putJsonArray(JSON_TABS) { tabs.forEach { tab -> add(encodeTab(tab)) } }
        }
    )

    private fun decodeTab(tab: JsonObject): MainPageTab? = when (tab.int(JSON_TAB_ID, -1)) {
        ID_BLANK -> MainPageTab.Blank

        ID_SUBSCRIPTIONS -> MainPageTab.Subscriptions

        ID_FEED -> MainPageTab.Feed

        ID_BOOKMARKS -> MainPageTab.Bookmarks

        ID_HISTORY -> MainPageTab.History

        ID_DEFAULT_KIOSK -> MainPageTab.DefaultKiosk

        ID_KIOSK -> MainPageTab.Kiosk(
            serviceId = tab.int(JSON_KIOSK_SERVICE_ID, NO_SERVICE),
            kioskId = tab.string(JSON_KIOSK_ID, NO_ID)
        )

        ID_CHANNEL -> MainPageTab.Channel(
            serviceId = tab.int(JSON_CHANNEL_SERVICE_ID, NO_SERVICE),
            url = tab.string(JSON_CHANNEL_URL, NO_URL),
            name = tab.string(JSON_CHANNEL_NAME, NO_NAME)
        )

        ID_PLAYLIST -> when (tab.string(JSON_PLAYLIST_TYPE, PLAYLIST_TYPE_LOCAL)) {
            PLAYLIST_TYPE_LOCAL -> MainPageTab.LocalPlaylist(
                playlistId = tab.long(JSON_PLAYLIST_ID, NO_LOCAL_ID),
                name = tab.string(JSON_PLAYLIST_NAME, NO_NAME)
            )

            PLAYLIST_TYPE_REMOTE -> MainPageTab.RemotePlaylist(
                serviceId = tab.int(JSON_PLAYLIST_SERVICE_ID, NO_SERVICE),
                url = tab.string(JSON_PLAYLIST_URL, NO_URL),
                name = tab.string(JSON_PLAYLIST_NAME, NO_NAME)
            )

            else -> null
        }

        ID_FEED_GROUP -> MainPageTab.FeedGroup(
            groupId = tab.long(JSON_FEED_GROUP_ID, NO_LOCAL_ID),
            name = tab.string(JSON_FEED_GROUP_NAME, NO_NAME),
            iconRes = tab.number(JSON_FEED_GROUP_ICON)?.intOrNull
        )

        else -> null
    }

    private fun encodeTab(tab: MainPageTab): JsonObject = buildJsonObject {
        when (tab) {
            MainPageTab.Blank -> put(JSON_TAB_ID, ID_BLANK)

            MainPageTab.Subscriptions -> put(JSON_TAB_ID, ID_SUBSCRIPTIONS)

            MainPageTab.Feed -> put(JSON_TAB_ID, ID_FEED)

            MainPageTab.Bookmarks -> put(JSON_TAB_ID, ID_BOOKMARKS)

            MainPageTab.History -> put(JSON_TAB_ID, ID_HISTORY)

            MainPageTab.DefaultKiosk -> put(JSON_TAB_ID, ID_DEFAULT_KIOSK)

            is MainPageTab.Kiosk -> {
                put(JSON_TAB_ID, ID_KIOSK)
                put(JSON_KIOSK_SERVICE_ID, tab.serviceId)
                put(JSON_KIOSK_ID, tab.kioskId)
            }

            is MainPageTab.Channel -> {
                put(JSON_TAB_ID, ID_CHANNEL)
                put(JSON_CHANNEL_SERVICE_ID, tab.serviceId)
                put(JSON_CHANNEL_URL, tab.url)
                put(JSON_CHANNEL_NAME, tab.name)
            }

            is MainPageTab.LocalPlaylist -> {
                put(JSON_TAB_ID, ID_PLAYLIST)
                put(JSON_PLAYLIST_SERVICE_ID, NO_SERVICE)
                put(JSON_PLAYLIST_URL, NO_URL)
                put(JSON_PLAYLIST_NAME, tab.name)
                put(JSON_PLAYLIST_ID, tab.playlistId)
                put(JSON_PLAYLIST_TYPE, PLAYLIST_TYPE_LOCAL)
            }

            is MainPageTab.RemotePlaylist -> {
                put(JSON_TAB_ID, ID_PLAYLIST)
                put(JSON_PLAYLIST_SERVICE_ID, tab.serviceId)
                put(JSON_PLAYLIST_URL, tab.url)
                put(JSON_PLAYLIST_NAME, tab.name)
                put(JSON_PLAYLIST_ID, NO_LOCAL_ID)
                put(JSON_PLAYLIST_TYPE, PLAYLIST_TYPE_REMOTE)
            }

            is MainPageTab.FeedGroup -> {
                put(JSON_TAB_ID, ID_FEED_GROUP)
                put(JSON_FEED_GROUP_ID, tab.groupId)
                put(JSON_FEED_GROUP_NAME, tab.name)
                // Left out when missing, so the legacy reader keeps falling back to its own icon
                tab.iconRes?.let { iconRes -> put(JSON_FEED_GROUP_ICON, iconRes) }
            }
        }
    }

    // Like nanojson, a value of the wrong type counts as missing
    private fun JsonObject.number(key: String): JsonPrimitive? = (this[key] as? JsonPrimitive)?.takeUnless { value -> value.isString }

    private fun JsonObject.int(key: String, default: Int): Int = number(key)?.intOrNull ?: default

    private fun JsonObject.long(key: String, default: Long): Long = number(key)?.longOrNull ?: default

    private fun JsonObject.string(key: String, default: String): String = (this[key] as? JsonPrimitive)?.takeIf { value -> value.isString }?.content ?: default
}
