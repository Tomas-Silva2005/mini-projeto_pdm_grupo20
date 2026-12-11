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

        List<String> suggestions = new ArrayList<>();
        List<LocationSearchResult> currentResults = new ArrayList<>();

        List<LocationSearchResult> initialLocals = UbiLandmarks.getLocalLandmarks("");
        currentResults.addAll(initialLocals);
        for (LocationSearchResult item : initialLocals) {
            suggestions.add(item.getDisplayName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                context,
                android.R.layout.simple_dropdown_item_1line,
                suggestions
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

                List<LocationSearchResult> localMatches = UbiLandmarks.getLocalLandmarks(query);
                suggestions.clear();
                currentResults.clear();
                currentResults.addAll(localMatches);
                for (LocationSearchResult item : localMatches) {
                    suggestions.add(item.getDisplayName());
                }
                adapter.notifyDataSetChanged();

                if (query.length() < 3) return;

                autoCompleteTextView.removeCallbacks(searchRunnable);
                searchRunnable = () -> geoRepository.searchAddress(query, new GeoRepository.GeoCallback<List<LocationSearchResult>>() {
                    @Override
                    public void onSuccess(List<LocationSearchResult> results) {
                        if (results != null && !results.isEmpty()) {
                            for (LocationSearchResult item : results) {
                                boolean exists = false;
                                for (LocationSearchResult existing : currentResults) {
                                    if (existing.getDisplayName().equalsIgnoreCase(item.getDisplayName())) {
                                        exists = true;
                                        break;
                                    }
                                }
                                if (!exists) {
                                    currentResults.add(item);
                                    suggestions.add(item.getDisplayName());
                                }
                            }
                            adapter.notifyDataSetChanged();
                            if (autoCompleteTextView.hasFocus() && !autoCompleteTextView.isPopupShowing()) {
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
            if (position >= 0 && position < currentResults.size()) {
                LocationSearchResult selected = currentResults.get(position);
                autoCompleteTextView.setText(selected.getDisplayName(), false);
                autoCompleteTextView.dismissDropDown();
                if (listener != null) {
                    listener.onAddressSelected(selected);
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
