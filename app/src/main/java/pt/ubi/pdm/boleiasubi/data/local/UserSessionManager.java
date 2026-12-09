package pt.ubi.pdm.boleiasubi.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

public class UserSessionManager {

    private static final String PREF_NAME = "boleias_ubi_secure_session";
    private static final String KEY_LOGGED_IN_EMAIL = "logged_in_email";

    private final SharedPreferences sharedPreferences;

    public UserSessionManager(Context context) {
        SharedPreferences prefs = null;
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            prefs = EncryptedSharedPreferences.create(
                    context,
                    PREF_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (Exception e) {
            // Fallback to standard SharedPreferences if encrypted fails on certain emulators/devices
            prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        }
        this.sharedPreferences = prefs;
    }

    public void saveLoggedInEmail(String email) {
        sharedPreferences.edit().putString(KEY_LOGGED_IN_EMAIL, email).apply();
    }

    public String getLoggedInEmail() {
        return sharedPreferences.getString(KEY_LOGGED_IN_EMAIL, null);
    }

    public void logout() {
        sharedPreferences.edit().remove(KEY_LOGGED_IN_EMAIL).apply();
    }
}
