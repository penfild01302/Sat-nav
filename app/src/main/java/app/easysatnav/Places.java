package app.easysatnav;

import android.content.Context;
import android.content.SharedPreferences;

/** The four saved places, stored on the phone so they work with no signal. */
final class Places {
    static final int COUNT = 4;
    private static final String[] DEFAULT_NAMES = {"Home", "Family", "Doctor", "Shops"};

    private final SharedPreferences prefs;

    Places(Context context) {
        prefs = context.getSharedPreferences("places", Context.MODE_PRIVATE);
    }

    String name(int i) {
        return prefs.getString("name" + i, DEFAULT_NAMES[i]);
    }

    String address(int i) {
        return prefs.getString("address" + i, "");
    }

    void save(int i, String name, String address) {
        String n = name.trim().isEmpty() ? DEFAULT_NAMES[i] : name.trim();
        prefs.edit().putString("name" + i, n).putString("address" + i, address.trim()).apply();
    }
}
