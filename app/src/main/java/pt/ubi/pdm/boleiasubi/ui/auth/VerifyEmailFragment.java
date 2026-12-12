package pt.ubi.pdm.boleiasubi.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import pt.ubi.pdm.boleiasubi.R;
import pt.ubi.pdm.boleiasubi.data.remote.SupabaseRepository;
import pt.ubi.pdm.boleiasubi.databinding.FragmentVerifyEmailBinding;

public class VerifyEmailFragment extends Fragment {

    private SupabaseRepository supabaseRepository;

    public VerifyEmailFragment() {
        super(R.layout.fragment_verify_email);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        supabaseRepository = new SupabaseRepository();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentVerifyEmailBinding binding = FragmentVerifyEmailBinding.bind(view);
        NavController nav = NavHostFragment.findNavController(this);
        Bundle args = getArguments();
        String email = args == null ? null : args.getString("email");
        if (email == null || email.isEmpty()) {
            email = "o seu e-mail";
        }
        final String targetEmail = email;
        binding.verifyEmail.setText(targetEmail);
        binding.btnBack.setOnClickListener(v -> nav.navigateUp());
        binding.correctEmail.setOnClickListener(v -> nav.navigateUp());

        binding.confirmCode.setEnabled(true);
        binding.resendCode.setEnabled(true);

        binding.confirmCode.setOnClickListener(v -> {
            String code = binding.code.getText() != null ? binding.code.getText().toString().trim() : "";
            if (code.length() != 8) {
                binding.codeLayout.setError("O código OTP deve ter exatamente 8 dígitos.");
                return;
            }
            binding.codeLayout.setError(null);
            binding.confirmCode.setEnabled(false);

            supabaseRepository.verifyEmail(targetEmail, code, new SupabaseRepository.DataCallback<Boolean>() {
                @Override
                public void onSuccess(Boolean data) {
                    if (!isAdded()) return;
                    Toast.makeText(requireContext(), "E-mail verificado com sucesso!", Toast.LENGTH_LONG).show();
                    nav.popBackStack(R.id.loginFragment, false);
                }

                @Override
                public void onError(String error) {
                    if (!isAdded()) return;
                    binding.confirmCode.setEnabled(true);
                    binding.codeLayout.setError(error);
                }
            });
        });

        binding.resendCode.setOnClickListener(v -> {
            binding.resendCode.setEnabled(false);
            supabaseRepository.resendVerificationCode(targetEmail, new SupabaseRepository.DataCallback<Boolean>() {
                @Override
                public void onSuccess(Boolean data) {
                    if (!isAdded()) return;
                    binding.resendCode.setEnabled(true);
                    Toast.makeText(requireContext(), "Novo código de 8 dígitos enviado para " + targetEmail, Toast.LENGTH_LONG).show();
                }

                @Override
                public void onError(String error) {
                    if (!isAdded()) return;
                    binding.resendCode.setEnabled(true);
                    Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}
