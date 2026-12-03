package pt.ubi.pdm.boleiasubi;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

public class SearchTripsFragment extends Fragment {

    public SearchTripsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search_trips, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.btn_profile_avatar).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_searchTrips_to_profile)
        );

        view.findViewById(R.id.btn_search).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_searchTrips_to_tripResults)
        );
    }
}