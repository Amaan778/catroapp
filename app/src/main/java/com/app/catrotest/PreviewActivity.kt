package com.app.catrotest

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2

class PreviewActivity : AppCompatActivity() {

    private lateinit var mediaPlayer: MediaPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preview)

        val images = intent.getParcelableArrayListExtra<Uri>("images")!!

        val viewPager = findViewById<ViewPager2>(R.id.viewPager)
        viewPager.adapter = SlideAdapter(images)
        viewPager.setPageTransformer(FadeSlideTransformer())

        playMusic()
        autoSlide(viewPager)
    }

    private fun playMusic() {
        mediaPlayer = MediaPlayer.create(this, R.raw.musics)
        mediaPlayer.isLooping = true
        mediaPlayer.start()
    }

    private fun autoSlide(viewPager: ViewPager2) {
        val handler = android.os.Handler(mainLooper)
        val runnable = object : Runnable {
            override fun run() {
                viewPager.currentItem =
                    (viewPager.currentItem + 1) % viewPager.adapter!!.itemCount
                handler.postDelayed(this, 3000)
            }
        }
        handler.postDelayed(runnable, 3000)
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer.release()
    }
}
