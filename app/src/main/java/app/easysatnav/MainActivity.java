package app.easysatnav;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

public class MainActivity extends Activity {
    private static final int[] SLOT_IDS = {R.id.place0, R.id.place1, R.id.place2, R.id.place3};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        findViewById(R.id.search).setOnClickListener(v ->
                startActivity(new Intent(this, SearchActivity.class)));

        for (int i = 0; i < Places.COUNT; i++) {
            final int slot = i;
            Button b = findViewById(SLOT_IDS[i]);
            b.setOnClickListener(v -> openPlace(slot));
            b.setOnLongClickListener(v -> {
                PlaceDialog.show(this, slot, null, this::refresh);
                return true;
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        Places places = new Places(this);
        for (int i = 0; i < Places.COUNT; i++) {
            ((Button) findViewById(SLOT_IDS[i])).setText(places.name(i));
        }
    }

    private void openPlace(int slot) {
        Places places = new Places(this);
        String address = places.address(slot);
        if (address.isEmpty()) {
            PlaceDialog.show(this, slot, null, this::refresh);
            return;
        }
        startActivity(new Intent(this, GoActivity.class)
                .putExtra(GoActivity.EXTRA_NAME, places.name(slot))
                .putExtra(GoActivity.EXTRA_ADDRESS, address));
    }
}
