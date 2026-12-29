package com.example.share

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import java.io.File
import java.io.FileOutputStream

enum class SharePlatform(val packageNames: List<String>, val displayNameAr: String) {
    WHATSAPP(listOf("com.whatsapp", "com.whatsapp.w4b"), "واتساب"),
    FACEBOOK(listOf("com.facebook.katana", "com.facebook.lite"), "فيسبوك"),
    TIKTOK(listOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill"), "تيك توك")
}

object ShareHelper {

    fun appPlayLink(referralName: String? = null): String {
        val base = "https://play.google.com/store/apps/details?id=com.aistudio.medtermchallenge.kxrtqp"
        return if (!referralName.isNullOrBlank()) {
            val encoded = java.net.URLEncoder.encode(referralName.trim(), "UTF-8")
            "$base?ref=$encoded"
        } else {
            base
        }
    }

    fun buildChallengeMessage(score: Int, rankTitle: String, playerName: String? = null): String {
        val link = appPlayLink(playerName)
        return "أنا جبت $score نقطة في تحدي المصطلحات الطبية، ولقبي $rankTitle 🩺، تقدر تجيب أكتر مني؟ العب هنا: $link وتحداني!"
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun shareText(
        context: Context,
        message: String,
        platform: SharePlatform? = null
    ) {
        if (platform != null) {
            for (pkg in platform.packageNames) {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    setPackage(pkg)
                    putExtra(Intent.EXTRA_TEXT, message)
                }
                try {
                    context.startActivity(intent)
                    return
                } catch (_: Exception) {
                    // Try next package or chooser
                }
            }
        }
        val chooserIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        context.startActivity(Intent.createChooser(chooserIntent, "مشاركة عبر"))
    }

    fun openPlayStoreForRating(context: Context) {
        val packageName = context.packageName
        val marketIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://details?id=$packageName")
        )
        try {
            context.startActivity(marketIntent)
        } catch (_: Exception) {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
            )
            try {
                context.startActivity(webIntent)
            } catch (_: Exception) {
                // Ignore if no browser available
            }
        }
    }

    fun openSocialPlatform(context: Context, platform: SharePlatform) {
        val url = when (platform) {
            SharePlatform.TIKTOK -> "https://www.tiktok.com/"
            SharePlatform.FACEBOOK -> "https://www.facebook.com/"
            SharePlatform.WHATSAPP -> "https://whatsapp.com/"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            shareText(context, "تابع تحدي المصطلحات الطبية - عربي / إنجليزي! ${appPlayLink()}", platform)
        }
    }

    data class SavedShareCardResult(
        val shareUri: Uri,
        val savedToGallery: Boolean
    )

    fun renderAndSaveShareCardPng(
        context: Context,
        playerName: String,
        specialty: String,
        score: Int,
        rankTitle: String,
        correctCount: Int
    ): SavedShareCardResult? {
        return try {
            val width = 1080
            val height = 1350
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val cairoTypeface = ResourcesCompat.getFont(context, R.font.cairo) ?: Typeface.DEFAULT_BOLD

            // Background Gradient
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, width.toFloat(), height.toFloat(),
                    intArrayOf(
                        Color.parseColor("#064B54"),
                        Color.parseColor("#0B6E7A"),
                        Color.parseColor("#0D9468")
                    ),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

            // Subtle Decorative ECG Wave
            val ecgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(42, 255, 255, 255)
                style = Paint.Style.STROKE
                strokeWidth = 6f
                strokeCap = Paint.Cap.ROUND
            }
            val ecgPath = Path().apply {
                moveTo(0f, 240f)
                lineTo(240f, 240f)
                lineTo(290f, 170f)
                lineTo(340f, 310f)
                lineTo(400f, 110f)
                lineTo(455f, 280f)
                lineTo(500f, 240f)
                lineTo(1080f, 240f)
            }
            canvas.drawPath(ecgPath, ecgPaint)

            // White Main Card Container
            val cardRect = RectF(72f, 96f, width - 72f, height - 96f)
            val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F8FCFD")
            }
            canvas.drawRoundRect(cardRect, 48f, 48f, cardPaint)

            // Top Teal Ribbon inside card
            val headerRect = RectF(72f, 96f, width - 72f, 250f)
            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#D4F3F6")
            }
            canvas.drawRoundRect(headerRect, 48f, 48f, headerPaint)
            canvas.drawRect(72f, 200f, width - 72f, 250f, headerPaint)

            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#04343B")
                textSize = 44f
                typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            }
            drawCenteredText(
                canvas,
                "تحدي المصطلحات الطبية - العب أنت كمان",
                width / 2f,
                148f,
                width - 200,
                titlePaint
            )

            // Doctor Avatar Image
            val avatarSize = 270
            val avatarCenterX = width / 2f
            val avatarCenterY = 420f
            val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0B6E7A")
            }
            canvas.drawCircle(avatarCenterX, avatarCenterY, avatarSize / 2f + 10f, ringPaint)

            val rawAvatar = BitmapFactory.decodeResource(context.resources, R.drawable.img_doctor_avatar)
            if (rawAvatar != null) {
                val scaled = Bitmap.createScaledBitmap(rawAvatar, avatarSize, avatarSize, true)
                val clipPath = Path().apply {
                    addCircle(avatarCenterX, avatarCenterY, avatarSize / 2f, Path.Direction.CW)
                }
                canvas.save()
                canvas.clipPath(clipPath)
                canvas.drawBitmap(
                    scaled,
                    avatarCenterX - avatarSize / 2f,
                    avatarCenterY - avatarSize / 2f,
                    null
                )
                canvas.restore()
            }

            // Player Name & Specialty
            val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F242C")
                textSize = 54f
                typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            }
            drawCenteredText(canvas, playerName, width / 2f, 590f, width - 200, namePaint)

            val specPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#4F6770")
                textSize = 34f
                typeface = Typeface.create(cairoTypeface, Typeface.NORMAL)
            }
            drawCenteredText(canvas, "التخصص: $specialty", width / 2f, 665f, width - 200, specPaint)

            // Rank Pill
            val pillRect = RectF(220f, 735f, width - 220f, 835f)
            val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0B6E7A")
            }
            canvas.drawRoundRect(pillRect, 50f, 50f, pillPaint)

            val rankPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 44f
                typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            }
            drawCenteredText(canvas, "اللقب: $rankTitle 🩺", width / 2f, 756f, 580, rankPaint)

            // Two Metric Boxes: Score & Correct Answers
            val boxLeft1 = RectF(130f, 885f, width / 2f - 20f, 1085f)
            val boxRight2 = RectF(width / 2f + 20f, 885f, width - 130f, 1085f)
            val metricBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E7F0F4")
            }
            canvas.drawRoundRect(boxLeft1, 32f, 32f, metricBg)
            canvas.drawRoundRect(boxRight2, 32f, 32f, metricBg)

            val metricLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#4F6770")
                textSize = 30f
                typeface = Typeface.create(cairoTypeface, Typeface.NORMAL)
            }
            val metricValuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0B6E7A")
                textSize = 54f
                typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            }

            drawCenteredText(canvas, "مجموع النقاط", boxLeft1.centerX(), 925f, 350, metricLabelPaint)
            drawCenteredText(canvas, "$score", boxLeft1.centerX(), 985f, 350, metricValuePaint)

            drawCenteredText(canvas, "إجابات صحيحة", boxRight2.centerX(), 925f, 350, metricLabelPaint)
            drawCenteredText(canvas, "$correctCount مصطلح", boxRight2.centerX(), 985f, 350, metricValuePaint)

            // Footer CTA inside Card
            val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0D9468")
                textSize = 34f
                typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            }
            drawCenteredText(
                canvas,
                "تحدي المصطلحات الطبية – عربي / إنجليزي",
                width / 2f,
                1140f,
                width - 200,
                footerPaint
            )

            // Save to cache for FileProvider sharing
            val cacheDir = File(context.cacheDir, "share_cards").apply { mkdirs() }
            val cacheFile = File(cacheDir, "med_challenge_result_${System.currentTimeMillis()}.png")
            FileOutputStream(cacheFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val shareUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                cacheFile
            )

            // Also save to Gallery via MediaStore (zero permissions on API 29+)
            val savedToGallery = savePngToGallery(context, bitmap)
            SavedShareCardResult(shareUri = shareUri, savedToGallery = savedToGallery)
        } catch (_: Throwable) {
            null
        }
    }

    fun shareImageToPlatform(
        context: Context,
        imageUri: Uri,
        caption: String,
        platform: SharePlatform? = null
    ) {
        if (platform != null) {
            for (pkg in platform.packageNames) {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    setPackage(pkg)
                    putExtra(Intent.EXTRA_STREAM, imageUri)
                    putExtra(Intent.EXTRA_TEXT, caption)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                try {
                    context.startActivity(intent)
                    return
                } catch (_: Exception) {
                    // Fallback to chooser
                }
            }
        }
        val fallback = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, imageUri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(fallback, "مشاركة بطاقة النتيجة"))
    }

    private fun savePngToGallery(context: Context, bitmap: Bitmap): Boolean {
        val fileName = "MedTermChallenge_${System.currentTimeMillis()}.png"
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/MedTermChallenge"
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return false
            try {
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                true
            } catch (_: Throwable) {
                false
            }
        } else {
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: return false
            val file = File(dir, fileName)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            true
        }
    }

    private fun drawCenteredText(
        canvas: Canvas,
        text: String,
        centerX: Float,
        topY: Float,
        maxWidth: Int,
        paint: TextPaint
    ) {
        val layout = StaticLayout.Builder
            .obtain(text, 0, text.length, paint, maxWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(centerX - maxWidth / 2f, topY)
        layout.draw(canvas)
        canvas.restore()
    }
}
