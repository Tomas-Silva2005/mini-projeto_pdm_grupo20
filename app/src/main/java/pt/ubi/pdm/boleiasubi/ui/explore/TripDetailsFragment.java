package pt.ubi.pdm.boleiasubi.ui.explore;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import pt.ubi.pdm.boleiasubi.R;
import pt.ubi.pdm.boleiasubi.databinding.FragmentTripDetailsBinding;

public class TripDetailsFragment extends Fragment {

    public TripDetailsFragment() {
        super(R.layout.fragment_trip_details);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentTripDetailsBinding binding = FragmentTripDetailsBinding.bind(view);
        binding.btnBack.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
    }
}
