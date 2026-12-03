package pt.ubi.pdm.boleiasubi;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

public class ResetPasswordFragment extends Fragment {

    public ResetPasswordFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_reset_password, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.btn_back).setOnClickListener(v ->
                Navigation.findNavController(v).navigateUp()
        );

        view.findViewById(R.id.tv_back_to_login).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_resetPassword_to_login)
        );

        view.findViewById(R.id.btn_reset_password).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_resetPassword_to_login)
        );
    }
}