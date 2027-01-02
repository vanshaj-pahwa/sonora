package app.vanshajpahwa.sonora.utils

import org.jetbrains.compose.resources.getString
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.about_group_updates
import app.vanshajpahwa.sonora.resources.add_to_queue
import app.vanshajpahwa.sonora.resources.added_to_queue
import app.vanshajpahwa.sonora.resources.explicit_content_blocked
import app.vanshajpahwa.sonora.resources.new_albums
import app.vanshajpahwa.sonora.resources.new_singles
import app.vanshajpahwa.sonora.resources.play
import app.vanshajpahwa.sonora.resources.song_skipped
import app.vanshajpahwa.sonora.resources.this_app_needs_to_access_your_notification
import app.vanshajpahwa.sonora.resources.time_out_check_internet_connection_or_change_piped_instance_in_settings
import app.vanshajpahwa.sonora.resources.update_done_text
import app.vanshajpahwa.sonora.resources.update_done_title

object ComposeResUtils {
    suspend fun getResString(
        type: StringType,
        vararg format: String,
    ): String =
        when (type) {
            StringType.EXPLICIT_CONTENT_BLOCKED -> {
                getString(Res.string.explicit_content_blocked)
            }

            StringType.NOTIFICATION_REQUEST -> {
                getString(Res.string.this_app_needs_to_access_your_notification)
            }

            StringType.TIME_OUT_ERROR -> {
                getString(Res.string.time_out_check_internet_connection_or_change_piped_instance_in_settings, *format)
            }

            StringType.SONG_SKIPPED -> {
                getString(Res.string.song_skipped, *format)
            }

            StringType.NEW_SINGLES -> {
                getString(Res.string.new_singles)
            }

            StringType.NEW_ALBUMS -> {
                getString(Res.string.new_albums)
            }

            StringType.UPDATES -> {
                getString(Res.string.about_group_updates)
            }

            StringType.UPDATE_DONE_TITLE -> {
                getString(Res.string.update_done_title)
            }

            StringType.UPDATE_DONE_TEXT -> {
                getString(Res.string.update_done_text)
            }

            StringType.PLAY -> {
                getString(Res.string.play)
            }

            StringType.ADD_TO_QUEUE -> {
                getString(Res.string.add_to_queue)
            }

            StringType.ADDED_TO_QUEUE -> {
                getString(Res.string.added_to_queue)
            }
        }

    enum class StringType {
        EXPLICIT_CONTENT_BLOCKED,
        NOTIFICATION_REQUEST,
        TIME_OUT_ERROR,
        SONG_SKIPPED,
        NEW_SINGLES,
        NEW_ALBUMS,
        UPDATES,
        UPDATE_DONE_TITLE,
        UPDATE_DONE_TEXT,
        PLAY,
        ADD_TO_QUEUE,
        ADDED_TO_QUEUE,
    }
}