package pt.ubi.pdm.boleiasubi.data.remote;

import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class SupabaseClient {
    private static final String SUPABASE_URL = "https://fxnaakxcdonxtpgdwkwv.supabase.co/rest/v1/";
    private static final String SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImZ4bmFha3hjZG9ueHRwZ2R3a3d2Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTY5MDgyNjEsImV4cCI6MjExMjQ4NDI2MX0.oz3PCaephtYYiYMl1SNobWCrCFC27C3ZVSMzmNnFK4E";

    private static Retrofit retrofit = null;

    public static Retrofit getClient() {
        if (retrofit == null) {
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .addInterceptor(chain -> {
                        Request original = chain.request();
                        Request request = original.newBuilder()
                                .header("apikey", SUPABASE_ANON_KEY)
                                .header("Content-Type", "application/json")
                                .method(original.method(), original.body())
                                .build();
                        Request.Builder authenticated = request.newBuilder();
                        if (original.header("Authorization") == null) {
                            authenticated.header("Authorization", "Bearer " + SUPABASE_ANON_KEY);
                        }
                        if (original.header("Prefer") == null) {
                            authenticated.header("Prefer", "return=representation");
                        }
                        return chain.proceed(authenticated.build());
                    })
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(SUPABASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static SupabaseApiService getApiService() {
        return getClient().create(SupabaseApiService.class);
    }
}
