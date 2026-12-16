package com.logistream.model;
import java.time.LocalDateTime;
public record DelayAlert(long shipmentId, int checkpointNo, String message, LocalDateTime createdAt, LocalDateTime revisedEta) {}
