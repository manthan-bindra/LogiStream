package com.logistream.service;

import com.logistream.model.*;
import com.logistream.repository.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/** Clearly labelled, scheduled simulation; it is not GPS or a live vehicle feed. */
public class TrackingSimulationService implements AutoCloseable {
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2, r -> {
        Thread t = new Thread(r, "logistream-tracking-simulator"); t.setDaemon(true); return t;
    });
    private final ShipmentCheckpointRepository checkpoints;
    private final TrackingRepository events;
    private final ShipmentRepository shipments;
    private final long intervalSeconds;
    private final Set<Long> running = ConcurrentHashMap.newKeySet();
    private final Map<Long,ScheduledFuture<?>> jobs = new ConcurrentHashMap<>();

    public TrackingSimulationService(ShipmentCheckpointRepository checkpoints, TrackingRepository events,
                                     ShipmentRepository shipments, long intervalSeconds) {
        this.checkpoints = checkpoints; this.events = events; this.shipments = shipments;
        if (intervalSeconds < 1) throw new IllegalArgumentException("Simulation interval must be at least one second.");
        this.intervalSeconds = intervalSeconds;
    }

    public void start(Shipment shipment) {
        if (!running.add(shipment.getId())) return;
        List<String> route = routeFor(shipment.getPickupCity(), shipment.getDeliveryCity());
        LocalDateTime now = LocalDateTime.now();
        List<ShipmentCheckpoint> plan = new ArrayList<>();
        for (int i = 0; i < route.size(); i++) plan.add(new ShipmentCheckpoint(shipment.getId(), i + 1, route.get(i), now.plusSeconds(intervalSeconds * i)));
        checkpoints.saveAll(shipment.getId(), plan);
        events.add(new TrackingEvent(shipment.getId(), route.get(0), "SIMULATION STARTED — simulated route tracking; not GPS."));
        ScheduledFuture<?> job=scheduler.scheduleAtFixedRate(new Runnable() {
            private int index = 0;
            private final AtomicBoolean stopped = new AtomicBoolean(false);
            @Override public void run() {
                try {
                    if (stopped.get() || index >= route.size()) { running.remove(shipment.getId()); jobs.remove(shipment.getId()); return; }
                    com.logistream.enums.ShipmentStatus currentStatus=shipments.find(shipment.getId()).map(Shipment::getStatus).orElse(shipment.getStatus());
                    if(currentStatus!=com.logistream.enums.ShipmentStatus.DISPATCHED&&currentStatus!=com.logistream.enums.ShipmentStatus.IN_TRANSIT){stopped.set(true);running.remove(shipment.getId());jobs.remove(shipment.getId());return;}
                    LocalDateTime time = LocalDateTime.now();
                    ShipmentCheckpoint cp = plan.get(index);
                    checkpoints.markArrival(shipment.getId(), cp.getSequenceNo(), time);
                    events.add(new TrackingEvent(shipment.getId(), cp.getLocation(), "SIMULATED ARRIVAL at checkpoint " + cp.getSequenceNo() + "/" + route.size()));
                    if(index>0&&shipment.getStatus()==com.logistream.enums.ShipmentStatus.DISPATCHED){shipment.setStatus(com.logistream.enums.ShipmentStatus.IN_TRANSIT);shipments.updateStatus(shipment);}
                    if (index == route.size() - 1) {
                        // Arrival at destination is not proof of handover. OTP verification is mandatory.
                        events.add(new TrackingEvent(shipment.getId(), cp.getLocation(), "Destination reached; awaiting OTP-verified proof of delivery."));
                        stopped.set(true); running.remove(shipment.getId());jobs.remove(shipment.getId());
                    } else {
                        checkpoints.markDeparture(shipment.getId(), cp.getSequenceNo(), LocalDateTime.now());
                    }
                    index++;
                } catch (RuntimeException ex) { com.logistream.common.AppLogger.log("Tracking simulation stopped for shipment "+shipment.getId()+": "+ex.getMessage());stopped.set(true); running.remove(shipment.getId());jobs.remove(shipment.getId()); }
            }
        }, 0, intervalSeconds, TimeUnit.SECONDS);
        jobs.put(shipment.getId(),job);
    }

    public List<ShipmentCheckpoint> timeline(long shipmentId) { return checkpoints.find(shipmentId); }

    /** Cancels an earlier route run before a scheduled retry is dispatched. */
    public void stop(long shipmentId) { ScheduledFuture<?> job=jobs.remove(shipmentId);if(job!=null)job.cancel(false);running.remove(shipmentId); }

    private List<String> routeFor(String from, String to) {
        String a = from.trim(), b = to.trim();
        if (a.equalsIgnoreCase("Chandigarh") && b.equalsIgnoreCase("Delhi")) return List.of(a, "Ambala", "Karnal", "Panipat", b);
        if (a.equalsIgnoreCase("Delhi") && b.equalsIgnoreCase("Chandigarh")) return List.of(a, "Panipat", "Karnal", "Ambala", b);
        return List.of(a, b);
    }

    @Override public void close() {
        scheduler.shutdown();
        jobs.values().forEach(job->job.cancel(false));jobs.clear();running.clear();
        try { if (!scheduler.awaitTermination(3, TimeUnit.SECONDS)) scheduler.shutdownNow(); }
        catch (InterruptedException e) { scheduler.shutdownNow(); Thread.currentThread().interrupt(); }
    }
}
