package pt.ubi.pdm.boleiasubi.data.remote;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.google.gson.JsonObject;
import okhttp3.ResponseBody;
import pt.ubi.pdm.boleiasubi.data.model.Trip;
import pt.ubi.pdm.boleiasubi.data.model.UserProfile;
import pt.ubi.pdm.boleiasubi.data.model.RideRequest;
import pt.ubi.pdm.boleiasubi.data.local.EncryptionManager;
import pt.ubi.pdm.boleiasubi.data.local.SecurityUtils;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SupabaseRepository {

    private final SupabaseApiService apiService;

    public SupabaseRepository() {
        apiService = SupabaseClient.getApiService();
    }

    public interface DataCallback<T> {
        void onSuccess(T data);
        void onError(String error);
    }

    public void registerUser(String name, String email, String password, DataCallback<Boolean> callback) {
        try {
            String signUpUrl = "https://fxnaakxcdonxtpgdwkwv.supabase.co/auth/v1/signup";
            SupabaseApiService.AuthBody authBody = new SupabaseApiService.AuthBody(email, password);

            apiService.signUp(signUpUrl, authBody).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    if (response.isSuccessful()) {
                        createProfileAfterSignUp(name, email, password, callback);
                    } else {
                        try {
                            String bodyStr = response.errorBody() != null ? response.errorBody().string() : "";
                            if (response.code() == 422 || response.code() == 409 || bodyStr.contains("already registered") || bodyStr.contains("already_exists") || bodyStr.contains("User already registered")) {
                                callback.onError("Este e-mail já está registado.");
                                return;
                            }
                            callback.onError("Erro Auth (" + response.code() + "): " + bodyStr);
                        } catch (Exception e) {
                            callback.onError("Erro ao registar no Supabase Auth (Código: " + response.code() + ")");
                        }
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    callback.onError("Falha na ligação ao Supabase Auth: " + t.getMessage());
                }
            });
        } catch (Exception e) {
            callback.onError("Erro: " + e.getMessage());
        }
    }

    private void createProfileAfterSignUp(String name, String email, String password, DataCallback<Boolean> callback) {
        try {
            String encryptedName = EncryptionManager.encrypt(name);
            String encryptedEmail = EncryptionManager.encrypt(email);
            String emailHash = SecurityUtils.hashEmail(email);
            String salt = SecurityUtils.generateSalt();
            String passwordHash = SecurityUtils.hashPassword(password, salt);
            String encryptedCampus = EncryptionManager.encrypt("Pólo I - Engenharia e Artes");
            String encryptedCourse = EncryptionManager.encrypt("Engenharia Informática");
            String encryptedPhone = EncryptionManager.encrypt("+351 912 345 678");

            UserProfile newUser = new UserProfile(
                    encryptedName,
                    encryptedEmail,
                    emailHash,
                    passwordHash,
                    salt,
                    encryptedCampus,
                    encryptedCourse,
                    encryptedPhone
            );

            apiService.createUserProfile(newUser).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    callback.onSuccess(true);
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    callback.onSuccess(true);
                }
            });
        } catch (Exception e) {
            callback.onSuccess(true);
        }
    }

    public void recoverPassword(String email, DataCallback<Boolean> callback) {
        SupabaseApiService.PasswordRecoveryBody body = new SupabaseApiService.PasswordRecoveryBody(email);
        String authUrl = "https://fxnaakxcdonxtpgdwkwv.supabase.co/auth/v1/recover";
        apiService.recoverPassword(authUrl, body).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(true);
                } else {
                    String errorDetails = "Erro " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            errorDetails += " - " + response.errorBody().string();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    callback.onError(errorDetails);
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                callback.onError("Falha na ligação: " + t.getMessage());
            }
        });
    }

    public void loginUser(String email, String password, DataCallback<JsonObject> callback) {
        SupabaseApiService.AuthBody body = new SupabaseApiService.AuthBody(email, password);
        apiService.signIn(body).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("E-mail ou palavra-passe incorretos.");
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                callback.onError("Falha na ligação: " + t.getMessage());
            }
        });
    }

    public void findMatchingTrips(double originLat, double originLon, double destLat, double destLon, String date, DataCallback<List<Trip>> callback) {
        SupabaseApiService.RpcMatchingParams params = new SupabaseApiService.RpcMatchingParams(originLat, originLon, destLat, destLon, 3000.0, date);
        apiService.findMatchingTrips(params).enqueue(new Callback<List<Trip>>() {
            @Override
            public void onResponse(Call<List<Trip>> call, Response<List<Trip>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    callback.onSuccess(response.body());
                } else {
                    fetchTrips(callback);
                }
            }

            @Override
            public void onFailure(Call<List<Trip>> call, Throwable t) {
                fetchTrips(callback);
            }
        });
    }

    public void fetchTrips(DataCallback<List<Trip>> callback) {
        fetchTrips(null, callback);
    }

    public void fetchTrips(String token, DataCallback<List<Trip>> callback) {
        apiService.getTrips("Bearer " + (token != null ? token : "")).enqueue(new Callback<List<Trip>>() {
            @Override
            public void onResponse(Call<List<Trip>> call, Response<List<Trip>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    fetchTrips(callback);
                }
            }

            @Override
            public void onFailure(Call<List<Trip>> call, Throwable t) {
                fetchTrips(callback);
            }
        });
    }

    public void publishTrip(Trip trip, DataCallback<Boolean> callback) {
        Map<String, Object> map = new HashMap<>();
        map.put("driver_name", trip.getDriverName());
        map.put("driver_course", trip.getDriverCourse());
        map.put("driver_rating", trip.getDriverRating());
        map.put("origin", trip.getOrigin());
        map.put("destination", trip.getDestination());
        map.put("departure_time", trip.getDepartureTime());
        map.put("arrival_time", trip.getArrivalTime());
        map.put("date", trip.getDate());
        map.put("available_seats", trip.getAvailableSeats());
        map.put("price", trip.getPrice());
        map.put("status", trip.getStatus());
        map.put("meeting_point", trip.getMeetingPoint());
        map.put("origin_lat", trip.getOriginLat());
        map.put("origin_lon", trip.getOriginLon());
        map.put("destination_lat", trip.getDestinationLat());
        map.put("destination_lon", trip.getDestinationLon());
        map.put("route_geojson", trip.getRouteGeoJson());
        publishTrip(null, map, callback);
    }

    public void publishTrip(String token, Map<String, Object> map, DataCallback<Boolean> callback) {
        apiService.publishTrip("Bearer " + (token != null ? token : ""), map).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                callback.onSuccess(response.isSuccessful());
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void fetchRequests(String token, String tripId, String passengerId, DataCallback<List<RideRequest>> callback) {
        apiService.getRequests("Bearer " + (token != null ? token : ""), tripId, passengerId, null).enqueue(new Callback<List<RideRequest>>() {
            @Override
            public void onResponse(Call<List<RideRequest>> call, Response<List<RideRequest>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onSuccess(new ArrayList<>());
                }
            }

            @Override
            public void onFailure(Call<List<RideRequest>> call, Throwable t) {
                callback.onSuccess(new ArrayList<>());
            }
        });
    }

    public void decideRideRequest(String token, String requestId, boolean accept, DataCallback<Boolean> callback) {
        Map<String, Object> body = new HashMap<>();
        body.put("request_id", requestId);
        body.put("status", accept ? "ACCEPTED" : "REJECTED");
        apiService.decideRideRequest("Bearer " + (token != null ? token : ""), body).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                callback.onSuccess(response.isSuccessful());
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }
}
