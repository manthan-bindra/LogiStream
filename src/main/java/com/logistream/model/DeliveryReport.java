package com.logistream.model;
import java.time.LocalDate;
public record DeliveryReport(LocalDate date,int total,int delivered,int failed,int returned) {}
