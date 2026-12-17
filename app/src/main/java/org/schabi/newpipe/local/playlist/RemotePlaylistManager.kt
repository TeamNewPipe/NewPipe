/*
 * SPDX-FileCopyrightText: 2018-2025 NewPipe contributors <https://newpipe.net>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package org.schabi.newpipe.local.playlist

import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.core.Single
import io.reactivex.rxjava3.schedulers.Schedulers
import org.schabi.newpipe.database.AppDatabase
import org.schabi.newpipe.database.playlist.model.PlaylistRemoteEntity
import org.schabi.newpipe.extractor.playlist.PlaylistInfo
import org.schabi.newpipe.util.image.ImageStrategy

class RemotePlaylistManager(database: AppDatabase) {
    private val playlistRemoteTable = database.playlistRemoteDAO()

    val playlists: Flowable<MutableList<PlaylistRemoteEntity>>
        get() = playlistRemoteTable.playlists.subscribeOn(Schedulers.io())

    fun getPlaylist(playlistId: Long): Flowable<PlaylistRemoteEntity> {
        return playlistRemoteTable.getPlaylist(playlistId).subscribeOn(Schedulers.io())
    }

    fun getPlaylist(info: PlaylistInfo): Flowable<MutableList<PlaylistRemoteEntity>> {
        return playlistRemoteTable.getPlaylist(info.serviceId.toLong(), info.url)
            .subscribeOn(Schedulers.io())
    }

    fun deletePlaylist(playlistId: Long): Single<Int> {
        return Single.fromCallable { playlistRemoteTable.deletePlaylist(playlistId) }
            .subscribeOn(Schedulers.io())
    }

    fun updatePlaylists(
        updateItems: List<PlaylistRemoteEntity>,
        deletedItems: List<Long>
    ): Completable {
        return Completable.fromRunnable {
            playlistRemoteTable.updatePlaylists(
                updateItems = updateItems,
                deletedItems = deletedItems
            )
        }.subscribeOn(Schedulers.io())
    }

    fun onBookmark(playlistInfo: PlaylistInfo): Single<Long> {
        return Single.fromCallable {
            val playlist = PlaylistRemoteEntity(playlistInfo)
            playlistRemoteTable.upsert(playlist)
        }.subscribeOn(Schedulers.io())
    }

    fun onUpdate(playlistId: Long, playlistInfo: PlaylistInfo): Single<Int> {
        return Single.fromCallable {
            playlistRemoteTable.updateMetadata(
                playlistId = playlistId,
                name = playlistInfo.name,
                thumbnailUrl = ImageStrategy.imageListToDbUrl(
                    playlistInfo.thumbnails.ifEmpty { playlistInfo.uploaderAvatars }
                ),
                uploader = playlistInfo.uploaderName,
                streamCount = playlistInfo.streamCount
            )
        }.subscribeOn(Schedulers.io())
    }
}
