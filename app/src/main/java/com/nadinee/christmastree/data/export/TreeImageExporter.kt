package com.nadinee.christmastree.data.export

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.nadinee.christmastree.domain.generator.TreeGeometryGenerator
import com.nadinee.christmastree.domain.model.OrnamentType
import com.nadinee.christmastree.domain.model.TreeConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

class TreeImageExporter(private val context: Context) {

    suspend fun createShareUri(config: TreeConfig): Uri? = withContext(Dispatchers.IO) {
        val bitmap = renderExportBitmap(config)
        val shareDir = File(context.cacheDir, "shared_trees").apply { mkdirs() }
        val file = File(shareDir, "christmas_tree_${config.seed}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    suspend fun saveToGallery(config: TreeConfig): Boolean = withContext(Dispatchers.IO) {
        val bitmap = renderExportBitmap(config)
        val filename = "ChristmasStudio_${config.seed}_${System.currentTimeMillis()}.png"
        val resolver = context.contentResolver

        val saved = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/ChristmasStudio")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return@runCatching false
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                true
            } else {
                @Suppress("DEPRECATION")
                val dir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                    "ChristmasStudio"
                ).apply { mkdirs() }
                val outFile = File(dir, filename)
                FileOutputStream(outFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                true
            }
        }.getOrDefault(false)

        bitmap.recycle()
        saved
    }

    private fun renderExportBitmap(config: TreeConfig): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Deep evergreen radial backdrop
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        bgPaint.setShader(
            RadialGradient(
                width / 2f,
                height * 0.42f,
                height * 0.7f,
                intArrayOf(0xFF173F35.toInt(), 0xFF102F29.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Subtle gold border frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0x59D8B978
            strokeWidth = 4f
        }
        canvas.drawRect(36f, 36f, width - 36f, height - 36f, framePaint)

        // Generate tree geometry on a crisp 540x620 logical stage scaled 2x
        val lw = 540f
        val lh = 610f
        val geometry = TreeGeometryGenerator.generate(config, lw, lh, compact = false)

        canvas.save()
        canvas.translate(0f, 32f)
        canvas.scale(2f, 2f)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }

        // Background stars
        geometry.backgroundStars.forEach { star ->
            fillPaint.color = 0x73FFF8EC
            canvas.drawCircle(star.x, star.y, star.radius, fillPaint)
        }

        // Ground shadow
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        shadowPaint.setShader(
            RadialGradient(
                geometry.shadow.cx,
                geometry.shadow.cy,
                geometry.shadow.rx,
                intArrayOf(0x94061411.toInt(), 0x00061411),
                null,
                Shader.TileMode.CLAMP
            )
        )
        canvas.drawOval(
            RectF(
                geometry.shadow.cx - geometry.shadow.rx,
                geometry.shadow.cy - geometry.shadow.ry,
                geometry.shadow.cx + geometry.shadow.rx,
                geometry.shadow.cy + geometry.shadow.ry
            ),
            shadowPaint
        )

        // Trunk
        fillPaint.color = geometry.trunk.colorArgb.toInt()
        canvas.drawRoundRect(
            RectF(
                geometry.trunk.left,
                geometry.trunk.top,
                geometry.trunk.left + geometry.trunk.width,
                geometry.trunk.top + geometry.trunk.height
            ),
            4f,
            4f,
            fillPaint
        )

        // Tiers
        geometry.tiers.forEach { tier ->
            if (tier.isNordic) {
                strokePaint.color = geometry.trunk.colorArgb.toInt()
                strokePaint.strokeWidth = tier.trunkBranchWidth
                val midLeft = (geometry.centerX + tier.leftX) / 2f
                val midRight = (geometry.centerX + tier.rightX) / 2f
                val branchPath = Path().apply {
                    moveTo(geometry.centerX, tier.yBase)
                    quadTo(midLeft, tier.yBase + 4f, tier.leftX, tier.yBase - 4f)
                    moveTo(geometry.centerX, tier.yBase)
                    quadTo(midRight, tier.yBase + 4f, tier.rightX, tier.yBase - 4f)
                }
                canvas.drawPath(branchPath, strokePaint)

                tier.nordicClusters.forEach { c ->
                    fillPaint.color = c.colorArgb.toInt()
                    val path = Path().apply {
                        moveTo(c.cx, c.baseY - c.height)
                        lineTo(c.cx - c.halfWidth, c.baseY)
                        lineTo(c.cx + c.halfWidth, c.baseY)
                        close()
                    }
                    canvas.drawPath(path, fillPaint)
                }
            } else {
                fillPaint.color = tier.boughColorArgb.toInt()
                val tierW = (tier.rightX - tier.leftX) / 2f
                val boughPath = Path().apply {
                    moveTo(geometry.centerX, tier.tipY)
                    quadTo(
                        geometry.centerX - tierW * 0.52f,
                        tier.boughCurveY,
                        tier.leftX,
                        tier.yBase + tier.tipLift
                    )
                    quadTo(
                        geometry.centerX,
                        tier.boughBottomControlY,
                        tier.rightX,
                        tier.yBase + tier.tipLift
                    )
                    quadTo(
                        geometry.centerX + tierW * 0.52f,
                        tier.boughCurveY,
                        geometry.centerX,
                        tier.tipY
                    )
                    close()
                }
                canvas.drawPath(boughPath, fillPaint)

                tier.sprigs.forEach { sprig ->
                    strokePaint.strokeWidth = 1.8f
                    val count = sprig.needleLengths.size
                    for (n in 0 until count) {
                        val nt = n.toFloat() / max(1, count - 1)
                        val nx = sprig.base.x + (sprig.tip.x - sprig.base.x) * nt
                        val ny = sprig.base.y + (sprig.tip.y - sprig.base.y) * nt
                        val nLen = sprig.needleLengths[n]
                        strokePaint.color = sprig.colorsArgb[n].toInt()
                        canvas.drawLine(
                            nx,
                            ny,
                            nx - nLen * 0.75f + sprig.direction * 2f,
                            ny + nLen * 0.65f,
                            strokePaint
                        )
                        canvas.drawLine(
                            nx,
                            ny,
                            nx + nLen * 0.75f + sprig.direction * 2f,
                            ny + nLen * 0.65f,
                            strokePaint
                        )
                    }
                }
            }

            tier.fantasyGarland?.let { g ->
                strokePaint.color = 0xB8D8B978.toInt()
                strokePaint.strokeWidth = g.strokeWidth
                val path = Path().apply {
                    moveTo(g.start.x, g.start.y)
                    quadTo(g.control.x, g.control.y, g.end.x, g.end.y)
                }
                canvas.drawPath(path, strokePaint)
            }

            tier.snowTufts.forEach { tuft ->
                val alphaInt = (tuft.alpha * 255).toInt().coerceIn(0, 255)
                strokePaint.color = (alphaInt shl 24) or 0x00FFF8EC
                strokePaint.strokeWidth = tuft.strokeWidth
                val path = Path().apply {
                    moveTo(tuft.start.x, tuft.start.y)
                    quadTo(tuft.control.x, tuft.control.y, tuft.end.x, tuft.end.y)
                }
                canvas.drawPath(path, strokePaint)
            }
        }

        // Ornaments
        geometry.ornaments.forEach { orn ->
            drawExportOrnament(canvas, orn.type, orn.x, orn.y, orn.radius, orn.colorArgb.toInt())
        }

        // Fairy lights
        if (config.lightsEnabled) {
            geometry.lights.forEach { light ->
                val baseRgb = light.colorArgb.toInt() and 0x00FFFFFF
                val glowAlpha = (0.42f * config.lightBrightness * 255).toInt().coerceIn(0, 255)
                fillPaint.color = (glowAlpha shl 24) or baseRgb
                canvas.drawCircle(light.x, light.y, 6.8f, fillPaint)

                val coreAlpha = (config.lightBrightness * 255).toInt().coerceIn(0, 255)
                fillPaint.color = (coreAlpha shl 24) or baseRgb
                canvas.drawCircle(light.x, light.y, 2.4f, fillPaint)
            }
        }

        // Top Star glow & star
        val star = geometry.topStar
        val starGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        starGlowPaint.setShader(
            RadialGradient(
                star.cx,
                star.cy,
                star.outerRadius * 2.5f,
                intArrayOf(0x70FFDF9D, 0x00FFDF9D),
                null,
                Shader.TileMode.CLAMP
            )
        )
        canvas.drawCircle(star.cx, star.cy, star.outerRadius * 2.5f, starGlowPaint)
        drawExportStar(canvas, star.cx, star.cy, star.outerRadius, star.outerRadius * 0.42f, star.colorArgb.toInt())
        drawExportStar(canvas, star.cx, star.cy, star.outerRadius * 0.56f, star.outerRadius * 0.24f, 0xFFFFFFFF.toInt())

        // Snowfall
        if (config.snowfallEnabled) {
            geometry.initialSnowflakes.forEach { flake ->
                val a = (flake.alpha * 255).toInt().coerceIn(0, 255)
                fillPaint.color = (a shl 24) or 0x00FFFFFF
                canvas.drawCircle(flake.x, flake.y, flake.radius, fillPaint)
            }
        }

        canvas.restore()

        // Editorial caption at bottom
        val captionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD8B978.toInt()
            textSize = 26f
            textAlign = Paint.Align.CENTER
        }
        captionPaint.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD))
        canvas.drawText(
            "${config.style.displayName}  ·  ${config.palette.displayName}  ·  #${config.seed}",
            width / 2f,
            height - 76f,
            captionPaint
        )

        return bitmap
    }

    private fun drawExportStar(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        outerR: Float,
        innerR: Float,
        color: Int
    ) {
        val path = Path()
        var rot = (PI / 2.0 * 3.0).toFloat()
        val step = (PI / 5.0).toFloat()
        path.moveTo(cx, cy - outerR)
        for (i in 0 until 5) {
            path.lineTo(cx + cos(rot) * outerR, cy + sin(rot) * outerR)
            rot += step
            path.lineTo(cx + cos(rot) * innerR, cy + sin(rot) * innerR)
            rot += step
        }
        path.close()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            this.color = color
        }
        canvas.drawPath(path, paint)
    }

    private fun drawExportOrnament(
        canvas: Canvas,
        type: OrnamentType,
        x: Float,
        y: Float,
        r: Float,
        color: Int
    ) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
        canvas.save()
        canvas.translate(x, y)
        when (type) {
            OrnamentType.BALLS -> {
                fill.shader = RadialGradient(
                    -r * 0.3f,
                    -r * 0.3f,
                    r,
                    intArrayOf(0xFFFFFFFF.toInt(), color, 0xFF102F29.toInt()),
                    floatArrayOf(0f, 0.3f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(0f, 0f, r, fill)
                fill.shader = null
                fill.color = 0xFFD8B978.toInt()
                canvas.drawRect(-r * 0.28f, -r - 2.2f, r * 0.28f, -r + 0.3f, fill)
            }
            OrnamentType.STARS -> {
                drawExportStar(canvas, 0f, 0f, r * 1.25f, r * 0.5f, 0xFFD8B978.toInt())
                drawExportStar(canvas, 0f, 0f, r * 0.65f, r * 0.28f, 0xFFFFF8EC.toInt())
            }
            OrnamentType.BELLS -> {
                val p = Path().apply {
                    moveTo(-r * 0.78f, r * 0.58f)
                    quadTo(-r * 0.62f, -r * 0.85f, 0f, -r * 0.92f)
                    quadTo(r * 0.62f, -r * 0.85f, r * 0.78f, r * 0.58f)
                    close()
                }
                fill.color = 0xFFD8B978.toInt()
                canvas.drawPath(p, fill)
                fill.color = 0xFF99443A.toInt()
                canvas.drawCircle(0f, r * 0.72f, r * 0.24f, fill)
            }
            OrnamentType.SNOWFLAKES -> {
                stroke.color = 0xFFFFFFFF.toInt()
                stroke.strokeWidth = max(1.1f, r * 0.22f)
                for (a in 0 until 3) {
                    canvas.save()
                    canvas.rotate(60f * a)
                    canvas.drawLine(-r * 1.05f, 0f, r * 1.05f, 0f, stroke)
                    canvas.drawLine(-r * 0.65f, -r * 0.28f, -r * 0.45f, 0f, stroke)
                    canvas.drawLine(-r * 0.65f, r * 0.28f, -r * 0.45f, 0f, stroke)
                    canvas.drawLine(r * 0.65f, -r * 0.28f, r * 0.45f, 0f, stroke)
                    canvas.drawLine(r * 0.65f, r * 0.28f, r * 0.45f, 0f, stroke)
                    canvas.restore()
                }
            }
            OrnamentType.CANDIES -> {
                stroke.color = 0xFFFFFFFF.toInt()
                stroke.strokeWidth = max(2.2f, r * 0.46f)
                val p = Path().apply {
                    arcTo(RectF(-r * 0.46f, -r * 0.76f, r * 0.46f, r * 0.16f), 180f, 180f)
                    lineTo(r * 0.46f, r * 0.85f)
                }
                canvas.drawPath(p, stroke)
                stroke.color = 0xFF99443A.toInt()
                stroke.pathEffect = DashPathEffect(floatArrayOf(2.5f, 2.5f), 0f)
                canvas.drawPath(p, stroke)
            }
            OrnamentType.GIFTS -> {
                val s = r * 1.55f
                fill.color = color
                canvas.drawRect(-s / 2f, -s / 2f, s / 2f, s / 2f, fill)
                fill.color = 0xFFD8B978.toInt()
                canvas.drawRect(-1.3f, -s / 2f, 1.3f, s / 2f, fill)
                canvas.drawRect(-s / 2f, -1.3f, s / 2f, 1.3f, fill)
            }
        }
        canvas.restore()
    }
}
