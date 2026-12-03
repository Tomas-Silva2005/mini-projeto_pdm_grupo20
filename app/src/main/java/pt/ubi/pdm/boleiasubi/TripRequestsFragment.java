package pt.ubi.pdm.boleiasubi;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class TripRequestsFragment extends Fragment {

    public TripRequestsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_trip_requests, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.btn_back).setOnClickListener(v ->
                Navigation.findNavController(v).navigateUp()
        );

        RecyclerView rvRequests = view.findViewById(R.id.rv_trip_requests);
        View emptyState = view.findViewById(R.id.layout_empty_requests);

        List<RideRequest> mockRequests = new ArrayList<>();
        mockRequests.add(new RideRequest("r1", "Carlos Eduardo", "Medicina • Pólo III", "Pendente"));
        mockRequests.add(new RideRequest("r2", "Beatriz Lima", "Design de Moda • Pólo I", "Pendente"));

        if (mockRequests.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            rvRequests.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            rvRequests.setVisibility(View.VISIBLE);

            RideRequestAdapter adapter = new RideRequestAdapter(mockRequests, new RideRequestAdapter.OnRequestActionListener() {
                @Override
                public void onAccept(RideRequest request) {
                    request.setStatus("Aceite");
                    Toast.makeText(requireContext(), "Pedido de " + request.getPassengerName() + " aceite!", Toast.LENGTH_SHORT).show();
                    rvRequests.getAdapter().notifyDataSetChanged();
                }

                @Override
                public void onDecline(RideRequest request) {
                    request.setStatus("Recusado");
                    Toast.makeText(requireContext(), "Pedido de " + request.getPassengerName() + " recusado.", Toast.LENGTH_SHORT).show();
                    rvRequests.getAdapter().notifyDataSetChanged();
                }
            });
            rvRequests.setAdapter(adapter);
        }
    }
}