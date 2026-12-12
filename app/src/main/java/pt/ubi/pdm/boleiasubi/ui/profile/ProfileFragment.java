package pt.ubi.pdm.boleiasubi.ui.profile;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import java.util.Locale;

import pt.ubi.pdm.boleiasubi.MainActivity;
import pt.ubi.pdm.boleiasubi.R;
import pt.ubi.pdm.boleiasubi.data.local.UserSessionManager;
import pt.ubi.pdm.boleiasubi.data.model.UserProfile;
import pt.ubi.pdm.boleiasubi.data.remote.SupabaseRepository;
import pt.ubi.pdm.boleiasubi.databinding.FragmentProfileBinding;

public class ProfileFragment extends Fragment {

    private static final String EDITING = "editing";
    private boolean editing;
    private UserProfile displayedProfile;
    private SupabaseRepository supabaseRepository;

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        supabaseRepository = new SupabaseRepository();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentProfileBinding binding = FragmentProfileBinding.bind(view);
        MainActivity activity = (MainActivity) requireActivity();
        NavController nav = NavHostFragment.findNavController(this);

        UserSessionManager session = new UserSessionManager(requireContext());
        String email = session.getLoggedInEmail();
        if (email == null) {
            activity.returnToLogin();
            return;
        }

        binding.profileEmail.setText(email);
        binding.btnLogout.setOnClickListener(v -> {
            session.logout();
            activity.returnToLogin();
        });
        binding.btnBack.setOnClickListener(v -> nav.navigateUp());

        String[] ubiCampuses = new String[]{
                "Pólo I - Engenharia e Artes",
                "Pólo II - Ciências Sociais e Humanas",
                "Pólo IV - Ciências da Saúde",
                "Faculdade de Engenharia",
                "Faculdade de Ciências",
                "Faculdade de Artes e Letras",
                "Faculdade de Ciências Sociais e Humanas",
                "Faculdade de Ciências da Saúde"
        };
        ArrayAdapter<String> campusAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                ubiCampuses
        );
        binding.etCampus.setAdapter(campusAdapter);
        binding.etCampus.setThreshold(1);
        binding.etCampus.setOnClickListener(v -> {
            if (!binding.etCampus.isPopupShowing()) {
                binding.etCampus.showDropDown();
            }
        });

        supabaseRepository.fetchUserProfile(email, new SupabaseRepository.DataCallback<UserProfile>() {
            @Override
            public void onSuccess(UserProfile profile) {
                if (!isAdded()) return;
                renderProfile(binding, profile);
                binding.btnEditProfile.setVisibility(View.VISIBLE);
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                UserProfile emptyProfile = new UserProfile(null, email, null, null, null);
                renderProfile(binding, emptyProfile);
                binding.btnEditProfile.setVisibility(View.VISIBLE);
                binding.profileDetails.setVisibility(View.VISIBLE);
            }
        });

        OnBackPressedCallback cancelEdit = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                setEditing(binding, false, this);
            }
        };
        activity.getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), cancelEdit);
        binding.btnBack.setOnClickListener(v -> {
            if (editing) {
                cancelEdit.handleOnBackPressed();
            } else {
                nav.navigateUp();
            }
        });
        binding.btnCancel.setOnClickListener(v -> cancelEdit.handleOnBackPressed());
        binding.btnEditProfile.setOnClickListener(v -> {
            if (displayedProfile != null) {
                binding.etName.setText(displayedProfile.getName());
                binding.etCampus.setText(displayedProfile.getCampus());
                binding.etCourse.setText(displayedProfile.getCourse());
                binding.etPhone.setText(displayedProfile.getPhone());
            }
            binding.message.setVisibility(View.GONE);
            setEditing(binding, true, cancelEdit);
        });
        binding.btnSaveChanges.setOnClickListener(v -> {
            String name = binding.etName.getText().toString().trim();
            String campus = binding.etCampus.getText().toString().trim();
            String course = binding.etCourse.getText().toString().trim();
            String phone = binding.etPhone.getText().toString().trim();

            boolean valid = true;
            if (name.isEmpty()) {
                binding.etNameLayout.setError(getString(R.string.required_field));
                valid = false;
            } else {
                binding.etNameLayout.setError(null);
            }
            if (campus.isEmpty()) {
                binding.etCampusLayout.setError(getString(R.string.required_field));
                valid = false;
            } else {
                binding.etCampusLayout.setError(null);
            }
            if (course.isEmpty()) {
                binding.etCourseLayout.setError(getString(R.string.required_field));
                valid = false;
            } else {
                binding.etCourseLayout.setError(null);
            }
            if (phone.isEmpty()) {
                binding.etPhoneLayout.setError(getString(R.string.required_field));
                valid = false;
            } else {
                binding.etPhoneLayout.setError(null);
            }

            if (!valid) {
                Toast.makeText(requireContext(), "Por favor preencha todos os campos obrigatórios.", Toast.LENGTH_SHORT).show();
                return;
            }

            String token = session.getAuthSession() != null ? session.getAuthSession().accessToken : null;
            supabaseRepository.updateUserProfile(token, email, name, campus, course, phone, new SupabaseRepository.DataCallback<Boolean>() {
                @Override
                public void onSuccess(Boolean success) {
                    if (!isAdded()) return;
                    if (success) {
                        renderProfile(binding, new UserProfile(name, email, campus, course, phone));
                        setEditing(binding, false, cancelEdit);
                        showMessage(binding, R.string.profile_saved);
                    } else {
                        showMessage(binding, R.string.profile_save_error);
                    }
                }

                @Override
                public void onError(String error) {
                    if (!isAdded()) return;
                    showMessage(binding, R.string.profile_save_error);
                }
            });
        });
        setEditing(binding, savedInstanceState != null && savedInstanceState.getBoolean(EDITING), cancelEdit);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putBoolean(EDITING, editing);
        super.onSaveInstanceState(outState);
    }

    private void setEditing(FragmentProfileBinding binding, boolean value, OnBackPressedCallback callback) {
        boolean leavingEditor = editing && !value;
        editing = value;
        callback.setEnabled(value);
        binding.editFields.setVisibility(value ? View.VISIBLE : View.GONE);
        binding.btnSaveChanges.setVisibility(value ? View.VISIBLE : View.GONE);
        binding.btnCancel.setVisibility(value ? View.VISIBLE : View.GONE);
        binding.profileDetails.setVisibility(value ? View.GONE : View.VISIBLE);
        binding.btnEditProfile.setVisibility(value ? View.VISIBLE : View.GONE);
        if (!value) {
            binding.etNameLayout.setError(null);
            binding.etCampusLayout.setError(null);
            binding.etCourseLayout.setError(null);
            binding.etPhoneLayout.setError(null);
            WindowInsetsControllerCompat insets = ViewCompat.getWindowInsetsController(binding.getRoot());
            if (leavingEditor && insets != null) {
                insets.hide(WindowInsetsCompat.Type.ime());
            }
        }
    }

    private void renderProfile(FragmentProfileBinding binding, UserProfile profile) {
        displayedProfile = profile;
        binding.profileName.setText(displayValue(profile.getName()));
        binding.initials.setText(initials(profile.getName()));
        binding.profileCampus.setText(displayValue(profile.getCampus()));
        binding.profileCourse.setText(displayValue(profile.getCourse()));
        binding.profilePhone.setText(displayValue(profile.getPhone()));
        binding.courseLabel.setVisibility(View.VISIBLE);
        binding.profileCourse.setVisibility(View.VISIBLE);
    }

    private String displayValue(@Nullable String value) {
        return value == null || value.isEmpty() ? getString(R.string.profile_value_empty) : value;
    }

    private String initials(@Nullable String name) {
        if (name == null || name.trim().isEmpty()) {
            return "?";
        }
        String[] parts = name.trim().split("\\s+");
        String first = firstCharacter(parts[0]);
        String last = parts.length > 1 ? firstCharacter(parts[parts.length - 1]) : "";
        Locale locale = getResources().getConfiguration().getLocales().get(0);
        return (first + last).toUpperCase(locale);
    }

    private String firstCharacter(String word) {
        return new String(Character.toChars(word.codePointAt(0)));
    }

    private void showMessage(FragmentProfileBinding binding, int message) {
        binding.message.setText(message);
        binding.message.setVisibility(View.VISIBLE);
    }
}
