package com.logistream;

import com.logistream.enums.*;
import com.logistream.model.*;
import com.logistream.repository.*;
import com.logistream.service.*;
import java.time.*;
import java.util.*;

/** Dependency-free smoke/integration checks for demo mode. Run after compiling main and test sources. */
public final class LogiStreamWorkflowTest {
    private static int checks;
    public static void main(String[] args) throws Exception {
        if(com.logistream.database.Database.isAvailable()) throw new IllegalStateException("Run this smoke test with MySQL stopped to exercise deterministic demo repositories.");
        ShipmentRepository shipments=new ShipmentRepository();TrackingRepository tracking=new TrackingRepository();
        DeliveryOperationsRepository ops=new DeliveryOperationsRepository();DeliveryService delivery=new DeliveryService(shipments,tracking,new DeliveryAssignmentRepository(),ops);
        Vehicle vehicle=new Vehicle(1,"Test Van",100,100,2,true);
        Shipment delivered=shipment(1001,vehicle);shipments.save(delivered);delivery.dispatch(delivered);
        expect(SecurityException.class,()->delivery.confirmDelivery(delivered,"000000","Receiver","test"),"invalid OTP rejected");
        String otp=delivery.generateDeliveryOtp(delivered);delivery.confirmDelivery(delivered,otp,"Receiver Name","Left at reception");
        check(delivered.getStatus()==ShipmentStatus.DELIVERED,"OTP delivery sets DELIVERED");
        check(ops.deliveryConfirmation(delivered.getId()).orElseThrow().receiverName().equals("Receiver Name"),"receiver and delivery confirmation persisted in repository");
        check(delivery.tracking(delivered.getId()).stream().anyMatch(e->e.getDescription().contains("OTP verification")),"delivery tracking event recorded");
        expect(IllegalStateException.class,()->delivery.confirmDelivery(delivered,otp,"Receiver","reuse"),"delivered shipment cannot be confirmed twice");
        String usedDigest=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(otp.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        check(!ops.consumeOtp(delivered.getId(),usedDigest,LocalDateTime.now()),"successfully used OTP cannot be consumed again");

        ops.saveOtp(777,"digest",LocalDateTime.now().minusSeconds(1));
        check(!ops.consumeOtp(777,"digest",LocalDateTime.now()),"expired OTP rejected");

        Shipment retry=shipment(1002,vehicle);shipments.save(retry);delivery.dispatch(retry);
        LocalDateTime due=LocalDateTime.now().plusNanos(150_000_000);
        check(delivery.recordFailure(retry,"Customer unavailable",due)==1,"first failure recorded");
        expect(IllegalStateException.class,()->delivery.dispatch(retry),"rescheduled retry cannot dispatch early");
        Thread.sleep(180);delivery.dispatch(retry);
        LocalDateTime dueAgain=LocalDateTime.now().plusNanos(120_000_000);
        check(delivery.recordFailure(retry,"Address clarification",dueAgain)==2,"second failure recorded");
        Thread.sleep(150);delivery.dispatch(retry);
        expect(IllegalStateException.class,()->delivery.recordFailure(retry,"third attempt with retry",LocalDateTime.now().plusHours(1)),"third attempt cannot be rescheduled");
        check(delivery.recordFailure(retry,"Customer refused",null)==3,"third failure recorded");
        expect(IllegalStateException.class,()->delivery.recordFailure(retry,"fourth attempt",null),"attempt limit enforced");
        check(delivery.notifications(retry.getId()).size()==3,"each failed attempt creates a customer notification");

        Shipment returned=shipment(1003,vehicle);shipments.save(returned);returned.setStatus(ShipmentStatus.DELIVERY_FAILED);
        ReturnService returns=new ReturnService(shipments,tracking,ops);returns.requestReturn(returned,"Recipient unavailable");
        returns.arriveAtNextStop(returned);
        expect(IllegalStateException.class,()->returns.arriveAtNextStop(returned),"next return checkpoint waits for prior departure");
        returns.departFromCurrentStop(returned);
        for(int i=1;i<5;i++){returns.arriveAtNextStop(returned);returns.departFromCurrentStop(returned);}
        check(returned.getStatus()==ShipmentStatus.RETURNED,"return status set only after reverse route completion");
        check(returns.timeline(returned.getId()).size()==5,"reverse route checkpoints retained");

        Shipment delayed=shipment(1004,vehicle);delayed.setStatus(ShipmentStatus.DISPATCHED);shipments.save(delayed);
        ShipmentCheckpointRepository cpRepo=new ShipmentCheckpointRepository();
        LocalDateTime laterEta=LocalDateTime.now().plusMinutes(10);
        cpRepo.saveAll(delayed.getId(),List.of(new ShipmentCheckpoint(delayed.getId(),1,"Ambala",LocalDateTime.now().minusMinutes(4)),new ShipmentCheckpoint(delayed.getId(),2,"Karnal",laterEta)));
        DelayMonitoringService monitor=new DelayMonitoringService(shipments,cpRepo,tracking,ops);monitor.scanNow();monitor.scanNow();monitor.close();
        check(ops.delays().stream().anyMatch(a->a.shipmentId()==delayed.getId()),"overdue checkpoint creates delay alert");
        check(ops.notifications(delayed.getId()).size()==1,"delay notification stored");
        check(cpRepo.find(delayed.getId()).get(1).getEstimatedArrival().isAfter(laterEta),"future checkpoint ETA recalculated after delay");

        CustomerRepository customers=new CustomerRepository();customers.save(new Customer(55,"Test Customer","test@example.com","9999999999","testpass"));
        ReportService reportService=new ReportService(shipments,customers,ops);
        java.nio.file.Path csv=reportService.exportShipmentReport();check(java.nio.file.Files.exists(csv),"shipment CSV report generated");check(reportService.readCsv(csv).size()>1,"shipment CSV report can be read back");java.nio.file.Files.deleteIfExists(csv);
        java.nio.file.Path deliveryCsv=reportService.exportDeliveryReport();java.nio.file.Path customerCsv=reportService.exportCustomerReport();java.nio.file.Path audit=reportService.exportAuditLog();
        check(java.nio.file.Files.exists(deliveryCsv)&&java.nio.file.Files.exists(customerCsv)&&java.nio.file.Files.exists(audit),"delivery, customer and audit reports generated");
        java.nio.file.Files.deleteIfExists(deliveryCsv);java.nio.file.Files.deleteIfExists(customerCsv);java.nio.file.Files.deleteIfExists(audit);
        AdminAnalyticsService adminAnalytics=new AdminAnalyticsService(shipments,new WarehouseRepository(),new VehicleRepository());
        check(adminAnalytics.shipmentCounts().get("Total shipments")>=4,"admin shipment analytics counts shipments");
        check(adminAnalytics.vehicleUtilization().containsKey("Mini Van"),"admin vehicle utilization is available");
        check(!adminAnalytics.warehouseCapacity().isEmpty(),"admin warehouse capacity is available");
        java.util.concurrent.ExecutorService pool=java.util.concurrent.Executors.newFixedThreadPool(4);
        for(int i=0;i<20;i++){final int n=i;pool.submit(()->shipments.save(shipment(2000+n,vehicle)));}pool.shutdown();check(pool.awaitTermination(3,java.util.concurrent.TimeUnit.SECONDS),"concurrent shipment workers shut down");
        check(shipments.findAll().size()>=24,"concurrent shipment writes retained");
        Shipment simulated=shipment(1005,vehicle);shipments.save(simulated);delivery.dispatch(simulated);
        ShipmentCheckpointRepository simulationCheckpoints=new ShipmentCheckpointRepository();
        TrackingSimulationService simulator=new TrackingSimulationService(simulationCheckpoints,tracking,shipments,1);simulator.start(simulated);Thread.sleep(4_300);
        check(simulator.timeline(simulated.getId()).size()==5,"fixed five-stop route advances automatically");
        check(simulator.timeline(simulated.getId()).stream().allMatch(ShipmentCheckpoint::isCompleted),"simulated route records all checkpoint arrivals");
        check(simulated.getStatus()==ShipmentStatus.IN_TRANSIT,"destination arrival waits for proof of delivery");
        String finalOtp=delivery.generateDeliveryOtp(simulated);delivery.confirmDelivery(simulated,finalOtp,"Final Route Receiver","verified at destination");
        check(simulated.getStatus()==ShipmentStatus.DELIVERED,"OTP completes delivery after simulated route");
        simulator.close();
        check(Thread.getAllStackTraces().keySet().stream().noneMatch(t->t.isAlive()&&t.getName().equals("logistream-tracking-simulator")),"tracking scheduler thread shut down");
        BackgroundProcessor background=new BackgroundProcessor();java.util.concurrent.atomic.AtomicBoolean backgroundRan=new java.util.concurrent.atomic.AtomicBoolean(false);background.submitReportTask(()->backgroundRan.set(true));background.close();check(backgroundRan.get(),"background report executor completes queued task before shutdown");
        System.out.println("PASS: "+checks+" workflow assertions");
    }
    private static Shipment shipment(long id,Vehicle vehicle){Shipment s=new Shipment(id,9,"Chandigarh","Delhi",250,4,"Box",DeliveryType.STANDARD,Priority.MEDIUM,500,vehicle);s.setStatus(ShipmentStatus.CONFIRMED);return s;}
    private static void check(boolean ok,String name){checks++;if(!ok)throw new AssertionError(name);System.out.println("PASS: "+name);}
    private static void expect(Class<? extends Throwable> type,Runnable action,String name){checks++;try{action.run();}catch(Throwable t){if(type.isInstance(t)){System.out.println("PASS: "+name);return;}throw new AssertionError(name+" — wrong exception "+t,t);}throw new AssertionError(name+" — no exception");}
}
