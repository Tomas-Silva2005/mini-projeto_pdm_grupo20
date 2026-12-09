package pt.ubi.pdm.boleiasubi.ui.auth;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import pt.ubi.pdm.boleiasubi.MainActivity;
import pt.ubi.pdm.boleiasubi.R;
import pt.ubi.pdm.boleiasubi.databinding.FragmentLoginBinding;

import androidx.lifecycle.ViewModelProvider;

public class LoginFragment extends Fragment {

    public LoginFragment() {
        super(R.layout.fragment_login);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentLoginBinding binding = FragmentLoginBinding.bind(view);
        MainActivity activity = (MainActivity) requireActivity();
        NavController nav = NavHostFragment.findNavController(this);
        binding.btnLogin.setOnClickListener(v -> {
            AuthViewModel auth = new ViewModelProvider(this).get(AuthViewModel.class);
            if (!auth.getAuthState().hasObservers()) {
                auth.getAuthState().observe(getViewLifecycleOwner(), state -> {
                    binding.btnLogin.setEnabled(state.getStatus() != AuthViewModel.AuthStatus.LOADING);
                    if (state.getStatus() == AuthViewModel.AuthStatus.SUCCESS) {
                        auth.resetState();
                        activity.enterExplore();
                    } else if (state.getStatus() == AuthViewModel.AuthStatus.ERROR) {
                        binding.etPasswordLayout.setError(state.getErrorMessage());
                    }
                });
            }
            binding.etPasswordLayout.setError(null);
            auth.login(binding.etEmail.getText().toString().trim(),
                    binding.etPassword.getText().toString());
        });
        binding.tvRegisterLink.setOnClickListener(v -> nav.navigate(R.id.registerFragment));
        binding.tvForgotPassword.setOnClickListener(v -> nav.navigate(R.id.forgotPasswordFragment));
    }
}
