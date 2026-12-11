package com.example.fourthwall.ui.component

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fourthwall.data.local.CoverStorage
import com.example.fourthwall.ui.theme.GlassFill
import com.example.fourthwall.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream

// uri dipakai untuk pratinjau gambar yang baru dipilih.
@Composable
fun CoverImage(coverPath: String?, modifier: Modifier = Modifier, uri: Uri? = null) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(null, coverPath, uri) {
        value = withContext(Dispatchers.IO) { loadCover(context, coverPath, uri) }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(GlassFill),
        contentAlignment = Alignment.Center
    ) {
        val image = bitmap
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = "Cover",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(text = "Cover", fontSize = 10.sp, color = TextSecondary)
        }
    }
}

private fun loadCover(context: Context, coverPath: String?, uri: Uri?): ImageBitmap? {
    fun open(): InputStream? = when {
        uri != null -> context.contentResolver.openInputStream(uri)
        !coverPath.isNullOrBlank() ->
            CoverStorage.file(context, coverPath).takeIf { it.exists() }?.inputStream()
        else -> null
    }

    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open()?.use { BitmapFactory.decodeStream(it, null, bounds) }

        // Perkecil gambar besar supaya hemat memori.
        var sample = 1
        while (bounds.outWidth / sample > 600) sample *= 2

        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        open()?.use { BitmapFactory.decodeStream(it, null, options)?.asImageBitmap() }
    } catch (e: Exception) {
        null
    }
}