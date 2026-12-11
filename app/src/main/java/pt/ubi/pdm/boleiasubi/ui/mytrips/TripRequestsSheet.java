package pt.ubi.pdm.boleiasubi.ui.mytrips;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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
        UserSessionManager.AuthSession session = new UserSessionManager(requireContext()).getAuthSession();
        if (session == null) {
            binding.emptyState.setText(R.string.trips_sign_in_again);
            return;
        }
        loadRequests(binding, session);
    }

    private void loadRequests(SheetTripRequestsBinding binding, UserSessionManager.AuthSession session) {
        binding.emptyState.setVisibility(View.VISIBLE);
        binding.emptyState.setText(R.string.trips_loading);
        String tripId = requireArguments().getString("tripId");
        repository.fetchRequests(session.accessToken, tripId, null, new SupabaseRepository.DataCallback<List<RideRequest>>() {
            @Override
            public void onSuccess(List<RideRequest> data) {
                if (getView() != binding.getRoot()) return;
                binding.emptyState.setText(R.string.empty_requests_title);
                binding.emptyState.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
                binding.requests.setAdapter(new RideRequestAdapter(data, () -> !deciding,
                        (request, status) -> decide(binding, session, request, status)));
            }

            @Override
            public void onError(String error) {
                if (getView() == binding.getRoot()) binding.emptyState.setText(error);
            }
        });
    }

    private void decide(SheetTripRequestsBinding binding, UserSessionManager.AuthSession session,
                        RideRequest request, RideRequest.Status status) {
        if (deciding) return;
        deciding = true;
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
                    binding.emptyState.setVisibility(View.VISIBLE);
                    binding.emptyState.setText(error);
                    if (binding.requests.getAdapter() != null) {
                        binding.requests.getAdapter().notifyDataSetChanged();
                    }
                }
            }
        });
    }
}
