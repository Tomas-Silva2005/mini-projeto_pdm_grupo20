package pt.ubi.pdm.boleiasubi.data.remote;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class GeoapifyResponse {

    @SerializedName("results")
    private List<GeoapifyResult> results;

    public List<GeoapifyResult> getResults() {
        return results;
    }

    public static class GeoapifyResult {
        @SerializedName("formatted")
        private String formatted;

        @SerializedName("lat")
        private Double lat;

        @SerializedName("lon")
        private Double lon;

        @SerializedName("result_type")
        private String resultType;

        @SerializedName("housenumber")
        private String housenumber;

        @SerializedName("street")
        private String street;

        @SerializedName("city")
        private String city;

        @SerializedName("postcode")
        private String postcode;

        @SerializedName("confidence")
        private Double confidence;

        @SerializedName("confidence_building_level")
        private Double confidenceBuildingLevel;

        @SerializedName("match_type")
        private String matchType;

        public String getFormatted() {
            return formatted != null ? formatted : "";
        }

        public Double getLat() {
            return lat;
        }

        public Double getLon() {
            return lon;
        }

        public String getResultType() {
            return resultType != null ? resultType : "";
        }

        public String getHousenumber() {
            return housenumber;
        }

        public String getStreet() {
            return street;
        }

        public String getCity() {
            return city;
        }

        public String getPostcode() {
            return postcode;
        }

        public double getConfidence() {
            return confidence != null ? confidence : 0.0;
        }

        public double getConfidenceBuildingLevel() {
            return confidenceBuildingLevel != null ? confidenceBuildingLevel : 0.0;
        }

        public String getMatchType() {
            return matchType != null ? matchType : "";
        }

        public boolean isValidCoordinates() {
            if (lat == null || lon == null) return false;
            return (lat >= -90.0 && lat <= 90.0) &&
                   (lon >= -180.0 && lon <= 180.0) &&
                   !(lat == 0.0 && lon == 0.0);
        }

        public LocationSearchResult toLocationSearchResult() {
            return new LocationSearchResult(
                    getFormatted(),
                    lat != null ? lat : Double.NaN,
                    lon != null ? lon : Double.NaN
            );
        }
    }
}
