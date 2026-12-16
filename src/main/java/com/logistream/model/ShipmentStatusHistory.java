package com.logistream.model;
import com.logistream.enums.ShipmentStatus;
import java.time.LocalDateTime;
public record ShipmentStatusHistory(long shipmentId,ShipmentStatus status,LocalDateTime changedAt,String note) {}
