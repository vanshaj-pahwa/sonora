package app.vanshajpahwa.sonora.utils

/** The look the What's new page offers to switch to: always the one that is not on. */
enum class LookOffer {
    GLASS,
    CLASSIC,
}

/** The offer that was hidden, by name. The other one still shows once the look changes. */
const val LOOK_OFFER_HIDDEN_KEY = "look_offer_hidden"
