package com.slidingpuzzle.app.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

/**
 * Small in-memory cache for gallery-picked images.
 * Keeps UI responsive by decoding on IO and reusing bitmaps across recompositions.
 */
object GalleryImageCache {

    // ~24MB cache (approx). Enough for a couple of downscaled photos.
    private val cache = object : LruCache<String, ImageBitmap>(24) {
        override fun sizeOf(key: String, value: ImageBitmap): Int = 1
    }

    fun get(key: String): ImageBitmap? = cache.get(key)

    fun put(key: String, value: ImageBitmap?) {
        if (value == null) return
        cache.put(key, value)
    }

    fun decode(context: Context, uri: Uri): ImageBitmap? {
        // Downsample to keep memory stable. Target ~2048px max dimension.
        val cr = context.contentResolver

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val (w, h) = bounds.outWidth to bounds.outHeight
        if (w <= 0 || h <= 0) return null

        val maxDim = 2048
        var sample = 1
        var tw = w
        var th = h
        while (tw / 2 >= maxDim || th / 2 >= maxDim) {
            sample *= 2
            tw /= 2
            th /= 2
        }

        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample.coerceAtLeast(1)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

        val bmp = cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return null
        return bmp.asImageBitmap()
    }
}

