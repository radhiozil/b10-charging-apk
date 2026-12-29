package com.radhi.b10charging

import android.app.Activity
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File

/**
 * Launched from the home-screen widget's camera button.
 * Opens Android's photo picker immediately, copies the chosen receipt image into our
 * FileProvider cache, and forwards it to MainActivity via ACTION_SEND so the TWA
 * Web Share Target opens and auto-scans the receipt in one seamless flow.
 */
class ScanShortcutActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            launchImagePicker()
        }
    }

    private fun launchImagePicker() {
        val pickIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Intent(MediaStore.ACTION_PICK_IMAGES).apply {
                type = "image/*"
            }
        } else {
            Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "image/*"
                addCategory(Intent.CATEGORY_OPENABLE)
            }
        }
        try {
            @Suppress("DEPRECATION")
            startActivityForResult(pickIntent, REQ_PICK_IMAGE)
        } catch (e: Exception) {
            // Fallback to generic ACTION_GET_CONTENT if MediaStore picker isn't available
            try {
                val fallback = Intent(Intent.ACTION_GET_CONTENT).apply {
                    type = "image/*"
                    addCategory(Intent.CATEGORY_OPENABLE)
                }
                @Suppress("DEPRECATION")
                startActivityForResult(fallback, REQ_PICK_IMAGE)
            } catch (e2: Exception) {
                Toast.makeText(this, "No photo picker available", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_PICK_IMAGE && resultCode == RESULT_OK) {
            val sourceUri = data?.data
            if (sourceUri != null) {
                forwardToTwaShareTarget(sourceUri)
            }
        }
        finish()
    }

    private fun forwardToTwaShareTarget(sourceUri: Uri) {
        try {
            val mime = contentResolver.getType(sourceUri)?.takeIf { it.startsWith("image/") } ?: "image/jpeg"
            val ext = when {
                mime.contains("png") -> "png"
                mime.contains("webp") -> "webp"
                else -> "jpg"
            }
            val dir = File(cacheDir, "shared_receipts").apply { mkdirs() }
            dir.listFiles()?.forEach { it.delete() }
            val outFile = File(dir, "receipt_${System.currentTimeMillis()}.$ext")
            contentResolver.openInputStream(sourceUri)?.use { input ->
                outFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return

            val contentUri = FileProvider.getUriForFile(
                this,
                getString(R.string.provider_authority),
                outFile
            )

            val shareIntent = Intent(this, MainActivity::class.java).apply {
                action = Intent.ACTION_SEND
                type = mime
                putExtra(Intent.EXTRA_STREAM, contentUri)
                clipData = ClipData.newRawUri("receipt", contentUri)
                addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
                )
            }
            startActivity(shareIntent)
        } catch (e: Exception) {
            Toast.makeText(this, "Could not open receipt image", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        private const val REQ_PICK_IMAGE = 1001
    }
}
