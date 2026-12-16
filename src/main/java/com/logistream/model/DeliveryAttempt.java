package com.logistream.model;
import java.time.LocalDateTime;
public record DeliveryAttempt(long shipmentId, int attemptNo, String reason, LocalDateTime attemptedAt, LocalDateTime rescheduledFor) {}
