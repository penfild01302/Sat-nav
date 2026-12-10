package app.easysatnav;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.View;
import android.widget.EditText;

/** Pop-up for setting a saved place's name and address. */
final class PlaceDialog {
    interface Done { void onSaved(); }

    private PlaceDialog() {}

    static void show(Activity activity, int slot, String presetAddress, Done done) {
        Places places = new Places(activity);
        View view = activity.getLayoutInflater().inflate(R.layout.dialog_place, null);
        EditText name = view.findViewById(R.id.name);
        EditText address = view.findViewById(R.id.address);
        name.setText(places.name(slot));
        address.setText(presetAddress != null ? presetAddress : places.address(slot));

        new AlertDialog.Builder(activity)
                .setTitle("Set up this place")
                .setView(view)
                .setPositiveButton("Save", (d, w) -> {
                    places.save(slot, name.getText().toString(), address.getText().toString());
                    if (done != null) done.onSaved();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
