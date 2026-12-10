package pt.ubi.pdm.boleiasubi.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import pt.ubi.pdm.boleiasubi.R;
import pt.ubi.pdm.boleiasubi.databinding.FragmentForgotPasswordBinding;

public class ForgotPasswordFragment extends Fragment {

    public ForgotPasswordFragment() {
        super(R.layout.fragment_forgot_password);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentForgotPasswordBinding binding = FragmentForgotPasswordBinding.bind(view);
        NavController nav = NavHostFragment.findNavController(this);
        binding.btnBack.setOnClickListener(v -> nav.navigateUp());
        binding.tvBackToLogin.setOnClickListener(v -> nav.popBackStack(R.id.loginFragment, false));

        AuthViewModel viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.btnSendRecovery.setOnClickListener(v -> {
            String email = binding.etEmail.getText().toString().trim();
            viewModel.recoverPassword(email);
        });

        viewModel.getAuthState().observe(getViewLifecycleOwner(), state -> {
            if (state.getStatus() == AuthViewModel.AuthStatus.SUCCESS) {
                Toast.makeText(requireContext(), "E-mail de recuperação enviado com sucesso!", Toast.LENGTH_LONG).show();
                nav.popBackStack(R.id.loginFragment, false);
                viewModel.resetState();
            } else if (state.getStatus() == AuthViewModel.AuthStatus.ERROR) {
                Toast.makeText(requireContext(), state.getErrorMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
