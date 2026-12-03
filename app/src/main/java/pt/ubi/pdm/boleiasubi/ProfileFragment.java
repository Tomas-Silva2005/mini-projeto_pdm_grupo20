package pt.ubi.pdm.boleiasubi;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

public class ProfileFragment extends Fragment {

    private UserDatabaseHelper dbHelper;
    private UserSessionManager sessionManager;
    private TextView tvName, tvEmail, tvCampus, tvCourse, tvPhone;

    public ProfileFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new UserDatabaseHelper(requireContext());
        sessionManager = new UserSessionManager(requireContext());

        tvName = view.findViewById(R.id.tv_profile_name);
        tvEmail = view.findViewById(R.id.tv_profile_email);
        tvCampus = view.findViewById(R.id.tv_profile_campus);
        tvCourse = view.findViewById(R.id.tv_profile_course);
        tvPhone = view.findViewById(R.id.tv_profile_phone);

        loadUserProfile();

        view.findViewById(R.id.btn_back).setOnClickListener(v ->
                Navigation.findNavController(v).navigateUp()
        );

        view.findViewById(R.id.btn_edit_profile).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_profile_to_editProfile)
        );

        view.findViewById(R.id.btn_logout).setOnClickListener(v -> {
            sessionManager.logout();
            Navigation.findNavController(v).navigate(R.id.action_profile_to_login);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserProfile();
    }

    private void loadUserProfile() {
        String email = sessionManager.getLoggedInEmail();
        if (email != null) {
            UserProfile profile = dbHelper.getUserProfile(email);
            if (profile != null) {
                tvName.setText(profile.getName());
                tvEmail.setText(profile.getEmail());
                tvCampus.setText(profile.getCampus() != null ? profile.getCampus() : "Pólo I");
                tvCourse.setText(profile.getCourse() != null ? profile.getCourse() : "Engenharia Informática");
                tvPhone.setText(profile.getPhone() != null ? profile.getPhone() : "+351 ...");
            }
        }
    }
}
