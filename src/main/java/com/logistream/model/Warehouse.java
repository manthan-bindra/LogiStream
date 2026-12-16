package com.logistream.model;
import com.logistream.common.Identifiable;
public class Warehouse implements Identifiable {
    private final long id; private final String name, city; private int capacity, availableUnits;
    public Warehouse(long id,String name,String city,int capacity,int availableUnits){
        this.id=id;this.name=name;this.city=city;this.capacity=capacity;this.availableUnits=availableUnits;
    }
    public long getId(){return id;} public String getName(){return name;} public String getCity(){return city;}
    public int getCapacity(){return capacity;} public int getAvailableUnits(){return availableUnits;}
    public synchronized boolean allocate(){if(availableUnits<=0)return false;availableUnits--;return true;}
    @Override public String toString(){return id+" | "+name+" | "+city+" | available slots: "+availableUnits+"/"+capacity;}
}
