package app.vanshajpahwa.sonora.utils

import app.vanshajpahwa.domain.data.model.update.UpdateData

/** Where Update sends the user when the release cannot be installed from inside the app. */
const val LATEST_RELEASE_URL = "https://github.com/vanshaj-pahwa/sonora/releases/latest"

/** The release tag the user answered Not now to. */
const val UPDATE_SKIPPED_KEY = "update_skipped_version"

/** The release tag whose banner was closed; that version shows the strip instead. */
const val UPDATE_BANNER_CLOSED_KEY = "update_banner_closed_version"

/** Fresh launches so far, which picks the strip message. */
const val UPDATE_LAUNCH_COUNT_KEY = "update_launch_count"

/**
 * The launch count for this process. The activity rebuilds its view models on every onCreate,
 * rotation included, so the count has to live outside them to stay fixed for the whole launch.
 */
object UpdateLaunch {
    var count: Int? = null
}

enum class HomeUpdatePrompt { Banner, Strip }

/**
 * A release newer than the running build, read once from the GitHub response.
 *
 * [isFeature] is true when the major or minor number went up, which is what earns the banner;
 * patch releases get the strip.
 */
data class AvailableUpdate(
    val data: UpdateData,
    val version: String,
    val isFeature: Boolean,
    val headline: String?,
    val notes: String,
)

/** Null unless [data] names a release later than [running]. */
fun availableUpdate(
    data: UpdateData?,
    running: String,
): AvailableUpdate? {
    data ?: return null
    val candidate = versionParts(data.tagName) ?: return null
    val current = versionParts(running) ?: return null
    if (!isNewer(candidate, current)) return null
    val isFeature =
        candidate.getOrElse(0) { 0 } > current.getOrElse(0) { 0 } ||
            (
                candidate.getOrElse(0) { 0 } == current.getOrElse(0) { 0 } &&
                    candidate.getOrElse(1) { 0 } > current.getOrElse(1) { 0 }
            )
    val (headline, body) = splitHeadline(data.body)
    return AvailableUpdate(
        data = data,
        version = displayVersion(candidate),
        isFeature = isFeature,
        headline = headline,
        notes = inAppNotes(releaseNotesText(body)),
    )
}

private val whatsNewHeading = Regex("^what'?s new:?$", RegexOption.IGNORE_CASE)
private val installLine = Regex("^(download sonora-|requires android)", RegexOption.IGNORE_CASE)

/**
 * The notes minus what only makes sense on the GitHub page: a "What's new" heading the sheet's own
 * title already says, and the line telling a browser visitor which APK to download.
 */
private fun inAppNotes(notes: String): String =
    notes
        .lines()
        .filterNot { line ->
            val text = line.trim()
            whatsNewHeading.matches(text) || installLine.containsMatchIn(text)
        }.joinToString("\n")
        .replace(Regex("\n{3,}"), "\n\n")
        .trim()

/** Whether [tagName] is later than [other]. A tag that does not parse is never later. */
fun isNewerVersion(
    tagName: String?,
    other: String?,
): Boolean {
    val candidate = versionParts(tagName) ?: return false
    val current = versionParts(other) ?: return true
    return isNewer(candidate, current)
}

// Part by part as numbers, so 1.10.0 is later than 1.9.0.
private fun isNewer(
    candidate: List<Int>,
    current: List<Int>,
): Boolean {
    for (i in 0 until maxOf(candidate.size, current.size)) {
        val a = candidate.getOrElse(i) { 0 }
        val b = current.getOrElse(i) { 0 }
        if (a != b) return a > b
    }
    return false
}

/** "v1.2.0" and "1.2.0" both become [1, 2, 0]. Null when any part is not a number. */
private fun versionParts(value: String?): List<Int>? {
    val parts =
        value
            ?.trim()
            ?.removePrefix("v")
            ?.removePrefix("V")
            ?.split('.')
            ?.map { it.toIntOrNull() ?: return null }
            ?: return null
    return parts.takeIf { it.isNotEmpty() }
}

/** 1.3.0 reads as "1.3"; a patch release keeps all three numbers. */
private fun displayVersion(parts: List<Int>): String {
    var shown = parts
    while (shown.size > 2 && shown.last() == 0) shown = shown.dropLast(1)
    return shown.joinToString(".")
}

private val headlineLine = Regex("^\\s*[*_]*headline[*_]*\\s*:\\s*(.+?)\\s*$", RegexOption.IGNORE_CASE)

/** Takes a "Headline: ..." line out of the release body, so it is shown once and never as a note. */
private fun splitHeadline(body: String): Pair<String?, String> {
    val lines = body.replace("\r\n", "\n").lines()
    val index = lines.indexOfFirst { headlineLine.matches(it) }
    if (index < 0) return null to body
    val headline =
        headlineLine
            .find(lines[index])
            ?.groupValues
            ?.get(1)
            ?.let { releaseNotesText(it) }
            ?.takeIf { it.isNotBlank() }
    return headline to (lines.take(index) + lines.drop(index + 1)).joinToString("\n")
}

/**
 * The GitHub release body as plain text. It is written in Markdown, and the markers that would
 * otherwise show as literal characters are dropped: heading hashes, bold and code marks, link
 * targets. List dashes become bullets.
 */
fun releaseNotesText(body: String): String =
    body
        .replace("\r\n", "\n")
        .lines()
        .joinToString("\n") { line ->
            line
                .replace(Regex("^\\s*#{1,6}\\s*"), "")
                .replace(Regex("^(\\s*)[-*+]\\s+"), "$1• ")
                .replace(Regex("\\[([^\\]]+)]\\([^)]*\\)"), "$1")
                .replace("**", "")
                .replace("__", "")
                .replace("`", "")
                .trimEnd()
        }.replace(Regex("\n{3,}"), "\n\n")
        .trim()
