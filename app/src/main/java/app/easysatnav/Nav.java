package app.easysatnav;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

/** Hands the journey over to the Google Maps app for spoken turn-by-turn driving directions. */
final class Nav {
    static final String MAPS = "com.google.android.apps.maps";

    private Nav() {}

    /** Starts spoken directions straight away on Google Maps' quickest route. */
    static void startDriving(Activity activity, String destination) {
        open(activity, Uri.parse("google.navigation:q=" + Uri.encode(destination) + "&mode=d"));
    }

    /**
     * Opens Google Maps' route overview: the quickest route is picked and highlighted,
     * other routes are shown with their times, and the person taps Start on the one they want.
     */
    static void showRoutes(Activity activity, String destination) {
        open(activity, Uri.parse("https://www.google.com/maps/dir/?api=1&travelmode=driving&destination="
                + Uri.encode(destination)));
    }

    private static void open(Activity activity, Uri uri) {
        Intent nav = new Intent(Intent.ACTION_VIEW, uri).setPackage(MAPS);
        try {
            activity.startActivity(nav);
            return;
        } catch (ActivityNotFoundException ignored) {
            // Google Maps missing or disabled: fall through.
        }
        Toast.makeText(activity, "Please install Google Maps first", Toast.LENGTH_LONG).show();
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=" + MAPS)));
        } catch (ActivityNotFoundException e) {
            activity.startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + MAPS)));
        }
    }
}
