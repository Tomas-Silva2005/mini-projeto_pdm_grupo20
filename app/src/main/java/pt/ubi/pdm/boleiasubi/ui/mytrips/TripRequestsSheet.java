package pt.ubi.pdm.boleiasubi.ui.mytrips;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import java.util.List;

import pt.ubi.pdm.boleiasubi.R;
import pt.ubi.pdm.boleiasubi.data.local.UserSessionManager;
import pt.ubi.pdm.boleiasubi.data.model.RideRequest;
import pt.ubi.pdm.boleiasubi.data.remote.SupabaseRepository;
import pt.ubi.pdm.boleiasubi.databinding.SheetTripRequestsBinding;

public class TripRequestsSheet extends BottomSheetDialogFragment {
    private final SupabaseRepository repository = new SupabaseRepository();

    public TripRequestsSheet() {
        super(R.layout.sheet_trip_requests);
    }

    private boolean deciding;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        SheetTripRequestsBinding binding = SheetTripRequestsBinding.bind(view);
        binding.btnClose.setOnClickListener(v -> dismiss());
        String tripRoute = requireArguments().getString("tripRoute");
        if (tripRoute != null && !tripRoute.isEmpty()) {
            binding.tripRoute.setText(tripRoute);
            binding.tripRoute.setVisibility(View.VISIBLE);
        }
        UserSessionManager.AuthSession session = new UserSessionManager(requireContext()).getAuthSession();
        if (session == null) {
            showStatus(binding, getString(R.string.trips_sign_in_again), true);
            return;
        }
        loadRequests(binding, session);
    }

    private void loadRequests(SheetTripRequestsBinding binding, UserSessionManager.AuthSession session) {
        binding.requests.setAdapter(null);
        showStatus(binding, getString(R.string.ride_requests_loading), false);
        String tripId = requireArguments().getString("tripId");
        repository.fetchRequests(session.accessToken, tripId, null, new SupabaseRepository.DataCallback<List<RideRequest>>() {
            @Override
            public void onSuccess(List<RideRequest> data) {
                if (getView() != binding.getRoot()) return;
                if (data.isEmpty()) {
                    showStatus(binding, getString(R.string.empty_requests_desc), false);
                } else {
                    binding.emptyState.setVisibility(View.GONE);
                }
                binding.requests.setAdapter(new RideRequestAdapter(data, () -> !deciding,
                        (request, status) -> decide(binding, session, request, status)));
            }

            @Override
            public void onError(String error) {
                if (getView() != binding.getRoot()) return;
                showStatus(binding, error, true);
            }
        });
    }

    private void decide(SheetTripRequestsBinding binding, UserSessionManager.AuthSession session,
                        RideRequest request, RideRequest.Status status) {
        if (deciding) return;
        deciding = true;
        binding.emptyState.setVisibility(View.GONE);
        repository.decideRideRequest(session.accessToken, request.getId(),
                status == RideRequest.Status.ACCEPTED, new SupabaseRepository.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                deciding = false;
                if (getView() == binding.getRoot()) {
                    getParentFragmentManager().setFragmentResult("rideRequestUpdated", Bundle.EMPTY);
                    loadRequests(binding, session);
                }
            }

            @Override
            public void onError(String error) {
                deciding = false;
                if (getView() == binding.getRoot()) {
                    showStatus(binding, error, true);
                    RecyclerView.Adapter<?> adapter = binding.requests.getAdapter();
                    if (adapter != null) {
                        adapter.notifyItemRangeChanged(0, adapter.getItemCount());
                    }
                }
            }
        });
    }

    private void showStatus(SheetTripRequestsBinding binding, String message, boolean error) {
        binding.emptyState.setBackgroundTintList(ColorStateList.valueOf(
                requireContext().getColor(error ? R.color.status_rejected_bg : R.color.blue_tint)));
        binding.emptyState.setTextColor(
                requireContext().getColor(error ? R.color.status_rejected : R.color.on_blue_tint));
        binding.emptyState.setText(message);
        binding.emptyState.setVisibility(View.VISIBLE);
    }
}
