USE logistream_final_db;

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
