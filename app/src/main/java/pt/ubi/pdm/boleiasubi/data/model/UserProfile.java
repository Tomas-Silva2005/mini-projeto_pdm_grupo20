package pt.ubi.pdm.boleiasubi.data.model;

import com.google.gson.annotations.SerializedName;
import pt.ubi.pdm.boleiasubi.data.local.EncryptionManager;

public class UserProfile {
    private String name;
    private String email;
    @SerializedName("email_hash")
    private String emailHash;
    @SerializedName("password_hash")
    private String passwordHash;
    @SerializedName("password_salt")
    private String passwordSalt;
    private String campus;
    private String course;
    private String phone;

    // Legacy constructor (5 arguments)
    public UserProfile(String name, String email, String campus, String course, String phone) {
        this.name = name;
        this.email = email;
        this.emailHash = null;
        this.passwordHash = null;
        this.passwordSalt = null;
        this.campus = campus;
        this.course = course;
        this.phone = phone;
    }

    // Full secure constructor (8 arguments)
    public UserProfile(String name, String email, String emailHash, String passwordHash, String passwordSalt, String campus, String course, String phone) {
        this.name = name;
        this.email = email;
        this.emailHash = emailHash;
        this.passwordHash = passwordHash;
        this.passwordSalt = passwordSalt;
        this.campus = campus;
        this.course = course;
        this.phone = phone;
    }

    public String getName() { return EncryptionManager.decrypt(name); }

    public String getDisplayName() {
        String displayName = getName();
        if (displayName == null || displayName.trim().isEmpty() || displayName.contains("@")) return null;
        // A profile encrypted on another device can come back as the original ciphertext.
        if (displayName.equals(name) && name.length() >= 40 && name.matches("[A-Za-z0-9+/]+={0,2}")) {
            return null;
        }
        return displayName.trim();
    }
    public String getEmail() { return EncryptionManager.decrypt(email); }
    public String getEmailHash() { return emailHash; }
    public String getPasswordHash() { return passwordHash; }
    public String getPasswordSalt() { return passwordSalt; }
    public String getCampus() { return EncryptionManager.decrypt(campus); }
    public String getCourse() { return EncryptionManager.decrypt(course); }
    public String getPhone() { return EncryptionManager.decrypt(phone); }
}
