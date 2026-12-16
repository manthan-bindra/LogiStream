package com.logistream.service;

import com.logistream.common.IdGenerator;
import com.logistream.common.AppLogger;
import com.logistream.common.InvoiceWriter;
import com.logistream.enums.*;
import com.logistream.model.*;
import com.logistream.repository.*;
import java.io.IOException;
import java.util.*;

public class BookingService {
    private final VehicleRepository vehicles; private final ShipmentRepository shipments;
    private final WarehouseRepository warehouses; private final TrackingRepository tracking;
    private final PriorityEngine priorityEngine=new PriorityEngine(); private final PricingEngine pricingEngine=new PricingEngine();
    private final DistanceEstimator distanceEstimator=new DistanceEstimator();
    private final InvoiceWriter invoiceWriter=new InvoiceWriter();
    public BookingService(VehicleRepository v,ShipmentRepository s,WarehouseRepository w,TrackingRepository t){vehicles=v;shipments=s;warehouses=w;tracking=t;}
    public List<Vehicle> availableVehicles(double weight){return vehicles.findAvailable(weight);}
    public double estimateDistance(String pickup,String delivery){return distanceEstimator.estimate(pickup,delivery);}
    public int estimatedDeliveryDays(double distance,DeliveryType type){
        double kmPerDay=switch(type){case STANDARD->400.0;case EXPRESS->700.0;case URGENT->1000.0;};
        return Math.max(1,(int)Math.ceil(distance/kmPerDay));
    }
    public Shipment book(long customerId,String pickup,String delivery,double distance,double weight,String parcel,
                         DeliveryType type,Vehicle vehicle){
        if(vehicle.getCapacityKg()<weight)throw new IllegalArgumentException("Selected vehicle capacity is insufficient.");
        Warehouse warehouse=warehouses.allocateBestForCity(pickup)
            .orElseThrow(()->new IllegalStateException("No warehouse has available capacity; booking was not created."));
        Priority priority=priorityEngine.calculate(type,distance,weight);
        Quotation quotation=pricingEngine.quote(distance,weight,vehicle,priority);
        Shipment shipment=new Shipment(IdGenerator.next(),customerId,pickup,delivery,distance,weight,parcel,type,priority,quotation.getEstimatedPrice(),vehicle);
        shipment.setWarehouse(warehouse);
        shipment.setFinalPrice(quotation.getEstimatedPrice());
        shipment.setStatus(ShipmentStatus.CONFIRMED);
        Shipment saved=shipments.save(shipment);AppLogger.log("Shipment booked: "+saved.getId()+" customer="+customerId);
        tracking.add(new TrackingEvent(saved.getId(),warehouse.getCity(),"Booking confirmed; warehouse assigned: "+warehouse.getName()));
        try{invoiceWriter.write(saved);}catch(IOException e){System.err.println("Invoice could not be written: "+e.getMessage());}
        return saved;
    }
    public List<Shipment> history(long customerId){return shipments.findByCustomer(customerId);}
}
