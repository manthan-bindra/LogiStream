package com.logistream.model;

import java.time.LocalDateTime;

/** One ordered stop on a simulated shipment route. */
public class ShipmentCheckpoint {
    private final long shipmentId;
    private final int sequenceNo;
    private final String location;
    private volatile LocalDateTime estimatedArrival;
    private volatile LocalDateTime actualArrival;
    private volatile LocalDateTime actualDeparture;
    private volatile boolean completed;

    public ShipmentCheckpoint(long shipmentId, int sequenceNo, String location, LocalDateTime estimatedArrival) {
        this.shipmentId = shipmentId;
        this.sequenceNo = sequenceNo;
        this.location = location;
        this.estimatedArrival = estimatedArrival;
    }
    public long getShipmentId() { return shipmentId; }
    public int getSequenceNo() { return sequenceNo; }
    public String getLocation() { return location; }
    public LocalDateTime getEstimatedArrival() { return estimatedArrival; }
    public LocalDateTime getActualArrival() { return actualArrival; }
    public LocalDateTime getActualDeparture() { return actualDeparture; }
    public boolean isCompleted() { return completed; }
    public void markArrived(LocalDateTime time) { actualArrival = time; completed = true; }
    public void markDeparted(LocalDateTime time) { actualDeparture = time; }
    public void shiftEstimatedArrival(long minutes) { estimatedArrival = estimatedArrival.plusMinutes(minutes); }
}
