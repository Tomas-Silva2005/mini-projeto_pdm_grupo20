package pt.ubi.pdm.boleiasubi;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.google.android.material.textfield.TextInputEditText;

public class LoginFragment extends Fragment {

    private AuthViewModel authViewModel;
    private TextInputEditText etEmail, etPassword;
    private Button btnLogin;

    public LoginFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize ViewModel (Unidirectional Data Flow setup)
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        etEmail = view.findViewById(R.id.et_email);
        etPassword = view.findViewById(R.id.et_password);
        btnLogin = view.findViewById(R.id.btn_login);

        // Observe state changes downwards from ViewModel
        authViewModel.getAuthState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            switch (state.getStatus()) {
                case IDLE:
                    btnLogin.setEnabled(true);
                    break;
                case LOADING:
                    btnLogin.setEnabled(false);
                    // Optional: show loading indicator
                    break;
                case SUCCESS:
                    btnLogin.setEnabled(true);
                    Toast.makeText(requireContext(), "Login efetuado com sucesso!", Toast.LENGTH_SHORT).show();
                    Navigation.findNavController(view).navigate(R.id.action_login_to_searchTrips);
                    authViewModel.resetState();
                    break;
                case ERROR:
                    btnLogin.setEnabled(true);
                    String errorMsg = state.getErrorMessage() != null ? state.getErrorMessage() : "Erro desconhecido";
                    Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_LONG).show();
                    break;
            }
        });

        // Send events upwards to ViewModel
        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
            authViewModel.login(email, password);
        });

        view.findViewById(R.id.tv_register_link).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_login_to_register)
        );

        view.findViewById(R.id.tv_forgot_password).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_login_to_forgotPassword)
        );
    }
}
