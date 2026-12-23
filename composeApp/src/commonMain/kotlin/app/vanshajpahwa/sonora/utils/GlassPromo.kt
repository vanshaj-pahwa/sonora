package app.vanshajpahwa.sonora.utils

import kotlinx.coroutines.flow.MutableStateFlow

/** "true" once the liquid glass strip should never show again. */
const val GLASS_PROMO_DONE_KEY = "glass_promo_done"

/** How many launches the liquid glass strip has been shown on. */
const val GLASS_PROMO_LAUNCHES_KEY = "glass_promo_launches"

/** Launches the strip is shown on before it retires by itself. */
const val GLASS_PROMO_MAX_LAUNCHES = 3

/**
 * Whether this process has already counted a showing of the strip. Lives outside the view models
 * for the same reason as [UpdateLaunch]: they are rebuilt on rotation, and a rotation is not a launch.
 */
object GlassPromoLaunch {
    val counted = MutableStateFlow(false)
}

/** "true" once the strip offering the classic look should never show again. */
const val GLASS_BACK_DONE_KEY = "glass_back_done"

/** How many launches the strip offering the classic look has been shown on. */
const val GLASS_BACK_LAUNCHES_KEY = "glass_back_launches"

/** The same once-per-process guard as [GlassPromoLaunch], for the strip offering the classic look. */
object GlassBackLaunch {
    val counted = MutableStateFlow(false)
}
