package pt.ubi.pdm.boleiasubi.data.remote;

import com.google.gson.annotations.SerializedName;

public class LocationSearchResult {

    @SerializedName("display_name")
    private String displayName;

    @SerializedName("lat")
    private String lat;

    @SerializedName("lon")
    private String lon;

    public LocationSearchResult() {}

    public LocationSearchResult(String displayName, double lat, double lon) {
        this.displayName = displayName;
        this.lat = String.valueOf(lat);
        this.lon = String.valueOf(lon);
    }

    public String getDisplayName() {
        return displayName != null ? displayName : "";
    }

    public boolean isValidCoordinates() {
        if (lat == null || lon == null) return false;
        try {
            double latitude = Double.parseDouble(lat);
            double longitude = Double.parseDouble(lon);
            return (latitude >= -90.0 && latitude <= 90.0) &&
                   (longitude >= -180.0 && longitude <= 180.0) &&
                   !(latitude == 0.0 && longitude == 0.0);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public double getLatitude() {
        if (lat == null) return Double.NaN;
        try {
            double latitude = Double.parseDouble(lat);
            if (latitude >= -90.0 && latitude <= 90.0) {
                return latitude;
            }
        } catch (NumberFormatException ignored) {}
        return Double.NaN;
    }

    public double getLongitude() {
        if (lon == null) return Double.NaN;
        try {
            double longitude = Double.parseDouble(lon);
            if (longitude >= -180.0 && longitude <= 180.0) {
                return longitude;
            }
        } catch (NumberFormatException ignored) {}
        return Double.NaN;
    }
}
