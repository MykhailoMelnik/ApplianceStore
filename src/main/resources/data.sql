-- Initial Data Script for Appliance Store

-- Roles
INSERT INTO roles (name) 
SELECT 'ROLE_ADMIN' WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_ADMIN')
UNION ALL
SELECT 'ROLE_EMPLOYEE' WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_EMPLOYEE')
UNION ALL
SELECT 'ROLE_CUSTOMER' WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_CUSTOMER');

-- Users (password = "password")
INSERT INTO users (username, password, email, enabled, created_at)
SELECT 'admin', '$2a$10$pp0tCBwaIA2/yzAQhRCUJ.n8vv8VzLhpav6Si5toEXRVHepGsCavO', 'admin@appliancestore.com', true, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin')
UNION ALL
SELECT 'employee1', '$2a$10$pp0tCBwaIA2/yzAQhRCUJ.n8vv8VzLhpav6Si5toEXRVHepGsCavO', 'employee1@appliancestore.com', true, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'employee1')
UNION ALL
SELECT 'customer1', '$2a$10$pp0tCBwaIA2/yzAQhRCUJ.n8vv8VzLhpav6Si5toEXRVHepGsCavO', 'customer1@example.com', true, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'customer1');

-- User Roles
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u
JOIN roles r ON r.name = 'ROLE_ADMIN'
WHERE u.username = 'admin' AND NOT EXISTS (
    SELECT 1 FROM user_roles ur 
    WHERE ur.user_id = u.id AND ur.role_id = r.id
)
UNION ALL
SELECT u.id, r.id FROM users u
JOIN roles r ON r.name = 'ROLE_EMPLOYEE'
WHERE u.username = 'employee1' AND NOT EXISTS (
    SELECT 1 FROM user_roles ur 
    WHERE ur.user_id = u.id AND ur.role_id = r.id
)
UNION ALL
SELECT u.id, r.id FROM users u
JOIN roles r ON r.name = 'ROLE_CUSTOMER'
WHERE u.username = 'customer1' AND NOT EXISTS (
    SELECT 1 FROM user_roles ur 
    WHERE ur.user_id = u.id AND ur.role_id = r.id
);

-- Appliances Categories
INSERT INTO categories (name, description)
SELECT 'Refrigerators', 'Household refrigerators and freezers'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Refrigerators')
UNION ALL
SELECT 'Washing Machines', 'Automatic and semi-automatic washing machines'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Washing Machines')
UNION ALL
SELECT 'Dishwashers', 'Built-in and freestanding dishwashers'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Dishwashers')
UNION ALL
SELECT 'Ovens', 'Electric and gas ovens'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Ovens')
UNION ALL
SELECT 'Microwaves', 'Microwave ovens'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Microwaves');

-- Appliances
-- Insert appliances only if they don't exist
INSERT INTO appliances (name, description, price, stock_quantity, category_id, created_at)
SELECT 'Samsung Refrigerator RF28R7351SG', '28 cu. ft. 4-Door Flex Refrigerator with Family Hub', 2499.99, 10, (SELECT id FROM categories WHERE name = 'Refrigerators'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Samsung Refrigerator RF28R7351SG')
UNION ALL
SELECT 'LG Refrigerator LRFVS3006S', '30 cu. ft. Smart InstaView Door-in-Door Refrigerator', 2199.99, 8, (SELECT id FROM categories WHERE name = 'Refrigerators'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'LG Refrigerator LRFVS3006S')
UNION ALL
SELECT 'Whirlpool Refrigerator WRX735SDHZ', '25 cu. ft. French Door Refrigerator', 1899.99, 12, (SELECT id FROM categories WHERE name = 'Refrigerators'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Whirlpool Refrigerator WRX735SDHZ')
UNION ALL
SELECT 'GE Refrigerator GNE27JYMFS', '27 cu. ft. French Door Refrigerator', 1599.99, 15, (SELECT id FROM categories WHERE name = 'Refrigerators'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'GE Refrigerator GNE27JYMFS')
UNION ALL
SELECT 'Frigidaire Refrigerator FGHI2164TF', '21.6 cu. ft. Top Freezer Refrigerator', 899.99, 18, (SELECT id FROM categories WHERE name = 'Refrigerators'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Frigidaire Refrigerator FGHI2164TF')
UNION ALL
-- Washing Machines
SELECT 'LG Washing Machine WM3900HWA', '4.5 cu. ft. Ultra Large Capacity Smart Front Load Washer', 1299.99, 15, (SELECT id FROM categories WHERE name = 'Washing Machines'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'LG Washing Machine WM3900HWA')
UNION ALL
SELECT 'Samsung Washing Machine WF45T6000AW', '4.5 cu. ft. High-Efficiency Top Load Washer', 999.99, 12, (SELECT id FROM categories WHERE name = 'Washing Machines'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Samsung Washing Machine WF45T6000AW')
UNION ALL
SELECT 'Whirlpool Washing Machine WTW5000DW', '4.3 cu. ft. High-Efficiency Top Load Washer', 799.99, 20, (SELECT id FROM categories WHERE name = 'Washing Machines'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Whirlpool Washing Machine WTW5000DW')
UNION ALL
SELECT 'GE Washing Machine GTW685BSLWS', '4.5 cu. ft. High-Efficiency Top Load Washer', 699.99, 18, (SELECT id FROM categories WHERE name = 'Washing Machines'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'GE Washing Machine GTW685BSLWS')
UNION ALL
SELECT 'Maytag Washing Machine MVWC465HW', '4.3 cu. ft. High-Efficiency Top Load Washer', 899.99, 14, (SELECT id FROM categories WHERE name = 'Washing Machines'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Maytag Washing Machine MVWC465HW')
UNION ALL
-- Dishwashers
SELECT 'Bosch Dishwasher SHPM88Z75N', '800 Series 24" Built-In Dishwasher', 999.99, 8, (SELECT id FROM categories WHERE name = 'Dishwashers'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Bosch Dishwasher SHPM88Z75N')
UNION ALL
SELECT 'KitchenAid Dishwasher KDTE334GPS', 'Built-In Dishwasher with ProWash Cycle', 849.99, 10, (SELECT id FROM categories WHERE name = 'Dishwashers'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'KitchenAid Dishwasher KDTE334GPS')
UNION ALL
SELECT 'Samsung Dishwasher DW80R9950UG', '24" Built-In Dishwasher with AutoRelease Door', 1099.99, 7, (SELECT id FROM categories WHERE name = 'Dishwashers'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Samsung Dishwasher DW80R9950UG')
UNION ALL
SELECT 'LG Dishwasher LDF5545ST', '24" Built-In Dishwasher with QuadWash', 799.99, 12, (SELECT id FROM categories WHERE name = 'Dishwashers'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'LG Dishwasher LDF5545ST')
UNION ALL
SELECT 'Whirlpool Dishwasher WDT750SAHZ', '24" Built-In Dishwasher with Sensor Cycle', 699.99, 15, (SELECT id FROM categories WHERE name = 'Dishwashers'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Whirlpool Dishwasher WDT750SAHZ')
UNION ALL
-- Ovens
SELECT 'GE Oven JGB735SPSS', '30" Freestanding Gas Range', 799.99, 12, (SELECT id FROM categories WHERE name = 'Ovens'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'GE Oven JGB735SPSS')
UNION ALL
SELECT 'Samsung Oven NE63T8511SS', '6.3 cu. ft. Self-Cleaning Freestanding Electric Range', 899.99, 10, (SELECT id FROM categories WHERE name = 'Ovens'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Samsung Oven NE63T8511SS')
UNION ALL
SELECT 'LG Oven LRE3193ST', '5.3 cu. ft. Self-Cleaning Freestanding Electric Range', 749.99, 14, (SELECT id FROM categories WHERE name = 'Ovens'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'LG Oven LRE3193ST')
UNION ALL
SELECT 'Whirlpool Oven WFE515S0ES', '5.0 cu. ft. Self-Cleaning Freestanding Electric Range', 649.99, 16, (SELECT id FROM categories WHERE name = 'Ovens'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Whirlpool Oven WFE515S0ES')
UNION ALL
SELECT 'KitchenAid Oven KFED500ESS', '5.0 cu. ft. Self-Cleaning Freestanding Electric Range', 1099.99, 8, (SELECT id FROM categories WHERE name = 'Ovens'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'KitchenAid Oven KFED500ESS')
UNION ALL
-- Microwaves
SELECT 'Panasonic Microwave NN-SN966S', '2.2 cu. ft. 1250W Sensor Microwave', 199.99, 20, (SELECT id FROM categories WHERE name = 'Microwaves'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Panasonic Microwave NN-SN966S')
UNION ALL
SELECT 'Samsung Microwave ME21K7010DS', '2.1 cu. ft. Over-the-Range Microwave', 299.99, 18, (SELECT id FROM categories WHERE name = 'Microwaves'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Samsung Microwave ME21K7010DS')
UNION ALL
SELECT 'LG Microwave LMV2031ST', '2.0 cu. ft. Over-the-Range Microwave', 279.99, 16, (SELECT id FROM categories WHERE name = 'Microwaves'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'LG Microwave LMV2031ST')
UNION ALL
SELECT 'GE Microwave JVM6175SKSS', '2.0 cu. ft. Over-the-Range Microwave', 249.99, 22, (SELECT id FROM categories WHERE name = 'Microwaves'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'GE Microwave JVM6175SKSS')
UNION ALL
SELECT 'Whirlpool Microwave WMH53521HZ', '2.0 cu. ft. Over-the-Range Microwave', 229.99, 20, (SELECT id FROM categories WHERE name = 'Microwaves'), CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM appliances WHERE name = 'Whirlpool Microwave WMH53521HZ');