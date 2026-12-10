package pt.ubi.pdm.boleiasubi.ui.explore;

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
import pt.ubi.pdm.boleiasubi.databinding.FragmentTripDetailsBinding;
import pt.ubi.pdm.boleiasubi.data.model.Trip;
public class TripDetailsFragment extends Fragment {
    private final SupabaseRepository repository = new SupabaseRepository();

    public TripDetailsFragment() {
        super(R.layout.fragment_trip_details);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentTripDetailsBinding binding = FragmentTripDetailsBinding.bind(view);
        binding.btnBack.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        String tripId = requireArguments().getString("tripId");
        UserSessionManager.AuthSession session = new UserSessionManager(requireContext()).getAuthSession();
        if (session == null) {
            binding.message.setText(R.string.trips_sign_in_again);
            return;
        }

        binding.message.setText(R.string.trips_loading);
        repository.fetchTrips(session.accessToken, new SupabaseRepository.DataCallback<List<Trip>>() {
            @Override
            public void onSuccess(List<Trip> data) {
                if (getView() != view) return;
                for (Trip trip : data) {
                    if (trip.getId().equals(tripId)) {
                        showTrip(binding, trip, session);
                        return;
                    }
                }
                binding.message.setText(R.string.trip_unavailable);
            }

            @Override
            public void onError(String error) {
                if (getView() == view) binding.message.setText(error);
            }
        });
    }

    private void showTrip(FragmentTripDetailsBinding binding, Trip trip, UserSessionManager.AuthSession session) {
        binding.detailsCard.setVisibility(View.VISIBLE);
        binding.schedule.setText(getString(R.string.trip_schedule_format,
                trip.getDepartureTime(), TripAdapter.formatDate(requireContext(), trip)));
        binding.route.setText(getString(R.string.trip_route_format, trip.getOrigin(), trip.getDestination()));
        binding.meetingPoint.setText(trip.getMeetingPoint());
        binding.seats.setText(getResources().getQuantityString(R.plurals.seats_available,
                trip.getAvailableSeats(), trip.getAvailableSeats()));
        binding.price.setText(getString(R.string.trip_price_format, trip.getPrice()));
        binding.message.setVisibility(View.GONE);
        if (session.userId.equals(trip.getDriverId())) return;
        loadRequest(binding, trip, session);
    }

    private void loadRequest(FragmentTripDetailsBinding binding, Trip trip, UserSessionManager.AuthSession session) {
        binding.btnRequestSeat.setVisibility(View.VISIBLE);
        binding.btnRequestSeat.setEnabled(false);
        repository.fetchRequests(session.accessToken, trip.getId(), session.userId, new SupabaseRepository.DataCallback<List<RideRequest>>() {
            @Override
            public void onSuccess(List<RideRequest> data) {
                if (getView() != binding.getRoot()) return;
                if (!data.isEmpty()) {
                    showMessage(binding, getString(statusLabel(data.get(0).getStatus())));
                } else if (trip.getAvailableSeats() > 0) {
                    binding.btnRequestSeat.setEnabled(true);
                    binding.btnRequestSeat.setOnClickListener(v -> requestSeat(binding, trip, session));
                }
            }

            @Override
            public void onError(String error) {
                if (getView() == binding.getRoot()) showMessage(binding, error);
            }
        });
    }

    private void requestSeat(FragmentTripDetailsBinding binding, Trip trip, UserSessionManager.AuthSession session) {
        binding.btnRequestSeat.setEnabled(false);
        repository.requestRide(session.accessToken, trip.getId(), new SupabaseRepository.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                if (getView() == binding.getRoot()) {
                    showMessage(binding, getString(R.string.ride_request_sent));
                    loadRequest(binding, trip, session);
                }
            }

            @Override
            public void onError(String error) {
                if (getView() == binding.getRoot()) {
                    showMessage(binding, error);
                    binding.btnRequestSeat.setEnabled(true);
                }
            }
        });
    }

    public static int statusLabel(RideRequest.Status status) {
        switch (status) {
            case ACCEPTED: return R.string.status_accepted;
            case REJECTED: return R.string.status_rejected;
            default: return R.string.status_pending;
        }
    }

    private void showMessage(FragmentTripDetailsBinding binding, String text) {
        binding.message.setText(text);
        binding.message.setVisibility(View.VISIBLE);
    }
}
