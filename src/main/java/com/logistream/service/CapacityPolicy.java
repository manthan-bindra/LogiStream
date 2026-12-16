package com.logistream.service;
import com.logistream.model.Vehicle;
public class CapacityPolicy {
    public boolean canCarry(Vehicle vehicle,double parcelWeight){return vehicle!=null&&parcelWeight>0&&vehicle.getCapacityKg()>=parcelWeight;}
}
