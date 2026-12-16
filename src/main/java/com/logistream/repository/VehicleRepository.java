package com.logistream.repository;

import com.logistream.database.Database;
import com.logistream.model.Vehicle;
import java.sql.*;
import java.util.*;

public class VehicleRepository {
    private final List<Vehicle> demo = new ArrayList<>(List.of(
        new Vehicle(1,"Mini Van",100,150,4.5,true),
        new Vehicle(2,"Delivery Truck",1000,500,8,true),
        new Vehicle(3,"Heavy Cargo Truck",5000,1200,12,true)));
    public List<Vehicle> findAll(){
        if(!Database.isAvailable())return new ArrayList<>(demo);
        List<Vehicle> out=new ArrayList<>();try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM vehicles ORDER BY vehicle_id");ResultSet r=p.executeQuery()){while(r.next())out.add(new Vehicle(r.getLong("vehicle_id"),r.getString("vehicle_name"),r.getDouble("capacity_kg"),r.getDouble("base_rate"),r.getDouble("per_km_rate"),r.getBoolean("available")));}catch(SQLException e){throw new RuntimeException("Could not load vehicles: "+e.getMessage(),e);}return out;
    }
    public List<Vehicle> findAvailable(double weight){
        if(!Database.isAvailable())return demo.stream().filter(v->v.isAvailable()&&v.getCapacityKg()>=weight).toList();
        List<Vehicle> out=new ArrayList<>();
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM vehicles WHERE available=TRUE AND capacity_kg>=?")){
            p.setDouble(1,weight);try(ResultSet r=p.executeQuery()){while(r.next())out.add(new Vehicle(r.getLong("vehicle_id"),r.getString("vehicle_name"),r.getDouble("capacity_kg"),r.getDouble("base_rate"),r.getDouble("per_km_rate"),r.getBoolean("available")));}
        }catch(SQLException e){throw new RuntimeException("Could not load vehicles: "+e.getMessage(),e);}
        return out;
    }
}
