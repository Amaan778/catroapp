package com.app.catrotest

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val selectedImages = ArrayList<Uri>()

    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
            if (uris.size in 3..5) {
                selectedImages.clear()
                selectedImages.addAll(uris)

                val intent = Intent(this, PreviewActivity::class.java)
                intent.putParcelableArrayListExtra("images", selectedImages)
                startActivity(intent)

            } else {
                Toast.makeText(
                    this,
                    "Please select 3–5 images",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnSelect).setOnClickListener {
            imagePicker.launch("image/*")
        }
    }
}
