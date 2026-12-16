package com.logistream.ui;

import com.logistream.database.Database;
import com.logistream.common.AppLogger;
import com.logistream.enums.*;
import com.logistream.model.*;
import com.logistream.repository.*;
import com.logistream.service.*;
import java.util.*;

public class ConsoleApp {
    private final Scanner scanner=new Scanner(System.in);
    private final Input in=new Input(scanner);
    private final CustomerRepository customerRepo=new CustomerRepository();
    private final VehicleRepository vehicleRepo=new VehicleRepository();
    private final WarehouseRepository warehouseRepo=new WarehouseRepository();
    private final ShipmentRepository shipmentRepo=new ShipmentRepository();
    private final TrackingRepository trackingRepo=new TrackingRepository();
    private final ShipmentCheckpointRepository checkpointRepo=new ShipmentCheckpointRepository();
    private final TrackingSimulationService trackingSimulation=new TrackingSimulationService(checkpointRepo,trackingRepo,shipmentRepo,5);
    private final DeliveryOperationsRepository operationsRepo=new DeliveryOperationsRepository();
    private final DelayMonitoringService delayMonitor=new DelayMonitoringService(shipmentRepo,checkpointRepo,trackingRepo,operationsRepo);
    private final ReturnService returnService=new ReturnService(shipmentRepo,trackingRepo,operationsRepo);
    private final AdminAnalyticsService analytics=new AdminAnalyticsService(shipmentRepo,warehouseRepo,vehicleRepo);
    private final ReportService reports=new ReportService(shipmentRepo,customerRepo,operationsRepo);
    private final BackgroundProcessor backgroundProcessor=new BackgroundProcessor();
    private final CustomerService customerService=new CustomerService(customerRepo);
    private final BookingService bookingService=new BookingService(vehicleRepo,shipmentRepo,warehouseRepo,trackingRepo);
    private final DeliveryService deliveryService=new DeliveryService(shipmentRepo,trackingRepo,new DeliveryAssignmentRepository(),operationsRepo);
    private Customer currentCustomer;

    public void start(){
        System.out.println("\n==========================================");
        System.out.println("       LOGISTREAM LOGISTICS SYSTEM");
        System.out.println("==========================================");
        System.out.println(Database.isAvailable()?"MySQL connected. Database mode enabled.":"MySQL not reachable. Running demo/in-memory mode.");
        AppLogger.log("Application started");
        delayMonitor.start();
        boolean running=true;
        try {
            while(running){
                System.out.println("\n1. Customer Portal\n2. Admin Portal\n3. Delivery Agent Portal\n0. Exit");
                switch(in.integer("Select portal: ")){
                    case 1->customerMenu();case 2->adminMenu();case 3->deliveryMenu();case 0->running=false;
                    default->System.out.println("Invalid option.");
                }
            }
        } finally { delayMonitor.close(); trackingSimulation.close(); backgroundProcessor.close(); }
        System.out.println("Thank you for using LogiStream.");
    }
    private void customerMenu(){
        boolean back=false;
        while(!back){
            if(currentCustomer==null){
                System.out.println("\n--- CUSTOMER PORTAL ---\n1. Register\n2. Login\n3. Back");
            }else{
                System.out.println("\n--- CUSTOMER PORTAL ("+currentCustomer.getName()+") ---\n1. Book shipment\n2. Booking history\n3. Track shipment\n4. Logout");
            }
            int ch=in.integer("Choice: ");
            try{
                switch(ch){
                    case 1->{if(currentCustomer==null)register();else book();}
                    case 2->{if(currentCustomer==null)login();else history();}
                    case 3->{if(currentCustomer==null)back=true;else track();}
                    case 4->{if(currentCustomer!=null){currentCustomer=null;back=true;}else System.out.println("Invalid option.");}
                    default->System.out.println("Invalid option.");
                }
            }catch(Exception e){System.out.println("Error: "+e.getMessage());}
        }
    }
    private void register(){
        Customer c=customerService.register(in.text("Full name: "),in.text("Email: "),in.text("Phone: "),in.text("Password: "));
        System.out.println("Registered successfully. Customer ID: "+c.getId());
    }
    private void login(){
        String email=in.text("Email: "),password=in.text("Password: ");
        currentCustomer=customerService.login(email,password).orElse(null);
        System.out.println(currentCustomer==null?"Login failed. Check email/password.":"Welcome, "+currentCustomer.getName());
    }
    private void book(){
        if(currentCustomer==null){System.out.println("Please register/login first.");return;}
        String from=in.text("Pickup city: "),to=in.text("Delivery city: ");
        double distance=bookingService.estimateDistance(from,to),weight=in.decimal("Parcel weight (kg): ");
        System.out.println("Estimated route distance: "+String.format("%.0f",distance)+" km");
        String parcel=in.text("Parcel type/description: ");
        DeliveryType type=in.choice("Delivery type (STANDARD/EXPRESS/URGENT): ",DeliveryType.class);
        List<Vehicle> options=bookingService.availableVehicles(weight);
        if(options.isEmpty()){System.out.println("No available vehicle can carry this weight.");return;}
        System.out.println("\nAvailable vehicles:");
        for(int i=0;i<options.size();i++)System.out.println((i+1)+". "+options.get(i)+" | estimated total Rs."+String.format("%.2f",new PricingEngine().quote(distance,weight,options.get(i),new PriorityEngine().calculate(type,distance,weight)).getEstimatedPrice()));
        int selected=in.integer("Select vehicle number: ")-1;
        if(selected<0||selected>=options.size()){System.out.println("Invalid vehicle selection.");return;}
        Shipment s=bookingService.book(currentCustomer.getId(),from,to,distance,weight,parcel,type,options.get(selected));
        System.out.println("\nBooking created: "+s);
        System.out.println("Warehouse assigned automatically: "+s.getWarehouse().getName()+" ("+s.getWarehouse().getCity()+")");
        System.out.println("Final price: Rs."+String.format("%.2f",s.getFinalPrice()));
        System.out.println("Estimated delivery: "+java.time.LocalDate.now().plusDays(bookingService.estimatedDeliveryDays(distance,type)));
        System.out.println("Status: "+s.getStatus()+". Booking confirmed automatically.");
    }
    private void history(){
        if(currentCustomer==null){System.out.println("Please login first.");return;}
        List<Shipment> list=bookingService.history(currentCustomer.getId());
        if(list.isEmpty())System.out.println("No shipment history available in this session.");
        else list.forEach(System.out::println);
    }
    private void track(){
        long id=in.longValue("Shipment ID (numeric): ");
        Optional<Shipment> s=deliveryService.find(id);
        if(s.isEmpty()||s.get().getCustomerId()!=currentCustomer.getId()){System.out.println("Shipment not found for this customer.");return;}
        System.out.println(s.get());
        List<TrackingEvent> events=deliveryService.tracking(id);
        if(events.isEmpty())System.out.println("No tracking events yet.");else {events.forEach(System.out::println);System.out.println("Last updated: "+events.get(events.size()-1).getTime());}
        List<ShipmentCheckpoint> checkpoints=trackingSimulation.timeline(id);
        if(!checkpoints.isEmpty()){
            System.out.println("\n--- SIMULATED CHECKPOINT TIMELINE (NOT GPS) ---");
            for(ShipmentCheckpoint cp:checkpoints){
                String state=cp.isCompleted()?"COMPLETED":(checkpoints.stream().filter(x->!x.isCompleted()).findFirst().orElse(null)==cp?"CURRENT":"UPCOMING");
                System.out.println(cp.getSequenceNo()+". "+cp.getLocation()+" | "+state+" | ETA: "+cp.getEstimatedArrival()+" | Actual arrival: "+cp.getActualArrival()+" | Actual departure: "+cp.getActualDeparture());
            }
        }
        List<String> notifications=deliveryService.notifications(id);if(!notifications.isEmpty()){System.out.println("--- CUSTOMER NOTIFICATIONS ---");notifications.forEach(System.out::println);}
        List<ReturnCheckpoint> reverse=returnService.timeline(id);
        if(!reverse.isEmpty()){System.out.println("--- RETURN TIMELINE ---");reverse.forEach(cp->System.out.println(cp.sequenceNo()+". "+cp.location()+" | arrived="+cp.arrivedAt()+" | departed="+cp.departedAt()));}
    }
    private void adminMenu(){
        boolean back=false;
        while(!back){
            System.out.println("\n--- ADMIN PORTAL ---\n1. View all shipments\n2. View available warehouses\n3. Shipment analytics\n4. Delay history\n5. Export shipment CSV\n6. Export delivery CSV\n7. Export customer CSV\n8. Export audit log\n9. Generate shipment CSV in background\n10. View fleet vehicles\n11. View fixed route plan\n0. Back");
            try { switch(in.integer("Choice: ")){
                case 1->{List<Shipment> all=shipmentRepo.findAll();if(all.isEmpty())System.out.println("No shipments found.");else all.forEach(System.out::println);}
                case 2->warehouseRepo.findAvailable().forEach(System.out::println);
                case 3->{analytics.shipmentCounts().forEach((k,v)->System.out.println(k+": "+v));System.out.println("Vehicle utilization: "+analytics.vehicleUtilization());System.out.println("Warehouse capacity: "+analytics.warehouseCapacity());System.out.println("Delayed shipments (alert records): "+operationsRepo.delays().stream().map(DelayAlert::shipmentId).distinct().count());}
                case 4->{List<DelayAlert> alerts=operationsRepo.delays();if(alerts.isEmpty())System.out.println("No delay alerts recorded.");else alerts.forEach(System.out::println);}
                case 5->System.out.println("Created: "+reports.exportShipmentReport());
                case 6->System.out.println("Created: "+reports.exportDeliveryReport());
                case 7->System.out.println("Created: "+reports.exportCustomerReport());
                case 8->System.out.println("Created: "+reports.exportAuditLog());
                case 9->{backgroundProcessor.submitReportTask(()->{try{System.out.println("Background shipment report created: "+reports.exportShipmentReport());}catch(java.io.IOException e){System.err.println("Report failed: "+e.getMessage());}});System.out.println("Shipment report queued on background worker.");}
                case 10->vehicleRepo.findAll().forEach(System.out::println);
                case 11->System.out.println("SIMULATED FIXED ROUTE: Chandigarh -> Ambala -> Karnal -> Panipat -> Delhi (not GPS). Return processing follows the reverse checkpoints.");
                case 0->back=true; default->System.out.println("Invalid option.");
            }} catch(Exception e){System.out.println("Admin operation failed: "+e.getMessage());}
        }
    }
    private void deliveryMenu(){
        boolean back=false;
        while(!back){
            System.out.println("\n--- DELIVERY AGENT PORTAL ---\n1. Dispatch confirmed shipment\n2. Update in-transit progress\n3. Generate delivery OTP\n4. Confirm delivery (OTP required)\n5. Record failed delivery / reschedule\n6. Initiate return\n7. Record next return arrival\n8. Depart return checkpoint\n9. View delivery attempts\n0. Back");
            try{
                switch(in.integer("Choice: ")){
                    case 1->{Shipment s=requireShipment();if(s.getStatus()==ShipmentStatus.CONFIRMED)trackingSimulation.stop(s.getId());System.out.println("Shipment dispatched and assigned to "+deliveryService.dispatch(s)+".");trackingSimulation.start(s);System.out.println("Automatic simulated checkpoint tracking started (5-second demo interval; not GPS). The destination still requires OTP confirmation.");}
                    case 2->{Shipment s=requireShipment();deliveryService.updateProgress(s,in.text("Current location: "),in.text("Update note: "));System.out.println("Tracking updated.");}
                    case 3->{Shipment s=requireShipment();String otp=deliveryService.generateDeliveryOtp(s);System.out.println("SIMULATED SMS TO CUSTOMER — Delivery OTP: "+otp+" (expires in 10 minutes; do not reuse).");}
                    case 4->{Shipment s=requireShipment();String otp=in.text("Six-digit OTP: ");String receiver=in.text("Receiver name: ");String remarks=in.text("Delivery remarks: ");deliveryService.confirmDelivery(s,otp,receiver,remarks);System.out.println("OTP verified. Delivery confirmation persisted.");}
                    case 5->{Shipment s=requireShipment();String reason=in.text("Failure reason: ");java.time.LocalDateTime when=null;if(deliveryService.attempts(s.getId()).size()<2&&in.text("Reschedule? (y/n): ").equalsIgnoreCase("y")){java.time.LocalDate date=java.time.LocalDate.parse(in.text("Reschedule date (yyyy-mm-dd): "));String time=in.text("Time (HH:mm): ");when=java.time.LocalDateTime.of(date,java.time.LocalTime.parse(time));}int attempt=deliveryService.recordFailure(s,reason,when);System.out.println("Failed attempt "+attempt+"/3 saved. "+(when==null?"No reschedule recorded.":"Rescheduled for "+when));}
                    case 6->{Shipment s=requireShipment();returnService.requestReturn(s,in.text("Return reason: "));System.out.println("Reverse journey initiated. Record checkpoint arrivals/departures until origin is reached.");}
                    case 7->{Shipment s=requireShipment();returnService.arriveAtNextStop(s);System.out.println("Return arrival recorded.");}
                    case 8->{Shipment s=requireShipment();returnService.departFromCurrentStop(s);System.out.println("Return departure recorded. Current status: "+s.getStatus());}
                    case 9->{Shipment s=requireShipment();List<DeliveryAttempt> attempts=deliveryService.attempts(s.getId());if(attempts.isEmpty())System.out.println("No delivery attempts.");else attempts.forEach(System.out::println);}
                    case 0->back=true; default->System.out.println("Invalid option.");
                }
            }catch(Exception e){System.out.println("Error: "+e.getMessage());}
        }
    }
    private Shipment requireShipment(){
        long id=in.longValue("Shipment ID: ");
        return deliveryService.find(id).orElseThrow(()->new IllegalArgumentException("Shipment not found."));
    }
}
