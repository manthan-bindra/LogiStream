package com.logistream.repository;
import com.logistream.database.Database;
import com.logistream.model.TrackingEvent;
import java.sql.*;
import java.util.*;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
public class TrackingRepository {
    private final Map<Long,List<TrackingEvent>> demo=new ConcurrentHashMap<>();
    public void add(TrackingEvent e){
        demo.computeIfAbsent(e.getShipmentId(),k->Collections.synchronizedList(new ArrayList<>())).add(e);
        if(!Database.isAvailable())return;
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("INSERT INTO tracking_events(shipment_id,location,description) VALUES(?,?,?)")){
            p.setLong(1,e.getShipmentId());p.setString(2,e.getLocation());p.setString(3,e.getDescription());p.executeUpdate();
        }catch(SQLException ex){throw new RuntimeException("Could not save tracking event: "+ex.getMessage(),ex);}
    }
    public List<TrackingEvent> find(long shipmentId){
        if(!Database.isAvailable()){List<TrackingEvent> list=demo.getOrDefault(shipmentId,List.of());synchronized(list){return new ArrayList<>(list);}}
        List<TrackingEvent> out=new ArrayList<>();
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("SELECT shipment_id,location,description,event_time FROM tracking_events WHERE shipment_id=? ORDER BY event_time")){
            p.setLong(1,shipmentId);try(ResultSet r=p.executeQuery()){while(r.next())out.add(new TrackingEvent(r.getLong("shipment_id"),r.getString("location"),r.getString("description"),r.getTimestamp("event_time").toLocalDateTime()));}
        }catch(SQLException e){throw new RuntimeException("Could not load tracking events: "+e.getMessage(),e);}return out;
    }
}
