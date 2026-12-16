# GitHub file ownership

This is one shared Java project. Each file has one primary owner; files marked shared must be coordinated before merging. Keep the existing package paths so the project still compiles.

## Vanshika   Customer portal

- src/main/java/com/logistream/service/AuthenticationService.java
- src/main/java/com/logistream/service/CustomerService.java
- src/main/java/com/logistream/service/BookingService.java
- src/main/java/com/logistream/service/VehicleSelectionService.java
- src/main/java/com/logistream/service/PricingEngine.java
- src/main/java/com/logistream/service/PriorityEngine.java
- src/main/java/com/logistream/service/DistanceEstimator.java
- src/main/java/com/logistream/repository/CustomerRepository.java
- src/main/java/com/logistream/model/Customer.java
- src/main/java/com/logistream/model/CustomerAccount.java
- src/main/java/com/logistream/model/Address.java
- src/main/java/com/logistream/model/ShipmentRequest.java
- src/main/java/com/logistream/model/Quotation.java
- src/main/java/com/logistream/model/VehicleOption.java
- src/main/java/com/logistream/model/PaymentReceipt.java
- Customer booking, login, booking-history, and tracking screens in ConsoleApp.java (coordinate edits with Manthan, who owns integration).

## Manthan   Admin portal

- src/main/java/com/logistream/service/AdminService.java
- src/main/java/com/logistream/service/AdminAnalyticsService.java
- src/main/java/com/logistream/service/AllocationPolicy.java
- src/main/java/com/logistream/service/CapacityPolicy.java
- src/main/java/com/logistream/service/ReportService.java
- src/main/java/com/logistream/repository/WarehouseRepository.java
- src/main/java/com/logistream/model/Admin.java
- src/main/java/com/logistream/model/InventoryItem.java
- src/main/java/com/logistream/model/Warehouse.java
- src/main/java/com/logistream/model/DeliveryReport.java
- Admin screens in src/main/java/com/logistream/ui/ConsoleApp.java
- README.md, docs/PROJECT_ARCHITECTURE.md, docs/JAVA_SYLLABUS_MAPPING.md, docs/UPGRADE_NOTES.md, docs/TESTING.md
- Integration owner for Main.java, ConsoleApp.java, database configuration/schema, shared models, enums, common utilities, and shared repository/service changes.

## Shreya   Delivery agent and returns

- src/main/java/com/logistream/service/DeliveryService.java
- src/main/java/com/logistream/service/ReturnService.java
- src/main/java/com/logistream/service/DeliveryStatusPolicy.java
- src/main/java/com/logistream/service/TrackingSimulationService.java
- src/main/java/com/logistream/service/DelayMonitoringService.java
- src/main/java/com/logistream/service/ShipmentQueue.java
- src/main/java/com/logistream/repository/DeliveryOperationsRepository.java
- src/main/java/com/logistream/repository/DeliveryAssignmentRepository.java
- src/main/java/com/logistream/repository/ReturnRepository.java
- src/main/java/com/logistream/repository/ShipmentCheckpointRepository.java
- src/main/java/com/logistream/repository/TrackingRepository.java
- src/main/java/com/logistream/model/DeliveryAgent.java
- src/main/java/com/logistream/model/DeliveryAssignment.java
- src/main/java/com/logistream/model/DeliveryAttempt.java
- src/main/java/com/logistream/model/DeliveryConfirmation.java
- src/main/java/com/logistream/model/DelayAlert.java
- src/main/java/com/logistream/model/ReturnRequest.java
- src/main/java/com/logistream/model/ReturnCheckpoint.java
- src/main/java/com/logistream/model/ShipmentCheckpoint.java
- src/main/java/com/logistream/model/ShipmentStatusHistory.java
- src/main/java/com/logistream/model/TrackingEvent.java
- Delivery screens in src/main/java/com/logistream/ui/ConsoleApp.java
- Delivery tests in src/test/java/com/logistream/LogiStreamWorkflowTest.java (coordinate shared workflow test changes with the team).

## Shared foundation

- src/main/java/com/logistream/Main.java   Manthan integrates.
- src/main/java/com/logistream/ui/Input.java   shared console input.
- src/main/java/com/logistream/common/   shared validation, logging, formatting, invoice, IDs, and interfaces.
- src/main/java/com/logistream/database/   shared JDBC configuration and connection.
- database/schema.sql, database/sample_data.sql, database/migrations/   shared database contract; Manthan coordinates changes.
- src/main/java/com/logistream/enums/   shared shipment status, priority, and delivery type.
- src/main/java/com/logistream/exception/LogiStreamException.java   shared exception type.
- src/main/java/com/logistream/model/Person.java, Employee.java, Shipment.java, Vehicle.java, Route.java, ShipmentPackage.java   shared domain models.
- src/main/java/com/logistream/repository/ShipmentRepository.java and VehicleRepository.java   shared persistence.
- src/main/java/com/logistream/service/BackgroundProcessor.java and TrackingService.java   shared services.
- src/test/java/com/logistream/LogiStreamIntegrationTest.java   shared integration harness.
- pom.xml, .gitignore, and .env.example   shared project setup.

## Do not commit

- .env contains the local database password and is ignored by Git.
- invoices/, reports/, logs/, target/, and compiled .class files are generated output.
- .github/modernize/ contains local tooling hooks, not the application modules; review it before including it in the class project.

## Suggested GitHub workflow

Use one branch per teammate: customer-vanshika, admin-manthan, and delivery-shreya. Each person commits only their owned files. Merge through pull requests into main; Manthan reviews integration changes to shared files. Never commit .env or database credentials.
