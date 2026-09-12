package com.slidingpuzzle.app.ui.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import androidx.core.content.FileProvider
import com.slidingpuzzle.app.presentation.PuzzleThemes
import com.slidingpuzzle.app.presentation.PuzzleUiState
import com.slidingpuzzle.app.ui.util.formatElapsedGameTime
import java.io.File
import java.io.FileOutputStream

object WinShareHelper {

    fun share(context: Context, state: PuzzleUiState, galleryBitmap: Bitmap? = null) {
        val card = renderCard(context, state, galleryBitmap)
        val uri = writeCachePng(context, card) ?: run {
            shareTextOnly(context, state)
            return
        }
        val text = caption(state)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = android.content.ClipData.newUri(context.contentResolver, "Slide clear", uri)
        }
        context.startActivity(Intent.createChooser(intent, "Share your clear"))
    }

    private fun shareTextOnly(context: Context, state: PuzzleUiState) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, caption(state))
        }
        context.startActivity(Intent.createChooser(intent, "Share your clear"))
    }

    private fun caption(state: PuzzleUiState): String {
        val picture = when {
            state.galleryImageUri != null -> "my photo"
            else -> PuzzleThemes.names.getOrElse(state.themeIndex) { "a picture" }
        }
        val kind = if (state.isDailyChallenge) "today’s Slide daily" else "a Slide puzzle"
        val scoreBit = state.lastScore?.let { " · $it pts" }.orEmpty()
        val starsBit = state.lastStars?.let { " · ${"★".repeat(it)}" }.orEmpty()
        return "I cleared $kind ($picture) in ${state.moves} moves" +
            " · ${formatElapsedGameTime(state.elapsedSeconds)}$scoreBit$starsBit."
    }

    private fun writeCachePng(context: Context, bitmap: Bitmap): Uri? {
        return runCatching {
            val dir = File(context.cacheDir, "share").apply { mkdirs() }
            val file = File(dir, "slide_clear_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
        }.getOrNull()
    }

    private fun renderCard(
        context: Context,
        state: PuzzleUiState,
        galleryBitmap: Bitmap?,
    ): Bitmap {
        val w = 1080
        val h = 1350
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF7F2FA.toInt() }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bg)

        val accent = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF6750A4.toInt() }
        canvas.drawRoundRect(RectF(48f, 48f, w - 48f, h - 48f), 48f, 48f, accent.apply {
            color = 0xFFFFFFFF.toInt()
        })

        // Soft border
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x206750A4
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        canvas.drawRoundRect(RectF(48f, 48f, w - 48f, h - 48f), 48f, 48f, border)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF1C1B1F.toInt()
            textSize = 64f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val title = when {
            state.solvedByAutoSolve -> "Solved for you"
            state.lastWasPersonalBest -> "New personal best!"
            state.isDailyChallenge -> "Daily cleared!"
            else -> "Nice clear!"
        }
        canvas.drawText(title, 96f, 160f, titlePaint)

        val thumb = resolveThumb(context, state, galleryBitmap)
        val thumbSize = 720f
        val thumbLeft = (w - thumbSize) / 2f
        val thumbTop = 220f
        val thumbRect = RectF(thumbLeft, thumbTop, thumbLeft + thumbSize, thumbTop + thumbSize)
        if (thumb != null) {
            canvas.drawRoundRect(thumbRect, 36f, 36f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFE8DEF8.toInt()
            })
            val src = android.graphics.Rect(0, 0, thumb.width, thumb.height)
            canvas.drawBitmap(thumb, src, thumbRect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        } else {
            canvas.drawRoundRect(thumbRect, 36f, 36f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFE8DEF8.toInt()
            })
        }

        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF49454F.toInt()
            textSize = 44f
        }
        val picture = when {
            state.galleryImageUri != null -> "Your photo"
            else -> PuzzleThemes.names.getOrElse(state.themeIndex) { "Puzzle" }
        }
        var y = thumbTop + thumbSize + 80f
        canvas.drawText(picture, 96f, y, body)
        y += 64f
        val score = state.lastScore?.toString() ?: "—"
        val stars = state.lastStars?.let { "★".repeat(it) + "☆".repeat(3 - it) } ?: ""
        canvas.drawText("$score pts  $stars", 96f, y, body.apply {
            color = 0xFF6750A4.toInt()
            textSize = 52f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        })
        y += 70f
        canvas.drawText(
            "${state.moves} moves · ${formatElapsedGameTime(state.elapsedSeconds)}",
            96f,
            y,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF49454F.toInt()
                textSize = 42f
            },
        )
        y += 72f
        canvas.drawText(
            "Slide",
            96f,
            y,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF6750A4.toInt()
                textSize = 40f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            },
        )
        return bmp
    }

    private fun resolveThumb(
        context: Context,
        state: PuzzleUiState,
        galleryBitmap: Bitmap?,
    ): Bitmap? {
        if (galleryBitmap != null) return galleryBitmap
        val resId = PuzzleThemes.drawableRes(state.themeIndex) ?: return null
        return BitmapFactory.decodeResource(context.resources, resId)
    }
}
