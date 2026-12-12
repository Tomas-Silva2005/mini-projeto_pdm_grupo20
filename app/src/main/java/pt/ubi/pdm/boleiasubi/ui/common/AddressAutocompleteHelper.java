package pt.ubi.pdm.boleiasubi.ui.common;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.util.ArrayList;
import java.util.List;

import pt.ubi.pdm.boleiasubi.data.remote.GeoRepository;
import pt.ubi.pdm.boleiasubi.data.remote.LocationSearchResult;

public class AddressAutocompleteHelper {

    public interface OnAddressSelectedListener {
        void onAddressSelected(LocationSearchResult location);
    }

    public static void setupAutocomplete(Context context,
                                         MaterialAutoCompleteTextView autoCompleteTextView,
                                         GeoRepository geoRepository,
                                         OnAddressSelectedListener listener) {

        List<String> suggestionTitles = new ArrayList<>();
        List<LocationSearchResult> currentResultObjects = new ArrayList<>();

        List<UbiLandmarks.LandmarkInfo> initialLandmarks = UbiLandmarks.getAllLandmarks();
        for (UbiLandmarks.LandmarkInfo lm : initialLandmarks) {
            suggestionTitles.add(lm.getName());
            currentResultObjects.add(lm.toSearchResult());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                context,
                android.R.layout.simple_dropdown_item_1line,
                suggestionTitles
        );
        autoCompleteTextView.setAdapter(adapter);
        autoCompleteTextView.setThreshold(1);

        autoCompleteTextView.setOnClickListener(v -> {
            if (!autoCompleteTextView.isPopupShowing()) {
                autoCompleteTextView.showDropDown();
            }
        });

        autoCompleteTextView.addTextChangedListener(new TextWatcher() {
            private Runnable searchRunnable;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (autoCompleteTextView.isPerformingCompletion()) return;

                String query = s != null ? s.toString().trim() : "";

                suggestionTitles.clear();
                currentResultObjects.clear();

                List<UbiLandmarks.LandmarkInfo> localMatches = UbiLandmarks.searchLandmarks(query);
                for (UbiLandmarks.LandmarkInfo lm : localMatches) {
                    suggestionTitles.add(lm.getName());
                    currentResultObjects.add(lm.toSearchResult());
                }
                adapter.notifyDataSetChanged();

                if (autoCompleteTextView.hasFocus() && !suggestionTitles.isEmpty()) {
                    showDropDownSafe(autoCompleteTextView);
                }

                if (query.length() < 2) return;

                autoCompleteTextView.removeCallbacks(searchRunnable);
                searchRunnable = () -> geoRepository.searchAddress(query, new GeoRepository.GeoCallback<List<LocationSearchResult>>() {
                    @Override
                    public void onSuccess(List<LocationSearchResult> results) {
                        if (results != null && !results.isEmpty()) {
                            for (LocationSearchResult remoteItem : results) {
                                if (remoteItem.isValidCoordinates()) {
                                    String name = remoteItem.getDisplayName();
                                    if (!suggestionTitles.contains(name)) {
                                        suggestionTitles.add(name);
                                        currentResultObjects.add(remoteItem);
                                    }
                                }
                            }
                            adapter.notifyDataSetChanged();
                            if (autoCompleteTextView.hasFocus() && !suggestionTitles.isEmpty()) {
                                showDropDownSafe(autoCompleteTextView);
                            }
                        }
                    }

                    @Override
                    public void onError(String error) {}
                });

                autoCompleteTextView.postDelayed(searchRunnable, 350);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        autoCompleteTextView.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < currentResultObjects.size()) {
                LocationSearchResult selectedLocation = currentResultObjects.get(position);
                String title = adapter.getItem(position);
                autoCompleteTextView.setText(title, false);
                autoCompleteTextView.dismissDropDown();

                if (listener != null && selectedLocation != null && selectedLocation.isValidCoordinates()) {
                    listener.onAddressSelected(selectedLocation);
                }
            }
        });
    }

    private static void showDropDownSafe(MaterialAutoCompleteTextView view) {
        try {
            if (!view.isPopupShowing()) {
                view.showDropDown();
            }
        } catch (Exception ignored) {}
    }
}
