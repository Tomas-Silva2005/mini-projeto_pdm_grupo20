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

public class PublishScheduleFragment extends Fragment {

    public PublishScheduleFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_publish_schedule, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.btn_back).setOnClickListener(v ->
                Navigation.findNavController(v).navigateUp()
        );

        view.findViewById(R.id.btn_publish_trip).setOnClickListener(v -> {
            Toast.makeText(requireContext(), "Viagem publicada com sucesso!", Toast.LENGTH_SHORT).show();
            Navigation.findNavController(v).navigate(R.id.action_publishSchedule_to_myTrips);
        });
    }
}