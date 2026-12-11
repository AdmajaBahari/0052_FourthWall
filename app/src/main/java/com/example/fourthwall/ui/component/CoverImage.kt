package com.example.fourthwall.ui.component

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.fourthwall.R
import com.example.fourthwall.data.local.CoverStorage
import com.example.fourthwall.ui.theme.TextPrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import kotlin.math.abs

private val FallbackGradients = listOf(
    Brush.linearGradient(listOf(Color(0xFFF9B4CE), Color(0xFF8B2F5E))),
    Brush.linearGradient(listOf(Color(0xFFF27BAA), Color(0xFF3A1030))),
    Brush.linearGradient(listOf(Color(0xFFC9A7FF), Color(0xFFF27BAA))),
    Brush.linearGradient(listOf(Color(0xFF8B5CF6), Color(0xFF161030))),
    Brush.linearGradient(listOf(Color(0xFF63B8F2), Color(0xFF251E54))),
    Brush.linearGradient(listOf(Color(0xFFFB7185), Color(0xFF3D112A)))
)

// uri dipakai untuk pratinjau gambar yang baru dipilih.
@Composable
fun CoverImage(
    coverPath: String?,
    modifier: Modifier = Modifier,
    uri: Uri? = null,
    seed: Int = 0,
    shape: Shape = RoundedCornerShape(14.dp)
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(null, coverPath, uri) {
        value = withContext(Dispatchers.IO) { loadCover(context, coverPath, uri) }
    }

    val gradient = FallbackGradients[abs(seed) % FallbackGradients.size]

    Box(
        modifier = modifier
            .clip(shape)
            .background(gradient),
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
            Icon(
                painter = painterResource(R.drawable.ic_fw_book),
                contentDescription = "Cover placeholder",
                tint = TextPrimary.copy(alpha = 0.6f),
                modifier = Modifier.size(28.dp)
            )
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
