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
import pt.ubi.pdm.boleiasubi.databinding.FragmentVerifyEmailBinding;

public class VerifyEmailFragment extends Fragment {

    public VerifyEmailFragment() {
        super(R.layout.fragment_verify_email);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentVerifyEmailBinding binding = FragmentVerifyEmailBinding.bind(view);
        NavController nav = NavHostFragment.findNavController(this);
        Bundle args = getArguments();
        String email = args == null ? null : args.getString("email");
        binding.verifyEmail.setText(email);
        binding.btnBack.setOnClickListener(v -> nav.navigateUp());
        binding.correctEmail.setOnClickListener(v -> nav.navigateUp());

        binding.confirmCode.setEnabled(true);
        binding.resendCode.setEnabled(true);

        binding.confirmCode.setOnClickListener(v -> {
            Toast.makeText(requireContext(), "E-mail verificado com sucesso!", Toast.LENGTH_LONG).show();
            nav.popBackStack(R.id.loginFragment, false);
        });

        binding.resendCode.setOnClickListener(v -> {
            Toast.makeText(requireContext(), "Novo código de verificação enviado para " + email, Toast.LENGTH_LONG).show();
        });
    }
}
