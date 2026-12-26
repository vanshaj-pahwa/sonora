package app.vanshajpahwa.media3.utils

import coil3.intercept.Interceptor
import coil3.request.ErrorResult
import coil3.request.ImageResult

/** Shows the saved cover of a downloaded song when the picture cannot be loaded. */
class SavedCoverInterceptor : Interceptor {
    override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
        val result = chain.proceed()
        if (result !is ErrorResult) return result
        val url = chain.request.data.toString()
        if (!url.startsWith("http")) return result
        val saved = SavedCovers.find(chain.request.context, url) ?: return result
        return chain.withRequest(chain.request.newBuilder().data(saved).build()).proceed()
    }
}
