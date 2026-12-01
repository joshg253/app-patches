package app.joshg253.patches.bandcamp.links

import app.joshg253.patches.bandcamp.COMPATIBILITY_BANDCAMP
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.findFreeRegister

private const val EXTENSION_CLASS =
    "Lapp/joshg253/extension/bandcamp/OpenArtistLinks;"

@Suppress("unused")
val openArtistLinksPatch = patch(
    name = "Open artist links",
    description = "Opens artist.bandcamp.com album and track links in the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BANDCAMP)

    extendWith("extensions/extension.mpe")

    execute {
        // Let Android offer the app for https://<artist>.bandcamp.com/album/... and /track/... links.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val activity = manifest.elements("activity").firstOrNull {
                it.attribute("android:name")?.endsWith("RootActivity") == true
            } ?: throw PatchException("Could not find RootActivity in the manifest")

            activity.appendChild("intent-filter") {
                appendChild("action") { setAttribute("android:name", "android.intent.action.VIEW") }
                appendChild("category") { setAttribute("android:name", "android.intent.category.DEFAULT") }
                appendChild("category") { setAttribute("android:name", "android.intent.category.BROWSABLE") }
                appendChild("data") { setAttribute("android:scheme", "https") }
                appendChild("data") { setAttribute("android:host", "*.bandcamp.com") }
                appendChild("data") { setAttribute("android:pathPrefix", "/album") }
                appendChild("data") { setAttribute("android:pathPrefix", "/track") }
            }
        }

        // The app only understands bandcamp.com/<user>/playlist/... links. Give the extension
        // the first look so it can look up the IDs the app needs and open the album or track.
        DeepLinkHandlerFingerprint.method.apply {
            val register = findFreeRegister(0)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p1 }, $EXTENSION_CLASS->handle(Landroid/content/Context;Landroid/content/Intent;)Z
                    move-result v$register
                    if-eqz v$register, :not_handled
                    return v$register
                    :not_handled
                    nop
                """
            )
        }
    }
}
