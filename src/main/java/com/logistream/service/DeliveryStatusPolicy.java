package com.logistream.service;
import com.logistream.enums.ShipmentStatus;
public class DeliveryStatusPolicy {
    public boolean isFinal(ShipmentStatus status){
        return status==ShipmentStatus.DELIVERED||status==ShipmentStatus.DELIVERY_FAILED||status==ShipmentStatus.RETURNED||status==ShipmentStatus.CANCELLED;
    }
}
