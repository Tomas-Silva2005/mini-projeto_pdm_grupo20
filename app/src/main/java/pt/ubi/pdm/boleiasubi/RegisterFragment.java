package pt.ubi.pdm.boleiasubi;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.google.android.material.textfield.TextInputEditText;

public class RegisterFragment extends Fragment {

    private AuthViewModel authViewModel;
    private TextInputEditText etName, etEmail, etPassword, etConfirmPassword;
    private Button btnRegister;

    public RegisterFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_register, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize ViewModel for UDF
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        etName = view.findViewById(R.id.et_name);
        etEmail = view.findViewById(R.id.et_email);
        etPassword = view.findViewById(R.id.et_password);
        etConfirmPassword = view.findViewById(R.id.et_confirm_password);
        btnRegister = view.findViewById(R.id.btn_register);

        // Observe state changes downwards
        authViewModel.getAuthState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;

            switch (state.getStatus()) {
                case IDLE:
                    btnRegister.setEnabled(true);
                    break;
                case LOADING:
                    btnRegister.setEnabled(false);
                    break;
                case SUCCESS:
                    btnRegister.setEnabled(true);
                    Toast.makeText(requireContext(), "Registo efetuado com sucesso! Faça login.", Toast.LENGTH_LONG).show();
                    Navigation.findNavController(view).navigate(R.id.action_register_to_login);
                    authViewModel.resetState();
                    break;
                case ERROR:
                    btnRegister.setEnabled(true);
                    String errorMsg = state.getErrorMessage() != null ? state.getErrorMessage() : "Erro no registo";
                    Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_LONG).show();
                    break;
            }
        });

        // Send events upwards
        btnRegister.setOnClickListener(v -> {
            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
            String confirmPassword = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString() : "";
            authViewModel.register(name, email, password, confirmPassword);
        });

        view.findViewById(R.id.btn_back).setOnClickListener(v ->
                Navigation.findNavController(v).navigateUp()
        );

        view.findViewById(R.id.tv_login_link).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_register_to_login)
        );
    }
}
