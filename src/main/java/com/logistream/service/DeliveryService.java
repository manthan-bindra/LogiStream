package com.logistream.service;

import com.logistream.enums.ShipmentStatus;
import com.logistream.common.AppLogger;
import com.logistream.model.*;
import com.logistream.repository.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.security.SecureRandom;
import java.util.*;

public class DeliveryService {
    private final ShipmentRepository shipments; private final TrackingRepository tracking;
    private final DeliveryAssignmentRepository assignments; private final DeliveryOperationsRepository operations;
    private final SecureRandom random=new SecureRandom();
    private final List<String> availableAgents=List.of("Delivery Agent 1","Delivery Agent 2","Delivery Agent 3");
    public DeliveryService(ShipmentRepository s,TrackingRepository t,DeliveryAssignmentRepository a){this(s,t,a,new DeliveryOperationsRepository());}
    public DeliveryService(ShipmentRepository s,TrackingRepository t,DeliveryAssignmentRepository a,DeliveryOperationsRepository o){shipments=s;tracking=t;assignments=a;operations=o;}
    public Optional<Shipment> find(long id){return shipments.find(id);}
    public String dispatch(Shipment s){
        if(s.getStatus()!=ShipmentStatus.CONFIRMED)throw new IllegalStateException("Shipment must be confirmed before dispatch.");
        Optional<LocalDateTime> scheduled=operations.latestReschedule(s.getId());if(scheduled.isPresent()&&LocalDateTime.now().isBefore(scheduled.get()))throw new IllegalStateException("This retry is scheduled for "+scheduled.get()+" and cannot be dispatched early.");
        String agent=availableAgents.get((int)(Math.abs(s.getId())%availableAgents.size()));
        assignments.assign(new DeliveryAssignment(s.getId(),agent));s.setStatus(ShipmentStatus.DISPATCHED);shipments.updateStatus(s);
        tracking.add(new TrackingEvent(s.getId(),s.getPickupCity(),"Dispatched by "+agent));AppLogger.log("Shipment dispatched: "+s.getId()+" agent="+agent);return agent;
    }
    public void updateProgress(Shipment s,String location,String note){
        if(s.getStatus()!=ShipmentStatus.DISPATCHED&&s.getStatus()!=ShipmentStatus.IN_TRANSIT)throw new IllegalStateException("Shipment is not dispatched.");
        s.setStatus(ShipmentStatus.IN_TRANSIT);shipments.updateStatus(s);tracking.add(new TrackingEvent(s.getId(),location,note));
    }
    /** Generates a six digit, single-use OTP valid for ten minutes. The demo console displays it as a simulated SMS. */
    public String generateDeliveryOtp(Shipment s){
        if(s.getStatus()!=ShipmentStatus.DISPATCHED&&s.getStatus()!=ShipmentStatus.IN_TRANSIT)throw new IllegalStateException("Shipment is not out for delivery.");
        String otp=String.format(Locale.ROOT,"%06d",random.nextInt(1_000_000));
        operations.saveOtp(s.getId(),sha256(otp),LocalDateTime.now().plusMinutes(10));
        operations.notifyCustomer(s.getId(),"Your delivery verification OTP has been generated and is valid for 10 minutes.");return otp;
    }
    public void confirmDelivery(Shipment s,String otp,String receiver,String remarks){
        if(s.getStatus()!=ShipmentStatus.DISPATCHED&&s.getStatus()!=ShipmentStatus.IN_TRANSIT)throw new IllegalStateException("Shipment is not eligible for delivery confirmation.");
        if(receiver==null||receiver.isBlank())throw new IllegalArgumentException("Receiver name is required.");
        if(otp==null||!otp.matches("\\d{6}")||!operations.consumeOtp(s.getId(),sha256(otp),LocalDateTime.now()))throw new SecurityException("Invalid, expired, or already-used OTP. Delivery was not confirmed.");
        LocalDateTime now=LocalDateTime.now();operations.saveDelivery(new DeliveryConfirmation(s.getId(),receiver.trim(),now,remarks==null?"":remarks.trim()));
        s.setStatus(ShipmentStatus.DELIVERED);shipments.updateStatus(s);tracking.add(new TrackingEvent(s.getId(),s.getDeliveryCity(),"Delivered to "+receiver.trim()+" after OTP verification. "+(remarks==null?"":remarks)));
        operations.notifyCustomer(s.getId(),"Shipment delivered successfully at "+now+".");AppLogger.log("OTP-verified delivery confirmed: "+s.getId()+" receiver="+receiver.trim());
    }
    public int recordFailure(Shipment s,String reason,LocalDateTime rescheduledFor){
        if(s.getStatus()!=ShipmentStatus.DISPATCHED&&s.getStatus()!=ShipmentStatus.IN_TRANSIT)throw new IllegalStateException("Shipment must be dispatched before a failed-delivery attempt.");
        if(reason==null||reason.isBlank())throw new IllegalArgumentException("Failure reason is required.");
        int count=operations.attempts(s.getId()).size();if(count>=3)throw new IllegalStateException("Maximum three delivery attempts reached. Rescheduling is blocked.");
        int attempt=count+1;if(attempt==3&&rescheduledFor!=null)throw new IllegalStateException("Maximum three attempts reached; a third reschedule is not permitted.");
        if(rescheduledFor!=null&&!rescheduledFor.isAfter(LocalDateTime.now()))throw new IllegalArgumentException("Reschedule time must be in the future.");
        operations.addAttempt(new DeliveryAttempt(s.getId(),attempt,Objects.requireNonNull(reason),LocalDateTime.now(),rescheduledFor));
        s.setStatus(rescheduledFor==null?ShipmentStatus.DELIVERY_FAILED:ShipmentStatus.CONFIRMED);shipments.updateStatus(s);tracking.add(new TrackingEvent(s.getId(),s.getDeliveryCity(),"Delivery attempt "+attempt+" failed: "+reason));
        operations.notifyCustomer(s.getId(),"Delivery attempt "+attempt+" failed: "+reason+(rescheduledFor==null?"":"; rescheduled for "+rescheduledFor));
        AppLogger.log("Delivery failure: shipment="+s.getId()+" attempt="+attempt+" reason="+reason);return attempt;
    }
    public List<DeliveryAttempt> attempts(long shipmentId){return operations.attempts(shipmentId);}
    public List<String> notifications(long shipmentId){return operations.notifications(shipmentId);}
    /** Kept for non-delivery terminal events; DELIVERED is intentionally prohibited here. */
    public void finish(Shipment s,ShipmentStatus status,String location,String note){
        if(status==ShipmentStatus.DELIVERED)throw new SecurityException("Use OTP-verified confirmDelivery() to deliver a shipment.");
        if(status!=ShipmentStatus.DELIVERY_FAILED&&status!=ShipmentStatus.RETURNED)throw new IllegalArgumentException("Invalid final delivery status.");
        if(status==ShipmentStatus.RETURNED)throw new IllegalStateException("Use the return workflow to complete a return.");
        recordFailure(s,note,null);
    }
    public List<TrackingEvent> tracking(long id){return tracking.find(id);}
    private String sha256(String value){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}}
}
