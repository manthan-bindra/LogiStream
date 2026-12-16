package com.logistream.service;
import java.util.Map;
public class DistanceEstimator {
    private static final Map<String,Double> KNOWN=Map.of("chandigarh-delhi",250.0,"delhi-chandigarh",250.0,"chandigarh-mohali",10.0,"mohali-chandigarh",10.0);
    public double estimate(String from,String to){
        String key=from.trim().toLowerCase()+"-"+to.trim().toLowerCase();
        return KNOWN.getOrDefault(key,100.0); // Illustrative fallback; enter actual distance in booking.
    }
}
