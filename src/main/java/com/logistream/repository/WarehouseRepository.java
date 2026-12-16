package com.logistream.repository;

import com.logistream.database.Database;
import com.logistream.model.Warehouse;
import java.sql.*;
import java.util.*;

public class WarehouseRepository {
    private final List<Warehouse> demo=new ArrayList<>(List.of(
        new Warehouse(1,"Chandigarh Central Warehouse","Chandigarh",200,180),
        new Warehouse(2,"Delhi Distribution Hub","Delhi",300,270)));
    public synchronized boolean allocate(long warehouseId){
        if(!Database.isAvailable()){
            return demo.stream().filter(w->w.getId()==warehouseId).findFirst().map(Warehouse::allocate).orElse(false);
        }
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("UPDATE warehouses SET available_units=available_units-1 WHERE warehouse_id=? AND available_units>0")){
            p.setLong(1,warehouseId);return p.executeUpdate()==1;
        }catch(SQLException e){throw new RuntimeException("Could not allocate warehouse capacity: "+e.getMessage(),e);}
    }
    public synchronized List<Warehouse> findAll(){
        if(!Database.isAvailable())return new ArrayList<>(demo);
        List<Warehouse> out=new ArrayList<>();try(Connection c=Database.getConnection();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT * FROM warehouses ORDER BY warehouse_id")){while(r.next())out.add(new Warehouse(r.getLong("warehouse_id"),r.getString("warehouse_name"),r.getString("city"),r.getInt("capacity_units"),r.getInt("available_units")));}catch(SQLException e){throw new RuntimeException("Could not load warehouses: "+e.getMessage(),e);}return out;
    }
    public List<Warehouse> findAvailable(){
        if(!Database.isAvailable())return demo.stream().filter(w->w.getAvailableUnits()>0).toList();
        List<Warehouse> out=new ArrayList<>();
        try(Connection c=Database.getConnection();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT * FROM warehouses WHERE available_units>0")){
            while(r.next())out.add(new Warehouse(r.getLong("warehouse_id"),r.getString("warehouse_name"),r.getString("city"),r.getInt("capacity_units"),r.getInt("available_units")));
        }catch(SQLException e){throw new RuntimeException("Could not load warehouses: "+e.getMessage(),e);}
        return out;
    }

    public Optional<Warehouse> allocateBestForCity(String city){
        List<Warehouse> candidates=new ArrayList<>(findAvailable());
        candidates.sort(Comparator
            .comparing((Warehouse w)->!w.getCity().equalsIgnoreCase(city.trim()))
            .thenComparing(Warehouse::getName));
        for(Warehouse warehouse:candidates){
            if(allocate(warehouse.getId()))return Optional.of(warehouse);
        }
        return Optional.empty();
    }
}
