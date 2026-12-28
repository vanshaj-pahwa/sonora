package app.vanshajpahwa.media3.alexa

import java.security.MessageDigest

/** The word that shows Alexa mode. The app only knows its hash. */
internal object AlexaWord {
    fun isRight(
        word: String,
        hash: String,
    ): Boolean = hash.isNotEmpty() && hashOf(word) == hash

    fun hashOf(word: String): String =
        MessageDigest
            .getInstance("SHA-256")
            .digest(word.trim().lowercase().toByteArray())
            .joinToString("") { "%02x".format(it) }
}
