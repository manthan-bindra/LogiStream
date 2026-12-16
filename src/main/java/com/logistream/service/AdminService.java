package com.logistream.service;

import com.logistream.model.*;
import com.logistream.repository.*;
import com.logistream.enums.ShipmentStatus;
import java.util.*;

public class AdminService {
    private final WarehouseRepository warehouses; private final ShipmentRepository shipments;
    public AdminService(WarehouseRepository w,ShipmentRepository s){warehouses=w;shipments=s;}
    public List<Warehouse> availableWarehouses(){return warehouses.findAvailable();}
    public boolean allocate(long shipmentId,Warehouse warehouse){
        Optional<Shipment> found=shipments.find(shipmentId);if(found.isEmpty())return false;
        Shipment s=found.get();if(!warehouses.allocate(warehouse.getId()))return false;
        s.setWarehouse(warehouse);s.setFinalPrice(s.getEstimatedPrice());s.setStatus(ShipmentStatus.CONFIRMED);
        shipments.updateStatus(s);return true;
    }
}
