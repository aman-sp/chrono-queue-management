DROP DATABASE IF EXISTS chrono;
CREATE DATABASE chrono;
USE chrono;

CREATE TABLE users (
    user_id VARCHAR(10) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL
);

CREATE TABLE vendors (
    vendor_id VARCHAR(10) PRIMARY KEY,
    vendor_name VARCHAR(50) NOT NULL UNIQUE,
    upi_id VARCHAR(100)
);

CREATE TABLE menu (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    vendor_id VARCHAR(10) NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    price INT NOT NULL,
    CONSTRAINT fk_menu_vendor
        FOREIGN KEY (vendor_id) REFERENCES vendors(vendor_id)
);

CREATE TABLE orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(10) NOT NULL,
    vendor_id VARCHAR(10) NOT NULL,
    total_price INT NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'pending',
    status VARCHAR(20) NOT NULL DEFAULT 'preparing',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_student
        FOREIGN KEY (student_id) REFERENCES users(user_id),
    CONSTRAINT fk_orders_vendor
        FOREIGN KEY (vendor_id) REFERENCES vendors(vendor_id)
);

INSERT INTO users VALUES
('2548442', 'Aman', '1234', 'student'),
('V001', 'Mingos', 'admin123', 'vendor'),
('V002', 'Hangyo', 'admin123', 'vendor'),
('V003', 'Break Time', 'admin123', 'vendor'),
('V004', 'Surf & Turf', 'admin123', 'vendor'),
('V005', 'Falcon', 'admin123', 'vendor'),
('V006', 'Cake Boutique', 'admin123', 'vendor');

INSERT INTO vendors (vendor_id, vendor_name, upi_id) VALUES
('V001', 'Mingos', 'mingos@upi'),
('V002', 'Hangyo', 'hangyo@upi'),
('V003', 'Break Time', 'breaktime@upi'),
('V004', 'Surf & Turf', 'surfturf@upi'),
('V005', 'Falcon', 'falcon@upi'),
('V006', 'Cake Boutique', 'cakeboutique@upi');

INSERT INTO menu (vendor_id, item_name, price) VALUES
('V001', 'Idli Plate (2 pcs)', 30),
('V001', 'Vada Plate (2 pcs)', 35),
('V001', 'Plain Dosa', 50),
('V001', 'Masala Dosa', 60),
('V001', 'Rava Dosa', 70),
('V001', 'Set Dosa', 65),
('V001', 'Pongal', 45),
('V001', 'Upma', 40),
('V001', 'Mini Tiffin Combo', 80),
('V001', 'Veg Fried Rice', 90),
('V001', 'Egg Fried Rice', 110),
('V001', 'Chicken Fried Rice', 140),
('V001', 'Chicken Noodles', 150),
('V001', 'Veg Noodles', 100),
('V001', 'Chicken Burger', 130),
('V001', 'Veg Burger', 90),
('V001', 'Steamed Veg Momos (6 pcs)', 80),
('V001', 'Chicken Momos (6 pcs)', 120),
('V001', 'Filter Coffee', 20),
('V001', 'Masala Tea', 15);

INSERT INTO menu (vendor_id, item_name, price) VALUES
('V002', 'Vanilla Ice Cream Cup', 40),
('V002', 'Chocolate Ice Cream Cup', 45),
('V002', 'Strawberry Ice Cream Cup', 45),
('V002', 'Butterscotch Cone', 50),
('V002', 'Chocolate Sundae', 70),
('V002', 'Brownie with Ice Cream', 90),
('V002', 'Hot Chocolate Fudge', 110),
('V002', 'Fruit Ice Cream Bowl', 75),
('V002', 'Mango Milkshake', 80),
('V002', 'Cold Coffee Float', 90);

INSERT INTO menu (vendor_id, item_name, price) VALUES
('V003', 'Samosa', 20),
('V003', 'Veg Puff', 25),
('V003', 'Egg Puff', 30),
('V003', 'Chicken Puff', 35),
('V003', 'Veg Cutlet', 25),
('V003', 'Aloo Sandwich', 50),
('V003', 'Veg Grilled Sandwich', 70),
('V003', 'Chicken Sandwich', 90),
('V003', 'Paneer Roll', 80),
('V003', 'Chicken Roll', 110),
('V003', 'Veg Momos (6 pcs)', 80),
('V003', 'Chicken Momos (6 pcs)', 120),
('V003', 'French Fries', 60),
('V003', 'Masala Maggi', 50),
('V003', 'Tea', 15),
('V003', 'Coffee', 20);

INSERT INTO menu (vendor_id, item_name, price) VALUES
('V004', 'Veg Burger', 80),
('V004', 'Paneer Burger', 100),
('V004', 'Chicken Burger', 130),
('V004', 'Double Chicken Burger', 170),
('V004', 'Veg Wrap', 90),
('V004', 'Chicken Wrap', 130),
('V004', 'Veg Momos (6 pcs)', 90),
('V004', 'Chicken Momos (6 pcs)', 130),
('V004', 'French Fries', 70),
('V004', 'Cheese Fries', 90),
('V004', 'Chicken Nuggets (6 pcs)', 140),
('V004', 'Grilled Chicken Sandwich', 150),
('V004', 'Cold Coffee', 70),
('V004', 'Chocolate Milkshake', 80),
('V004', 'Oreo Milkshake', 90);

INSERT INTO menu (vendor_id, item_name, price) VALUES
('V005', 'Veg Meals', 120),
('V005', 'North Indian Thali', 140),
('V005', 'Paneer Butter Masala', 150),
('V005', 'Veg Kolhapuri', 130),
('V005', 'Dal Tadka', 110),
('V005', 'Jeera Rice', 90),
('V005', 'Veg Fried Rice', 100),
('V005', 'Veg Biryani', 120),
('V005', 'Curd Rice', 60),
('V005', 'Chapati (2 pcs)', 30),
('V005', 'Butter Naan', 45),
('V005', 'Paneer Tikka', 160),
('V005', 'Gobi Manchurian', 120),
('V005', 'Veg Momos (6 pcs)', 90),
('V005', 'Fresh Lime Juice', 40),
('V005', 'Sweet Lassi', 50);

INSERT INTO menu (vendor_id, item_name, price) VALUES
('V006', 'Chocolate Pastry', 70),
('V006', 'Red Velvet Pastry', 80),
('V006', 'Black Forest Pastry', 75),
('V006', 'Blueberry Cheesecake', 120),
('V006', 'Chocolate Truffle Cake Slice', 110),
('V006', 'Garlic Bread', 60),
('V006', 'Cheese Garlic Bread', 80),
('V006', 'Veg Pizza Slice', 90),
('V006', 'Paneer Pizza Slice', 110),
('V006', 'Chocolate Brownie', 80),
('V006', 'Brownie with Ice Cream', 100),
('V006', 'Cappuccino', 80),
('V006', 'Latte', 85),
('V006', 'Cold Coffee', 90),
('V006', 'Strawberry Milkshake', 95);
