package com.logistream.repository;

import com.logistream.database.Database;
import com.logistream.model.Customer;
import java.sql.*;
import java.util.*;

public class CustomerRepository {
    private final Map<Long,Customer> demo = new java.util.concurrent.ConcurrentHashMap<>();
    public Customer save(Customer c) {
        if (!Database.isAvailable()) { demo.put(c.getId(),c); return c; }
        String sql="INSERT INTO customers(full_name,email,phone,password_hash) VALUES(?,?,?,?)";
        try(Connection con=Database.getConnection(); PreparedStatement ps=con.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1,c.getName());ps.setString(2,c.getEmail());ps.setString(3,c.getPhone());ps.setString(4,c.getPassword());
            ps.executeUpdate();try(ResultSet rs=ps.getGeneratedKeys()){if(rs.next())return new Customer(rs.getLong(1),c.getName(),c.getEmail(),c.getPhone(),c.getPassword());}
        }catch(SQLException e){throw new RuntimeException("Could not save customer: "+e.getMessage(),e);}
        return c;
    }
    public List<Customer> findAll(){
        if(!Database.isAvailable()) return new ArrayList<>(demo.values());
        List<Customer> out=new ArrayList<>();
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement("SELECT customer_id,full_name,email,phone,password_hash FROM customers ORDER BY customer_id");ResultSet r=p.executeQuery()){while(r.next())out.add(new Customer(r.getLong("customer_id"),r.getString("full_name"),r.getString("email"),r.getString("phone"),r.getString("password_hash")));}
        catch(SQLException e){throw new RuntimeException("Could not load customers: "+e.getMessage(),e);}return out;
    }
    public Optional<Customer> findByEmail(String email) {
        if(!Database.isAvailable()) return demo.values().stream().filter(c->c.getEmail().equalsIgnoreCase(email)).findFirst();
        try(Connection con=Database.getConnection();PreparedStatement ps=con.prepareStatement("SELECT * FROM customers WHERE email=?")){
            ps.setString(1,email);try(ResultSet rs=ps.executeQuery()){if(rs.next())return Optional.of(new Customer(rs.getLong("customer_id"),rs.getString("full_name"),rs.getString("email"),rs.getString("phone"),rs.getString("password_hash")));}
        }catch(SQLException e){throw new RuntimeException("Could not find customer: "+e.getMessage(),e);}
        return Optional.empty();
    }
}
