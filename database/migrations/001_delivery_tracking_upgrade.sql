USE logistream_final_db;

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

SET @has_status = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'return_requests' AND COLUMN_NAME = 'status');
SET @ddl = IF(@has_status = 0, 'ALTER TABLE return_requests ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT \'INITIATED\'', 'SELECT 1');
PREPARE migration_stmt FROM @ddl;
EXECUTE migration_stmt;
DEALLOCATE PREPARE migration_stmt;

SET @has_completed_at = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'return_requests' AND COLUMN_NAME = 'completed_at');
SET @ddl = IF(@has_completed_at = 0, 'ALTER TABLE return_requests ADD COLUMN completed_at DATETIME NULL', 'SELECT 1');
PREPARE migration_stmt FROM @ddl;
EXECUTE migration_stmt;
DEALLOCATE PREPARE migration_stmt;
