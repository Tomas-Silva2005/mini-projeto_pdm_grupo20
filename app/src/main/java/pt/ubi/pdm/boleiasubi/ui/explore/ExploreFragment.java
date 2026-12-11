package pt.ubi.pdm.boleiasubi.ui.explore;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import pt.ubi.pdm.boleiasubi.R;
import pt.ubi.pdm.boleiasubi.data.model.Trip;
import pt.ubi.pdm.boleiasubi.data.remote.GeoRepository;
import pt.ubi.pdm.boleiasubi.data.remote.SupabaseRepository;
import pt.ubi.pdm.boleiasubi.ui.common.AddressAutocompleteHelper;
import pt.ubi.pdm.boleiasubi.databinding.FragmentExploreBinding;

public class ExploreFragment extends Fragment {

    private FragmentExploreBinding binding;
    private GeoRepository geoRepository;
    private SupabaseRepository supabaseRepository;

    public ExploreFragment() {
        super(R.layout.fragment_explore);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        geoRepository = new GeoRepository();
        supabaseRepository = new SupabaseRepository();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentExploreBinding.bind(view);

        binding.btnProfileAvatar.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.profileFragment));

        binding.btnSearch.setOnClickListener(v -> performTextSearch(view));

        AddressAutocompleteHelper.setupAutocomplete(requireContext(), binding.routeFields.origin, geoRepository, null);
        AddressAutocompleteHelper.setupAutocomplete(requireContext(), binding.routeFields.destination, geoRepository, null);

        // Carregar todas as viagens ativas inicialmente
        loadInitialTrips();
    }

    private void loadInitialTrips() {
        supabaseRepository.fetchTrips(new SupabaseRepository.DataCallback<List<Trip>>() {
            @Override
            public void onSuccess(List<Trip> trips) {
                if (trips == null || trips.isEmpty()) {
                    binding.emptyResults.setVisibility(View.VISIBLE);
                    binding.results.setVisibility(View.GONE);
                } else {
                    binding.emptyResults.setVisibility(View.GONE);
                    binding.results.setVisibility(View.VISIBLE);
                    setupAdapter(trips);
                }
            }

            @Override
            public void onError(String error) {
                binding.emptyResults.setVisibility(View.VISIBLE);
                binding.results.setVisibility(View.GONE);
            }
        });
    }

    private void performTextSearch(View view) {
        String originStr = binding.routeFields.origin.getText() != null ? binding.routeFields.origin.getText().toString().trim().toLowerCase() : "";
        String destStr = binding.routeFields.destination.getText() != null ? binding.routeFields.destination.getText().toString().trim().toLowerCase() : "";
        String dateStr = binding.date.getText() != null ? binding.date.getText().toString().trim() : "";

        if (!dateStr.isEmpty()) {
            try {
                LocalDate.parse(dateStr);
            } catch (DateTimeParseException invalid) {
                binding.dateLayout.setError(getString(R.string.date_invalid));
                return;
            }
        }
        binding.dateLayout.setError(null);

        WindowInsetsControllerCompat insets = ViewCompat.getWindowInsetsController(view);
        if (insets != null) {
            insets.hide(WindowInsetsCompat.Type.ime());
        }

        supabaseRepository.fetchTrips(new SupabaseRepository.DataCallback<List<Trip>>() {
            @Override
            public void onSuccess(List<Trip> allTrips) {
                if (allTrips == null || allTrips.isEmpty()) {
                    binding.emptyResults.setVisibility(View.VISIBLE);
                    binding.results.setVisibility(View.GONE);
                    return;
                }

                List<Trip> filtered = new ArrayList<>();
                for (Trip trip : allTrips) {
                    String orig = trip.getOrigin() != null ? trip.getOrigin().toLowerCase() : "";
                    String dest = trip.getDestination() != null ? trip.getDestination().toLowerCase() : "";
                    String tripDate = trip.getDate() != null ? trip.getDate() : "";

                    boolean matchOrigin = originStr.isEmpty() || orig.contains(originStr);
                    boolean matchDest = destStr.isEmpty() || dest.contains(destStr);
                    boolean matchDate = dateStr.isEmpty() || tripDate.contains(dateStr);

                    if (matchOrigin && matchDest && matchDate) {
                        filtered.add(trip);
                    }
                }

                if (filtered.isEmpty()) {
                    binding.emptyResults.setVisibility(View.VISIBLE);
                    binding.results.setVisibility(View.GONE);
                } else {
                    binding.emptyResults.setVisibility(View.GONE);
                    binding.results.setVisibility(View.VISIBLE);
                    setupAdapter(filtered);
                }
            }

            @Override
            public void onError(String error) {
                binding.emptyResults.setVisibility(View.VISIBLE);
                binding.results.setVisibility(View.GONE);
            }
        });
    }

    private void setupAdapter(List<Trip> trips) {
        TripAdapter adapter = new TripAdapter(
                trips,
                Trip::getAvailableSeats,
                Trip::getStatus,
                trip -> {
                    Bundle args = new Bundle();
                    args.putString("tripId", trip.getId() != null ? trip.getId() : "1");
                    NavHostFragment.findNavController(this).navigate(R.id.tripDetailsFragment, args);
                },
                null
        );
        binding.results.setAdapter(adapter);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
