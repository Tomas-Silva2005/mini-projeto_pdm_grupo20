package pt.ubi.pdm.boleiasubi.ui.common;

import android.util.Log;
import org.json.JSONArray;
import org.json.JSONObject;
import org.maplibre.android.geometry.LatLng;

import java.util.ArrayList;
import java.util.List;

public class GeoJsonParser {

    private static final String TAG = "BoleiasGeo";

    public static List<LatLng> parseLineString(String geoJsonStr) {
        List<LatLng> points = new ArrayList<>();
        if (geoJsonStr == null || geoJsonStr.trim().isEmpty()) {
            Log.w(TAG, "[GEOJSON PARSER] String GeoJSON nulo ou vazio.");
            return points;
        }

        try {
            JSONObject json = new JSONObject(geoJsonStr);
            JSONArray coordinates = json.optJSONArray("coordinates");
            if (coordinates != null) {
                for (int i = 0; i < coordinates.length(); i++) {
                    JSONArray point = coordinates.optJSONArray(i);
                    if (point != null && point.length() >= 2) {
                        // GeoJSON [longitude (X), latitude (Y)] -> MapLibre LatLng(latitude (Y), longitude (X))
                        double lon = point.getDouble(0);
                        double lat = point.getDouble(1);
                        points.add(new LatLng(lat, lon));
                    }
                }
                if (!points.isEmpty()) {
                    LatLng start = points.get(0);
                    LatLng end = points.get(points.size() - 1);
                    Log.d(TAG, "[GEOJSON PARSER SUCCESS] Pontos extraídos: " + points.size() +
                            " | Inicio: (" + start.getLatitude() + ", " + start.getLongitude() + ")" +
                            " | Fim: (" + end.getLatitude() + ", " + end.getLongitude() + ")");
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "[GEOJSON PARSER ERROR] " + e.getMessage());
        }

        return points;
    }
}
