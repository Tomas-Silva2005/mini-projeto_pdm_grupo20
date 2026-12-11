package pt.ubi.pdm.boleiasubi.data.remote;

import com.google.gson.annotations.SerializedName;

public class LocationSearchResult {
    @SerializedName("display_name")
    private String displayName;
    private String lat;
    private String lon;

    public LocationSearchResult() {}

    public LocationSearchResult(String displayName, double lat, double lon) {
        this.displayName = displayName;
        this.lat = String.valueOf(lat);
        this.lon = String.valueOf(lon);
    }

    public String getDisplayName() { return displayName; }
    public double getLatitude() {
        try {
            return Double.parseDouble(lat);
        } catch (Exception e) {
            return 0.0;
        }
    }
    public double getLongitude() {
        try {
            return Double.parseDouble(lon);
        } catch (Exception e) {
            return 0.0;
        }
    }
}
