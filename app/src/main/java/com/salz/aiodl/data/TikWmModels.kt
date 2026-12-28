package com.salz.aiodl.data

import com.google.gson.annotations.SerializedName

data class TikWmResponse(
    val code: Int = -1,
    val msg: String? = null,
    val data: TikWmData? = null
)

data class TikWmData(
    val id: String? = null,
    val title: String? = null,
    val cover: String? = null,
    @SerializedName("origin_cover") val originCover: String? = null,
    @SerializedName("ai_dynamic_cover") val aiDynamicCover: String? = null,
    val duration: Int? = null,
    val play: String? = null,
    val wmplay: String? = null,
    val hdplay: String? = null,
    val size: Long? = null,
    @SerializedName("hd_size") val hdSize: Long? = null,
    val music: String? = null,
    @SerializedName("music_info") val musicInfo: MusicInfo? = null,
    @SerializedName("play_count") val playCount: Long? = null,
    @SerializedName("digg_count") val diggCount: Long? = null,
    @SerializedName("comment_count") val commentCount: Long? = null,
    @SerializedName("share_count") val shareCount: Long? = null,
    @SerializedName("download_count") val downloadCount: Long? = null,
    @SerializedName("create_time") val createTime: Long? = null,
    val author: Author? = null
)

data class Author(
    val id: String? = null,
    @SerializedName("unique_id") val uniqueId: String? = null,
    val nickname: String? = null,
    val avatar: String? = null
)

data class MusicInfo(
    val id: Long? = null,
    val title: String? = null,
    val play: String? = null,
    val cover: String? = null,
    val author: String? = null
)
