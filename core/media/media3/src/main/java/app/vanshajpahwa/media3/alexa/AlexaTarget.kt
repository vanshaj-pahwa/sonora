package app.vanshajpahwa.media3.alexa

/** Where the phone connects to, and the key it shows there. */
internal data class AlexaTarget(
    val address: String,
    val key: String,
) {
    /** Only a test server on this device, or on the computer that runs the emulator, may go without TLS. */
    val url: String
        get() = if (address.substringBefore(':') in LOCAL_HOSTS) "http://$address/phone" else "https://$address/phone"

    companion object {
        const val KEY_LENGTH = 20
        private const val KEY_LETTERS = "0123456789ABCDEFGHJKMNPQRSTVWXYZ"
        private val LOCAL_HOSTS = setOf("127.0.0.1", "10.0.2.2")
        private val HOST = Regex("""(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\.)+[a-z0-9]+(?::\d{1,5})?""")

        /** The host of what was typed or pasted, or null when it is not an address. */
        fun address(
            text: String,
            allowLocal: Boolean,
        ): String? {
            val host =
                text
                    .trim()
                    .lowercase()
                    .removePrefix("https://")
                    .removePrefix("http://")
                    .substringBefore('/')
            if (!HOST.matches(host)) return null
            val local = host.substringBefore(':') in LOCAL_HOSTS
            return host.takeIf { if (local) allowLocal else host.substringAfterLast('.').any(Char::isLetter) }
        }

        fun key(text: String): String? =
            text
                .uppercase()
                .filterNot { it.isWhitespace() || it == '-' }
                .map {
                    when (it) {
                        'O' -> '0'
                        'I', 'L' -> '1'
                        else -> it
                    }
                }.joinToString("")
                .takeIf { key -> key.length == KEY_LENGTH && key.all { it in KEY_LETTERS } }
    }
}
