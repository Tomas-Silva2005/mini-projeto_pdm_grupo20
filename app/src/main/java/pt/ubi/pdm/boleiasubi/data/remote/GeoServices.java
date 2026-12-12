package pt.ubi.pdm.boleiasubi.data.remote;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Query;
import retrofit2.http.Url;

public interface GeoServices {

    @GET("search")
    Call<List<LocationSearchResult>> searchLocation(
            @Query("q") String query,
            @Query("format") String format,
            @Query("viewbox") String viewbox,
            @Query("limit") int limit,
            @Header("User-Agent") String userAgent
    );

    @GET("https://api.geoapify.com/v1/geocode/search")
    Call<GeoapifyResponse> searchGeoapify(
            @Query("text") String text,
            @Query("format") String format,
            @Query("filter") String filter,
            @Query("apiKey") String apiKey
    );

    @GET("reverse")
    Call<LocationSearchResult> reverseGeocode(
            @Query("lat") double lat,
            @Query("lon") double lon,
            @Query("format") String format,
            @Header("User-Agent") String userAgent
    );

    @GET
    Call<OsrmRouteResponse> calculateRoute(@Url String url);
}
