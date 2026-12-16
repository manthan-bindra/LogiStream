# LogiStream architecture and team boundaries

## Existing package architecture retained

- `com.logistream.ui`: console menus and input handling.
- `com.logistream.model`: domain objects and delivery/return records.
- `com.logistream.enums`: shipment, priority and delivery classifications.
- `com.logistream.service`: booking, pricing, delivery, return, tracking, analytics, reporting and background responsibilities.
- `com.logistream.repository`: JDBC repositories plus explicit demo-mode in-memory repositories.
- `com.logistream.database`: connection configuration and connection access.
- `com.logistream.common`: validation, ID generation, invoice writing and audit logging.

The three portals are separated by menu and service ownership, not by duplicating common entities or introducing a second architecture.

## Team module ownership

| Member | Portal/module | Main existing and extended classes |
|---|---|---|
| Vanshika | Customer | `ConsoleApp` customer menu, `CustomerService`, `BookingService`, `PricingEngine`, `VehicleSelectionService`, `TrackingService`, `TrackingSimulationService`, `DeliveryOperationsRepository` notifications |
| Manthan | Admin | `AdminService`, `AdminAnalyticsService`, `DelayMonitoringService`, `ReportService`, `WarehouseRepository`, `VehicleRepository`, shipment visibility |
| Shreya | Delivery | `DeliveryService`, `ReturnService`, `TrackingSimulationService`, `ShipmentCheckpointRepository`, `DeliveryOperationsRepository`, `DeliveryAssignmentRepository` |

## Main data flows

1. Customer registration/login uses `CustomerRepository`.
2. Booking validates vehicle capacity, calculates priority/price, allocates a warehouse and saves a shipment. An invoice and tracking event are written.
3. Admin reads shared shipments and warehouse/fleet data. Analytics and reports use repository data rather than duplicate storage.
4. Delivery dispatch assigns an agent and starts the scheduled simulated checkpoint worker.
5. Destination arrival does not mark a shipment delivered. Delivery requires a fresh, unexpired, single-use OTP.
6. Failed delivery attempts are recorded independently from shipment status. A future retry is stored and early dispatch is rejected.
7. A failed shipment may enter a reverse route. Return checkpoints are persisted separately; `RETURNED` is assigned only at return completion.
8. The scheduled delay monitor compares checkpoint ETAs to actual arrivals, updates later checkpoint ETAs, and persists delay alerts and customer notifications.

## Persistence boundaries

- `ShipmentRepository`: shipment CRUD/status changes.
- `TrackingRepository`: permanent tracking event history.
- `ShipmentCheckpointRepository`: planned route and actual checkpoint timestamps.
- `DeliveryOperationsRepository`: OTP hashes/expiry/use, delivery confirmation, failed attempts, notifications, return checkpoints, return requests and delay alerts.
- `CustomerRepository`, `VehicleRepository`, `WarehouseRepository`, `DeliveryAssignmentRepository`: existing core entities.

All SQL values are bound with `PreparedStatement`. Table/column names in dynamic update SQL are selected only from fixed internal constants, never user input. Connections, statements and result sets use try-with-resources.

## Concurrency responsibilities

- `TrackingSimulationService`: `ScheduledExecutorService` drives simulated checkpoint progression.
- `DelayMonitoringService`: scheduled monitor scans overdue/late checkpoints.
- `BackgroundProcessor`: `ExecutorService` runs report work away from the menu thread.
- `AtomicBoolean` stops scheduled shipment work; `AtomicLong` creates IDs; concurrent maps/sets and synchronized collections protect shared demo state.
- `WarehouseRepository.allocate` and `AppLogger.log` synchronize critical updates.
- Every managed executor has a shutdown/await/shutdownNow path.

A separate producer-consumer worker using `wait()`/`notify()` is not required by the current synchronous booking flow. The existing `ShipmentQueue` is a priority queue utility, not an active worker pipeline. These concepts are explicitly mapped as not currently applicable rather than added as artificial threads.
