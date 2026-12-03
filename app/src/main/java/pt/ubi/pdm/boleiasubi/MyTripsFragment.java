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
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.List;

public class MyTripsFragment extends Fragment {

    private RecyclerView rvMyTrips;
    private View emptyState;

    public MyTripsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_my_trips, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TabLayout tabLayout = view.findViewById(R.id.tab_layout_my_trips);
        rvMyTrips = view.findViewById(R.id.rv_my_trips);
        emptyState = view.findViewById(R.id.layout_empty_my_trips);

        showPassengerTrips(view);

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    showPassengerTrips(view);
                } else {
                    showDriverTrips(view);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void showPassengerTrips(View view) {
        List<Trip> passengerTrips = new ArrayList<>();
        passengerTrips.add(new Trip("101", "João Silva", "Engenharia Informática", "4.9",
                "Pólo I", "Pólo III - Saúde", "08:30", "08:45",
                "Hoje, 24 Maio", 2, "Grátis", "Aceite", "Ponto de Encontro Pólo I"));
        passengerTrips.add(new Trip("102", "Ana Martins", "Medicina", "4.8",
                "Pólo I", "Quinta da Caldeira", "09:15", "09:30",
                "Amanhã, 25 Maio", 3, "1,50 €", "Pendente", "Entrada Pólo I"));

        emptyState.setVisibility(View.GONE);
        rvMyTrips.setVisibility(View.VISIBLE);

        TripAdapter adapter = new TripAdapter(passengerTrips, trip ->
                Navigation.findNavController(view).navigate(R.id.action_myTrips_to_tripDetails)
        );
        rvMyTrips.setAdapter(adapter);
    }

    private void showDriverTrips(View view) {
        List<Trip> driverTrips = new ArrayList<>();
        driverTrips.add(new Trip("201", "Você (Condutor)", "O seu curso", "5.0",
                "Pólo I", "Pólo III", "08:30", "08:45",
                "Hoje, 24 Maio", 2, "Grátis", "2 pedidos pendentes", "Pólo I"));

        emptyState.setVisibility(View.GONE);
        rvMyTrips.setVisibility(View.VISIBLE);

        TripAdapter adapter = new TripAdapter(driverTrips,
                trip -> Navigation.findNavController(view).navigate(R.id.action_myTrips_to_tripDetails),
                trip -> Navigation.findNavController(view).navigate(R.id.action_myTrips_to_tripRequests),
                true
        );
        rvMyTrips.setAdapter(adapter);
    }
}