package pt.ubi.pdm.boleiasubi;

public class RideRequest {
    private String id;
    private String passengerName;
    private String passengerInfo;
    private String status; // "Pendente", "Aceite", "Recusado"

    public RideRequest(String id, String passengerName, String passengerInfo, String status) {
        this.id = id;
        this.passengerName = passengerName;
        this.passengerInfo = passengerInfo;
        this.status = status;
    }

    public String getId() { return id; }
    public String getPassengerName() { return passengerName; }
    public String getPassengerInfo() { return passengerInfo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}