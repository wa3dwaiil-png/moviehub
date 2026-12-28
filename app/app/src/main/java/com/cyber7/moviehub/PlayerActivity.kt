package com.cyber7.moviehub

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.cyber7.moviehub.data.Movie
import com.cyber7.moviehub.data.OpenSubtitlesClient
import com.cyber7.moviehub.data.SubtitleHelper
import com.cyber7.moviehub.data.toMagnet
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.MimeTypes
import com.google.android.exoplayer2.ui.PlayerView
import kotlinx.coroutines.launch

class PlayerActivity : AppCompatActivity() {

    private lateinit var player: ExoPlayer
    private lateinit var playerView: PlayerView
    private lateinit var movie: Movie
    private val subtitleSpinner: Spinner by lazy { findViewById(R.id.spinnerSubs) }
    private val qualitySpinner: Spinner by lazy { findViewById(R.id.spinnerQuality) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        movie = intent.getSerializableExtra("movie") as Movie
        playerView = findViewById(R.id.playerView)
        player = ExoPlayer.Builder(this).build()
        playerView.player = player

        val torrents = movie.torrents ?: emptyList()
        val qualities = torrents.map { "${it.quality} ${it.type} (${it.size})" }
        qualitySpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, qualities)

        findViewById<Button>(R.id.btnDownload).setOnClickListener {
            val idx = qualitySpinner.selectedItemPosition
            val t = torrents.getOrNull(idx) ?: return@setOnClickListener
            val magnet = t.toMagnet()
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(magnet))
            try {
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "No torrent app found", Toast.LENGTH_SHORT).show()
            }
        }

        loadSubtitles()
    }

    private fun loadSubtitles() {
        lifecycleScope.launch {
            try {
                val resp = OpenSubtitlesClient.api.search(
                    apiKey = "YOUR_OPENSUBTITLES_API_KEY",
                    imdbId = null,
                    query = movie.title
                )
                val subs = resp.data ?: emptyList()
                val langs = subs.map { "${it.attributes.language} (${it.attributes.download_count})" }
                subtitleSpinner.adapter = ArrayAdapter(this@PlayerActivity, android.R.layout.simple_spinner_item, langs)

                findViewById<Button>(R.id.btnApplySub).setOnClickListener {
                    val idx = subtitleSpinner.selectedItemPosition
                    val sub = subs.getOrNull(idx) ?: return@setOnClickListener
                    lifecycleScope.launch {
                        val fileId = sub.attributes.files.firstOrNull()?.file_id ?: return@launch
                        val file = SubtitleHelper.downloadSubtitle(this@PlayerActivity, "YOUR_OPENSUBTITLES_API_KEY", fileId)
                        if (file != null) attachSubtitle(file)
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(this@PlayerActivity, "Subtitle search failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun attachSubtitle(file: java.io.File) {
        val idx = qualitySpinner.selectedItemPosition
        val t = movie.torrents?.getOrNull(idx) ?: return
        val mediaItem = MediaItem.Builder()
            .setUri(t.toMagnet())
            .setSubtitleConfigurations(
                listOf(
                    MediaItem.SubtitleConfiguration.Builder(Uri.fromFile(file))
                        .setMimeType(MimeTypes.APPLICATION_SUBRIP)
                        .setLanguage("auto")
                        .setSelectionFlags(com.google.android.exoplayer2.C.SELECTION_FLAG_DEFAULT)
                        .build()
                )
            )
            .build()
        player.setMediaItem(mediaItem)
        player.prepare()
        player.play()
    }

    override fun onDestroy() {
        player.release()
        super.onDestroy()
    }
}
