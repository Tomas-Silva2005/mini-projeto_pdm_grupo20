package pt.ubi.pdm.boleiasubi.data.local;

import pt.ubi.pdm.boleiasubi.data.model.Trip;
import pt.ubi.pdm.boleiasubi.data.model.UserProfile;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class UserDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "boleias_ubi_profile.db";
    private static final int DATABASE_VERSION = 4;

    public static final String TABLE_USERS = "users";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_EMAIL_HASH = "email_hash";
    public static final String COLUMN_PASSWORD_HASH = "password_hash";
    public static final String COLUMN_PASSWORD_SALT = "password_salt";
    public static final String COLUMN_CAMPUS = "campus";
    public static final String COLUMN_COURSE = "course";
    public static final String COLUMN_PHONE = "phone";

    public static final String TABLE_TRIPS = "trips";
    public static final String COLUMN_TRIP_ID = "trip_id";
    public static final String COLUMN_ORIGIN = "origin";
    public static final String COLUMN_DESTINATION = "destination";
    public static final String COLUMN_DATE_TIME = "date_time";
    public static final String COLUMN_PRICE = "price";
    public static final String COLUMN_SEATS = "seats";
    public static final String COLUMN_DRIVER_EMAIL = "driver_email";

    private static final String TABLE_USERS_CREATE =
            "CREATE TABLE " + TABLE_USERS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAME + " TEXT NOT NULL, " +
                    COLUMN_EMAIL + " TEXT NOT NULL, " +
                    COLUMN_EMAIL_HASH + " TEXT UNIQUE NOT NULL, " +
                    COLUMN_PASSWORD_HASH + " TEXT NOT NULL, " +
                    COLUMN_PASSWORD_SALT + " TEXT NOT NULL, " +
                    COLUMN_CAMPUS + " TEXT, " +
                    COLUMN_COURSE + " TEXT, " +
                    COLUMN_PHONE + " TEXT);";

    private static final String TABLE_TRIPS_CREATE =
            "CREATE TABLE " + TABLE_TRIPS + " (" +
                    COLUMN_TRIP_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_ORIGIN + " TEXT NOT NULL, " +
                    COLUMN_DESTINATION + " TEXT NOT NULL, " +
                    COLUMN_DATE_TIME + " TEXT NOT NULL, " +
                    COLUMN_PRICE + " TEXT NOT NULL, " +
                    COLUMN_SEATS + " TEXT NOT NULL, " +
                    COLUMN_DRIVER_EMAIL + " TEXT NOT NULL);";

    public UserDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_USERS_CREATE);
        db.execSQL(TABLE_TRIPS_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRIPS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // Register user with full encryption
    public boolean registerUser(String name, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = null;

        try {
            String emailHash = SecurityUtils.hashEmail(email);

            cursor = db.query(TABLE_USERS,
                    new String[]{COLUMN_ID},
                    COLUMN_EMAIL_HASH + "=?",
                    new String[]{emailHash},
                    null, null, null);

            if (cursor != null && cursor.getCount() > 0) {
                return false;
            }
            if (cursor != null) {
                cursor.close();
                cursor = null;
            }

            String encryptedName = EncryptionManager.encrypt(name);
            String encryptedEmail = EncryptionManager.encrypt(email);
            String salt = SecurityUtils.generateSalt();
            String passwordHash = SecurityUtils.hashPassword(password, salt);

            ContentValues values = new ContentValues();
            values.put(COLUMN_NAME, encryptedName);
            values.put(COLUMN_EMAIL, encryptedEmail);
            values.put(COLUMN_EMAIL_HASH, emailHash);
            values.put(COLUMN_PASSWORD_HASH, passwordHash);
            values.put(COLUMN_PASSWORD_SALT, salt);
            values.put(COLUMN_CAMPUS, EncryptionManager.encrypt("Pólo I - Engenharia e Artes"));
            values.put(COLUMN_COURSE, EncryptionManager.encrypt("Engenharia Informática"));
            values.put(COLUMN_PHONE, EncryptionManager.encrypt("+351 912 345 678"));

            long result = db.insert(TABLE_USERS, null, values);
            return result != -1;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    // Authenticate user securely
    public boolean authenticateUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        boolean isAuthenticated = false;

        try {
            String emailHash = SecurityUtils.hashEmail(email);
            cursor = db.query(TABLE_USERS,
                    new String[]{COLUMN_PASSWORD_HASH, COLUMN_PASSWORD_SALT},
                    COLUMN_EMAIL_HASH + "=?",
                    new String[]{emailHash},
                    null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                String storedHash = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD_HASH));
                String storedSalt = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD_SALT));

                isAuthenticated = SecurityUtils.verifyPassword(password, storedSalt, storedHash);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return isAuthenticated;
    }

    // Get decrypted user profile by email
    public UserProfile getUserProfile(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        UserProfile profile = null;
        try {
            String emailHash = SecurityUtils.hashEmail(email);
            cursor = db.query(TABLE_USERS,
                    new String[]{COLUMN_NAME, COLUMN_EMAIL, COLUMN_CAMPUS, COLUMN_COURSE, COLUMN_PHONE},
                    COLUMN_EMAIL_HASH + "=?",
                    new String[]{emailHash},
                    null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                String encName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                String encEmail = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL));
                String encCampus = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CAMPUS));
                String encCourse = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE));
                String encPhone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE));

                profile = new UserProfile(
                        EncryptionManager.decrypt(encName),
                        EncryptionManager.decrypt(encEmail),
                        EncryptionManager.decrypt(encCampus),
                        EncryptionManager.decrypt(encCourse),
                        EncryptionManager.decrypt(encPhone)
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return profile;
    }

    // Update user profile fields with full encryption
    public boolean updateUserProfile(String currentEmail, String newName, String newCampus, String newPhone) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            String emailHash = SecurityUtils.hashEmail(currentEmail);
            ContentValues values = new ContentValues();
            if (newName != null) values.put(COLUMN_NAME, EncryptionManager.encrypt(newName));
            if (newCampus != null) values.put(COLUMN_CAMPUS, EncryptionManager.encrypt(newCampus));
            if (newPhone != null) values.put(COLUMN_PHONE, EncryptionManager.encrypt(newPhone));

            int rows = db.update(TABLE_USERS, values, COLUMN_EMAIL_HASH + "=?", new String[]{emailHash});
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Insert planned trip with full encryption
    public boolean insertTrip(String origin, String destination, String dateTime, String price, String seats, String driverEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put(COLUMN_ORIGIN, EncryptionManager.encrypt(origin));
            values.put(COLUMN_DESTINATION, EncryptionManager.encrypt(destination));
            values.put(COLUMN_DATE_TIME, EncryptionManager.encrypt(dateTime));
            values.put(COLUMN_PRICE, EncryptionManager.encrypt(price));
            values.put(COLUMN_SEATS, EncryptionManager.encrypt(seats));
            values.put(COLUMN_DRIVER_EMAIL, driverEmail);

            long result = db.insert(TABLE_TRIPS, null, values);
            return result != -1;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Retrieve and decrypt all trips
    public List<Trip> getAllTrips() {
        List<Trip> trips = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_TRIPS, null, null, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TRIP_ID));
                    String encOrigin = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORIGIN));
                    String encDest = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESTINATION));
                    String encDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE_TIME));
                    String encPrice = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRICE));
                    String encSeats = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SEATS));
                    String driverEmail = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DRIVER_EMAIL));

                    int seatsInt = 4;
                    try {
                        seatsInt = Integer.parseInt(EncryptionManager.decrypt(encSeats));
                    } catch (Exception ignored) {}

                    trips.add(new Trip(
                            String.valueOf(id),
                            driverEmail,
                            "UBI",
                            "5.0",
                            EncryptionManager.decrypt(encOrigin),
                            EncryptionManager.decrypt(encDest),
                            EncryptionManager.decrypt(encDate),
                            "",
                            EncryptionManager.decrypt(encDate),
                            seatsInt,
                            EncryptionManager.decrypt(encPrice),
                            "Disponível",
                            ""
                    ));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return trips;
    }
}
