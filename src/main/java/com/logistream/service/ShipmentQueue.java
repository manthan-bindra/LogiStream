package com.logistream.service;
import com.logistream.model.Shipment;
import java.util.PriorityQueue;
import java.util.Comparator;
public class ShipmentQueue {
    private final PriorityQueue<Shipment> queue=new PriorityQueue<>(Comparator.comparing((Shipment s)->s.getPriority().ordinal()).reversed());
    public void add(Shipment shipment){queue.offer(shipment);}
    public Shipment next(){return queue.poll();}
    public int size(){return queue.size();}
}
