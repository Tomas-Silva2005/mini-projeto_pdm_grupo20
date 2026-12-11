package pt.ubi.pdm.boleiasubi.data.remote;

import java.util.List;
import java.util.Locale;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class GeoRepository {

    private static final String NOMINATIM_URL = "https://nominatim.openstreetmap.org/search";
    private static final String OSRM_BASE_URL = "https://router.project-osrm.org/route/v1/driving/";

    private final GeoServices geoServices;

    public GeoRepository() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://nominatim.openstreetmap.org/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        geoServices = retrofit.create(GeoServices.class);
    }

    public interface GeoCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }

    public void searchAddress(String query, GeoCallback<List<LocationSearchResult>> callback) {
        if (query == null || query.trim().length() < 3) {
            callback.onError("Insira pelo menos 3 caracteres.");
            return;
        }

        geoServices.searchLocation(
                NOMINATIM_URL,
                query.trim(),
                "json",
                "pt",
                5,
                "BoleiasUBI/1.0 (pt.ubi.pdm.boleiasubi)"
        ).enqueue(new Callback<List<LocationSearchResult>>() {
            @Override
            public void onResponse(Call<List<LocationSearchResult>> call, Response<List<LocationSearchResult>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Erro na pesquisa de moradas: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<LocationSearchResult>> call, Throwable t) {
                callback.onError("Falha de rede na pesquisa: " + t.getMessage());
            }
        });
    }

    public void calculateDrivingRoute(double originLat, double originLon, double destLat, double destLon, GeoCallback<OsrmRouteResponse.Route> callback) {
        String routeUrl = String.format(Locale.US, "%s%.6f,%.6f;%.6f,%.6f", OSRM_BASE_URL, originLon, originLat, destLon, destLat);

        geoServices.calculateRoute(routeUrl, "full", "geojson").enqueue(new Callback<OsrmRouteResponse>() {
            @Override
            public void onResponse(Call<OsrmRouteResponse> call, Response<OsrmRouteResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    callback.onSuccess(response.body().getPrimaryRoute());
                } else {
                    callback.onError("Erro ao calcular rota real de condução.");
                }
            }

            @Override
            public void onFailure(Call<OsrmRouteResponse> call, Throwable t) {
                callback.onError("Falha na ligação ao serviço de rotas: " + t.getMessage());
            }
        });
    }
}
