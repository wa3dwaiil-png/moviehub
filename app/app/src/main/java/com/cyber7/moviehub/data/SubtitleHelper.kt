package com.cyber7.moviehub.data

import android.content.Context
import java.io.File
import java.nio.charset.Charset

object SubtitleHelper {

    suspend fun downloadSubtitle(
        context: Context,
        apiKey: String,
        fileId: Int
    ): File? {
        return try {
            val resp = OpenSubtitlesClient.api.download(apiKey, fileId)
            val url = resp.link
            val conn = java.net.URL(url).openConnection()
            conn.setRequestProperty("User-Agent", "MovieHub/1.0")
            val input = conn.getInputStream()

            val outFile = File(context.cacheDir, "sub_${fileId}.srt")
            outFile.outputStream().use { out -> input.copyTo(out) }

            val bytes = outFile.readBytes()
            val utf8 = String(bytes, Charset.forName("UTF-8"))
            outFile.writeText(utf8, Charsets.UTF_8)

            outFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
