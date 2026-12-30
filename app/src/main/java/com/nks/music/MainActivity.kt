package com.nks.music

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

class MainActivity : AppCompatActivity() {
    private var player: ExoPlayer? = null
    private val tracks = mutableListOf<MediaItem>()
    private var currentIndex = 0

    private val pickAudio = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNullOrEmpty()) return@registerForActivityResult
        tracks.clear()
        uris.forEach { uri ->
            try { contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            catch (_: Exception) { }
            tracks.add(MediaItem.fromUri(uri))
        }
        currentIndex = 0
        player?.setMediaItems(tracks, true)
        player?.prepare()
        player?.play()
        updateTitle("Your phone music", "${tracks.size} track(s) added")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        player = ExoPlayer.Builder(this).build()

        val title = findViewById<TextView>(R.id.songTitle)
        val subtitle = findViewById<TextView>(R.id.songSubtitle)
        val status = findViewById<TextView>(R.id.statusText)
        val play = findViewById<Button>(R.id.playButton)

        findViewById<Button>(R.id.pickFilesButton).setOnClickListener {
            pickAudio.launch(arrayOf("audio/*"))
        }

        findViewById<Button>(R.id.streamButton).setOnClickListener {
            val url = findViewById<EditText>(R.id.urlInput).text.toString().trim()
            if (!(url.startsWith("https://") || url.startsWith("http://"))) {
                Toast.makeText(this, "Please enter a valid http(s) audio URL", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            tracks.clear()
            tracks.add(MediaItem.fromUri(Uri.parse(url)))
            currentIndex = 0
            player?.setMediaItem(tracks[0])
            player?.prepare()
            player?.play()
            updateTitle("Online stream", url.substringAfterLast('/').take(36).ifBlank { "Audio stream" })
            status.text = "Streaming URL"
        }

        play.setOnClickListener {
            val p = player ?: return@setOnClickListener
            if (p.mediaItemCount == 0) {
                Toast.makeText(this, "Choose a song first", Toast.LENGTH_SHORT).show()
            } else if (p.isPlaying) {
                p.pause()
                play.text = "▶ PLAY"
            } else {
                p.play()
                play.text = "Ⅱ PAUSE"
            }
        }
        findViewById<Button>(R.id.nextButton).setOnClickListener {
            player?.let { if (it.hasNextMediaItem()) it.seekToNextMediaItem() }
        }
        findViewById<Button>(R.id.previousButton).setOnClickListener {
            player?.let { if (it.hasPreviousMediaItem()) it.seekToPreviousMediaItem() else it.seekTo(0) }
        }

        player?.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                play.text = if (isPlaying) "Ⅱ PAUSE" else "▶ PLAY"
            }
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                title.text = mediaItem?.mediaMetadata?.title ?: "Now playing"
            }
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                status.text = "Could not play this source. Check the URL or audio format."
            }
        })
    }

    private fun updateTitle(main: String, detail: String) {
        findViewById<TextView>(R.id.songTitle).text = main
        findViewById<TextView>(R.id.songSubtitle).text = detail
        findViewById<TextView>(R.id.statusText).text = "Playback started"
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}
