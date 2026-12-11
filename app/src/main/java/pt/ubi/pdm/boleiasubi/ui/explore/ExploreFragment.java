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
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import pt.ubi.pdm.boleiasubi.data.local.UserSessionManager;

import pt.ubi.pdm.boleiasubi.R;
import pt.ubi.pdm.boleiasubi.data.model.Trip;
import pt.ubi.pdm.boleiasubi.data.remote.GeoRepository;
import pt.ubi.pdm.boleiasubi.data.remote.SupabaseRepository;
import pt.ubi.pdm.boleiasubi.ui.common.AddressAutocompleteHelper;
import pt.ubi.pdm.boleiasubi.databinding.FragmentExploreBinding;

public class ExploreFragment extends Fragment {

    private FragmentExploreBinding binding;
    private int searchVersion;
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

    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) performTextSearch(binding.getRoot());
    }

    private void performTextSearch(View view) {
        String originStr = binding.routeFields.origin.getText() != null ? binding.routeFields.origin.getText().toString().trim().toLowerCase(Locale.ROOT) : "";
        String destStr = binding.routeFields.destination.getText() != null ? binding.routeFields.destination.getText().toString().trim().toLowerCase(Locale.ROOT) : "";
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

        FragmentExploreBinding current = binding;
        int version = ++searchVersion;
        UserSessionManager.AuthSession session = new UserSessionManager(requireContext()).getAuthSession();
        if (session == null) {
            binding.emptyResults.setText(R.string.trips_sign_in_again);
            binding.emptyResults.setVisibility(View.VISIBLE);
            binding.results.setVisibility(View.GONE);
            return;
        }
        supabaseRepository.fetchTrips(session.accessToken, new SupabaseRepository.DataCallback<List<Trip>>() {
            @Override
            public void onSuccess(List<Trip> allTrips) {
                if (binding != current || version != searchVersion) return;
                binding.emptyResults.setText(R.string.explore_empty_normal);
                if (allTrips == null || allTrips.isEmpty()) {
                    binding.emptyResults.setVisibility(View.VISIBLE);
                    binding.results.setVisibility(View.GONE);
                    return;
                }

                List<Trip> filtered = new ArrayList<>();
                for (Trip trip : allTrips) {
                    String orig = trip.getOrigin() != null ? trip.getOrigin().toLowerCase(Locale.ROOT) : "";
                    String dest = trip.getDestination() != null ? trip.getDestination().toLowerCase(Locale.ROOT) : "";
                    String tripDate = trip.getDate() != null ? trip.getDate() : "";

                    boolean matchOrigin = originStr.isEmpty() || orig.contains(originStr);
                    boolean matchDest = destStr.isEmpty() || dest.contains(destStr);
                    boolean matchDate = dateStr.isEmpty() || tripDate.contains(dateStr);

                    if (trip.getAvailableSeats() > 0 && matchOrigin && matchDest && matchDate) {
                        filtered.add(trip);
                    }
                }

                if (filtered.isEmpty()) {
                    binding.emptyResults.setVisibility(View.VISIBLE);
                    binding.results.setVisibility(View.GONE);
                } else {
                    binding.emptyResults.setVisibility(View.GONE);
                    binding.results.setVisibility(View.VISIBLE);
                    sortByDeparture(filtered);
                    setupAdapter(filtered);
                }
            }

            @Override
            public void onError(String error) {
                if (binding != current || version != searchVersion) return;
                binding.emptyResults.setText(error);
                binding.emptyResults.setVisibility(View.VISIBLE);
                binding.results.setVisibility(View.GONE);
            }
        });
    }

    private void sortByDeparture(List<Trip> trips) {
        LocalDateTime now = LocalDateTime.now();
        Comparator<LocalDateTime> departureOrder = Comparator
                .comparing((LocalDateTime departure) -> departure.isBefore(now))
                .thenComparing(Comparator.naturalOrder());
        trips.sort(Comparator.comparing(this::departureOf, Comparator.nullsLast(departureOrder)));
    }

    @Nullable
    private LocalDateTime departureOf(Trip trip) {
        String date = trip.getDate();
        String time = trip.getDepartureTime();
        if (date == null || time == null) return null;

        String clock = time.trim();
        if (clock.indexOf(':') == 1) clock = "0" + clock;
        try {
            return LocalDateTime.of(LocalDate.parse(date.trim()), LocalTime.parse(clock));
        } catch (DateTimeParseException invalid) {
            return null;
        }
    }

    private void setupAdapter(List<Trip> trips) {
        TripAdapter adapter = new TripAdapter(
                trips,
                Trip::getAvailableSeats,
                trip -> null,
                trip -> {
                    Bundle args = new Bundle();
                    if (trip.getId() == null) return;
                    args.putString("tripId", trip.getId());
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
