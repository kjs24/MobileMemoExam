package com.example.mobilememo.util

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.LruCache
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ImageLoader(private val resolver: ContentResolver) {
    private val cache = object : LruCache<String, Bitmap>(CACHE_BYTES) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount
    }

    suspend fun load(uriText: String, maxSide: Int = 512) = withContext(Dispatchers.IO) {
        val cached = cache.get(uriText)
        if (cached != null) {
            return@withContext cached.asImageBitmap()
        }

        val uri = Uri.parse(uriText)
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(resolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val scale = maxOf(info.size.width, info.size.height).toFloat() / maxSide
                if (scale > 1f) {
                    decoder.setTargetSize(
                        (info.size.width / scale).toInt(),
                        (info.size.height / scale).toInt()
                    )
                }
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return@withContext null
        }

        cache.put(uriText, bitmap)
        bitmap.asImageBitmap()
    }

    companion object {
        private const val CACHE_BYTES = 8 * 1024 * 1024
    }
}
