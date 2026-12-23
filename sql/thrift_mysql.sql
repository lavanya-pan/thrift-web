-- THRIFT SHOPPING SYSTEM (MySQL 8.0.16 or later) - 5 tables
DROP VIEW IF EXISTS order_details;
DROP TABLE IF EXISTS orders, item, buyer, category, seller;

-- ===== TABLES =====
CREATE TABLE seller (
  seller_id INT AUTO_INCREMENT PRIMARY KEY,
  name      VARCHAR(60) NOT NULL,
  email     VARCHAR(80) NOT NULL UNIQUE,
  phone     VARCHAR(15) NOT NULL,
  city      VARCHAR(40) NOT NULL
);
CREATE TABLE category (
  category_id   INT AUTO_INCREMENT PRIMARY KEY,
  category_name VARCHAR(40) NOT NULL UNIQUE
);
CREATE TABLE item (
  item_id        INT AUTO_INCREMENT PRIMARY KEY,
  seller_id      INT NOT NULL,
  category_id    INT NOT NULL,
  title          VARCHAR(80) NOT NULL,
  item_condition VARCHAR(10) NOT NULL CHECK (item_condition IN ('LIKE NEW','GOOD','FAIR')),
  price          NUMERIC(8,2) NOT NULL CHECK (price > 0),
  status         VARCHAR(10) NOT NULL DEFAULT 'AVAILABLE' CHECK (status IN ('AVAILABLE','SOLD')),
  FOREIGN KEY (seller_id) REFERENCES seller (seller_id),
  FOREIGN KEY (category_id) REFERENCES category (category_id)
);
CREATE TABLE buyer (
  buyer_id INT AUTO_INCREMENT PRIMARY KEY,
  name     VARCHAR(60) NOT NULL,
  email    VARCHAR(80) NOT NULL UNIQUE,
  phone    VARCHAR(15) NOT NULL,
  city     VARCHAR(40) NOT NULL
);
-- orders: the many-to-many relationship between buyer and item
CREATE TABLE orders (
  buyer_id       INT NOT NULL,
  item_id        INT NOT NULL,
  order_date     DATE NOT NULL DEFAULT (CURRENT_DATE),
  sold_price     NUMERIC(8,2) NOT NULL CHECK (sold_price > 0),
  order_status   VARCHAR(10) NOT NULL DEFAULT 'PLACED' CHECK (order_status IN ('PLACED','SHIPPED','DELIVERED')),
  payment_method VARCHAR(10) NOT NULL CHECK (payment_method IN ('UPI','CARD','COD')),
  payment_status VARCHAR(10) NOT NULL DEFAULT 'PENDING' CHECK (payment_status IN ('PAID','PENDING')),
  PRIMARY KEY (buyer_id, item_id),
  FOREIGN KEY (buyer_id) REFERENCES buyer (buyer_id),
  FOREIGN KEY (item_id) REFERENCES item (item_id)
);

-- ===== TRIGGERS =====
-- 1. refuse an order for an item that is already sold
DELIMITER //
CREATE TRIGGER trg_check_available BEFORE INSERT ON orders
FOR EACH ROW
BEGIN
  IF (SELECT status FROM item WHERE item_id = NEW.item_id) = 'SOLD' THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Item is already sold';
  END IF;
END//
DELIMITER ;
-- 2. mark the item SOLD once it is ordered
CREATE TRIGGER trg_mark_sold AFTER INSERT ON orders
FOR EACH ROW
  UPDATE item SET status = 'SOLD' WHERE item_id = NEW.item_id;

-- ===== VIEW: readable order list =====
CREATE VIEW order_details AS
SELECT b.name AS buyer, i.title AS item, s.name AS seller,
       o.sold_price, o.order_date, o.order_status, o.payment_status
FROM orders o
JOIN buyer b USING (buyer_id)
JOIN item i USING (item_id)
JOIN seller s USING (seller_id);

-- ===== SAMPLE DATA =====
INSERT INTO seller (name,email,phone,city) VALUES
('Retro Rack','retro@example.com','9100000001','Mumbai'),
('Second Story','story@example.com','9100000002','Pune'),
('Vintage Vault','vault@example.com','9100000003','Delhi'),
('ReWear Co','rewear@example.com','9100000004','Bengaluru');
INSERT INTO category (category_name) VALUES ('Tops'),('Jeans'),('Jackets'),('Shoes'),('Books');
INSERT INTO item (seller_id,category_id,title,item_condition,price) VALUES
(1,3,'Denim Jacket','GOOD',900),
(1,2,'High Waist Jeans','LIKE NEW',650),
(2,1,'Floral Top','GOOD',250),
(2,5,'Classic Novel Set','FAIR',300),
(3,3,'Leather Jacket','LIKE NEW',2200),
(3,4,'Canvas Sneakers','GOOD',700),
(4,1,'Oversized Tee','FAIR',180),
(4,2,'Cargo Pants','GOOD',550),
(1,4,'Ankle Boots','GOOD',1100),
(2,1,'Knit Sweater','LIKE NEW',480);
INSERT INTO buyer (name,email,phone,city) VALUES
('Aisha Khan','aisha@example.com','9000000001','Pune'),
('Rohan Mehta','rohan@example.com','9000000002','Mumbai'),
('Neha Iyer','neha@example.com','9000000003','Chennai'),
('Kabir Das','kabir@example.com','9000000004','Delhi'),
('Sara Thomas','sara@example.com','9000000005','Kochi');
INSERT INTO orders (buyer_id,item_id,order_date,sold_price,order_status,payment_method,payment_status) VALUES
(1,1,'2026-11-02',900,'DELIVERED','UPI','PAID'),
(1,3,'2026-11-02',230,'DELIVERED','UPI','PAID'),
(2,5,'2026-11-10',2100,'DELIVERED','CARD','PAID'),
(3,2,'2026-11-18',650,'SHIPPED','UPI','PAID'),
(1,6,'2026-11-25',700,'PLACED','COD','PENDING');
