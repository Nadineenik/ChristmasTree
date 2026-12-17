package com.nadinee.christmastree.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class TreeStyle(val displayName: String, val description: String) {
    CLASSIC_FIR("Classic Fir", "Traditional layered Christmas tree"),
    NORDIC_PINE("Nordic Pine", "Minimal, elegant silhouette"),
    SNOWY_TREE("Snowy Tree", "Snow-covered winter branches"),
    FANTASY_TREE("Fantasy Tree", "Whimsical decorative silhouette")
}

@Serializable
enum class TreeHeight(val displayName: String, val scale: Float) {
    SMALL("Small", 0.66f),
    MEDIUM("Medium", 0.78f),
    LARGE("Large", 0.88f)
}

@Serializable
enum class TreeWidth(val displayName: String, val scale: Float) {
    SLIM("Slim", 0.74f),
    BALANCED("Balanced", 1.0f),
    WIDE("Wide", 1.24f)
}

@Serializable
enum class BranchDensity(val displayName: String, val baseTiers: Int) {
    SPARSE("Sparse", 6),
    MEDIUM("Medium", 10),
    DENSE("Dense", 13)
}

@Serializable
enum class BranchLength(val displayName: String, val multiplier: Float) {
    SHORT("Short", 0.82f),
    MEDIUM("Medium", 1.0f),
    LONG("Long", 1.18f)
}

@Serializable
enum class TreeSymmetry(val displayName: String) {
    REGULAR("Regular"),
    ORGANIC("Organic")
}

@Serializable
enum class TreePalette(
    val displayName: String,
    val description: String,
    val foliageDarkArgb: Long,
    val foliageMidArgb: Long,
    val foliageLightArgb: Long,
    val trunkArgb: Long,
    val ornamentArgbs: List<Long>,
    val starArgb: Long,
    val swatchArgbs: List<Long>
) {
    CLASSIC(
        displayName = "Classic Christmas",
        description = "Red, gold & evergreen",
        foliageDarkArgb = 0xFF0D372DL,
        foliageMidArgb = 0xFF1B4D3EL,
        foliageLightArgb = 0xFF2E6B56L,
        trunkArgb = 0xFF4A2F21L,
        ornamentArgbs = listOf(0xFF99443AL, 0xFFD8B978L, 0xFFFFF8ECL, 0xFFB85C51L),
        starArgb = 0xFFE2C381L,
        swatchArgbs = listOf(0xFF99443AL, 0xFFD8B978L, 0xFF173F35L)
    ),
    NORDIC(
        displayName = "Nordic Winter",
        description = "White, silver & dark green",
        foliageDarkArgb = 0xFF102F29L,
        foliageMidArgb = 0xFF1F473EL,
        foliageLightArgb = 0xFF3B6A5EL,
        trunkArgb = 0xFF3E2E26L,
        ornamentArgbs = listOf(0xFFFFFFFFL, 0xFFC0C8C4L, 0xFFD8B978L, 0xFFA6CFC1L),
        starArgb = 0xFFFFF8ECL,
        swatchArgbs = listOf(0xFFFFFFFFL, 0xFFA6CFC1L, 0xFF102F29L)
    ),
    GOLDEN(
        displayName = "Golden Christmas",
        description = "Champagne gold, cream & warm green",
        foliageDarkArgb = 0xFF14382CL,
        foliageMidArgb = 0xFF245240L,
        foliageLightArgb = 0xFF3E735AL,
        trunkArgb = 0xFF523824L,
        ornamentArgbs = listOf(0xFFD8B978L, 0xFFFFF8ECL, 0xFFE2C381L, 0xFFC5A868L),
        starArgb = 0xFFFFDF9DL,
        swatchArgbs = listOf(0xFFD8B978L, 0xFFFFF8ECL, 0xFF173F35L)
    ),
    CANDY(
        displayName = "Candy Christmas",
        description = "Red, soft rose & snow white",
        foliageDarkArgb = 0xFF143D33L,
        foliageMidArgb = 0xFF22594BL,
        foliageLightArgb = 0xFF387A67L,
        trunkArgb = 0xFF4F3227L,
        ornamentArgbs = listOf(0xFF99443AL, 0xFFE88D8DL, 0xFFFFFFFFL, 0xFFD8B978L),
        starArgb = 0xFFFFF8ECL,
        swatchArgbs = listOf(0xFF99443AL, 0xFFFFDF9DL, 0xFFFFFFFFL)
    ),
    FROZEN(
        displayName = "Frozen Christmas",
        description = "Icy blue, silver & white",
        foliageDarkArgb = 0xFF0F2E36L,
        foliageMidArgb = 0xFF1C4A54L,
        foliageLightArgb = 0xFF36707DL,
        trunkArgb = 0xFF3B3330L,
        ornamentArgbs = listOf(0xFFCFFAFEL, 0xFFE2E8F0L, 0xFF93C5FDL, 0xFFFFFFFFL),
        starArgb = 0xFFE0F2FEL,
        swatchArgbs = listOf(0xFFA6CFC1L, 0xFFFFFFFFL, 0xFF274E43L)
    )
}

@Serializable
enum class OrnamentType(val displayName: String) {
    BALLS("Christmas Balls"),
    STARS("Golden Stars"),
    BELLS("Small Bells"),
    SNOWFLAKES("Snowflakes"),
    CANDIES("Candy Canes"),
    GIFTS("Tiny Gifts")
}

@Serializable
enum class OrnamentDistribution(val displayName: String) {
    BALANCED("Balanced"),
    TOP_HEAVY("Crown"),
    BOTTOM_HEAVY("Cascade")
}

@Serializable
enum class LightPalette(val displayName: String, val argbs: List<Long>) {
    WARM("Warm Gold", listOf(0xFFFFDF9DL, 0xFFFFF8ECL, 0xFFE2C381L)),
    MULTI("Festive", listOf(0xFFFFDF9DL, 0xFFF78E80L, 0xFFA6CFC1L, 0xFFFFF8ECL)),
    FROST("Frost", listOf(0xFFFFFFFFL, 0xFFCFFAFEL, 0xFFA6CFC1L))
}

@Serializable
enum class SnowIntensity(val displayName: String, val particleCount: Int) {
    LOW("Low", 22),
    MEDIUM("Medium", 45),
    HIGH("High", 80)
}

@Serializable
data class TreeConfig(
    val seed: Int = 4829,
    val style: TreeStyle = TreeStyle.CLASSIC_FIR,
    val height: TreeHeight = TreeHeight.MEDIUM,
    val width: TreeWidth = TreeWidth.BALANCED,
    val density: BranchDensity = BranchDensity.MEDIUM,
    val branchLength: BranchLength = BranchLength.MEDIUM,
    val symmetry: TreeSymmetry = TreeSymmetry.ORGANIC,
    val palette: TreePalette = TreePalette.CLASSIC,
    val ornamentQty: Int = 26,
    val ornamentSize: Float = 1.0f,
    val ornamentDistribution: OrnamentDistribution = OrnamentDistribution.BALANCED,
    val ornamentTypes: Set<OrnamentType> = setOf(
        OrnamentType.BALLS,
        OrnamentType.STARS,
        OrnamentType.BELLS,
        OrnamentType.SNOWFLAKES
    ),
    val lightsEnabled: Boolean = true,
    val lightDensity: Int = 28,
    val lightPalette: LightPalette = LightPalette.WARM,
    val lightBrightness: Float = 0.85f,
    val lightsTwinkle: Boolean = true,
    val snowOnBranches: Boolean = true,
    val snowfallEnabled: Boolean = true,
    val snowIntensity: SnowIntensity = SnowIntensity.MEDIUM
) {
    fun sanitized(): TreeConfig = copy(
        seed = if (seed == 0) 4829 else seed,
        ornamentQty = ornamentQty.coerceIn(0, 60),
        ornamentSize = ornamentSize.coerceIn(0.5f, 1.6f),
        ornamentTypes = ornamentTypes.ifEmpty { setOf(OrnamentType.BALLS) },
        lightDensity = lightDensity.coerceIn(0, 80),
        lightBrightness = lightBrightness.coerceIn(0.1f, 1.0f)
    )
}

@Serializable
data class SavedTree(
    val id: String,
    val name: String,
    val savedAtLabel: String,
    val config: TreeConfig
)

@Serializable
data class StudioSettings(
    val twinklingLights: Boolean = true,
    val backgroundSnowfall: Boolean = true,
    val reduceMotion: Boolean = false
)
