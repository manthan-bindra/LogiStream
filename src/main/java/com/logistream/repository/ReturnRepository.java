package com.logistream.repository;
import com.logistream.model.ReturnRequest;
import java.util.*;
public class ReturnRepository {
    private final List<ReturnRequest> requests=new ArrayList<>();
    public void save(ReturnRequest request){requests.add(request);}
    public List<ReturnRequest> findAll(){return List.copyOf(requests);}
}
