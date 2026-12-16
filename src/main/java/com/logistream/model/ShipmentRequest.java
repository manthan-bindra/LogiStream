package com.logistream.model;
import com.logistream.enums.DeliveryType;
public record ShipmentRequest(long customerId,String pickupCity,String deliveryCity,double distanceKm,double weightKg,String parcelType,DeliveryType deliveryType) {}
