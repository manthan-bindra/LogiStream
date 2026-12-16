package com.logistream.service;

import com.logistream.model.*;
import com.logistream.common.AppLogger;
import com.logistream.repository.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;

/** Periodically compares checkpoint ETAs with actual arrivals. Simulation only; no GPS feed. */
public class DelayMonitoringService implements AutoCloseable {
    private final ScheduledExecutorService scheduler=Executors.newSingleThreadScheduledExecutor(r->{Thread t=new Thread(r,"logistream-delay-monitor");t.setDaemon(true);return t;});
    private final ShipmentRepository shipments; private final ShipmentCheckpointRepository checkpoints; private final TrackingRepository tracking; private final DeliveryOperationsRepository operations;
    private final Set<String> alerted=ConcurrentHashMap.newKeySet();
    public DelayMonitoringService(ShipmentRepository s,ShipmentCheckpointRepository c,TrackingRepository t,DeliveryOperationsRepository o){shipments=s;checkpoints=c;tracking=t;operations=o;}
    public void start(){scheduler.scheduleWithFixedDelay(this::scanSafely,5,5,TimeUnit.SECONDS);}
    public void scanNow(){for(Shipment s:shipments.findAll()){
        if(s.getStatus()!=com.logistream.enums.ShipmentStatus.DISPATCHED&&s.getStatus()!=com.logistream.enums.ShipmentStatus.IN_TRANSIT)continue;
        for(ShipmentCheckpoint cp:checkpoints.find(s.getId())){
        boolean lateArrival=cp.getActualArrival()!=null&&cp.getActualArrival().isAfter(cp.getEstimatedArrival());
        boolean overdue=cp.getActualArrival()==null&&LocalDateTime.now().isAfter(cp.getEstimatedArrival());
        if(lateArrival||overdue){
            String key=s.getId()+":"+cp.getSequenceNo();if(alerted.add(key)&&!operations.hasDelayAlert(s.getId(),cp.getSequenceNo())){
                LocalDateTime observed=cp.getActualArrival()==null?LocalDateTime.now():cp.getActualArrival();
                long lateMinutes=Math.max(1,Duration.between(cp.getEstimatedArrival(),observed).toMinutes());
                checkpoints.shiftUpcomingEtas(s.getId(),cp.getSequenceNo(),lateMinutes);
                List<ShipmentCheckpoint> revisedPlan=checkpoints.find(s.getId());
                LocalDateTime revised=revisedPlan.isEmpty()?LocalDateTime.now().plusMinutes(lateMinutes):revisedPlan.get(revisedPlan.size()-1).getEstimatedArrival();
                if(revised.isBefore(LocalDateTime.now()))revised=LocalDateTime.now().plusMinutes(15);
                String message="Checkpoint "+cp.getLocation()+" is delayed by approximately "+lateMinutes+" minute(s). Revised estimated delivery: "+revised;
                operations.saveDelay(new DelayAlert(s.getId(),cp.getSequenceNo(),message,LocalDateTime.now(),revised));
                operations.notifyCustomer(s.getId(),message);AppLogger.log("Delay detected: shipment="+s.getId()+" checkpoint="+cp.getSequenceNo());tracking.add(new TrackingEvent(s.getId(),cp.getLocation(),message));
            }
        }
    }}
    }
    private void scanSafely(){try{scanNow();}catch(RuntimeException ex){System.err.println("Delay monitor: "+ex.getMessage());}}
    public List<DelayAlert> history(){return operations.delays();}
    @Override public void close(){scheduler.shutdown();try{if(!scheduler.awaitTermination(3,TimeUnit.SECONDS))scheduler.shutdownNow();}catch(InterruptedException e){scheduler.shutdownNow();Thread.currentThread().interrupt();}}
}
