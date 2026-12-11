package pt.ubi.pdm.boleiasubi.data.remote;

import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class OsrmRouteResponse {
    private String code;
    private List<Route> routes;

    public boolean isSuccess() {
        return "Ok".equalsIgnoreCase(code) && routes != null && !routes.isEmpty();
    }

    public Route getPrimaryRoute() {
        return isSuccess() ? routes.get(0) : null;
    }

    public static class Route {
        private double distance; // em metros
        private double duration; // em segundos
        private JsonElement geometry; // GeoJSON LineString

        public double getDistanceMeters() { return distance; }
        public double getDurationSeconds() { return duration; }
        public String getGeometryJson() {
            return geometry != null ? geometry.toString() : null;
        }
    }
}
