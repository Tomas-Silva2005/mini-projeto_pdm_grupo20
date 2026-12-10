package pt.ubi.pdm.boleiasubi.data.remote;

import java.util.List;
import okhttp3.ResponseBody;
import pt.ubi.pdm.boleiasubi.data.model.Trip;
import pt.ubi.pdm.boleiasubi.data.model.UserProfile;
import pt.ubi.pdm.boleiasubi.data.model.RideRequest;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;
import retrofit2.http.Url;

public interface SupabaseApiService {

    class AuthBody {
        private String email;
        private String password;
        public AuthBody(String email, String password) {
            this.email = email;
            this.password = password;
        }
    }

    class PasswordRecoveryBody {
        private String email;
        public PasswordRecoveryBody(String email) {
            this.email = email;
        }
    }

    @POST
    Call<ResponseBody> signUp(@Url String url, @Body AuthBody body);

    @POST
    Call<ResponseBody> recoverPassword(@Url String url, @Body PasswordRecoveryBody body);

    @GET("users")
    Call<List<UserProfile>> getUserProfile(@Query(value = "email_hash", encoded = true) String emailHashEq);

    @POST("users")
    Call<ResponseBody> createUserProfile(@Body UserProfile user);

    @GET("trips")
    Call<List<Trip>> getTrips();

    @POST("trips")
    Call<ResponseBody> publishTrip(@Body Trip trip);

    @GET("ride_requests")
    Call<List<RideRequest>> getRequestsForTrip(@Query("trip_id") String tripId);

    @POST("ride_requests")
    Call<ResponseBody> createRideRequest(@Body RideRequest request);
}
