package com.logistream.model;
import java.time.LocalDateTime;
public record ReturnCheckpoint(long shipmentId, int sequenceNo, String location, LocalDateTime arrivedAt, LocalDateTime departedAt) {}
