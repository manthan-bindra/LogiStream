package com.logistream.repository;

import com.logistream.database.Database;
import com.logistream.model.ShipmentCheckpoint;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Persists ordered checkpoint plans and their actual arrival/departure times. */
public class ShipmentCheckpointRepository {
    private final Map<Long, List<ShipmentCheckpoint>> demo = new ConcurrentHashMap<>();

    public void saveAll(long shipmentId, List<ShipmentCheckpoint> checkpoints) {
        if (!Database.isAvailable()) { demo.put(shipmentId, new ArrayList<>(checkpoints)); return; }
        String sql = "INSERT INTO shipment_checkpoints(shipment_id,sequence_no,location,estimated_arrival) VALUES(?,?,?,?) ON DUPLICATE KEY UPDATE location=VALUES(location),estimated_arrival=VALUES(estimated_arrival),actual_arrival=NULL,actual_departure=NULL";
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement p = c.prepareStatement(sql)) {
                for (ShipmentCheckpoint cp : checkpoints) {
                    p.setLong(1, shipmentId); p.setInt(2, cp.getSequenceNo()); p.setString(3, cp.getLocation());
                    p.setTimestamp(4, Timestamp.valueOf(cp.getEstimatedArrival())); p.addBatch();
                }
                p.executeBatch(); c.commit();
            } catch (SQLException e) { c.rollback(); throw e; }
        } catch (SQLException e) { throw new IllegalStateException("Could not save route checkpoints: " + e.getMessage(), e); }
    }

    public List<ShipmentCheckpoint> find(long shipmentId) {
        if (!Database.isAvailable()) {List<ShipmentCheckpoint> list=demo.getOrDefault(shipmentId,List.of());synchronized(list){return new ArrayList<>(list);}}
        List<ShipmentCheckpoint> result = new ArrayList<>();
        String sql = "SELECT sequence_no,location,estimated_arrival,actual_arrival,actual_departure FROM shipment_checkpoints WHERE shipment_id=? ORDER BY sequence_no";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, shipmentId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    ShipmentCheckpoint cp = new ShipmentCheckpoint(shipmentId, r.getInt("sequence_no"), r.getString("location"), r.getTimestamp("estimated_arrival").toLocalDateTime());
                    Timestamp arrival = r.getTimestamp("actual_arrival"), departure = r.getTimestamp("actual_departure");
                    if (arrival != null) cp.markArrived(arrival.toLocalDateTime());
                    if (departure != null) cp.markDeparted(departure.toLocalDateTime());
                    result.add(cp);
                }
            }
        } catch (SQLException e) { throw new IllegalStateException("Could not load checkpoints: " + e.getMessage(), e); }
        return result;
    }

    public void markArrival(long shipmentId, int sequenceNo, LocalDateTime time) {
        updateTime(shipmentId, sequenceNo, "actual_arrival", time);
        if (!Database.isAvailable()) {
            List<ShipmentCheckpoint> list=demo.getOrDefault(shipmentId,List.of());synchronized(list){list.stream().filter(c -> c.getSequenceNo() == sequenceNo).findFirst().ifPresent(c -> c.markArrived(time));}
        }
    }
    public void markDeparture(long shipmentId, int sequenceNo, LocalDateTime time) {
        updateTime(shipmentId, sequenceNo, "actual_departure", time);
        if (!Database.isAvailable()) {
            List<ShipmentCheckpoint> list=demo.getOrDefault(shipmentId,List.of());synchronized(list){list.stream().filter(c -> c.getSequenceNo() == sequenceNo).findFirst().ifPresent(c -> c.markDeparted(time));}
        }
    }

    /** Adds a detected delay to every later planned stop so the customer sees a revised route ETA. */
    public void shiftUpcomingEtas(long shipmentId,int afterSequence,long delayMinutes) {
        if(delayMinutes<=0)return;
        if(!Database.isAvailable()) { List<ShipmentCheckpoint> list=demo.getOrDefault(shipmentId,List.of()); synchronized(list){list.stream().filter(cp->cp.getSequenceNo()>afterSequence).forEach(cp->cp.shiftEstimatedArrival(delayMinutes));} return; }
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("UPDATE shipment_checkpoints SET estimated_arrival=DATE_ADD(estimated_arrival, INTERVAL ? MINUTE) WHERE shipment_id=? AND sequence_no>?")) {
            p.setLong(1,delayMinutes);p.setLong(2,shipmentId);p.setInt(3,afterSequence);p.executeUpdate();
        } catch(SQLException e) { throw new IllegalStateException("Could not recalculate checkpoint ETAs: "+e.getMessage(),e); }
    }

    private void updateTime(long shipmentId, int sequenceNo, String column, LocalDateTime time) {
        if (!Database.isAvailable()) return;
        // Column is selected only by the two private, fixed call sites above.
        String sql = "UPDATE shipment_checkpoints SET " + column + "=? WHERE shipment_id=? AND sequence_no=?";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setTimestamp(1, Timestamp.valueOf(time)); p.setLong(2, shipmentId); p.setInt(3, sequenceNo);
            if (p.executeUpdate() != 1) throw new IllegalStateException("Checkpoint not found for shipment " + shipmentId);
        } catch (SQLException e) { throw new IllegalStateException("Could not update checkpoint: " + e.getMessage(), e); }
    }
}
