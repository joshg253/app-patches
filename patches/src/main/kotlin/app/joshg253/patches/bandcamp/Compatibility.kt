package app.joshg253.patches.bandcamp

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val COMPATIBILITY_BANDCAMP = Compatibility(
    name = "Bandcamp",
    packageName = "com.bandcamp.android",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x629AA9,
    targets = listOf(
        // Version the patches were developed and tested against.
        AppTarget(version = "3.3.6"),
        // Other versions may work, but fingerprints are untested.
        AppTarget(version = null, isExperimental = true),
    ),
)
