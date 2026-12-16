package com.logistream.repository;

import com.logistream.database.Database;
import com.logistream.model.*;
import com.logistream.enums.*;
import java.sql.*;
import java.util.*;

public class ShipmentRepository {
    private final Map<Long,Shipment> demo=new java.util.concurrent.ConcurrentHashMap<>();
    public Shipment save(Shipment s){
        if(!Database.isAvailable()){demo.put(s.getId(),s);return s;}
        String sql="INSERT INTO shipments(customer_id,pickup_city,delivery_city,distance_km,weight_kg,parcel_type,delivery_type,priority,vehicle_id,warehouse_id,estimated_price,final_price,status) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            p.setLong(1,s.getCustomerId());p.setString(2,s.getPickupCity());p.setString(3,s.getDeliveryCity());p.setDouble(4,s.getDistanceKm());p.setDouble(5,s.getWeightKg());p.setString(6,s.getParcelType());p.setString(7,s.getDeliveryType().name());p.setString(8,s.getPriority().name());p.setLong(9,s.getVehicle().getId());
            if(s.getWarehouse()==null)p.setNull(10,Types.BIGINT);else p.setLong(10,s.getWarehouse().getId());
            p.setDouble(11,s.getEstimatedPrice());p.setDouble(12,s.getFinalPrice());p.setString(13,s.getStatus().name());
            p.executeUpdate();try(ResultSet r=p.getGeneratedKeys()){if(r.next()){Shipment saved=new Shipment(r.getLong(1),s.getCustomerId(),s.getPickupCity(),s.getDeliveryCity(),s.getDistanceKm(),s.getWeightKg(),s.getParcelType(),s.getDeliveryType(),s.getPriority(),s.getEstimatedPrice(),s.getVehicle());saved.setStatus(s.getStatus());saved.setFinalPrice(s.getFinalPrice());saved.setWarehouse(s.getWarehouse());return saved;}}
        }catch(SQLException e){throw new RuntimeException("Could not save shipment. Check schema and IDs: "+e.getMessage(),e);}
        return s;
    }
    private Shipment mapRow(ResultSet r) throws SQLException {
        Vehicle v = new Vehicle(r.getLong("vehicle_id"), r.getString("vehicle_name"), r.getDouble("capacity_kg"),
                r.getDouble("base_rate"), r.getDouble("per_km_rate"), true);
        Shipment s = new Shipment(r.getLong("shipment_id"), r.getLong("customer_id"), r.getString("pickup_city"),
                r.getString("delivery_city"), r.getDouble("distance_km"), r.getDouble("weight_kg"),
                r.getString("parcel_type"), DeliveryType.valueOf(r.getString("delivery_type")),
                Priority.valueOf(r.getString("priority")), r.getDouble("estimated_price"), v);
        s.setStatus(ShipmentStatus.valueOf(r.getString("status")));
        s.setFinalPrice(r.getDouble("final_price"));
        long warehouseId=r.getLong("warehouse_id");
        if(!r.wasNull()) s.setWarehouse(new Warehouse(warehouseId, r.getString("warehouse_name"), r.getString("warehouse_city"), 0, 0));
        return s;
    }
    private String selectSql(){return "SELECT s.*,v.vehicle_name,v.capacity_kg,v.base_rate,v.per_km_rate,w.warehouse_name,w.city AS warehouse_city FROM shipments s JOIN vehicles v ON s.vehicle_id=v.vehicle_id LEFT JOIN warehouses w ON s.warehouse_id=w.warehouse_id";}
    public Optional<Shipment> find(long id){
        if(!Database.isAvailable())return Optional.ofNullable(demo.get(id));
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(selectSql()+" WHERE s.shipment_id=?")){
            p.setLong(1,id);try(ResultSet r=p.executeQuery()){if(r.next())return Optional.of(mapRow(r));}
        }catch(SQLException e){throw new RuntimeException("Could not load shipment: "+e.getMessage(),e);}return Optional.empty();
    }
    public List<Shipment> findByCustomer(long customerId){
        if(!Database.isAvailable())return demo.values().stream().filter(s->s.getCustomerId()==customerId).toList();
        return query(selectSql()+" WHERE s.customer_id=? ORDER BY s.created_at DESC",customerId);
    }
    public List<Shipment> findAll(){
        if(!Database.isAvailable())return new ArrayList<>(demo.values());
        return query(selectSql()+" ORDER BY s.created_at DESC",null);
    }
    private List<Shipment> query(String sql,Long customerId){
        List<Shipment> out=new ArrayList<>();
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(sql)){
            if(customerId!=null)p.setLong(1,customerId);
            try(ResultSet r=p.executeQuery()){while(r.next())out.add(mapRow(r));}
        }catch(SQLException e){throw new RuntimeException("Could not load shipments: "+e.getMessage(),e);}return out;
    }
    public void updateStatus(Shipment s){
        if(!Database.isAvailable())return;
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("UPDATE shipments SET status=?,warehouse_id=?,final_price=? WHERE shipment_id=?")){
            p.setString(1,s.getStatus().name());if(s.getWarehouse()==null)p.setNull(2,Types.BIGINT);else p.setLong(2,s.getWarehouse().getId());p.setDouble(3,s.getFinalPrice());p.setLong(4,s.getId());p.executeUpdate();
        }catch(SQLException e){throw new RuntimeException("Could not update shipment: "+e.getMessage(),e);}
    }
}
