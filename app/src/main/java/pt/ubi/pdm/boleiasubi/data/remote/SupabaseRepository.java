package pt.ubi.pdm.boleiasubi.data.remote;

import java.util.List;
import pt.ubi.pdm.boleiasubi.data.model.RideRequest;
import java.util.Map;
import java.util.LinkedHashMap;
import com.google.gson.JsonObject;
import okhttp3.ResponseBody;
import pt.ubi.pdm.boleiasubi.data.model.Trip;
import pt.ubi.pdm.boleiasubi.data.model.UserProfile;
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
        apiService.signIn(new SupabaseApiService.AuthBody(email, password)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                JsonObject session = response.body();
                if (response.isSuccessful() && session != null && session.has("access_token")
                        && session.get("access_token").isJsonPrimitive()
                        && session.has("user") && session.get("user").isJsonObject()
                        && session.getAsJsonObject("user").has("id")
                        && session.getAsJsonObject("user").get("id").isJsonPrimitive()) {
                    callback.onSuccess(session);
                    return;
                }
                callback.onError("Não foi possível iniciar sessão. Verifica as credenciais e confirma o email.");
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable error) {
                callback.onError("Falha na ligação ao Supabase Auth.");
            }
        });
    }

    public void fetchTrips(String accessToken, DataCallback<List<Trip>> callback) {
        apiService.getTrips("Bearer " + accessToken).enqueue(new Callback<List<Trip>>() {
            @Override
            public void onResponse(Call<List<Trip>> call, Response<List<Trip>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Erro ao carregar viagens: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Trip>> call, Throwable t) {
                callback.onError("Falha na ligação: " + t.getMessage());
            }
        });
    }

    public void publishTrip(String accessToken, String driverId, Trip trip, DataCallback<Boolean> callback) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("driver_id", driverId);
        payload.put("origin", trip.getOrigin());
        payload.put("destination", trip.getDestination());
        payload.put("date_time", trip.getDate() + "T" + trip.getDepartureTime() + ":00");
        payload.put("seats", String.valueOf(trip.getAvailableSeats()));
        payload.put("meeting_point", trip.getMeetingPoint());
        payload.put("price", trip.getPrice() == null ? "0" : trip.getPrice());
        apiService.publishTrip("Bearer " + accessToken, payload).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(true);
                } else {
                    callback.onError("Erro ao publicar viagem (" + response.code() + "). "
                            + "Confirma a sessão e a permissão de publicação.");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                callback.onError("Falha na ligação: " + t.getMessage());
            }
        });
    }
    public void fetchRequests(String token, String tripId, String passengerId,
                              DataCallback<List<RideRequest>> callback) {
        apiService.getRequests("Bearer " + token, tripId == null ? null : "eq." + tripId,
                passengerId == null ? null : "eq." + passengerId, "created_at.desc").enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<RideRequest>> call, Response<List<RideRequest>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Não foi possível carregar os pedidos (" + response.code() + ").");
                }
            }

            @Override
            public void onFailure(Call<List<RideRequest>> call, Throwable error) {
                callback.onError("Falha na ligação ao consultar os pedidos.");
            }
        });
    }

    public void requestRide(String token, String tripId, DataCallback<Boolean> callback) {
        completeRequest(apiService.requestRide("Bearer " + token, java.util.Collections.singletonMap("p_trip_id", tripId)), callback);
    }

    public void decideRideRequest(String token, String requestId, boolean accept,
                                  DataCallback<Boolean> callback) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("p_request_id", requestId);
        payload.put("p_accept", accept);
        completeRequest(apiService.decideRideRequest("Bearer " + token, payload), callback);
    }

    private void completeRequest(Call<ResponseBody> operation, DataCallback<Boolean> callback) {
        operation.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    if (response.body() != null) response.body().close();
                    callback.onSuccess(true);
                } else {
                    if (response.errorBody() != null) response.errorBody().close();
                    callback.onError("Não foi possível concluir o pedido (" + response.code() + ").");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable error) {
                callback.onError("Falha na ligação ao enviar o pedido.");
            }
        });
    }
}
