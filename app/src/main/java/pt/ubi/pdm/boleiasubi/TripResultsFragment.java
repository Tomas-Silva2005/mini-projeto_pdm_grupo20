package pt.ubi.pdm.boleiasubi;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class TripResultsFragment extends Fragment {

    public TripResultsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_trip_results, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.btn_back).setOnClickListener(v ->
                Navigation.findNavController(v).navigateUp()
        );

        RecyclerView rvResults = view.findViewById(R.id.rv_trip_results);
        View emptyState = view.findViewById(R.id.layout_empty_state);

        List<Trip> mockTrips = new ArrayList<>();
        mockTrips.add(new Trip("1", "João Silva", "Engenharia Informática", "4.9",
                "Pólo I", "Pólo III - Ciências da Saúde", "08:30", "08:45",
                "Hoje, 24 Maio", 2, "Grátis", "2 lugares vagos",
                "Paragem de autocarro do Pólo I"));
        mockTrips.add(new Trip("2", "Ana Martins", "Medicina", "4.8",
                "Pólo I", "Quinta da Caldeira", "09:15", "09:30",
                "Hoje, 24 Maio", 3, "1,50 €", "3 lugares vagos",
                "Entrada principal do Pólo I"));
        mockTrips.add(new Trip("3", "Pedro Costa", "Design de Moda", "5.0",
                "Fundão (Estação)", "Pólo I", "07:45", "08:15",
                "Hoje, 24 Maio", 1, "2,00 €", "1 lugar vago",
                "Junto à rotunda do Fundão"));

        if (mockTrips.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            rvResults.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            rvResults.setVisibility(View.VISIBLE);
            TripAdapter adapter = new TripAdapter(mockTrips, trip ->
                    Navigation.findNavController(view).navigate(R.id.action_tripResults_to_tripDetails)
            );
            rvResults.setAdapter(adapter);
        }
    }
}