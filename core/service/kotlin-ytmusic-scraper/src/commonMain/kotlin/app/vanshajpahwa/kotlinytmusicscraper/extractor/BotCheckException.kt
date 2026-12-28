package app.vanshajpahwa.kotlinytmusicscraper.extractor

/** YouTube wants the listener to confirm in person that they are not a robot. */
class BotCheckException : Exception("YouTube asks for a bot check")

private val BOT_WORDS = listOf("not a bot", "NotBot")

fun isBotCheck(message: String?): Boolean = message != null && BOT_WORDS.any { it in message }
