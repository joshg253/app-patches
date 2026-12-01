/*
 * Based on the De-Vanced "Remove play limits" patch
 * (https://github.com/RookieEnough/De-Vanced), forked from ReVanced.
 * Licensed under GPLv3, see the LICENSE file.
 */

package app.joshg253.patches.bandcamp.limitations

import app.joshg253.patches.bandcamp.COMPATIBILITY_BANDCAMP
import app.joshg253.patches.shared.returnEarly
import app.morphe.patcher.patch.patch

@Suppress("unused")
val removePlayLimitsPatch = patch(
    name = "Remove play limits",
    description = "Disables purchase nagging and playback limits for tracks that are not purchased.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BANDCAMP)

    execute {
        HandlePlaybackLimitsFingerprint.method.returnEarly()
    }
}
