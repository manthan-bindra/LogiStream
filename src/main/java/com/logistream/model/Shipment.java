package com.logistream.model;

import com.logistream.common.Identifiable;
import com.logistream.enums.*;

public class Shipment implements Identifiable {
    private final long id, customerId;
    private final String pickupCity, deliveryCity, parcelType;
    private final double distanceKm, weightKg, estimatedPrice;
    private double finalPrice;
    private final DeliveryType deliveryType;
    private final Priority priority;
    private Vehicle vehicle;
    private Warehouse warehouse;
    private ShipmentStatus status;
    public Shipment(long id,long customerId,String pickupCity,String deliveryCity,double distanceKm,double weightKg,
                    String parcelType,DeliveryType deliveryType,Priority priority,double estimatedPrice,Vehicle vehicle){
        this.id=id;this.customerId=customerId;this.pickupCity=pickupCity;this.deliveryCity=deliveryCity;
        this.distanceKm=distanceKm;this.weightKg=weightKg;this.parcelType=parcelType;this.deliveryType=deliveryType;
        this.priority=priority;this.estimatedPrice=estimatedPrice;this.vehicle=vehicle;this.status=ShipmentStatus.PENDING_ADMIN;
    }
    public long getId(){return id;} public long getCustomerId(){return customerId;}
    public String getPickupCity(){return pickupCity;} public String getDeliveryCity(){return deliveryCity;}
    public double getDistanceKm(){return distanceKm;} public double getWeightKg(){return weightKg;}
    public String getParcelType(){return parcelType;} public DeliveryType getDeliveryType(){return deliveryType;}
    public Priority getPriority(){return priority;} public double getEstimatedPrice(){return estimatedPrice;}
    public double getFinalPrice(){return finalPrice;} public void setFinalPrice(double v){finalPrice=v;}
    public Vehicle getVehicle(){return vehicle;} public String getVehicleName(){return vehicle==null?"Not selected":vehicle.getName();}
    public void setVehicle(Vehicle v){vehicle=v;} public Warehouse getWarehouse(){return warehouse;}
    public void setWarehouse(Warehouse w){warehouse=w;} public ShipmentStatus getStatus(){return status;}
    public void setStatus(ShipmentStatus s){status=s;}
    @Override public String toString(){return "LS"+id+" | "+pickupCity+" -> "+deliveryCity+" | "+weightKg+"kg | "+priority+" | "+getVehicleName()+" | "+(warehouse==null?"No warehouse":warehouse.getName())+" | "+status+" | Rs."+String.format("%.2f",finalPrice>0?finalPrice:estimatedPrice);}
}
