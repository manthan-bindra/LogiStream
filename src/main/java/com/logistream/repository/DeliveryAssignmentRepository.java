package com.logistream.repository;
import com.logistream.database.Database;
import com.logistream.model.DeliveryAssignment;
import java.sql.*;
import java.util.*;
public class DeliveryAssignmentRepository {
    private final Map<Long,DeliveryAssignment> assignments=new java.util.concurrent.ConcurrentHashMap<>();
    public void assign(DeliveryAssignment assignment){
        assignments.put(assignment.shipmentId(),assignment);
        if(!Database.isAvailable())return;
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(
            "INSERT INTO delivery_assignments(shipment_id,agent_name) VALUES(?,?) ON DUPLICATE KEY UPDATE agent_name=VALUES(agent_name)")){
            p.setLong(1,assignment.shipmentId());p.setString(2,assignment.agentName());p.executeUpdate();
        }catch(SQLException e){throw new RuntimeException("Could not save delivery assignment: "+e.getMessage(),e);}
    }
    public Optional<DeliveryAssignment> find(long shipmentId){
        if(!Database.isAvailable())return Optional.ofNullable(assignments.get(shipmentId));
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("SELECT shipment_id,agent_name FROM delivery_assignments WHERE shipment_id=?")){
            p.setLong(1,shipmentId);try(ResultSet r=p.executeQuery()){if(r.next())return Optional.of(new DeliveryAssignment(r.getLong(1),r.getString(2)));}
        }catch(SQLException e){throw new RuntimeException("Could not load delivery assignment: "+e.getMessage(),e);}
        return Optional.empty();
    }
}
