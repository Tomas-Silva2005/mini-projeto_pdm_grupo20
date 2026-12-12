package pt.ubi.pdm.boleiasubi.data.remote;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import com.google.gson.JsonObject;
import okhttp3.ResponseBody;
import pt.ubi.pdm.boleiasubi.data.model.Trip;
import pt.ubi.pdm.boleiasubi.data.model.UserProfile;
import pt.ubi.pdm.boleiasubi.data.model.RideRequest;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Query;
import retrofit2.http.Url;

public interface SupabaseApiService {

    class AuthBody {
        private String email;
        private String password;
        private final Map<String, String> data;

        public AuthBody(String email, String password) {
            this(email, password, null);
        }

        public AuthBody(String email, String password, String displayName) {
            this.email = email;
            this.password = password;
            this.data = displayName == null
                    ? null : Collections.singletonMap("name", displayName);
        }
    }

    class PasswordRecoveryBody {
        private String email;
        public PasswordRecoveryBody(String email) {
            this.email = email;
        }
    }

    class VerifyBody {
        private String type;
        private String email;
        private String token;

        public VerifyBody(String type, String email, String token) {
            this.type = type;
            this.email = email;
            this.token = token;
        }
    }

    class ResendBody {
        private String type;
        private String email;

        public ResendBody(String type, String email) {
            this.type = type;
            this.email = email;
        }
    }

    class RpcMatchingParams {
        private double p_origin_lat;
        private double p_origin_lon;
        private double p_destination_lat;
        private double p_destination_lon;
        private double p_max_corridor_meters;
        private String p_date;

        public RpcMatchingParams(double p_origin_lat, double p_origin_lon, double p_destination_lat, double p_destination_lon, double p_max_corridor_meters, String p_date) {
            this.p_origin_lat = p_origin_lat;
            this.p_origin_lon = p_origin_lon;
            this.p_destination_lat = p_destination_lat;
            this.p_destination_lon = p_destination_lon;
            this.p_max_corridor_meters = p_max_corridor_meters;
            this.p_date = p_date;
        }
    }

    @POST("rpc/find_matching_trips")
    Call<List<Trip>> findMatchingTrips(@Body RpcMatchingParams params);

    @POST
    Call<ResponseBody> signUp(@Url String url, @Body AuthBody body);

    @POST
    Call<ResponseBody> recoverPassword(@Url String url, @Body PasswordRecoveryBody body);

    @POST
    Call<JsonObject> verifyEmail(@Url String url, @Body VerifyBody body);

    @POST
    Call<ResponseBody> resendCode(@Url String url, @Body ResendBody body);

    @GET("users")
    Call<List<UserProfile>> getUserProfile(@Query(value = "email_hash", encoded = true) String emailHashEq);

    @Headers("Prefer: return=minimal")
    @PATCH("users")
    Call<ResponseBody> updateUserProfile(
            @Header("Authorization") String authorization,
            @Query(value = "email_hash", encoded = true) String emailHashEq,
            @Body UserProfile user);

    @GET("users?select=name&limit=1")
    Call<List<UserProfile>> getOwnProfileName(
            @Header("Authorization") String authorization, @Query("email_hash") String emailHashEq);

    @POST("users")
    Call<ResponseBody> createUserProfile(@Body UserProfile user);

    @Headers({"Prefer: return=minimal", "Prefer: resolution=merge-duplicates,on_conflict=email_hash"})
    @POST("users")
    Call<ResponseBody> upsertUserProfile(
            @Header("Authorization") String authorization,
            @Body UserProfile user);

    @GET("trips")
    Call<List<Trip>> getTrips();

    @GET("trips")
    Call<List<Trip>> getTrips(@Header("Authorization") String authorization);

    @POST("../../auth/v1/token?grant_type=password")
    Call<JsonObject> signIn(@Body AuthBody body);

    @Headers("Prefer: return=minimal")
    @POST("trips")
    Call<ResponseBody> publishTrip(@Body Trip trip);

    @Headers("Prefer: return=minimal")
    @POST("trips")
    Call<ResponseBody> publishTrip(@Header("Authorization") String authorization, @Body Map<String, Object> trip);

    @GET("ride_requests")
    Call<List<RideRequest>> getRequests(
            @Header("Authorization") String authorization,
            @Query("trip_id") String tripFilter,
            @Query("passenger_id") String passengerFilter,
            @Query("order") String order);

    @POST("rpc/request_ride")
    Call<ResponseBody> requestRide(@Header("Authorization") String authorization, @Body Map<String, Object> body);

    @POST("rpc/decide_ride_request")
    Call<ResponseBody> decideRideRequest(@Header("Authorization") String authorization, @Body Map<String, Object> body);
}
