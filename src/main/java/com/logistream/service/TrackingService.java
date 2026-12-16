package com.logistream.service;
import com.logistream.model.TrackingEvent;
import com.logistream.repository.TrackingRepository;
import java.util.List;
public class TrackingService {
    private final TrackingRepository repository;
    public TrackingService(TrackingRepository repository){this.repository=repository;}
    public void record(long shipmentId,String location,String note){repository.add(new TrackingEvent(shipmentId,location,note));}
    public List<TrackingEvent> history(long shipmentId){return repository.find(shipmentId);}
}
