package app.vanshajpahwa.kotlinytmusicscraper

import app.vanshajpahwa.kotlinytmusicscraper.models.response.BrowseResponse
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpStatusCode

/**
 * What YouTube said about the account when it answered a request sent with the account cookie.
 *
 * False when it refused the cookie: HTTP 401, or a normal answer whose tracking parameters carry
 * logged_in=0. True when they carry logged_in=1. Null when nothing was said about the account at
 * all, which covers no connection, a timeout, a server error and an answer without the parameter.
 */
fun Result<BrowseResponse>.signedInAnswer(): Boolean? {
    val error = exceptionOrNull()
    if (error != null) {
        val refused = (error as? ClientRequestException)?.response?.status == HttpStatusCode.Unauthorized
        return if (refused) false else null
    }
    val loggedIn =
        getOrNull()
            ?.responseContext
            ?.serviceTrackingParams
            .orEmpty()
            .flatMap { it.params }
            .firstOrNull { it.key == "logged_in" }
            ?.value
    return when (loggedIn) {
        "1" -> true
        "0" -> false
        else -> null
    }
}
