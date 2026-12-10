package pt.ubi.pdm.boleiasubi.data.model;

import com.google.gson.annotations.SerializedName;

public class Trip {
    private String id;
    @SerializedName("driver_id")
    private String driverId;
    private String driverName;
    private String driverCourse;
    private String driverRating;
    private String origin;
    private String destination;
    private String departureTime;
    private String arrivalTime;
    private String date;
    @SerializedName("seats")
    private int availableSeats;
    private String price;
    private String status; // e.g. "2 lugares vagos", "Pendente", "Aceite"
    @SerializedName("meeting_point")
    private String meetingPoint;
    @SerializedName("date_time")
    private String dateTime;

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

    public String getId() { return id; }
    public String getDriverId() { return driverId; }
    public String getDriverName() { return driverName; }
    public String getDriverCourse() { return driverCourse; }
    public String getDriverRating() { return driverRating; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public String getDepartureTime() { return dateTime != null && dateTime.length() >= 16 ? dateTime.substring(11, 16) : departureTime; }
    public String getArrivalTime() { return arrivalTime; }
    public String getDate() { return dateTime != null && dateTime.length() >= 10 ? dateTime.substring(0, 10) : date; }
    public int getAvailableSeats() { return availableSeats; }
    public String getPrice() { return price; }
    public String getStatus() { return status; }
    public String getMeetingPoint() { return meetingPoint; }
}