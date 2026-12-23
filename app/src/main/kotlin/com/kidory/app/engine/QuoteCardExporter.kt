package com.kidory.app.engine

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.kidory.app.domain.model.SavedQuote
import java.io.File
import java.io.FileOutputStream

/**
 * Renders a crisp 9:16 (1080x1920) editorial PNG quote card into cache and
 * returns a share Intent via FileProvider — zero extra imaging libraries.
 */
object QuoteCardExporter {
    private const val WIDTH = 1080
    private const val HEIGHT = 1920

    fun renderAndCreateShareIntent(context: Context, quote: SavedQuote): Intent {
        val dir = File(context.cacheDir, "shared_quotes").apply { mkdirs() }
        val file = File(dir, "kidory_quote_${quote.id.take(8)}.png")

        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val topTint = runCatching { Color.parseColor(quote.tintHex) }.getOrDefault(Color.parseColor("#2B211A"))

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, HEIGHT.toFloat(),
                topTint,
                Color.parseColor("#0B0A10"),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), bgPaint)

        canvas.drawCircle(WIDTH * 0.5f, 360f, 150f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#26F5B041") })
        canvas.drawCircle(WIDTH * 0.5f, 360f, 22f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFF5B041") })

        val markPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5B041")
            textSize = 160f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("“", WIDTH * 0.5f, 640f, markPaint)

        val quotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5F2EB")
            textSize = 54f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        val layout = StaticLayout.Builder.obtain(
            quote.quoteText,
            0,
            quote.quoteText.length,
            quotePaint,
            WIDTH - 200,
        )
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(20f, 1.42f)
            .build()
        canvas.save()
        canvas.translate(100f, (HEIGHT - layout.height) * 0.48f)
        layout.draw(canvas)
        canvas.restore()

        canvas.drawText(
            quote.storyTitle,
            WIDTH * 0.5f,
            1540f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F5B041")
                textSize = 40f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            },
        )
        canvas.drawText(
            "by ${quote.author}",
            WIDTH * 0.5f,
            1600f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#ABA5B8")
                textSize = 30f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textAlign = Paint.Align.CENTER
            },
        )
        canvas.drawText(
            "KIDORY",
            WIDTH * 0.5f,
            1780f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#88F5F2EB")
                textSize = 32f
                letterSpacing = 0.25f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            },
        )

        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 95, it) }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "\"${quote.quoteText}\" — ${quote.storyTitle} (Kidory)")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
