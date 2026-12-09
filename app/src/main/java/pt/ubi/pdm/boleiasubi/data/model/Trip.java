package pt.ubi.pdm.boleiasubi.data.model;

public class Trip {
    private String id;
    private String driverName;
    private String driverCourse;
    private String driverRating;
    private String origin;
    private String destination;
    private String departureTime;
    private String arrivalTime;
    private String date;
    private int availableSeats;
    private String price;
    private String status; // e.g. "2 lugares vagos", "Pendente", "Aceite"
    private String meetingPoint;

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
    public String getDriverName() { return driverName; }
    public String getDriverCourse() { return driverCourse; }
    public String getDriverRating() { return driverRating; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public String getDepartureTime() { return departureTime; }
    public String getArrivalTime() { return arrivalTime; }
    public String getDate() { return date; }
    public int getAvailableSeats() { return availableSeats; }
    public String getPrice() { return price; }
    public String getStatus() { return status; }
    public String getMeetingPoint() { return meetingPoint; }
}