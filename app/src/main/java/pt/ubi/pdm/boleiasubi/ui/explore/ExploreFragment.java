package pt.ubi.pdm.boleiasubi.ui.explore;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import pt.ubi.pdm.boleiasubi.R;
import pt.ubi.pdm.boleiasubi.databinding.FragmentExploreBinding;

public class ExploreFragment extends Fragment {

    public ExploreFragment() {
        super(R.layout.fragment_explore);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentExploreBinding binding = FragmentExploreBinding.bind(view);
        binding.btnProfileAvatar.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.profileFragment));
        binding.btnSearch.setOnClickListener(v -> {
            String date = binding.date.getText().toString().trim();
            if (!date.isEmpty()) {
                try {
                    LocalDate.parse(date);
                } catch (DateTimeParseException invalid) {
                    binding.dateLayout.setError(getString(R.string.date_invalid));
                    return;
                }
            }

            binding.dateLayout.setError(null);
            WindowInsetsControllerCompat insets = ViewCompat.getWindowInsetsController(view);
            if (insets != null) {
                insets.hide(WindowInsetsCompat.Type.ime());
            }
        });
    }
}
