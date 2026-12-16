package com.logistream.service;
import com.logistream.enums.ShipmentStatus;
import com.logistream.model.*;
import com.logistream.repository.*;
import java.util.*;
import java.util.stream.Collectors;
public class AdminAnalyticsService {
    private final ShipmentRepository shipments; private final WarehouseRepository warehouses; private final VehicleRepository vehicles;
    public AdminAnalyticsService(ShipmentRepository s,WarehouseRepository w,VehicleRepository v){shipments=s;warehouses=w;vehicles=v;}
    public Map<String,Long> shipmentCounts(){List<Shipment> all=shipments.findAll();Map<String,Long> result=new LinkedHashMap<>();result.put("Total shipments",(long)all.size());for(ShipmentStatus st:ShipmentStatus.values())result.put(st.name(),all.stream().filter(s->s.getStatus()==st).count());result.put("Pending shipments",all.stream().filter(s->s.getStatus()==ShipmentStatus.PENDING_ADMIN||s.getStatus()==ShipmentStatus.CONFIRMED||s.getStatus()==ShipmentStatus.DISPATCHED||s.getStatus()==ShipmentStatus.IN_TRANSIT).count());return result;}
    public Map<String,String> vehicleUtilization(){Map<String,String> result=new LinkedHashMap<>();List<Shipment> all=shipments.findAll();for(Vehicle v:vehicles.findAll()){List<Shipment> assignedShipments=all.stream().filter(s->s.getVehicle()!=null&&s.getVehicle().getId()==v.getId()).toList();long assigned=assignedShipments.size();double load=assignedShipments.stream().mapToDouble(Shipment::getWeightKg).sum();double utilization=assigned==0?0.0:(load/(v.getCapacityKg()*assigned))*100.0;result.put(v.getName(),assigned+" shipment(s) assigned; average capacity used "+String.format(Locale.ROOT,"%.1f%%",utilization)+"; "+(v.isAvailable()?"available":"unavailable"));}return result;}
    public Map<String,String> warehouseCapacity(){return warehouses.findAll().stream().collect(Collectors.toMap(Warehouse::getName,w->(w.getCapacity()-w.getAvailableUnits())+" used / "+w.getCapacity()+" total; "+w.getAvailableUnits()+" free",(a,b)->a,LinkedHashMap::new));}
}
