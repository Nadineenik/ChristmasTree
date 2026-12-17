package com.nadinee.christmastree.domain.usecase

import com.nadinee.christmastree.domain.model.TreeConfig
import com.nadinee.christmastree.domain.model.TreeHeight
import com.nadinee.christmastree.domain.model.TreePalette
import com.nadinee.christmastree.domain.model.TreeStyle
import com.nadinee.christmastree.domain.model.TreeWidth
import kotlin.random.Random

class GenerateRandomTreeUseCase(
    private val random: Random = Random.Default
) {
    operator fun invoke(
        current: TreeConfig,
        keepStyleAndPalette: Boolean
    ): TreeConfig {
        val nextSeed = random.nextInt(1000, 10000)
        val styles = TreeStyle.entries
        val palettes = TreePalette.entries
        val heights = TreeHeight.entries
        val widths = TreeWidth.entries

        return current.copy(
            seed = nextSeed,
            style = if (keepStyleAndPalette) current.style else styles[random.nextInt(styles.size)],
            palette = if (keepStyleAndPalette) current.palette else palettes[random.nextInt(palettes.size)],
            height = heights[random.nextInt(heights.size)],
            width = widths[random.nextInt(widths.size)]
        )
    }
}