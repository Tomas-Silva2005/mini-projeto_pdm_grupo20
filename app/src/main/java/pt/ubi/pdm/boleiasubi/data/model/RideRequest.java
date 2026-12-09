package pt.ubi.pdm.boleiasubi.data.model;

public class RideRequest {
    public enum Status { PENDING, ACCEPTED, REJECTED }

    private final String passengerName;
    private final String passengerInfo;
    private Status status = Status.PENDING;

    public RideRequest(String passengerName, String passengerInfo) {
        this.passengerName = passengerName;
        this.passengerInfo = passengerInfo;
    }

    public String getPassengerName() { return passengerName; }
    public String getPassengerInfo() { return passengerInfo; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
