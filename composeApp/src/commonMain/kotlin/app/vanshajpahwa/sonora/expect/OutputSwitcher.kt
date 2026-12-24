package app.vanshajpahwa.sonora.expect

/**
 * Opens the system's output picker.
 *
 * Only the system can move audio between routes or pair a new one, so the app's own output sheet
 * hands over to this for anything other than the current device. Does nothing where no such picker
 * exists.
 */
expect fun openOutputSwitcher()
