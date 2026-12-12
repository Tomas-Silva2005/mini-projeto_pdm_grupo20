package pt.ubi.pdm.boleiasubi.ui.mytrips;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import java.util.List;

import pt.ubi.pdm.boleiasubi.R;
import pt.ubi.pdm.boleiasubi.data.local.UserSessionManager;
import pt.ubi.pdm.boleiasubi.data.model.RideRequest;
import pt.ubi.pdm.boleiasubi.data.remote.SupabaseRepository;
import pt.ubi.pdm.boleiasubi.databinding.FragmentMyTripsBinding;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import com.google.android.material.tabs.TabLayout;
import pt.ubi.pdm.boleiasubi.data.model.Trip;
import pt.ubi.pdm.boleiasubi.ui.explore.TripAdapter;
import pt.ubi.pdm.boleiasubi.ui.explore.TripDetailsFragment;
public class MyTripsFragment extends Fragment {
    private final SupabaseRepository repository = new SupabaseRepository();

    public MyTripsFragment() {
        super(R.layout.fragment_my_trips);
    }

    private boolean driverTab;
    private int loadVersion;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentMyTripsBinding binding = FragmentMyTripsBinding.bind(view);
        getParentFragmentManager().setFragmentResultListener("rideRequestUpdated", getViewLifecycleOwner(),
                (key, result) -> loadTrips(binding));
        driverTab = savedInstanceState != null && savedInstanceState.getBoolean("driverTab");
        binding.tabs.selectTab(binding.tabs.getTabAt(driverTab ? 1 : 0));
        binding.tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                driverTab = tab.getPosition() == 1;
                loadTrips(binding);
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTrips(FragmentMyTripsBinding.bind(requireView()));
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putBoolean("driverTab", driverTab);
        super.onSaveInstanceState(outState);
    }

    private boolean current(FragmentMyTripsBinding binding, int version) {
        return getView() == binding.getRoot() && loadVersion == version;
    }

    private void loadTrips(FragmentMyTripsBinding binding) {
        int version = ++loadVersion;
        binding.trips.setAdapter(null);
        binding.emptyState.setVisibility(View.VISIBLE);
        binding.emptyState.setText(R.string.trips_loading);
        UserSessionManager.AuthSession session = new UserSessionManager(requireContext()).getAuthSession();
        if (session == null) {
            binding.emptyState.setText(R.string.trips_sign_in_again);
            return;
        }
        repository.fetchTrips(session.accessToken, new SupabaseRepository.DataCallback<List<Trip>>() {
            @Override
            public void onSuccess(List<Trip> data) {
                if (!current(binding, version)) return;
                if (driverTab) {
                    List<Trip> owned = new ArrayList<>();
                    for (Trip trip : data) {
                        if (session.userId.equals(trip.getDriverId())) owned.add(trip);
                    }
                    display(binding, owned, new LinkedHashMap<>());
                } else {
                    loadPassengerTrips(binding, session, data, version);
                }
            }

            @Override
            public void onError(String error) {
                if (current(binding, version)) binding.emptyState.setText(error);
            }
        });
    }

    private void loadPassengerTrips(FragmentMyTripsBinding binding, UserSessionManager.AuthSession session,
                                    List<Trip> trips, int version) {
        repository.fetchRequests(session.accessToken, null, session.userId, new SupabaseRepository.DataCallback<List<RideRequest>>() {
            @Override
            public void onSuccess(List<RideRequest> data) {
                if (!current(binding, version)) return;
                Map<String, RideRequest.Status> statuses = new LinkedHashMap<>();
                for (RideRequest request : data) {
                    statuses.putIfAbsent(request.getTripId(), request.getStatus());
                }
                List<Trip> requested = new ArrayList<>();
                for (Trip trip : trips) {
                    if (statuses.containsKey(trip.getId())) requested.add(trip);
                }
                display(binding, requested, statuses);
            }

            @Override
            public void onError(String error) {
                if (current(binding, version)) binding.emptyState.setText(error);
            }
        });
    }

    private void display(FragmentMyTripsBinding binding, List<Trip> trips, Map<String, RideRequest.Status> statuses) {
        binding.emptyState.setText(driverTab ? R.string.driver_empty : R.string.passenger_empty);
        binding.emptyState.setVisibility(trips.isEmpty() ? View.VISIBLE : View.GONE);
        binding.trips.setAdapter(new TripAdapter(trips, Trip::getAvailableSeats,
                trip -> driverTab ? getString(R.string.status_published)
                        : getString(TripDetailsFragment.statusLabel(statuses.get(trip.getId()))),
                trip -> openTrip(trip, R.id.tripDetailsFragment),
                driverTab ? trip -> openTrip(trip, R.id.tripRequestsSheet) : null));
    }

    private void openTrip(Trip trip, int destination) {
        Bundle args = new Bundle();
        args.putString("tripId", trip.getId());
        if (destination == R.id.tripRequestsSheet) {
            args.putString("tripRoute", getString(R.string.trip_route_format, trip.getOrigin(), trip.getDestination()));
        }
        NavHostFragment.findNavController(this).navigate(destination, args);
    }
}
