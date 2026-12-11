package pt.ubi.pdm.boleiasubi.ui.common;

import org.json.JSONArray;
import org.json.JSONObject;
import org.maplibre.android.geometry.LatLng;

import java.util.ArrayList;
import java.util.List;

public class GeoJsonParser {

    public static List<LatLng> parseLineString(String geoJsonStr) {
        List<LatLng> points = new ArrayList<>();
        if (geoJsonStr == null || geoJsonStr.trim().isEmpty()) {
            return points;
        }

        try {
            JSONObject json = new JSONObject(geoJsonStr);
            JSONArray coordinates = json.optJSONArray("coordinates");
            if (coordinates != null) {
                for (int i = 0; i < coordinates.length(); i++) {
                    JSONArray point = coordinates.optJSONArray(i);
                    if (point != null && point.length() >= 2) {
                        double lon = point.getDouble(0);
                        double lat = point.getDouble(1);
                        points.add(new LatLng(lat, lon));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return points;
    }
}
