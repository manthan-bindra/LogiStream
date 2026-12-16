package com.logistream.service;
import com.logistream.model.Warehouse;
public class AllocationPolicy {
    public boolean hasCapacity(Warehouse warehouse){return warehouse!=null&&warehouse.getAvailableUnits()>0;}
}
