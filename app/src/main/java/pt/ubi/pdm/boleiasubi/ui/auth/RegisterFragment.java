package pt.ubi.pdm.boleiasubi.ui.auth;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import pt.ubi.pdm.boleiasubi.R;
import pt.ubi.pdm.boleiasubi.databinding.FragmentRegisterBinding;

import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

public class RegisterFragment extends Fragment {

    public RegisterFragment() {
        super(R.layout.fragment_register);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentRegisterBinding binding = FragmentRegisterBinding.bind(view);
        NavController nav = NavHostFragment.findNavController(this);
        binding.btnBack.setOnClickListener(v -> nav.navigateUp());
        binding.tvLoginLink.setOnClickListener(v -> nav.popBackStack(R.id.loginFragment, false));

        binding.btnRegister.setOnClickListener(v -> {
            String name = binding.etName.getText().toString().trim();
            String email = binding.etEmail.getText().toString().trim();
            String password = binding.etPassword.getText().toString();
            String confirmation = binding.etConfirmPassword.getText().toString();

            AuthViewModel auth = new ViewModelProvider(this).get(AuthViewModel.class);
            if (!auth.getAuthState().hasObservers()) {
                auth.getAuthState().observe(getViewLifecycleOwner(), state -> {
                    binding.btnRegister.setEnabled(state.getStatus() != AuthViewModel.AuthStatus.LOADING);
                    if (state.getStatus() == AuthViewModel.AuthStatus.SUCCESS) {
                        auth.resetState();
                        Toast.makeText(requireContext(), R.string.register_complete, Toast.LENGTH_LONG).show();
                        nav.popBackStack(R.id.loginFragment, false);
                    } else if (state.getStatus() == AuthViewModel.AuthStatus.ERROR) {
                        binding.etConfirmPasswordLayout.setError(state.getErrorMessage());
                    }
                });
            }
            binding.etConfirmPasswordLayout.setError(null);
            auth.register(name, email, password, confirmation);
        });
    }
}
