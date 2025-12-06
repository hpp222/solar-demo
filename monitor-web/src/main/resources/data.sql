-- Sample data for Solar Monitor

INSERT INTO device (device_id, device_name, device_type, location, status, current_power, total_energy, install_date, firmware_version) VALUES
('SP001', 'Solar Panel - Rooftop A1', 'SOLAR_PANEL', 'Building A, Rooftop', 'ONLINE', 5.2, 1250.5, '2023-01-15 10:00:00', 'v1.2.3'),
('SP002', 'Solar Panel - Rooftop A2', 'SOLAR_PANEL', 'Building A, Rooftop', 'ONLINE', 4.8, 1180.3, '2023-01-15 10:00:00', 'v1.2.3'),
('SP003', 'Solar Panel - Rooftop B1', 'SOLAR_PANEL', 'Building B, Rooftop', 'FAULT', 0.0, 980.7, '2023-02-20 09:30:00', 'v1.2.1'),
('BT001', 'Battery Storage Unit 1', 'BATTERY', 'Building A, Ground Floor', 'ONLINE', 3.5, 850.2, '2023-01-20 14:00:00', 'v2.0.1'),
('BT002', 'Battery Storage Unit 2', 'BATTERY', 'Building B, Ground Floor', 'ONLINE', 3.8, 920.4, '2023-02-25 11:00:00', 'v2.0.1'),
('IV001', 'Inverter - Building A', 'INVERTER', 'Building A, Equipment Room', 'ONLINE', 8.5, 2100.8, '2023-01-18 13:00:00', 'v3.1.0'),
('IV002', 'Inverter - Building B', 'INVERTER', 'Building B, Equipment Room', 'OFFLINE', 0.0, 1850.5, '2023-02-22 15:30:00', 'v3.0.5');
