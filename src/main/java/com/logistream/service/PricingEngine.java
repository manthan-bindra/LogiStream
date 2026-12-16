package com.logistream.service;

import com.logistream.enums.Priority;
import com.logistream.model.*;

public class PricingEngine {
    public Quotation quote(double distance,double weight,Vehicle vehicle,Priority priority){
        double weightCharge=weight*1.25;
        double distanceCharge=distance*vehicle.getPerKmRate();
        double priorityMultiplier=switch(priority){case LOW->1.0;case MEDIUM->1.10;case HIGH->1.25;case CRITICAL->1.50;};
        double total=(vehicle.getBaseRate()+distanceCharge+weightCharge)*priorityMultiplier;
        return new Quotation(Math.round(total*100.0)/100.0,
                "Base Rs."+vehicle.getBaseRate()+" + distance Rs."+String.format("%.2f",distanceCharge)
                +" + weight Rs."+String.format("%.2f",weightCharge)+"; priority multiplier x"+priorityMultiplier);
    }
}
