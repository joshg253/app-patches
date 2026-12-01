package app.joshg253.extension.bandcamp;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Opens https://artist.bandcamp.com/album/slug and /track/slug links in the Bandcamp app.
 * <p>
 * The app can only open a release when it is given the release type, release ID and band ID,
 * and none of those are in the URL. They are in the public page, so this looks them up and then
 * hands them to the app the same way the app handles a new-release push notification.
 */
@SuppressWarnings("unused")
public final class OpenArtistLinks {

    private static final String TAG = "OpenArtistLinks";
    private static final String ROOT_ACTIVITY = "com.bandcamp.android.root.RootActivity";
    private static final Pattern PATH = Pattern.compile("^/(album|track)/[^/]+/?$");

    // The page embeds these as HTML-escaped JSON (&quot;key&quot;:value).
    private static final Pattern ITEM_TYPE =
            Pattern.compile("item_type(?:&quot;|\")\\s*:\\s*(?:&quot;|\")([at])");
    private static final Pattern ITEM_ID =
            Pattern.compile("item_id(?:&quot;|\")\\s*:\\s*(\\d+)");
    private static final Pattern BAND_ID =
            Pattern.compile("band_id(?:&quot;|\")\\s*:\\s*(\\d+)");

    private static final int MAX_PAGE_CHARS = 600_000;

    /**
     * Injected at the start of the app's deeplink handler.
     *
     * @return true if the link was taken over and the app should do nothing else with it.
     */
    public static boolean handle(Context context, Intent intent) {
        try {
            if (context == null || intent == null) return false;

            Uri data = intent.getData();
            if (data == null || !"https".equals(data.getScheme())) return false;

            String host = data.getHost();
            if (host == null || !host.endsWith(".bandcamp.com") || "www.bandcamp.com".equals(host)) {
                return false;
            }

            String path = data.getPath();
            if (path == null || !PATH.matcher(path).matches()) return false;

            final Context appContext = context.getApplicationContext();
            final Uri pageUri = new Uri.Builder().scheme("https").authority(host).path(path).build();

            new Thread(() -> resolveAndOpen(appContext, pageUri), "OpenArtistLinks").start();
            return true;
        } catch (Exception ex) {
            Log.e(TAG, "handle failed", ex);
            return false;
        }
    }

    private static void resolveAndOpen(Context context, Uri pageUri) {
        Intent open = null;
        try {
            String html = fetch(pageUri.toString());

            String type = firstGroup(ITEM_TYPE, html);
            String itemId = firstGroup(ITEM_ID, html);
            String bandId = firstGroup(BAND_ID, html);

            if (type != null && itemId != null && bandId != null) {
                // Same extras the app reads for a "new release" push notification.
                open = new Intent(Intent.ACTION_VIEW);
                open.setComponent(new ComponentName(context.getPackageName(), ROOT_ACTIVITY));
                open.putExtra("notification_type", "fr");
                open.putExtra("tralbum_type", type);
                open.putExtra("tralbum_id", Long.parseLong(itemId));
                open.putExtra("band_id", Long.parseLong(bandId));
                open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            } else {
                Log.w(TAG, "Could not find release IDs in " + pageUri);
            }
        } catch (Exception ex) {
            Log.w(TAG, "Failed to look up " + pageUri, ex);
        }

        final Intent finalOpen = open;
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                if (finalOpen != null) {
                    context.startActivity(finalOpen);
                } else {
                    openInBrowser(context, pageUri);
                }
            } catch (Exception ex) {
                Log.e(TAG, "Failed to open " + pageUri, ex);
            }
        });
    }

    /** Falls back to the default browser, which avoids sending the link back to this app. */
    private static void openInBrowser(Context context, Uri uri) {
        Toast.makeText(context, "Could not open in the Bandcamp app, opening browser", Toast.LENGTH_SHORT).show();
        Intent browser = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_BROWSER);
        browser.setData(uri);
        browser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(browser);
    }

    private static String fetch(String url) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(10_000);
            connection.setReadTimeout(10_000);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Android)");
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                throw new IllegalStateException("HTTP " + connection.getResponseCode());
            }

            StringBuilder page = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), "UTF-8"))) {
                char[] buffer = new char[8192];
                int read;
                while ((read = reader.read(buffer)) != -1 && page.length() < MAX_PAGE_CHARS) {
                    page.append(buffer, 0, read);
                    // The IDs are in the page head, so stop as soon as all of them are present.
                    if (ITEM_TYPE.matcher(page).find()
                            && ITEM_ID.matcher(page).find()
                            && BAND_ID.matcher(page).find()) {
                        break;
                    }
                }
            }
            return page.toString();
        } finally {
            connection.disconnect();
        }
    }

    private static String firstGroup(Pattern pattern, CharSequence text) {
        Matcher matcher = pattern.matcher(text);
        return matcher.find() ? matcher.group(1) : null;
    }
}
