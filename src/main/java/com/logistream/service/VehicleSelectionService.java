package com.logistream.service;
import com.logistream.model.*;
import com.logistream.repository.VehicleRepository;
import com.logistream.enums.Priority;
import java.util.*;
public class VehicleSelectionService {
    private final VehicleRepository repository; private final PricingEngine pricing=new PricingEngine();
    public VehicleSelectionService(VehicleRepository repository){this.repository=repository;}
    public List<VehicleOption> options(double weight,double distance,Priority priority){
        return repository.findAvailable(weight).stream().map(v->{Quotation q=pricing.quote(distance,weight,v,priority);return new VehicleOption(v,q.getEstimatedPrice(),q.getBreakdown());}).toList();
    }
}
