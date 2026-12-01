package app.joshg253.patches.bandcamp.links

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * `static boolean handle(Context, Intent)` that handles https://bandcamp.com/<user>/playlist/...
 * links. It logs "Invalid deeplink found" for any other path and returns false.
 *
 * Its siblings for x-bandcamp:// links and push notifications have the same signature,
 * so the string is what tells them apart.
 */
internal object DeepLinkHandlerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    filters = listOf(
        string("Invalid deeplink found"),
    )
)
