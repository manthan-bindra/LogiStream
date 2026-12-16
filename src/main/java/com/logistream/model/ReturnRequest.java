package com.logistream.model;
public class ReturnRequest {
    private final long shipmentId; private final String reason;
    public ReturnRequest(long shipmentId,String reason){this.shipmentId=shipmentId;this.reason=reason;}
    public long getShipmentId(){return shipmentId;} public String getReason(){return reason;}
}
