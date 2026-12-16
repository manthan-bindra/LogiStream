# Core Java syllabus concept mapping

This mapping describes the actual project implementation. Concepts marked **Not used** are intentionally not forced into the application because the current console logistics workflows do not need them.

| Syllabus area | Project mapping | Status / explanation |
|---|---|---|
| Classes, objects, constructors | Domain models, repositories and services | Implemented throughout |
| `this` / `super` | `Person`, `Employee`, `Customer`, `Admin`, `DeliveryAgent` constructors | Implemented in model inheritance |
| `static` | `IdGenerator`, database configuration and utility methods | Implemented |
| Inheritance / polymorphism / abstraction | `Person` → `Employee` → admin/agent; abstract base classes and interface-based contracts | Implemented |
| Interfaces / encapsulation | `Identifiable`, `Printable`; private fields and controlled methods | Implemented |
| 1D arrays | OTP string split and JDBC-generated result handling | Used where a fixed sequence is appropriate |
| 2D arrays | No matrix-shaped domain data exists | Not used; lists/models are clearer |
| `String` / `StringBuilder` | Validation, menu text, escaped CSV row construction | Implemented |
| `StringBuffer` | No shared mutable string-building operation needs synchronized append | Not used; `StringBuilder` is the correct local builder |
| Wrapper classes | `Long`, `Integer`, `Double`, nullable JDBC values and generic collections | Implemented |
| try/catch/finally and resource management | Console error handling, JDBC try-with-resources, scheduler shutdown | Implemented |
| `throw` / `throws` | Validation, workflow guards and file/JDBC operations | Implemented |
| Custom exceptions | `LogiStreamException` is retained as a project exception type; workflow guards currently use standard exception subclasses | Available; specialized use is limited |
| Multiple catch blocks | No current operation needs different recovery branches for several unrelated exception types | Not forced |
| `ArrayList` / `HashMap` / `LinkedHashMap` | Shipment lists, lookup state and ordered analytics | Implemented |
| `ConcurrentHashMap` / synchronized collections | Shared scheduler/demo state | Implemented |
| `PriorityQueue` / `Comparator` | Existing priority-based `ShipmentQueue` utility and warehouse sorting | Implemented as utility |
| `Collections` utilities | Synchronized list wrappers and immutable list snapshots | Implemented |
| `LinkedList`, `HashSet`, `LinkedHashSet`, `TreeSet`, `TreeMap` | No current requirement for linked-list insertion patterns or sorted key/set indexes | Not used |
| `Queue`, `Deque`, `Iterator`, `ListIterator`, `Comparable` | Stream/list operations and the current menu flow do not require explicit traversal/ordering contracts | Not used directly; comparator-based ordering is used instead |
| JDBC `DriverManager`, `Connection` | `Database` / `DatabaseConfig` | Implemented |
| `PreparedStatement`, `executeQuery`, `executeUpdate`, `ResultSet` | All repositories | Implemented |
| CRUD / resource management | Customer, shipment, checkpoint, tracking and delivery repositories | Implemented; DB mode requires local MySQL |
| Lambda / functional interfaces | Repository binders, sorting and scheduled tasks | Implemented |
| Stream API `filter`, `map`, `sorted`, `distinct`, `Collectors` | Analytics and repository-derived views | Implemented where suitable |
| `limit`, `skip` | No paging requirement in the current console menus | Not used |
| Generic classes / methods | Generic enum input method and repository callback interfaces | Implemented |
| Bounded / wildcard generics | No heterogeneous collection API requires wildcard variance | Not used |
| `Thread` / `Runnable` | Thread factories and scheduled Runnable jobs | Implemented |
| `ExecutorService` / `ScheduledExecutorService` | Background reports, tracking and delay monitoring | Implemented |
| Synchronization / intrinsic locks | Warehouse allocation, audit logging and synchronized demo lists | Implemented |
| Atomicity / visibility / race prevention | Atomic counters/flags, concurrent collections and synchronized updates | Implemented for shared state |
| Producer-consumer / `wait()` / `notify()` | No independent continuous booking producer and dispatch consumer is required | Not used; no artificial worker pipeline added |
| FileReader / BufferedReader | Audit log and CSV reading | Implemented |
| FileWriter / BufferedWriter | CSV and audit report writing | Implemented |
| CSV read/write | `ReportService` | Implemented |
| FileInputStream / FileOutputStream | Current text invoices/CSV/audit files do not require binary stream processing | Not used |
| File exception safety | try-with-resources and declared `IOException` | Implemented |

## Viva explanation guidance

Explain each implemented concept through its actual responsibility: OTP verification is a guarded service operation; JDBC repositories isolate SQL; scheduled executors perform simulation/monitoring; concurrent collections protect state shared with scheduled tasks; streams aggregate analytics; and file writers generate reports. Do not claim unused collections or `wait/notify` are implemented.
