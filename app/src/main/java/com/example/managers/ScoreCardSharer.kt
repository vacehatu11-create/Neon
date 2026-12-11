package com.example.managers

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import com.example.model.NeonSkin
import com.example.model.RunSummary
import java.io.File
import java.io.FileOutputStream

object ScoreCardSharer {

    fun shareRunScoreCard(
        context: Context,
        summary: RunSummary,
        callsign: String,
        skin: NeonSkin
    ) {
        val bitmap = renderScoreCardBitmap(summary, callsign, skin)
        val cacheDir = File(context.cacheDir, "scorecards").apply { mkdirs() }
        val file = File(cacheDir, "neon_dodge_scorecard.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareText = buildString {
            append("I scored ${summary.score} in Neon Dodge! ")
            append("Beat my run using Challenge Code: ${summary.challengeCode}")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, shareText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Neon Dodge Scorecard"))
    }

    private fun renderScoreCardBitmap(
        summary: RunSummary,
        callsign: String,
        skin: NeonSkin
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background gradient
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    Color.parseColor("#060814"),
                    Color.parseColor("#0D1230"),
                    Color.parseColor("#180A2E")
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Subtle cyber grid
        val gridPaint = Paint().apply {
            color = Color.argb(35, 0, 240, 255)
            strokeWidth = 2f
        }
        for (x in 0..width step 90) {
            canvas.drawLine(x.toFloat(), 0f, x.toFloat(), height.toFloat(), gridPaint)
        }
        for (y in 0..height step 90) {
            canvas.drawLine(0f, y.toFloat(), width.toFloat(), y.toFloat(), gridPaint)
        }

        // Neon border frame
        val framePaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = 8f
            color = skin.primaryColor.toArgb()
            isAntiAlias = true
        }
        canvas.drawRoundRect(RectF(42f, 42f, width - 42f, height - 42f), 48f, 48f, framePaint)

        // Title
        val titlePaint = Paint().apply {
            color = Color.parseColor("#00F0FF")
            textSize = 72f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText("NEON DODGE", width / 2f, 175f, titlePaint)

        val subPaint = Paint().apply {
            color = Color.parseColor("#9BA8D6")
            textSize = 34f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }
        canvas.drawText("PILOT // $callsign • SKIN // ${skin.name.uppercase()}", width / 2f, 240f, subPaint)

        // Central glowing skin orb
        val orbCx = width / 2f
        val orbCy = 460f
        val glowPaint = Paint().apply {
            shader = RadialGradient(
                orbCx, orbCy, 200f,
                intArrayOf(skin.glowColor.toArgb(), Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
            isAntiAlias = true
        }
        canvas.drawCircle(orbCx, orbCy, 200f, glowPaint)

        val orbPaint = Paint().apply {
            shader = RadialGradient(
                orbCx, orbCy, 110f,
                intArrayOf(skin.coreColor.toArgb(), skin.primaryColor.toArgb(), skin.secondaryColor.toArgb()),
                null,
                Shader.TileMode.CLAMP
            )
            isAntiAlias = true
        }
        canvas.drawCircle(orbCx, orbCy, 110f, orbPaint)

        // Big score
        val labelPaint = Paint().apply {
            color = Color.parseColor("#FF2A85")
            textSize = 38f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }
        canvas.drawText(
            if (summary.isNewRecord) "NEW RECORD" else "FINAL SCORE",
            width / 2f,
            690f,
            labelPaint
        )

        val scorePaint = Paint().apply {
            color = Color.WHITE
            textSize = 185f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText(summary.score.toString(), width / 2f, 870f, scorePaint)

        // Stats box
        val boxPaint = Paint().apply {
            color = Color.argb(200, 18, 24, 58)
            isAntiAlias = true
        }
        canvas.drawRoundRect(RectF(96f, 940f, width - 96f, 1130f), 28f, 28f, boxPaint)

        val statPaint = Paint().apply {
            color = Color.parseColor("#E2E8FF")
            textSize = 36f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }
        canvas.drawText(
            "DODGED: ${summary.obstaclesDodged}   •   GRAZES: ${summary.nearMisses}   •   COINS: +${summary.coinsEarned}",
            width / 2f,
            1020f,
            statPaint
        )
        statPaint.color = Color.parseColor("#FFD60A")
        canvas.drawText(
            "CHALLENGE CODE: ${summary.challengeCode}",
            width / 2f,
            1085f,
            statPaint
        )

        val footerPaint = Paint().apply {
            color = Color.parseColor("#6470A3")
            textSize = 30f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("Can you survive the laser grid?", width / 2f, 1235f, footerPaint)

        return bitmap
    }
}
