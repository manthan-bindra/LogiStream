package com.logistream.model;
import java.time.LocalDateTime;
public class TrackingEvent {
    private final long shipmentId; private final String location, description; private final LocalDateTime time;
    public TrackingEvent(long shipmentId,String location,String description){this(shipmentId,location,description,LocalDateTime.now());}
    public TrackingEvent(long shipmentId,String location,String description,LocalDateTime time){this.shipmentId=shipmentId;this.location=location;this.description=description;this.time=time;}
    public long getShipmentId(){return shipmentId;} public String getLocation(){return location;}
    public String getDescription(){return description;} public LocalDateTime getTime(){return time;}
    @Override public String toString(){return time+" | "+location+" | "+description;}
}
