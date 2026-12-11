package pt.ubi.pdm.boleiasubi.data.model;

import com.google.gson.annotations.SerializedName;

public class Trip {
    private String id;
    @SerializedName("driver_name")
    private String driverName;
    @SerializedName("driver_id")
    private String driverId;
    @SerializedName("driver_course")
    private String driverCourse;
    @SerializedName("driver_rating")
    private String driverRating;
    private String origin;
    private String destination;
    @SerializedName("departure_time")
    private String departureTime;
    @SerializedName("arrival_time")
    private String arrivalTime;
    private String date;
    @SerializedName("date_time") private String dateTime;
    @SerializedName(value = "available_seats", alternate = {"seats"})
    private int availableSeats;
    private String price;
    private String status;
    @SerializedName("meeting_point")
    private String meetingPoint;

    @SerializedName("origin_lat")
    private Double originLat;
    @SerializedName("origin_lon")
    private Double originLon;
    @SerializedName("destination_lat")
    private Double destinationLat;
    @SerializedName("destination_lon")
    private Double destinationLon;
    @SerializedName("route_geojson")
    private String routeGeoJson;
    @SerializedName("detour_meters")
    private Double detourMeters;

    public Trip(String id, String driverName, String driverCourse, String driverRating,
                String origin, String destination, String departureTime, String arrivalTime,
                String date, int availableSeats, String price, String status, String meetingPoint) {
        this.id = id;
        this.driverName = driverName;
        this.driverCourse = driverCourse;
        this.driverRating = driverRating;
        this.origin = origin;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.date = date;
        this.availableSeats = availableSeats;
        this.price = price;
        this.status = status;
        this.meetingPoint = meetingPoint;
    }

    public Trip(String id, String driverName, String driverCourse, String driverRating,
                String origin, String destination, String departureTime, String arrivalTime,
                String date, int availableSeats, String price, String status, String meetingPoint,
                Double originLat, Double originLon, Double destinationLat, Double destinationLon,
                String routeGeoJson) {
        this(id, driverName, driverCourse, driverRating, origin, destination, departureTime, arrivalTime, date, availableSeats, price, status, meetingPoint);
        this.originLat = originLat;
        this.originLon = originLon;
        this.destinationLat = destinationLat;
        this.destinationLon = destinationLon;
        this.routeGeoJson = routeGeoJson;
    }

    public String getId() { return id; }
    public String getDriverName() {
        if (driverName == null || driverName.contains("@")) return null;
        String name = driverName.trim();
        return name.isEmpty() ? null : name;
    }
    public String getDriverId() { return driverId != null ? driverId : driverName; }
    public String getDriverCourse() { return driverCourse; }
    public String getDriverRating() { return driverRating; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public String getDepartureTime() { return departureTime != null ? departureTime : dateTime != null && dateTime.length() >= 16 ? dateTime.substring(11, 16) : null; }
    public String getArrivalTime() { return arrivalTime; }
    public String getDate() { return date != null ? date : dateTime != null && dateTime.length() >= 10 ? dateTime.substring(0, 10) : null; }
    public int getAvailableSeats() { return availableSeats; }
    public String getPrice() { return price; }
    public String getStatus() { return status; }
    public String getMeetingPoint() { return meetingPoint; }

    public Double getOriginLat() { return originLat; }
    public Double getOriginLon() { return originLon; }
    public Double getDestinationLat() { return destinationLat; }
    public Double getDestinationLon() { return destinationLon; }
    public String getRouteGeoJson() { return routeGeoJson; }
    public Double getDetourMeters() { return detourMeters; }

    public void setCoordinates(Double originLat, Double originLon, Double destinationLat, Double destinationLon) {
        this.originLat = originLat;
        this.originLon = originLon;
        this.destinationLat = destinationLat;
        this.destinationLon = destinationLon;
    }

    public void setRouteGeoJson(String routeGeoJson) {
        this.routeGeoJson = routeGeoJson;
    }
}
