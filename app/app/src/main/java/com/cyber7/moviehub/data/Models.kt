package com.cyber7.moviehub.data

data class YtsResponse(
    val status: String,
    val data: YtsData
)

data class YtsData(
    val movie_count: Int,
    val movies: List<Movie>?
)

data class Movie(
    val id: Int,
    val title: String,
    val year: Int,
    val rating: Double,
    val runtime: Int,
    val genres: List<String>,
    val summary: String,
    val medium_cover_image: String,
    val large_cover_image: String,
    val torrents: List<Torrent>?
) : java.io.Serializable

data class Torrent(
    val url: String,
    val hash: String,
    val quality: String,
    val type: String,
    val size: String,
    val seeds: Int,
    val peers: Int
) : java.io.Serializable

fun Torrent.toMagnet(): String =
    "magnet:?xt=urn:btih:$hash&dn=${java.net.URLEncoder.encode("movie", "UTF-8")}" +
        "&tr=udp://open.demonii.com:1337/announce" +
        "&tr=udp://tracker.openbittorrent.com:80" +
        "&tr=udp://tracker.coppersurfer.tk:6969" +
        "&tr=udp://glotorrents.pw:6969/announce" +
        "&tr=udp://tracker.opentrackr.org:1337/announce"
