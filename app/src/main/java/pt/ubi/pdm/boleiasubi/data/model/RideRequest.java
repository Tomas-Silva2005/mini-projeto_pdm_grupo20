package pt.ubi.pdm.boleiasubi.data.model;

import com.google.gson.annotations.SerializedName;

public class RideRequest {
    public enum Status {
        @SerializedName("pending") PENDING,
        @SerializedName("accepted") ACCEPTED,
        @SerializedName("rejected") REJECTED
    }

    private String id;
    @SerializedName("trip_id") private String tripId;
    @SerializedName("passenger_name") private String passengerName;
    @SerializedName("passenger_info") private String passengerInfo;
    private Status status;

    public RideRequest() {}

    public RideRequest(String passengerName, String passengerInfo) {
        this.passengerName = passengerName;
        this.passengerInfo = passengerInfo;
        this.status = Status.PENDING;
    }

    public String getId() { return id; }
    public String getTripId() { return tripId; }
    public String getPassengerName() { return passengerName; }
    public String getPassengerInfo() { return passengerInfo; }
    public Status getStatus() { return status == null ? Status.PENDING : status; }

    public boolean isAccepted() { return getStatus() == Status.ACCEPTED; }
    public boolean isRejected() { return getStatus() == Status.REJECTED; }
    public boolean isPending() { return getStatus() == Status.PENDING; }
}
