package com.logistream.model;

import com.logistream.common.Identifiable;

public class Vehicle implements Identifiable {
    private final long id;
    private final String name;
    private final double capacityKg, baseRate, perKmRate;
    private boolean available;
    public Vehicle(long id, String name, double capacityKg, double baseRate, double perKmRate, boolean available) {
        this.id=id; this.name=name; this.capacityKg=capacityKg; this.baseRate=baseRate;
        this.perKmRate=perKmRate; this.available=available;
    }
    public long getId(){return id;} public String getName(){return name;}
    public double getCapacityKg(){return capacityKg;} public double getBaseRate(){return baseRate;}
    public double getPerKmRate(){return perKmRate;} public boolean isAvailable(){return available;}
    public void setAvailable(boolean value){available=value;}
    public double calculateCost(double distance){return baseRate + perKmRate * distance;}
    @Override public String toString(){return id+" | "+name+" | capacity "+capacityKg+" kg | estimated vehicle cost Rs."+String.format("%.2f",baseRate)+" + distance | "+(available?"Available":"Unavailable");}
}
