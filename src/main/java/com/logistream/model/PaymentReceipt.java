package com.logistream.model;
import java.time.LocalDateTime;
public record PaymentReceipt(long shipmentId,double amount,String paymentMode,LocalDateTime paidAt) {}
