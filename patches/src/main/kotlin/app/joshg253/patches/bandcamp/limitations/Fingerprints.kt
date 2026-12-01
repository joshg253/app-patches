package app.joshg253.patches.bandcamp.limitations

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * Method that enforces the play limits and purchase nagging for tracks that were not purchased.
 *
 * Fingerprint idea from the De-Vanced "Remove play limits" patch
 * (https://github.com/RookieEnough/De-Vanced), itself forked from ReVanced.
 */
internal object HandlePlaybackLimitsFingerprint : Fingerprint(
    filters = listOf(
        string("track_id"),
        string("play_count"),
    )
)
