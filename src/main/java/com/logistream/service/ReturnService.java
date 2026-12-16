package com.logistream.service;
import com.logistream.enums.ShipmentStatus;
import com.logistream.common.AppLogger;
import com.logistream.model.*;
import com.logistream.repository.*;
import java.time.LocalDateTime;
import java.util.*;
public class ReturnService {
    private final ShipmentRepository shipments; private final TrackingRepository tracking; private final DeliveryOperationsRepository operations;
    public ReturnService(ShipmentRepository repository){this(repository,new TrackingRepository(),new DeliveryOperationsRepository());}
    public ReturnService(ShipmentRepository repository,TrackingRepository tracking,DeliveryOperationsRepository operations){this.shipments=repository;this.tracking=tracking;this.operations=operations;}
    public void requestReturn(Shipment shipment,String reason){
        if(shipment.getStatus()!=ShipmentStatus.DELIVERY_FAILED)throw new IllegalStateException("A return can only start after a failed delivery.");
        if(reason==null||reason.isBlank())throw new IllegalArgumentException("Return reason is required.");
        if(operations.hasReturnRequest(shipment.getId()))throw new IllegalStateException("A return journey is already active for this shipment.");
        List<String> route=reverseRoute(shipment.getPickupCity(),shipment.getDeliveryCity());
        operations.saveReturnRequest(shipment.getId(),reason);
        for(int i=0;i<route.size();i++)operations.saveReturnCheckpoint(new ReturnCheckpoint(shipment.getId(),i+1,route.get(i),null,null));
        tracking.add(new TrackingEvent(shipment.getId(),shipment.getDeliveryCity(),"Return initiated: "+reason+". Reverse journey started."));
        operations.notifyCustomer(shipment.getId(),"Return initiated: "+reason+".");AppLogger.log("Return initiated: shipment="+shipment.getId()+" reason="+reason);
    }
    public void arriveAtNextStop(Shipment shipment){
        List<ReturnCheckpoint> timeline=operations.returnTimeline(shipment.getId());
        if(timeline.isEmpty())throw new IllegalStateException("No return journey has been initiated.");
        int next=-1;for(int i=0;i<timeline.size();i++)if(timeline.get(i).arrivedAt()==null){next=i;break;}
        if(next<0)throw new IllegalStateException("All reverse checkpoints are already completed.");
        if(next>0&&timeline.get(next-1).departedAt()==null)throw new IllegalStateException("Depart the previous return checkpoint before recording the next arrival.");
        ReturnCheckpoint old=timeline.get(next);LocalDateTime now=LocalDateTime.now();operations.saveReturnCheckpoint(new ReturnCheckpoint(shipment.getId(),old.sequenceNo(),old.location(),now,null));
        tracking.add(new TrackingEvent(shipment.getId(),old.location(),"Return checkpoint arrival recorded."));
    }
    public void departFromCurrentStop(Shipment shipment){
        List<ReturnCheckpoint> timeline=operations.returnTimeline(shipment.getId());
        ReturnCheckpoint current=timeline.stream().filter(c->c.arrivedAt()!=null&&c.departedAt()==null).findFirst().orElseThrow(()->new IllegalStateException("No arrived return checkpoint is waiting for departure."));
        operations.saveReturnCheckpoint(new ReturnCheckpoint(shipment.getId(),current.sequenceNo(),current.location(),current.arrivedAt(),LocalDateTime.now()));
        boolean complete=timeline.stream().allMatch(c->c.sequenceNo()==current.sequenceNo()?true:c.arrivedAt()!=null&&c.departedAt()!=null);
        if(complete&&current.location().equalsIgnoreCase(shipment.getPickupCity())){shipment.setStatus(ShipmentStatus.RETURNED);shipments.updateStatus(shipment);operations.completeReturnRequest(shipment.getId());tracking.add(new TrackingEvent(shipment.getId(),current.location(),"Return completed; shipment marked RETURNED."));operations.notifyCustomer(shipment.getId(),"Returned shipment has arrived at origin.");AppLogger.log("Return completed: shipment="+shipment.getId());}
    }
    public List<ReturnCheckpoint> timeline(long id){return operations.returnTimeline(id);}
    private List<String> reverseRoute(String pickup,String delivery){if(pickup.equalsIgnoreCase("Chandigarh")&&delivery.equalsIgnoreCase("Delhi"))return List.of("Delhi","Panipat","Karnal","Ambala","Chandigarh");if(pickup.equalsIgnoreCase("Delhi")&&delivery.equalsIgnoreCase("Chandigarh"))return List.of("Chandigarh","Ambala","Karnal","Panipat","Delhi");return List.of(delivery,pickup);}
}
