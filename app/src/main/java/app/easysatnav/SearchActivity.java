package app.easysatnav;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SearchActivity extends Activity {
    private static final int SPEAK = 1;

    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private EditText query;
    private LinearLayout results;
    private TextView status;
    private int searchId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        query = findViewById(R.id.query);
        results = findViewById(R.id.results);
        status = findViewById(R.id.status);

        findViewById(R.id.back).setOnClickListener(v -> finish());
        findViewById(R.id.find).setOnClickListener(v -> search());
        findViewById(R.id.mic).setOnClickListener(v -> speak());
        query.setOnEditorActionListener((v, action, e) -> {
            if (action == EditorInfo.IME_ACTION_SEARCH) {
                search();
                return true;
            }
            return false;
        });
        query.requestFocus();
    }

    @Override
    protected void onDestroy() {
        worker.shutdownNow();
        super.onDestroy();
    }

    private void speak() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_PROMPT, "Say where you want to go");
        try {
            startActivityForResult(i, SPEAK);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Voice typing isn't available on this phone", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != SPEAK || resultCode != RESULT_OK || data == null) return;
        ArrayList<String> heard = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (heard == null || heard.isEmpty()) return;
        query.setText(heard.get(0));
        query.setSelection(query.length());
        search();
    }

    private void search() {
        String text = query.getText().toString().trim();
        if (text.isEmpty()) {
            query.setError("Type where you want to go");
            return;
        }
        hideKeyboard();
        results.removeAllViews();
        // Always offer the typed words as-is: Google Maps can often find them even offline.
        addResult(text, "Let Google Maps find it", text, true);

        if (!Geocoder.isPresent()) return;
        status.setVisibility(View.VISIBLE);
        status.setText("Looking…");
        final int id = ++searchId;
        worker.execute(() -> {
            List<Address> found = null;
            try {
                found = new Geocoder(this, Locale.getDefault()).getFromLocationName(text, 5);
            } catch (Exception ignored) {
                // No signal or no lookup service: the typed words still work.
            }
            final List<Address> list = found;
            runOnUiThread(() -> {
                if (id != searchId || isFinishing()) return;
                showFound(list);
            });
        });
    }

    private void showFound(List<Address> list) {
        if (list == null || list.isEmpty()) {
            status.setText("No other matches found. If there's no signal, tap the first choice and Google Maps will look for it.");
            return;
        }
        status.setText("Tap the right one:");
        List<String> seen = new ArrayList<>();
        for (Address a : list) {
            String full = a.getAddressLine(0);
            if (full == null || seen.contains(full)) continue;
            seen.add(full);
            String title = a.getFeatureName();
            if (title == null || title.matches("\\d+")) title = a.getThoroughfare();
            if (title == null) title = full;
            String dest = a.hasLatitude() ? a.getLatitude() + "," + a.getLongitude() : full;
            addResult(title, full, dest, false);
        }
    }

    private void addResult(String title, String subtitle, String destination, boolean typed) {
        Button b = (Button) LayoutInflater.from(this).inflate(R.layout.item_result, results, false);
        b.setText(title + "\n" + subtitle);
        b.setOnClickListener(v -> startActivity(new Intent(this, GoActivity.class)
                .putExtra(GoActivity.EXTRA_NAME, title)
                .putExtra(GoActivity.EXTRA_ADDRESS, typed ? destination : subtitle)
                .putExtra(GoActivity.EXTRA_CAN_SAVE, true)));
        results.addView(b);
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(query.getWindowToken(), 0);
    }
}
