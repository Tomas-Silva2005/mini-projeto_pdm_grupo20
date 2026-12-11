package pt.ubi.pdm.boleiasubi.ui.auth;

import pt.ubi.pdm.boleiasubi.data.remote.SupabaseRepository;
import pt.ubi.pdm.boleiasubi.data.local.UserSessionManager;

import android.app.Application;
import android.util.Patterns;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public class AuthViewModel extends AndroidViewModel {

    public enum AuthStatus {
        IDLE,
        LOADING,
        SUCCESS,
        ERROR
    }

    public static class AuthState {
        private final AuthStatus status;
        private final String errorMessage;

        public AuthState(AuthStatus status, String errorMessage) {
            this.status = status;
            this.errorMessage = errorMessage;
        }

        public AuthStatus getStatus() {
            return status;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }

    private final MutableLiveData<AuthState> authState = new MutableLiveData<>(new AuthState(AuthStatus.IDLE, null));
    private final SupabaseRepository supabaseRepository;
    private final UserSessionManager sessionManager;

    public AuthViewModel(@NonNull Application application) {
        super(application);
        supabaseRepository = new SupabaseRepository();
        sessionManager = new UserSessionManager(application);
    }

    public LiveData<AuthState> getAuthState() {
        return authState;
    }

    public void login(String email, String password) {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            authState.setValue(new AuthState(AuthStatus.ERROR, "Preencha todos os campos."));
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            authState.setValue(new AuthState(AuthStatus.ERROR, "Formato de e-mail inválido."));
            return;
        }

        String cleanEmail = email.trim().toLowerCase();
        if (!cleanEmail.endsWith("@ubi.pt") && !cleanEmail.endsWith("@student.ubi.pt")) {
            authState.setValue(new AuthState(AuthStatus.ERROR, "Apenas são permitidos e-mails institucionais da UBI (@ubi.pt ou @student.ubi.pt)."));
            return;
        }

        if (password.length() < 6) {
            authState.setValue(new AuthState(AuthStatus.ERROR, "A palavra-passe deve ter pelo menos 6 caracteres."));
            return;
        }

        authState.setValue(new AuthState(AuthStatus.LOADING, null));

        supabaseRepository.loginUser(email.trim(), password, new SupabaseRepository.DataCallback<JsonObject>() {
            @Override
            public void onSuccess(JsonObject data) {
                JsonObject user = data.getAsJsonObject("user");
                JsonElement metadata = user.get("user_metadata");
                JsonElement name = metadata != null && metadata.isJsonObject()
                        ? metadata.getAsJsonObject().get("name") : null;
                String displayName = name != null && name.isJsonPrimitive()
                        && name.getAsJsonPrimitive().isString() ? name.getAsString() : null;
                sessionManager.saveAuthSession(email.trim(), data.get("access_token").getAsString(),
                        user.get("id").getAsString(), displayName);
                authState.setValue(new AuthState(AuthStatus.SUCCESS, null));
            }

            @Override
            public void onError(String error) {
                authState.setValue(new AuthState(AuthStatus.ERROR, error));
            }
        });
    }

    public void register(String name, String email, String password, String confirmPassword) {
        if (name == null || name.trim().isEmpty() ||
            email == null || email.trim().isEmpty() ||
            password == null || password.isEmpty() ||
            confirmPassword == null || confirmPassword.isEmpty()) {
            authState.setValue(new AuthState(AuthStatus.ERROR, "Preencha todos os campos de registo."));
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            authState.setValue(new AuthState(AuthStatus.ERROR, "Formato de e-mail inválido."));
            return;
        }

        String cleanEmail = email.trim().toLowerCase();
        if (!cleanEmail.endsWith("@ubi.pt") && !cleanEmail.endsWith("@student.ubi.pt")) {
            authState.setValue(new AuthState(AuthStatus.ERROR, "Apenas são permitidos e-mails institucionais da UBI (@ubi.pt ou @student.ubi.pt)."));
            return;
        }

        if (password.length() < 6) {
            authState.setValue(new AuthState(AuthStatus.ERROR, "A palavra-passe deve ter pelo menos 6 caracteres."));
            return;
        }

        if (!password.equals(confirmPassword)) {
            authState.setValue(new AuthState(AuthStatus.ERROR, "As palavras-passe não coincidem."));
            return;
        }

        authState.setValue(new AuthState(AuthStatus.LOADING, null));

        supabaseRepository.registerUser(name.trim(), email.trim(), password, new SupabaseRepository.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                sessionManager.saveLoggedInEmail(email.trim());
                authState.setValue(new AuthState(AuthStatus.SUCCESS, null));
            }

            @Override
            public void onError(String error) {
                authState.setValue(new AuthState(AuthStatus.ERROR, error));
            }
        });
    }

    public void resetState() {
        authState.setValue(new AuthState(AuthStatus.IDLE, null));
    }

    public void recoverPassword(String email) {
        if (email == null || email.trim().isEmpty()) {
            authState.setValue(new AuthState(AuthStatus.ERROR, "Insira o seu e-mail."));
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            authState.setValue(new AuthState(AuthStatus.ERROR, "Formato de e-mail inválido."));
            return;
        }

        String cleanEmail = email.trim().toLowerCase();
        if (!cleanEmail.endsWith("@ubi.pt") && !cleanEmail.endsWith("@student.ubi.pt")) {
            authState.setValue(new AuthState(AuthStatus.ERROR, "Apenas são permitidos e-mails institucionais da UBI (@ubi.pt ou @student.ubi.pt)."));
            return;
        }

        authState.setValue(new AuthState(AuthStatus.LOADING, null));

        supabaseRepository.recoverPassword(email.trim(), new SupabaseRepository.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                authState.setValue(new AuthState(AuthStatus.SUCCESS, null));
            }

            @Override
            public void onError(String error) {
                authState.setValue(new AuthState(AuthStatus.ERROR, error));
            }
        });
    }
}
