CREATE DATABASE IF NOT EXISTS logistream_final_db;
USE logistream_final_db;

CREATE TABLE IF NOT EXISTS customers (
  customer_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  full_name VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  phone VARCHAR(25) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS addresses (
  address_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  customer_id BIGINT NOT NULL,
  address_line VARCHAR(255) NOT NULL,
  city VARCHAR(80) NOT NULL,
  postal_code VARCHAR(15),
  address_type ENUM('PICKUP','DELIVERY') NOT NULL,
  FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS vehicles (
  vehicle_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  vehicle_name VARCHAR(80) NOT NULL,
  capacity_kg DECIMAL(10,2) NOT NULL,
  base_rate DECIMAL(10,2) NOT NULL,
  per_km_rate DECIMAL(10,2) NOT NULL,
  available BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS warehouses (
  warehouse_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  warehouse_name VARCHAR(100) NOT NULL,
  city VARCHAR(80) NOT NULL,
  capacity_units INT NOT NULL DEFAULT 100,
  available_units INT NOT NULL DEFAULT 100
);

CREATE TABLE IF NOT EXISTS shipments (
  shipment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  customer_id BIGINT NOT NULL,
  pickup_city VARCHAR(80) NOT NULL,
  delivery_city VARCHAR(80) NOT NULL,
  distance_km DECIMAL(10,2) NOT NULL,
  weight_kg DECIMAL(10,2) NOT NULL,
  parcel_type VARCHAR(60) NOT NULL,
  delivery_type ENUM('STANDARD','EXPRESS','URGENT') NOT NULL,
  priority ENUM('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL,
  vehicle_id BIGINT,
  warehouse_id BIGINT,
  estimated_price DECIMAL(10,2) NOT NULL,
  final_price DECIMAL(10,2),
  status ENUM('PENDING_ADMIN','CONFIRMED','DISPATCHED','IN_TRANSIT','DELIVERED','DELIVERY_FAILED','RETURNED','CANCELLED') NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
  FOREIGN KEY (vehicle_id) REFERENCES vehicles(vehicle_id),
  FOREIGN KEY (warehouse_id) REFERENCES warehouses(warehouse_id)
);

CREATE TABLE IF NOT EXISTS tracking_events (
  tracking_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  shipment_id BIGINT NOT NULL,
  event_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  location VARCHAR(120) NOT NULL,
  description VARCHAR(255) NOT NULL,
  FOREIGN KEY (shipment_id) REFERENCES shipments(shipment_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS delivery_assignments (
  assignment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  shipment_id BIGINT NOT NULL UNIQUE,
  agent_name VARCHAR(100) NOT NULL,
  assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (shipment_id) REFERENCES shipments(shipment_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS return_requests (
  return_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  shipment_id BIGINT NOT NULL,
  reason VARCHAR(255) NOT NULL,
  requested_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  status VARCHAR(20) NOT NULL DEFAULT 'INITIATED',
  completed_at DATETIME NULL,
  FOREIGN KEY (shipment_id) REFERENCES shipments(shipment_id)
);

INSERT INTO vehicles(vehicle_name,capacity_kg,base_rate,per_km_rate,available)
SELECT 'Mini Van',100,150,4.50,TRUE WHERE NOT EXISTS (SELECT 1 FROM vehicles WHERE vehicle_name='Mini Van');
INSERT INTO vehicles(vehicle_name,capacity_kg,base_rate,per_km_rate,available)
SELECT 'Delivery Truck',1000,500,8.00,TRUE WHERE NOT EXISTS (SELECT 1 FROM vehicles WHERE vehicle_name='Delivery Truck');
INSERT INTO vehicles(vehicle_name,capacity_kg,base_rate,per_km_rate,available)
SELECT 'Heavy Cargo Truck',5000,1200,12.00,TRUE WHERE NOT EXISTS (SELECT 1 FROM vehicles WHERE vehicle_name='Heavy Cargo Truck');

INSERT INTO warehouses(warehouse_name,city,capacity_units,available_units)
SELECT 'Chandigarh Central Warehouse','Chandigarh',200,180 WHERE NOT EXISTS (SELECT 1 FROM warehouses WHERE warehouse_name='Chandigarh Central Warehouse');
INSERT INTO warehouses(warehouse_name,city,capacity_units,available_units)
SELECT 'Delhi Distribution Hub','Delhi',300,270 WHERE NOT EXISTS (SELECT 1 FROM warehouses WHERE warehouse_name='Delhi Distribution Hub');

-- Ordered checkpoint plan and actual simulated movement timestamps.
CREATE TABLE IF NOT EXISTS shipment_checkpoints (
  checkpoint_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  shipment_id BIGINT NOT NULL,
  sequence_no INT NOT NULL,
  location VARCHAR(120) NOT NULL,
  estimated_arrival DATETIME NOT NULL,
  actual_arrival DATETIME NULL,
  actual_departure DATETIME NULL,
  UNIQUE KEY uq_shipment_checkpoint (shipment_id, sequence_no),
  CONSTRAINT fk_checkpoint_shipment FOREIGN KEY (shipment_id) REFERENCES shipments(shipment_id) ON DELETE CASCADE
);

-- Delivery operations and analytics persistence (same definitions as migration 001).


CREATE TABLE IF NOT EXISTS delivery_otps (
  shipment_id BIGINT PRIMARY KEY,
  otp_hash CHAR(64) NOT NULL,
  expires_at DATETIME NOT NULL,
  used BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_delivery_otp_shipment FOREIGN KEY (shipment_id) REFERENCES shipments(shipment_id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS delivery_confirmations (
  confirmation_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  shipment_id BIGINT NOT NULL UNIQUE,
  receiver_name VARCHAR(120) NOT NULL,
  delivered_at DATETIME NOT NULL,
  remarks VARCHAR(500),
  CONSTRAINT fk_delivery_confirmation_shipment FOREIGN KEY (shipment_id) REFERENCES shipments(shipment_id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS delivery_attempts (
  attempt_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  shipment_id BIGINT NOT NULL,
  attempt_no TINYINT NOT NULL,
  failure_reason VARCHAR(500) NOT NULL,
  attempted_at DATETIME NOT NULL,
  rescheduled_for DATETIME NULL,
  UNIQUE KEY uq_delivery_attempt (shipment_id,attempt_no),
  CONSTRAINT chk_delivery_attempt_no CHECK (attempt_no BETWEEN 1 AND 3),
  CONSTRAINT fk_delivery_attempt_shipment FOREIGN KEY (shipment_id) REFERENCES shipments(shipment_id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS customer_notifications (
  notification_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  shipment_id BIGINT NOT NULL,
  message VARCHAR(1000) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  read_flag BOOLEAN NOT NULL DEFAULT FALSE,
  CONSTRAINT fk_notification_shipment FOREIGN KEY (shipment_id) REFERENCES shipments(shipment_id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS return_checkpoints (
  return_checkpoint_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  shipment_id BIGINT NOT NULL,
  sequence_no INT NOT NULL,
  location VARCHAR(120) NOT NULL,
  arrived_at DATETIME NULL,
  departed_at DATETIME NULL,
  UNIQUE KEY uq_return_checkpoint (shipment_id,sequence_no),
  CONSTRAINT fk_return_checkpoint_shipment FOREIGN KEY (shipment_id) REFERENCES shipments(shipment_id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS delay_alerts (
  delay_alert_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  shipment_id BIGINT NOT NULL,
  checkpoint_no INT NOT NULL,
  message VARCHAR(1000) NOT NULL,
  created_at DATETIME NOT NULL,
  revised_eta DATETIME NOT NULL,
  CONSTRAINT fk_delay_alert_shipment FOREIGN KEY (shipment_id) REFERENCES shipments(shipment_id) ON DELETE CASCADE
);


