package com.logistream.service;
import com.logistream.model.*;
import com.logistream.repository.*;
import java.nio.file.*;
import java.io.*;
import java.time.LocalDate;
import java.util.*;
public class ReportService {
    private final ShipmentRepository repository; private final CustomerRepository customers; private final DeliveryOperationsRepository operations;
    public ReportService(ShipmentRepository repository){this(repository,new CustomerRepository(),new DeliveryOperationsRepository());}
    public ReportService(ShipmentRepository repository,CustomerRepository customers,DeliveryOperationsRepository operations){this.repository=repository;this.customers=customers;this.operations=operations;}
    public Path exportShipmentReport() throws IOException {List<String> rows=new ArrayList<>(List.of("shipment_id,customer_id,pickup_city,delivery_city,weight_kg,status,estimated_price"));for(Shipment s:repository.findAll())rows.add(csv(s.getId())+","+csv(s.getCustomerId())+","+csv(s.getPickupCity())+","+csv(s.getDeliveryCity())+","+csv(s.getWeightKg())+","+csv(s.getStatus())+","+csv(s.getEstimatedPrice()));return writeCsv("shipment-report",rows);}
    public Path exportDeliveryReport() throws IOException {List<String> rows=new ArrayList<>(List.of("shipment_id,attempts,last_failure_reason"));for(Shipment s:repository.findAll()){List<DeliveryAttempt> a=operations.attempts(s.getId());rows.add(csv(s.getId())+","+a.size()+","+csv(a.isEmpty()?"":a.get(a.size()-1).reason()));}return writeCsv("delivery-report",rows);}
    public Path exportCustomerReport() throws IOException {List<String> rows=new ArrayList<>(List.of("customer_id,name,email,phone"));for(Customer c:customers.findAll())rows.add(csv(c.getId())+","+csv(c.getName())+","+csv(c.getEmail())+","+csv(c.getPhone()));return writeCsv("customer-report",rows);}
    public Path exportAuditLog() throws IOException {
        Path dir=Path.of("reports");Files.createDirectories(dir);Path out=dir.resolve("audit-log-"+LocalDate.now()+".txt");Path log=Path.of("logs/logistream.log");
        try(BufferedReader reader=Files.exists(log)?new BufferedReader(new FileReader(log.toFile())):new BufferedReader(new StringReader("No audit log entries yet."));BufferedWriter writer=new BufferedWriter(new FileWriter(out.toFile()))){String line;while((line=reader.readLine())!=null){writer.write(line);writer.newLine();}}
        return out;
    }
    public List<String> readCsv(Path file) throws IOException {List<String> rows=new ArrayList<>();try(BufferedReader reader=new BufferedReader(new FileReader(file.toFile()))){String line;while((line=reader.readLine())!=null)rows.add(line);}return rows;}
    private Path writeCsv(String name,List<String> rows)throws IOException{Path dir=Path.of("reports");Files.createDirectories(dir);Path file=dir.resolve(name+"-"+LocalDate.now()+".csv");try(BufferedWriter w=new BufferedWriter(new FileWriter(file.toFile()))){for(String row:rows){w.write(row);w.newLine();}}return file;}
    private String csv(Object value){String s=String.valueOf(value);StringBuilder escaped=new StringBuilder("\"");escaped.append(s.replace("\"","\"\""));return escaped.append('\"').toString();}
}
