package com.logistream.model;
import java.time.LocalDateTime;
public record DeliveryConfirmation(long shipmentId, String receiverName, LocalDateTime deliveredAt, String remarks) {}
