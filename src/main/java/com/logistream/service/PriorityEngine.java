package com.logistream.service;

import com.logistream.enums.*;

public class PriorityEngine {
    public Priority calculate(DeliveryType type,double distanceKm,double weightKg){
        int score=0;
        score += switch(type){case STANDARD->0;case EXPRESS->2;case URGENT->4;};
        if(distanceKm>800)score++;
        if(weightKg>500)score++;
        if(score>=5)return Priority.CRITICAL;
        if(score>=3)return Priority.HIGH;
        if(score>=1)return Priority.MEDIUM;
        return Priority.LOW;
    }
}
