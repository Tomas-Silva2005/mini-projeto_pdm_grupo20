package pt.ubi.pdm.boleiasubi;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.google.android.material.textfield.TextInputEditText;

public class EditProfileFragment extends Fragment {

    private UserDatabaseHelper dbHelper;
    private UserSessionManager sessionManager;
    private TextInputEditText etName, etCampus, etPhone;

    public EditProfileFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_edit_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new UserDatabaseHelper(requireContext());
        sessionManager = new UserSessionManager(requireContext());

        etName = view.findViewById(R.id.et_name);
        etCampus = view.findViewById(R.id.et_campus);
        etPhone = view.findViewById(R.id.et_phone);

        loadCurrentProfileData();

        view.findViewById(R.id.btn_back).setOnClickListener(v ->
                Navigation.findNavController(v).navigateUp()
        );

        view.findViewById(R.id.btn_save_changes).setOnClickListener(v -> {
            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String campus = etCampus.getText() != null ? etCampus.getText().toString().trim() : "";
            String phone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";

            if (name.isEmpty()) {
                Toast.makeText(requireContext(), "O nome não pode estar vazio.", Toast.LENGTH_SHORT).show();
                return;
            }

            String email = sessionManager.getLoggedInEmail();
            if (email != null) {
                boolean updated = dbHelper.updateUserProfile(email, name, campus, phone);
                if (updated) {
                    Toast.makeText(requireContext(), "Perfil atualizado e encriptado com sucesso!", Toast.LENGTH_SHORT).show();
                    Navigation.findNavController(v).navigateUp();
                } else {
                    Toast.makeText(requireContext(), "Erro ao atualizar o perfil.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void loadCurrentProfileData() {
        String email = sessionManager.getLoggedInEmail();
        if (email != null) {
            UserProfile profile = dbHelper.getUserProfile(email);
            if (profile != null) {
                if (etName != null && profile.getName() != null) etName.setText(profile.getName());
                if (etCampus != null && profile.getCampus() != null) etCampus.setText(profile.getCampus());
                if (etPhone != null && profile.getPhone() != null) etPhone.setText(profile.getPhone());
            }
        }
    }
}
