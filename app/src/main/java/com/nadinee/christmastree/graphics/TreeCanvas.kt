package com.nadinee.christmastree.graphics

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.nadinee.christmastree.domain.generator.GeneratedTreeGeometry
import com.nadinee.christmastree.domain.generator.TreeGeometryGenerator
import com.nadinee.christmastree.domain.model.OrnamentType
import com.nadinee.christmastree.domain.model.StudioSettings
import com.nadinee.christmastree.domain.model.TreeConfig
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private class MutableSnowflake(
    var x: Float,
    var y: Float,
    val radius: Float,
    val speed: Float,
    val drift: Float,
    val alpha: Float
)

@Composable
fun ProceduralTreeCanvas(
    config: TreeConfig,
    settings: StudioSettings,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onTap: (() -> Unit)? = null
) {
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var animTime by remember { mutableFloatStateOf(0f) }

    // Smooth entrance pulse when seed changes
    var scaleTarget by remember(config.seed) { mutableFloatStateOf(0.95f) }
    LaunchedEffect(config.seed) {
        scaleTarget = 1f
    }
    val treeScale by animateFloatAsState(
        targetValue = scaleTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "treeGenerateScale"
    )

    // Generate static geometry ONLY when config, size, or compact mode changes
    val geometry: GeneratedTreeGeometry? = remember(config, canvasSize, compact) {
        if (canvasSize.width <= 0 || canvasSize.height <= 0) {
            null
        } else {
            TreeGeometryGenerator.generate(
                rawConfig = config,
                width = canvasSize.width.toFloat(),
                height = canvasSize.height.toFloat(),
                compact = compact
            )
        }
    }

    val snowflakes = remember(geometry) {
        geometry?.initialSnowflakes?.map {
            MutableSnowflake(it.x, it.y, it.radius, it.speed, it.drift, it.alpha)
        } ?: emptyList()
    }

    // Drive smooth 60fps animation state without recomposing parent hierarchy
    LaunchedEffect(settings.reduceMotion, compact, geometry) {
        if (settings.reduceMotion || compact || geometry == null) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                val dt = if (lastNanos == 0L) 0.016f else ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = frameNanos
                animTime += dt * 1.8f

                if (config.snowfallEnabled && settings.backgroundSnowfall) {
                    val w = geometry.canvasWidth
                    val h = geometry.canvasHeight
                    val stepFactor = dt * 60f
                    snowflakes.forEach { f ->
                        f.y += f.speed * stepFactor
                        f.x += (f.drift + sin(animTime + f.y * 0.02f) * 0.2f) * stepFactor
                        if (f.y > h) {
                            f.y = -4f
                            f.x = (f.x + w) % w
                        }
                        if (f.x > w) f.x = 0f
                        if (f.x < 0f) f.x = w
                    }
                }
            }
        }
    }

    val interactiveModifier = if (onTap != null) {
        modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onTap
        )
    } else {
        modifier
    }

    Canvas(
        modifier = interactiveModifier
            .fillMaxSize()
            .onSizeChanged { canvasSize = it }
    ) {
        val geom = geometry ?: return@Canvas
        val t = animTime
        val reduceMotion = settings.reduceMotion
        val allowTwinkle = config.lightsTwinkle && settings.twinklingLights && !reduceMotion
        val allowSnow = !compact && config.snowfallEnabled && settings.backgroundSnowfall

        // 1. Background stars
        if (!compact) {
            geom.backgroundStars.forEach { star ->
                val twinkle = if (reduceMotion) {
                    0.4f
                } else {
                    0.25f + 0.35f * sin(t * 1.4f + star.phase)
                }
                drawCircle(
                    color = Color(0xFFFFF8EC).copy(alpha = twinkle.coerceIn(0.05f, 1f)),
                    radius = star.radius,
                    center = Offset(star.x, star.y)
                )
            }
        }

        // Scale the tree slightly on seed regeneration
        scale(
            scale = if (compact) 1f else treeScale,
            pivot = Offset(geom.centerX, geom.canopyBottomY)
        ) {
            // 2. Ground shadow
            val shadow = geom.shadow
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x94061411),
                        Color(0x00061411)
                    ),
                    center = Offset(shadow.cx, shadow.cy),
                    radius = max(1f, shadow.rx)
                ),
                topLeft = Offset(shadow.cx - shadow.rx, shadow.cy - shadow.ry),
                size = Size(shadow.rx * 2f, shadow.ry * 2f)
            )

            // 3. Trunk
            drawRoundRect(
                color = Color(geom.trunk.colorArgb),
                topLeft = Offset(geom.trunk.left, geom.trunk.top),
                size = Size(geom.trunk.width, geom.trunk.height),
                cornerRadius = CornerRadius(4f, 4f)
            )

            // 4. Tiers, pine-needle sprigs, fantasy garlands, snow tufts
            geom.tiers.forEach { tier ->
                if (tier.isNordic) {
                    val trunkColor = Color(geom.trunk.colorArgb)
                    val branchPath = Path().apply {
                        moveTo(geom.centerX, tier.yBase)
                        quadraticTo(
                            (geom.centerX + tier.leftX) / 2f,
                            tier.yBase + 4f,
                            tier.leftX,
                            tier.yBase - 4f
                        )
                        moveTo(geom.centerX, tier.yBase)
                        quadraticTo(
                            (geom.centerX + tier.rightX) / 2f,
                            tier.yBase + 4f,
                            tier.rightX,
                            tier.yBase - 4f
                        )
                    }
                    drawPath(
                        path = branchPath,
                        color = trunkColor,
                        style = Stroke(width = tier.trunkBranchWidth, cap = StrokeCap.Round)
                    )

                    tier.nordicClusters.forEach { cluster ->
                        val clusterPath = Path().apply {
                            moveTo(cluster.cx, cluster.baseY - cluster.height)
                            lineTo(cluster.cx - cluster.halfWidth, cluster.baseY)
                            lineTo(cluster.cx + cluster.halfWidth, cluster.baseY)
                            close()
                        }
                        drawPath(clusterPath, color = Color(cluster.colorArgb))
                    }
                } else {
                    val tierHalfW = (tier.rightX - tier.leftX) / 2f
                    val boughPath = Path().apply {
                        moveTo(geom.centerX, tier.tipY)
                        quadraticTo(
                            geom.centerX - tierHalfW * 0.52f,
                            tier.boughCurveY,
                            tier.leftX,
                            tier.yBase + tier.tipLift
                        )
                        quadraticTo(
                            geom.centerX,
                            tier.boughBottomControlY,
                            tier.rightX,
                            tier.yBase + tier.tipLift
                        )
                        quadraticTo(
                            geom.centerX + tierHalfW * 0.52f,
                            tier.boughCurveY,
                            geom.centerX,
                            tier.tipY
                        )
                        close()
                    }
                    drawPath(boughPath, color = Color(tier.boughColorArgb))

                    tier.sprigs.forEach { sprig ->
                        val count = sprig.needleLengths.size
                        for (n in 0 until count) {
                            val nt = n.toFloat() / max(1, count - 1)
                            val nx = sprig.base.x + (sprig.tip.x - sprig.base.x) * nt
                            val ny = sprig.base.y + (sprig.tip.y - sprig.base.y) * nt
                            val nLen = sprig.needleLengths[n]
                            val needleColor = Color(sprig.colorsArgb[n])
                            val strokeW = if (compact) 1.2f else 1.8f

                            drawLine(
                                color = needleColor,
                                start = Offset(nx, ny),
                                end = Offset(nx - nLen * 0.75f + sprig.direction * 2f, ny + nLen * 0.65f),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = needleColor,
                                start = Offset(nx, ny),
                                end = Offset(nx + nLen * 0.75f + sprig.direction * 2f, ny + nLen * 0.65f),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                tier.fantasyGarland?.let { g ->
                    val garlandPath = Path().apply {
                        moveTo(g.start.x, g.start.y)
                        quadraticTo(g.control.x, g.control.y, g.end.x, g.end.y)
                    }
                    drawPath(
                        path = garlandPath,
                        color = Color(0xFFD8B978).copy(alpha = g.alpha),
                        style = Stroke(width = g.strokeWidth, cap = StrokeCap.Round)
                    )
                }

                tier.snowTufts.forEach { tuft ->
                    val tuftPath = Path().apply {
                        moveTo(tuft.start.x, tuft.start.y)
                        quadraticTo(tuft.control.x, tuft.control.y, tuft.end.x, tuft.end.y)
                    }
                    drawPath(
                        path = tuftPath,
                        color = Color(0xFFFFF8EC).copy(alpha = tuft.alpha),
                        style = Stroke(width = tuft.strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }

            // 5. Ornaments
            geom.ornaments.forEach { orn ->
                drawCanvasOrnament(
                    type = orn.type,
                    x = orn.x,
                    y = orn.y,
                    r = orn.radius,
                    color = Color(orn.colorArgb)
                )
            }

            // 6. Fairy Lights
            if (config.lightsEnabled) {
                geom.lights.forEach { light ->
                    val twinkle = if (allowTwinkle) {
                        0.45f + 0.55f * (0.5f + 0.5f * sin(t * light.speed + light.phase))
                    } else {
                        0.9f
                    }
                    val alpha = (twinkle * config.lightBrightness).coerceIn(0f, 1f)
                    val lightColor = Color(light.colorArgb)

                    drawCircle(
                        color = lightColor.copy(alpha = alpha * 0.45f),
                        radius = if (compact) 3.8f else 6.8f,
                        center = Offset(light.x, light.y)
                    )
                    drawCircle(
                        color = lightColor.copy(alpha = min(1f, alpha)),
                        radius = if (compact) 1.5f else 2.4f,
                        center = Offset(light.x, light.y)
                    )
                }
            }

            // 7. Crown Star Glow + Multi-layered Star
            val star = geom.topStar
            if (!compact) {
                val starPulse = if (reduceMotion) {
                    0.42f
                } else {
                    0.35f + 0.22f * sin(t * 2.2f)
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFDF9D).copy(alpha = starPulse.coerceIn(0.1f, 0.9f)),
                            Color(0x00FFDF9D)
                        ),
                        center = Offset(star.cx, star.cy),
                        radius = star.outerRadius * 2.5f
                    ),
                    radius = star.outerRadius * 2.5f,
                    center = Offset(star.cx, star.cy)
                )
            }
            drawStarPolygon(
                cx = star.cx,
                cy = star.cy,
                outerR = star.outerRadius,
                innerR = star.outerRadius * 0.42f,
                color = Color(star.colorArgb)
            )
            drawStarPolygon(
                cx = star.cx,
                cy = star.cy,
                outerR = star.outerRadius * 0.56f,
                innerR = star.outerRadius * 0.24f,
                color = Color.White
            )
        }

        // 8. Snowfall Particles
        if (allowSnow) {
            snowflakes.forEach { flake ->
                drawCircle(
                    color = Color.White.copy(alpha = flake.alpha),
                    radius = flake.radius,
                    center = Offset(flake.x, flake.y)
                )
            }
        }
    }
}

private fun DrawScope.drawStarPolygon(
    cx: Float,
    cy: Float,
    outerR: Float,
    innerR: Float,
    color: Color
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
    drawPath(path, color = color)
}

private fun DrawScope.drawCanvasOrnament(
    type: OrnamentType,
    x: Float,
    y: Float,
    r: Float,
    color: Color
) {
    translate(left = x, top = y) {
        when (type) {
            OrnamentType.BALLS -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color.White,
                        0.28f to color,
                        1.0f to Color(0xFF102F29),
                        center = Offset(-r * 0.3f, -r * 0.3f),
                        radius = max(1f, r)
                    ),
                    radius = r,
                    center = Offset.Zero
                )
                drawRect(
                    color = Color(0xFFD8B978),
                    topLeft = Offset(-r * 0.28f, -r - 2.2f),
                    size = Size(r * 0.56f, 2.5f)
                )
            }
            OrnamentType.STARS -> {
                drawStarPolygon(0f, 0f, r * 1.25f, r * 0.5f, Color(0xFFD8B978))
                drawStarPolygon(0f, 0f, r * 0.65f, r * 0.28f, Color(0xFFFFF8EC))
            }
            OrnamentType.BELLS -> {
                val bellPath = Path().apply {
                    moveTo(-r * 0.78f, r * 0.58f)
                    quadraticTo(-r * 0.62f, -r * 0.85f, 0f, -r * 0.92f)
                    quadraticTo(r * 0.62f, -r * 0.85f, r * 0.78f, r * 0.58f)
                    close()
                }
                drawPath(bellPath, color = Color(0xFFD8B978))
                drawPath(bellPath, color = Color(0xFFFFDF9D), style = Stroke(width = 1f))
                drawCircle(
                    color = Color(0xFF99443A),
                    radius = r * 0.24f,
                    center = Offset(0f, r * 0.72f)
                )
            }
            OrnamentType.SNOWFLAKES -> {
                val w = max(1.1f, r * 0.22f)
                for (a in 0 until 3) {
                    rotate(degrees = 60f * a, pivot = Offset.Zero) {
                        drawLine(Color.White, Offset(-r * 1.05f, 0f), Offset(r * 1.05f, 0f), w, StrokeCap.Round)
                        drawLine(Color.White, Offset(-r * 0.65f, -r * 0.28f), Offset(-r * 0.45f, 0f), w, StrokeCap.Round)
                        drawLine(Color.White, Offset(-r * 0.65f, r * 0.28f), Offset(-r * 0.45f, 0f), w, StrokeCap.Round)
                        drawLine(Color.White, Offset(r * 0.65f, -r * 0.28f), Offset(r * 0.45f, 0f), w, StrokeCap.Round)
                        drawLine(Color.White, Offset(r * 0.65f, r * 0.28f), Offset(r * 0.45f, 0f), w, StrokeCap.Round)
                    }
                }
            }
            OrnamentType.CANDIES -> {
                val w = max(2.2f, r * 0.46f)
                val canePath = Path().apply {
                    arcTo(
                        rect = Rect(-r * 0.46f, -r * 0.76f, r * 0.46f, r * 0.16f),
                        startAngleDegrees = 180f,
                        sweepAngleDegrees = 180f,
                        forceMoveTo = false
                    )
                    lineTo(r * 0.46f, r * 0.85f)
                }
                drawPath(canePath, color = Color.White, style = Stroke(width = w, cap = StrokeCap.Round))
                drawPath(
                    path = canePath,
                    color = Color(0xFF99443A),
                    style = Stroke(
                        width = w,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.5f, 2.5f), 0f)
                    )
                )
            }
            OrnamentType.GIFTS -> {
                val s = r * 1.55f
                drawRect(
                    color = color,
                    topLeft = Offset(-s / 2f, -s / 2f),
                    size = Size(s, s)
                )
                drawRect(
                    color = Color(0xFFD8B978),
                    topLeft = Offset(-1.3f, -s / 2f),
                    size = Size(2.6f, s)
                )
                drawRect(
                    color = Color(0xFFD8B978),
                    topLeft = Offset(-s / 2f, -1.3f),
                    size = Size(s, 2.6f)
                )
            }
        }
    }
}
