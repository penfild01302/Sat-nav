package app.easysatnav;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

public class GoActivity extends Activity {
    static final String EXTRA_NAME = "name";
    static final String EXTRA_ADDRESS = "address";
    static final String EXTRA_CAN_SAVE = "can_save";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_go);

        String name = getIntent().getStringExtra(EXTRA_NAME);
        String address = getIntent().getStringExtra(EXTRA_ADDRESS);
        ((TextView) findViewById(R.id.name)).setText(name);
        TextView addressView = findViewById(R.id.address);
        if (address == null || address.equals(name)) {
            addressView.setVisibility(View.GONE);
        } else {
            addressView.setText(address);
        }

        findViewById(R.id.back).setOnClickListener(v -> finish());
        findViewById(R.id.drive).setOnClickListener(v -> Nav.startDriving(this, address));
        findViewById(R.id.routes).setOnClickListener(v -> Nav.showRoutes(this, address));

        if (getIntent().getBooleanExtra(EXTRA_CAN_SAVE, false)) {
            View save = findViewById(R.id.save);
            save.setVisibility(View.VISIBLE);
            save.setOnClickListener(v -> chooseSlot(address));
        }
    }

    private void chooseSlot(String address) {
        Places places = new Places(this);
        String[] names = new String[Places.COUNT];
        for (int i = 0; i < Places.COUNT; i++) names[i] = "Replace “" + places.name(i) + "”";
        new AlertDialog.Builder(this)
                .setTitle("Which button should this go on?")
                .setItems(names, (d, slot) -> PlaceDialog.show(this, slot, address, () ->
                        Toast.makeText(this, "Saved to My places", Toast.LENGTH_SHORT).show()))
                .setNegativeButton("Cancel", null)
                .show();
    }
}
