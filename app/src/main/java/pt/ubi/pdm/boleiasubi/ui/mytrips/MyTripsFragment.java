package pt.ubi.pdm.boleiasubi.ui.mytrips;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.tabs.TabLayout;

import pt.ubi.pdm.boleiasubi.R;
import pt.ubi.pdm.boleiasubi.databinding.FragmentMyTripsBinding;

public class MyTripsFragment extends Fragment {

    private static final String DRIVER_TAB = "driverTab";
    private boolean driverTab;

    public MyTripsFragment() {
        super(R.layout.fragment_my_trips);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentMyTripsBinding binding = FragmentMyTripsBinding.bind(view);

        driverTab = savedInstanceState != null && savedInstanceState.getBoolean(DRIVER_TAB);
        binding.tabs.selectTab(binding.tabs.getTabAt(driverTab ? 1 : 0));
        binding.emptyState.setText(driverTab ? R.string.driver_empty : R.string.passenger_empty);
        binding.tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                driverTab = tab.getPosition() == 1;
                binding.emptyState.setText(driverTab ? R.string.driver_empty : R.string.passenger_empty);
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putBoolean(DRIVER_TAB, driverTab);
        super.onSaveInstanceState(outState);
    }
}
