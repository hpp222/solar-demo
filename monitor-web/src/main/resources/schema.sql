-- Solar Monitor Database Schema for H2
-- H2 in MySQL compatibility mode

-- Device table
DROP TABLE IF EXISTS device;

CREATE TABLE device (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id VARCHAR(50) NOT NULL UNIQUE,
    device_name VARCHAR(100) NOT NULL,
    device_type VARCHAR(20) NOT NULL,
    location VARCHAR(200),
    status VARCHAR(20) NOT NULL DEFAULT 'OFFLINE',
    current_power DOUBLE DEFAULT 0.0,
    total_energy DOUBLE DEFAULT 0.0,
    install_date DATETIME,
    last_update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    firmware_version VARCHAR(20)
);

CREATE INDEX idx_device_id ON device(device_id);
CREATE INDEX idx_status ON device(status);
CREATE INDEX idx_device_type ON device(device_type);
