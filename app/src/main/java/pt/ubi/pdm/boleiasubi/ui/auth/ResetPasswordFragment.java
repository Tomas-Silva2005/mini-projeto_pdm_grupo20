package pt.ubi.pdm.boleiasubi.ui.auth;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import pt.ubi.pdm.boleiasubi.R;
import pt.ubi.pdm.boleiasubi.databinding.FragmentResetPasswordBinding;

public class ResetPasswordFragment extends Fragment {

    public ResetPasswordFragment() {
        super(R.layout.fragment_reset_password);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentResetPasswordBinding binding = FragmentResetPasswordBinding.bind(view);
        NavController nav = NavHostFragment.findNavController(this);
        binding.btnBack.setOnClickListener(v -> nav.navigateUp());
        binding.tvBackToLogin.setOnClickListener(v -> nav.popBackStack(R.id.loginFragment, false));
        binding.btnResetPassword.setEnabled(false);
    }
}
