package pt.ubi.pdm.boleiasubi.data.remote;

import android.util.Log;
import androidx.annotation.NonNull;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import pt.ubi.pdm.boleiasubi.BuildConfig;
import pt.ubi.pdm.boleiasubi.ui.common.UbiLandmarks;

public class GeoRepository {

    private static final String TAG = "BoleiasGeo";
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
        if (query == null || query.trim().length() < 2) {
            callback.onError("Insira pelo menos 2 caracteres.");
            return;
        }

        String cleanQuery = query.trim();
        Log.d(TAG, "[GEOCODING REQUEST GEOAPIFY] Endereço Original: " + cleanQuery);

        List<LocationSearchResult> localMatches = UbiLandmarks.getLocalLandmarksAsResults(cleanQuery);
        if (!localMatches.isEmpty()) {
            LocationSearchResult top = localMatches.get(0);
            Log.d(TAG, "[GEOCODING MATCH LOCAL UBI] Nome: " + top.getDisplayName() + " | Lat: " + top.getLatitude() + " | Lon: " + top.getLongitude());
            callback.onSuccess(localMatches);
            return;
        }

        String apiKey = BuildConfig.GEOAPIFY_API_KEY;
        geoServices.searchGeoapify(cleanQuery, "json", "countrycode:pt", apiKey)
                .enqueue(new Callback<GeoapifyResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<GeoapifyResponse> call, @NonNull Response<GeoapifyResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().getResults() != null && !response.body().getResults().isEmpty()) {
                            List<GeoapifyResponse.GeoapifyResult> rawResults = response.body().getResults();

                            List<GeoapifyResponse.GeoapifyResult> validResults = new ArrayList<>();
                            for (GeoapifyResponse.GeoapifyResult item : rawResults) {
                                if (item.isValidCoordinates()) {
                                    validResults.add(item);
                                }
                            }

                            if (validResults.isEmpty()) {
                                searchNominatimFallback(cleanQuery, callback);
                                return;
                            }

                            Collections.sort(validResults, (r1, r2) -> {
                                int score1 = computeScore(r1);
                                int score2 = computeScore(r2);
                                return Integer.compare(score2, score1);
                            });

                            List<LocationSearchResult> mappedResults = new ArrayList<>();
                            for (GeoapifyResponse.GeoapifyResult res : validResults) {
                                LocationSearchResult mapped = res.toLocationSearchResult();
                                if (mapped.isValidCoordinates()) {
                                    mappedResults.add(mapped);
                                }
                            }

                            if (!mappedResults.isEmpty()) {
                                LocationSearchResult top = mappedResults.get(0);
                                Log.d(TAG, "[GEOCODING SUCCESS GEOAPIFY] Top Result: " + top.getDisplayName() + " | Lat: " + top.getLatitude() + " | Lon: " + top.getLongitude());
                                callback.onSuccess(mappedResults);
                            } else {
                                searchNominatimFallback(cleanQuery, callback);
                            }
                        } else {
                            searchNominatimFallback(cleanQuery, callback);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<GeoapifyResponse> call, @NonNull Throwable t) {
                        Log.e(TAG, "[GEOCODING GEOAPIFY FAILURE] Erro na rede: " + t.getMessage());
                        searchNominatimFallback(cleanQuery, callback);
                    }
                });
    }

    private int computeScore(GeoapifyResponse.GeoapifyResult r) {
        int score = 0;
        String type = r.getResultType();
        if ("building".equalsIgnoreCase(type) || "address".equalsIgnoreCase(type)) {
            score += 100;
        } else if ("street".equalsIgnoreCase(type)) {
            score += 50;
        }

        if (r.getHousenumber() != null && !r.getHousenumber().isEmpty()) {
            score += 40;
        }

        if ("full_match".equalsIgnoreCase(r.getMatchType())) {
            score += 30;
        }

        score += (int) (r.getConfidence() * 20.0);
        return score;
    }

    private void searchNominatimFallback(String cleanQuery, GeoCallback<List<LocationSearchResult>> callback) {
        Log.d(TAG, "[GEOCODING FALLBACK NOMINATIM] A consultar Nominatim para '" + cleanQuery + "'");
        geoServices.searchLocation(cleanQuery, "json", "-7.560,40.320,-7.450,40.240", 10, "BoleiasUBI/1.0 (pt.ubi.pdm.boleiasubi)")
                .enqueue(new Callback<List<LocationSearchResult>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<LocationSearchResult>> call, @NonNull Response<List<LocationSearchResult>> response) {
                        if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                            List<LocationSearchResult> valids = new ArrayList<>();
                            for (LocationSearchResult item : response.body()) {
                                if (item.isValidCoordinates()) valids.add(item);
                            }
                            if (!valids.isEmpty()) {
                                callback.onSuccess(valids);
                                return;
                            }
                        }
                        callback.onError("Nenhum endereço encontrado para '" + cleanQuery + "'.");
                    }

                    @Override
                    public void onFailure(@NonNull Call<List<LocationSearchResult>> call, @NonNull Throwable t) {
                        callback.onError("Falha na ligação à Internet ao pesquisar '" + cleanQuery + "'.");
                    }
                });
    }

    public void reverseGeocode(double lat, double lon, GeoCallback<String> callback) {
        Log.d(TAG, "[REVERSE GEOCODE REQUEST] Lat: " + lat + " | Lon: " + lon);
        if (Double.isNaN(lat) || Double.isNaN(lon) || lat < -90 || lat > 90 || lon < -180 || lon > 180) {
            callback.onError("Coordenadas inválidas para geocodificação inversa.");
            return;
        }

        geoServices.reverseGeocode(
                lat,
                lon,
                "json",
                "BoleiasUBI/1.0 (pt.ubi.pdm.boleiasubi)"
        ).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<LocationSearchResult> call, @NonNull Response<LocationSearchResult> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getDisplayName() != null && !response.body().getDisplayName().isEmpty()) {
                    String display = response.body().getDisplayName();
                    Log.d(TAG, "[REVERSE GEOCODE SUCCESS] Morada Devolvida: " + display);
                    callback.onSuccess(display);
                } else {
                    String fallback = String.format(Locale.US, "Localização (%.4f, %.4f)", lat, lon);
                    Log.w(TAG, "[REVERSE GEOCODE EMPTY] Retornando formato padronizado: " + fallback);
                    callback.onSuccess(fallback);
                }
            }

            @Override
            public void onFailure(@NonNull Call<LocationSearchResult> call, @NonNull Throwable t) {
                String fallback = String.format(Locale.US, "Localização (%.4f, %.4f)", lat, lon);
                Log.e(TAG, "[REVERSE GEOCODE FAILURE] " + t.getMessage());
                callback.onSuccess(fallback);
            }
        });
    }

    public void calculateDrivingRoute(double originLat, double originLon, double destLat, double destLon, GeoCallback<OsrmRouteResponse.Route> callback) {
        if (Double.isNaN(originLat) || Double.isNaN(originLon) || Double.isNaN(destLat) || Double.isNaN(destLon)) {
            callback.onError("Coordenadas de rota inválidas.");
            return;
        }

        String routeUrl = String.format(Locale.US, "%s%.6f,%.6f;%.6f,%.6f?overview=full&geometries=geojson", OSRM_BASE_URL, originLon, originLat, destLon, destLat);
        Log.d(TAG, "[OSRM ROUTE REQUEST] URL: " + routeUrl);
        Log.d(TAG, "[OSRM ROUTE INPUT] Origem: (" + originLat + ", " + originLon + ") -> Destino: (" + destLat + ", " + destLon + ")");

        geoServices.calculateRoute(routeUrl).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<OsrmRouteResponse> call, @NonNull Response<OsrmRouteResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    OsrmRouteResponse.Route route = response.body().getPrimaryRoute();
                    Log.d(TAG, "[OSRM ROUTE SUCCESS] Distância: " + route.getDistanceMeters() + "m | Duração: " + route.getDurationSeconds() + "s");
                    callback.onSuccess(route);
                } else {
                    Log.e(TAG, "[OSRM ROUTE ERROR] Código HTTP: " + response.code());
                    callback.onError("Erro ao calcular rota real de condução.");
                }
            }

            @Override
            public void onFailure(@NonNull Call<OsrmRouteResponse> call, @NonNull Throwable t) {
                Log.e(TAG, "[OSRM ROUTE FAILURE] " + t.getMessage());
                callback.onError("Falha na ligação ao serviço de rotas: " + t.getMessage());
            }
        });
    }
}
