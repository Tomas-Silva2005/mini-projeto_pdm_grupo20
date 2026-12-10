package pt.ubi.pdm.boleiasubi.ui.publish;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import pt.ubi.pdm.boleiasubi.R;
import pt.ubi.pdm.boleiasubi.data.model.Trip;
import pt.ubi.pdm.boleiasubi.data.remote.SupabaseRepository;
import pt.ubi.pdm.boleiasubi.databinding.FragmentPublishBinding;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import pt.ubi.pdm.boleiasubi.data.local.UserSessionManager;

public class PublishFragment extends Fragment {
    public PublishFragment() {
        super(R.layout.fragment_publish);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentPublishBinding binding = FragmentPublishBinding.bind(view);
        binding.btnPublishTrip.setOnClickListener(v -> submit(binding));
    }

    private void submit(FragmentPublishBinding binding) {
        UserSessionManager.AuthSession session = new UserSessionManager(requireContext()).getAuthSession();
        if (session == null) {
            binding.publishMessage.setText("Volta a iniciar sessão para publicar.");
            return;
        }
        String origin = binding.routeFields.origin.getText().toString().trim();
        String destination = binding.routeFields.destination.getText().toString().trim();
        String meeting = binding.meeting.getText().toString().trim();
        if (origin.isEmpty() || destination.isEmpty() || meeting.isEmpty()) {
            binding.publishMessage.setText(R.string.trip_publish_required);
            return;
        }
        String date;
        String time;
        int seats;
        String price = binding.price.getText().toString().trim().replace(',', '.');
        try {
            date = LocalDate.parse(binding.date.getText().toString().trim()).toString();
            time = LocalTime.parse(binding.time.getText().toString().trim()).toString();
            if (time.length() != 5) throw new IllegalArgumentException();
            seats = Integer.parseInt(binding.seats.getText().toString().trim());
            if (seats < 1 || (!price.isEmpty() && new BigDecimal(price).signum() < 0)) {
                throw new IllegalArgumentException();
            }
        } catch (RuntimeException invalid) {
            binding.publishMessage.setText(R.string.trip_publish_invalid);
            return;
        }

        Trip trip = new Trip(null, null, null, null, origin, destination, time, null,
                date, seats, price.isEmpty() ? null : price, null, meeting);
        binding.btnPublishTrip.setEnabled(false);
        binding.publishMessage.setText(R.string.trip_publishing);
        new SupabaseRepository().publishTrip(session.accessToken, session.userId, trip, new SupabaseRepository.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean ignored) {
                if (getView() != binding.getRoot()) return;
                android.widget.Toast.makeText(requireContext(), R.string.trip_published_live,
                        android.widget.Toast.LENGTH_SHORT).show();
                NavHostFragment.findNavController(PublishFragment.this).popBackStack(R.id.exploreFragment, false);
            }

            @Override
            public void onError(String error) {
                if (getView() != binding.getRoot()) return;
                binding.btnPublishTrip.setEnabled(true);
                binding.publishMessage.setText(error);
            }
        });
    }
}
