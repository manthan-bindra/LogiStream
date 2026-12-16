package com.logistream.model;
public class Quotation {
    private final double estimatedPrice; private final String breakdown;
    public Quotation(double price,String breakdown){this.estimatedPrice=price;this.breakdown=breakdown;}
    public double getEstimatedPrice(){return estimatedPrice;} public String getBreakdown(){return breakdown;}
}
