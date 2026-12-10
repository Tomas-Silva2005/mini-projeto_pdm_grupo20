package pt.ubi.pdm.boleiasubi.ui.explore;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import pt.ubi.pdm.boleiasubi.R;
import pt.ubi.pdm.boleiasubi.data.local.UserSessionManager;
import pt.ubi.pdm.boleiasubi.data.model.Trip;
import pt.ubi.pdm.boleiasubi.data.remote.SupabaseRepository;
import pt.ubi.pdm.boleiasubi.databinding.FragmentExploreBinding;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ExploreFragment extends Fragment {
    private int loadVersion;

    public ExploreFragment() {
        super(R.layout.fragment_explore);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentExploreBinding binding = FragmentExploreBinding.bind(view);
        binding.btnProfileAvatar.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.profileFragment));
        binding.btnSearch.setOnClickListener(v -> loadTrips(binding));
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTrips(FragmentExploreBinding.bind(requireView()));
    }

    private void loadTrips(FragmentExploreBinding binding) {
        String date = binding.date.getText().toString().trim();
        if (!date.isEmpty()) {
            try {
                LocalDate.parse(date);
            } catch (DateTimeParseException invalid) {
                binding.dateLayout.setError(getString(R.string.date_invalid));
                return;
            }
        }
        binding.dateLayout.setError(null);
        String origin = binding.routeFields.origin.getText().toString().trim();
        String destination = binding.routeFields.destination.getText().toString().trim();
        int version = ++loadVersion;
        binding.btnSearch.setEnabled(false);
        binding.results.setAdapter(null);
        binding.emptyResults.setVisibility(View.VISIBLE);
        binding.emptyResults.setText(R.string.trips_loading);
        UserSessionManager.AuthSession session = new UserSessionManager(requireContext()).getAuthSession();
        if (session == null) {
            binding.btnSearch.setEnabled(true);
            binding.emptyResults.setText(R.string.trips_sign_in_again);
            return;
        }
        new SupabaseRepository().fetchTrips(session.accessToken, new SupabaseRepository.DataCallback<List<Trip>>() {
            @Override
            public void onSuccess(List<Trip> trips) {
                if (getView() != binding.getRoot() || version != loadVersion) return;
                List<Trip> matches = new ArrayList<>();
                for (Trip trip : trips) {
                    if (trip.getId() != null && contains(trip.getOrigin(), origin)
                            && contains(trip.getDestination(), destination)
                            && (date.isEmpty() || date.equals(trip.getDate()))) {
                        matches.add(trip);
                    }
                }
                binding.btnSearch.setEnabled(true);
                binding.emptyResults.setVisibility(matches.isEmpty() ? View.VISIBLE : View.GONE);
                binding.emptyResults.setText(R.string.empty_results_title);
                binding.results.setAdapter(new TripAdapter(matches, Trip::getAvailableSeats, trip -> null,
                        trip -> {
                            Bundle args = new Bundle();
                            args.putString("tripId", trip.getId());
                            NavHostFragment.findNavController(ExploreFragment.this)
                                    .navigate(R.id.tripDetailsFragment, args);
                        }, null));
            }

            @Override
            public void onError(String error) {
                if (getView() != binding.getRoot() || version != loadVersion) return;
                binding.btnSearch.setEnabled(true);
                binding.emptyResults.setText(error);
            }
        });
    }

    private boolean contains(String value, String filter) {
        return filter.isEmpty() || (value != null
                && value.toLowerCase(Locale.ROOT).contains(filter.toLowerCase(Locale.ROOT)));
    }
}
