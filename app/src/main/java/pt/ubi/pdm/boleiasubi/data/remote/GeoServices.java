package pt.ubi.pdm.boleiasubi.data.remote;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Query;
import retrofit2.http.Url;

public interface GeoServices {

    @GET
    Call<List<LocationSearchResult>> searchLocation(
            @Url String url,
            @Query("q") String query,
            @Query("format") String format,
            @Query("countrycodes") String countryCodes,
            @Query("limit") int limit,
            @Header("User-Agent") String userAgent
    );

    @GET
    Call<OsrmRouteResponse> calculateRoute(
            @Url String url,
            @Query("overview") String overview,
            @Query("geometries") String geometries
    );
}
