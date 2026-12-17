package com.nadinee.christmastree.domain.generator

import com.nadinee.christmastree.domain.model.OrnamentDistribution
import com.nadinee.christmastree.domain.model.OrnamentType
import com.nadinee.christmastree.domain.model.TreeConfig
import com.nadinee.christmastree.domain.model.TreeStyle
import com.nadinee.christmastree.domain.model.TreeSymmetry
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sign

data class Point2D(val x: Float, val y: Float)

data class GroundShadow(
    val cx: Float,
    val cy: Float,
    val rx: Float,
    val ry: Float
)

data class TrunkGeometry(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
    val colorArgb: Long
)

data class NeedleSprig(
    val base: Point2D,
    val tip: Point2D,
    val direction: Float,
    val needleLengths: List<Float>,
    val colorsArgb: List<Long>
)

data class NordicCluster(
    val cx: Float,
    val baseY: Float,
    val halfWidth: Float,
    val height: Float,
    val colorArgb: Long
)

data class SnowTuft(
    val start: Point2D,
    val control: Point2D,
    val end: Point2D,
    val strokeWidth: Float,
    val alpha: Float
)

data class TreeTierGeometry(
    val tierIndex: Int,
    val normalizedHeight: Float,
    val yBase: Float,
    val tipY: Float,
    val leftX: Float,
    val rightX: Float,
    val boughCurveY: Float,
    val boughBottomControlY: Float,
    val tipLift: Float,
    val boughColorArgb: Long,
    val isNordic: Boolean,
    val trunkBranchWidth: Float,
    val nordicClusters: List<NordicCluster>,
    val sprigs: List<NeedleSprig>,
    val fantasyGarland: SnowTuft?,
    val snowTufts: List<SnowTuft>
)

data class OrnamentPlacement(
    val x: Float,
    val y: Float,
    val radius: Float,
    val type: OrnamentType,
    val colorArgb: Long
)

data class LightPlacement(
    val x: Float,
    val y: Float,
    val colorArgb: Long,
    val phase: Float,
    val speed: Float
)

data class TopStarPlacement(
    val cx: Float,
    val cy: Float,
    val outerRadius: Float,
    val colorArgb: Long
)

data class StarParticle(
    val x: Float,
    val y: Float,
    val radius: Float,
    val phase: Float
)

data class SnowParticle(
    val x: Float,
    val y: Float,
    val radius: Float,
    val speed: Float,
    val drift: Float,
    val alpha: Float
)

data class GeneratedTreeGeometry(
    val canvasWidth: Float,
    val canvasHeight: Float,
    val centerX: Float,
    val topApexY: Float,
    val canopyBottomY: Float,
    val maxHalfWidth: Float,
    val shadow: GroundShadow,
    val trunk: TrunkGeometry,
    val tiers: List<TreeTierGeometry>,
    val ornaments: List<OrnamentPlacement>,
    val lights: List<LightPlacement>,
    val topStar: TopStarPlacement,
    val backgroundStars: List<StarParticle>,
    val initialSnowflakes: List<SnowParticle>
)

private data class BranchAnchor(
    val x: Float,
    val y: Float,
    val tierNormalized: Float,
    val tierLeftX: Float,
    val tierRightX: Float
)

object TreeGeometryGenerator {

    fun generate(
        rawConfig: TreeConfig,
        width: Float,
        height: Float,
        compact: Boolean = false
    ): GeneratedTreeGeometry {
        val safeW = max(width, if (compact) 120f else 240f)
        val safeH = max(height, if (compact) 110f else 200f)
        val config = rawConfig.sanitized()
        val rng = DeterministicRng(config.seed)
        val pal = config.palette

        val isNordic = config.style == TreeStyle.NORDIC_PINE
        val isSnowy = config.style == TreeStyle.SNOWY_TREE
        val isFantasy = config.style == TreeStyle.FANTASY_TREE

        val baseTiers = config.density.baseTiers
        val tiersCount = if (isNordic) max(5, baseTiers - 3) else baseTiers
        val organicAmt = if (config.symmetry == TreeSymmetry.ORGANIC) 1f else 0.18f

        val cx = safeW / 2f
        val bottomY = safeH * 0.90f
        val treeH = safeH * config.height.scale
        val topY = bottomY - treeH * 0.86f
        val widthCap = if (compact) safeW * 0.36f else min(safeW * 0.37f, 165f)
        val maxHalfW = widthCap * config.width.scale * config.branchLength.multiplier

        val shadow = GroundShadow(
            cx = cx,
            cy = bottomY + 6f,
            rx = maxHalfW * 0.9f,
            ry = if (compact) 7f else 14f
        )

        val trunkW = if (isNordic) {
            max(if (compact) 4.5f else 9f, maxHalfW * 0.085f)
        } else {
            max(if (compact) 6f else 12f, maxHalfW * 0.12f)
        }
        val trunkH = if (isNordic) treeH * 0.22f else treeH * 0.15f
        val trunk = TrunkGeometry(
            left = cx - trunkW / 2f,
            top = bottomY - trunkH,
            width = trunkW,
            height = trunkH,
            colorArgb = pal.trunkArgb
        )

        val canopyBottom = bottomY - treeH * (if (isNordic) 0.14f else 0.11f)
        val canopyH = canopyBottom - topY
        val anchors = mutableListOf<BranchAnchor>()
        val tiers = mutableListOf<TreeTierGeometry>()
        var topApexY = topY

        for (i in 0 until tiersCount) {
            val t = i.toFloat() / max(1, tiersCount - 1)
            val yBase = canopyBottom - t * canopyH
            val taper = if (isNordic) {
                (1f - t * 0.86f).toDouble().pow(1.05).toFloat()
            } else {
                (1f - t * 0.84f).toDouble().pow(0.95).toFloat()
            }
            val tierWidth = maxHalfW * taper * (if (isNordic) 0.90f else 1.0f)
            val tierDrop = (canopyH / tiersCount) * when {
                isNordic -> 1.12f
                isFantasy -> 1.35f
                else -> 1.55f
            }
            val tipY = yBase - tierDrop * (if (isNordic) 1.02f else 1.15f)
            if (i == tiersCount - 1) {
                topApexY = tipY
            }

            val jitterScale = if (compact) 6f else 14f
            val jitterL = (rng.nextFloat() - 0.5f) * jitterScale * organicAmt * (if (isNordic) 0.55f else 1f)
            val jitterR = (rng.nextFloat() - 0.5f) * jitterScale * organicAmt * (if (isNordic) 0.55f else 1f)
            val leftX = (cx - tierWidth + jitterL).coerceAtLeast(8f)
            val rightX = (cx + tierWidth + jitterR).coerceAtMost(safeW - 8f)

            val nordicClusters = mutableListOf<NordicCluster>()
            val sprigs = mutableListOf<NeedleSprig>()

            if (isNordic) {
                val sprigCount = max(4, ((if (compact) 5f else 7f) * (1f - t * 0.42f)).roundToInt())
                for (s in 0 until sprigCount) {
                    val st = (s.toFloat() / max(1, sprigCount - 1)) * 2f - 1f
                    val bx = (cx + st * tierWidth * 0.84f).coerceIn(leftX + 4f, rightX - 4f)
                    val by = yBase - (1f - abs(st)) * (if (compact) 2.5f else 5f) + abs(st) * (if (compact) 2.5f else 4.5f)
                    anchors += BranchAnchor(bx, by, t, leftX, rightX)

                    // Subtle Scandinavian pine-needle wisps along the outer wing tips
                    if (abs(st) >= 0.42f) {
                        val sprigLen = ((if (compact) 6f else 12f) + rng.nextFloat() * 3f) * (1f - t * 0.35f)
                        val dir = sign(st)
                        val needlePairs = if (compact) 3 else 4
                        val lengths = ArrayList<Float>(needlePairs)
                        val colors = ArrayList<Long>(needlePairs)
                        for (n in 0 until needlePairs) {
                            val nt = n.toFloat() / max(1, needlePairs - 1)
                            val nLen = ((if (compact) 3.2f else 6.2f) - nt * 2.4f) * (1f - t * 0.25f)
                            lengths += nLen
                            colors += if (n % 2 == 0) pal.foliageLightArgb else pal.foliageMidArgb
                        }
                        sprigs += NeedleSprig(
                            base = Point2D(bx, by),
                            tip = Point2D(bx + dir * sprigLen * 0.68f, by + sprigLen * 0.32f),
                            direction = dir,
                            needleLengths = lengths,
                            colorsArgb = colors
                        )
                    }
                }
            } else {
                val sprigCount = max(4, ((if (compact) 6f else 9f) * (1f - t * 0.45f)).roundToInt())
                for (s in 0 until sprigCount) {
                    val st = (s.toFloat() / max(1, sprigCount - 1)) * 2f - 1f
                    val bx = (cx + st * tierWidth * 0.86f).coerceIn(leftX + 4f, rightX - 4f)
                    val by = yBase + (1f - abs(st)) * (if (compact) 4f else 7f) + (rng.nextFloat() - 0.5f) * 3f
                    anchors += BranchAnchor(bx, by, t, leftX, rightX)

                    val sprigLen = ((if (compact) 9f else 18f) + rng.nextFloat() * (if (compact) 3f else 6f)) * (1f - t * 0.4f)
                    val dir = if (st == 0f) 0f else sign(st)
                    val tipX = bx + dir * sprigLen * 0.55f
                    val tipY2 = by + sprigLen * 0.45f

                    val needlePairs = if (compact) 4 else 6
                    val lengths = ArrayList<Float>(needlePairs)
                    val colors = ArrayList<Long>(needlePairs)
                    for (n in 0 until needlePairs) {
                        val nt = n.toFloat() / max(1, needlePairs - 1)
                        val nLen = ((if (compact) 4.5f else 9f) - nt * (if (compact) 2f else 4.5f)) * (1f - t * 0.3f)
                        lengths += nLen
                        colors += if (n % 2 == 0) pal.foliageLightArgb else pal.foliageMidArgb
                    }
                    sprigs += NeedleSprig(
                        base = Point2D(bx, by),
                        tip = Point2D(tipX, tipY2),
                        direction = dir,
                        needleLengths = lengths,
                        colorsArgb = colors
                    )
                }
            }

            val fantasyGarland = if (isFantasy && i < tiersCount - 1) {
                SnowTuft(
                    start = Point2D(leftX * 0.92f + cx * 0.08f, yBase - 2f),
                    control = Point2D(cx, yBase + (if (compact) 9f else 16f)),
                    end = Point2D(rightX * 0.92f + cx * 0.08f, yBase - 2f),
                    strokeWidth = if (compact) 1.1f else 1.6f,
                    alpha = 0.72f
                )
            } else {
                null
            }

            val snowTufts = mutableListOf<SnowTuft>()
            if (isSnowy || config.snowOnBranches) {
                val tuftCount = if (isSnowy) 6 else 4
                for (k in 0 until tuftCount) {
                    val kt = (k.toFloat() / max(1, tuftCount - 1)) * 2f - 1f
                    if (abs(kt) < 0.15f && !isSnowy) continue
                    val sx = cx + kt * tierWidth * 0.78f + (rng.nextFloat() - 0.5f) * 6f
                    val sy = yBase + (1f - abs(kt)) * 3f
                    val sw = (if (isSnowy) (if (compact) 7f else 14f) else (if (compact) 5f else 9f)) * (1f - t * 0.35f)
                    snowTufts += SnowTuft(
                        start = Point2D(sx - sw, sy + 2f),
                        control = Point2D(sx, sy - (if (isSnowy) 3f else 1.8f)),
                        end = Point2D(sx + sw, sy + 2f),
                        strokeWidth = if (isSnowy) (if (compact) 2.2f else 3.5f) else (if (compact) 1.4f else 2.2f),
                        alpha = if (isSnowy) 0.88f else 0.52f
                    )
                }
            }

            val curveY = when {
                isNordic -> yBase - tierDrop * 0.28f
                isFantasy -> yBase - tierDrop * 0.35f
                else -> yBase - tierDrop * 0.12f
            }
            val tipLift = when {
                isNordic -> if (compact) 2.5f else 5f
                isFantasy -> if (compact) -4f else -8f
                else -> if (compact) 4f else 8f
            }
            val bottomCtrlY = when {
                isNordic -> yBase - (if (compact) 3.5f else 7f)
                isFantasy -> yBase + 2f
                else -> yBase + (if (compact) 9f else 16f)
            }

            tiers += TreeTierGeometry(
                tierIndex = i,
                normalizedHeight = t,
                yBase = yBase,
                tipY = tipY,
                leftX = leftX,
                rightX = rightX,
                boughCurveY = curveY,
                boughBottomControlY = bottomCtrlY,
                tipLift = tipLift,
                boughColorArgb = if (isNordic) {
                    if (i % 2 == 0) pal.foliageMidArgb else pal.foliageLightArgb
                } else {
                    if (i % 2 == 0) pal.foliageDarkArgb else pal.foliageMidArgb
                },
                isNordic = isNordic,
                trunkBranchWidth = max(if (compact) 1.5f else 2f, (if (compact) 2.5f else 4f) * (1f - t * 0.6f)),
                nordicClusters = nordicClusters,
                sprigs = sprigs,
                fantasyGarland = fantasyGarland,
                snowTufts = snowTufts
            )
        }

        // Ornaments placed strictly along branch anchors within each tier's horizontal span
        val availableTypes = config.ornamentTypes.toList()
        val desiredOrnaments = min(config.ornamentQty, anchors.size * 2)
        val ornaments = ArrayList<OrnamentPlacement>(desiredOrnaments)
        if (anchors.isNotEmpty() && desiredOrnaments > 0) {
            for (i in 0 until desiredOrnaments) {
                val anchor = selectWeightedAnchor(anchors, config.ornamentDistribution, rng)
                val ox = (anchor.x + (rng.nextFloat() - 0.5f) * (if (compact) 6f else 12f))
                    .coerceIn(anchor.tierLeftX + 4f, anchor.tierRightX - 4f)
                val oy = (anchor.y + (rng.nextFloat() - 0.5f) * (if (compact) 4f else 7f))
                    .coerceIn(topApexY, canopyBottom + 6f)
                val type = availableTypes[rng.nextInt(availableTypes.size)]
                val color = pal.ornamentArgbs[rng.nextInt(pal.ornamentArgbs.size)]
                val baseR = if (compact) 2.6f + rng.nextFloat() * 1.3f else 4.8f + rng.nextFloat() * 2.4f
                val r = baseR * config.ornamentSize * (1f - anchor.tierNormalized * 0.24f)
                ornaments += OrnamentPlacement(
                    x = ox,
                    y = oy,
                    radius = r,
                    type = type,
                    colorArgb = color
                )
            }
        }

        // Fairy lights distributed along branches
        val lights = mutableListOf<LightPlacement>()
        if (config.lightsEnabled && anchors.isNotEmpty()) {
            val lightColors = config.lightPalette.argbs
            for (i in 0 until config.lightDensity) {
                val anchor = anchors[rng.nextInt(anchors.size)]
                val lx = (anchor.x + (rng.nextFloat() - 0.5f) * (if (compact) 8f else 16f))
                    .coerceIn(anchor.tierLeftX + 2f, anchor.tierRightX - 2f)
                val ly = (anchor.y + (rng.nextFloat() - 0.5f) * (if (compact) 5f else 9f))
                    .coerceIn(topApexY, canopyBottom + 6f)
                lights += LightPlacement(
                    x = lx,
                    y = ly,
                    colorArgb = lightColors[rng.nextInt(lightColors.size)],
                    phase = rng.nextFloat() * (2f * PI.toFloat()),
                    speed = 1.5f + rng.nextFloat() * 2.2f
                )
            }
        }

        // Crown star centered at exact apex
        val starR = if (compact) (if (isFantasy) 10f else 8.5f) else (if (isFantasy) 20f else 17f)
        val topStar = TopStarPlacement(
            cx = cx,
            cy = topApexY - 3f,
            outerRadius = starR,
            colorArgb = pal.starArgb
        )

        // Particles
        val particleRng = DeterministicRng(config.seed + 99)
        val bgStars = List(24) {
            StarParticle(
                x = particleRng.nextFloat() * safeW,
                y = particleRng.nextFloat() * safeH * 0.72f,
                radius = 0.7f + particleRng.nextFloat() * 1.1f,
                phase = particleRng.nextFloat() * (2f * PI.toFloat())
            )
        }
        val initialSnowflakes = List(config.snowIntensity.particleCount) {
            SnowParticle(
                x = particleRng.nextFloat() * safeW,
                y = particleRng.nextFloat() * safeH,
                radius = 1.2f + particleRng.nextFloat() * 2.4f,
                speed = 0.35f + particleRng.nextFloat() * 0.85f,
                drift = (particleRng.nextFloat() - 0.5f) * 0.4f,
                alpha = 0.35f + particleRng.nextFloat() * 0.55f
            )
        }

        return GeneratedTreeGeometry(
            canvasWidth = safeW,
            canvasHeight = safeH,
            centerX = cx,
            topApexY = topApexY,
            canopyBottomY = canopyBottom,
            maxHalfWidth = maxHalfW,
            shadow = shadow,
            trunk = trunk,
            tiers = tiers,
            ornaments = ornaments,
            lights = lights,
            topStar = topStar,
            backgroundStars = bgStars,
            initialSnowflakes = initialSnowflakes
        )
    }

    private fun selectWeightedAnchor(
        anchors: List<BranchAnchor>,
        distribution: OrnamentDistribution,
        rng: DeterministicRng
    ): BranchAnchor {
        if (distribution == OrnamentDistribution.BALANCED || anchors.size <= 1) {
            return anchors[rng.nextInt(anchors.size)]
        }
        var best = anchors[rng.nextInt(anchors.size)]
        for (attempt in 0 until 2) {
            val candidate = anchors[rng.nextInt(anchors.size)]
            val preferCandidate = when (distribution) {
                OrnamentDistribution.TOP_HEAVY -> candidate.tierNormalized > best.tierNormalized
                OrnamentDistribution.BOTTOM_HEAVY -> candidate.tierNormalized < best.tierNormalized
                OrnamentDistribution.BALANCED -> false
            }
            if (preferCandidate) {
                best = candidate
            }
        }
        return best
    }
}
