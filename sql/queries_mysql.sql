-- Q1. Available items under Rs 600, cheapest first
SELECT title, item_condition, price FROM item
WHERE status = 'AVAILABLE' AND price < 600
ORDER BY price;

-- Q2. Items with category and seller (join)
SELECT i.title, c.category_name AS category, s.name AS seller, i.status
FROM item i
JOIN category c USING (category_id)
JOIN seller s USING (seller_id)
ORDER BY i.item_id;

-- Q3. Number of items and average price per category
SELECT c.category_name AS category, COUNT(i.item_id) AS items, ROUND(AVG(i.price),2) AS avg_price
FROM category c LEFT JOIN item i USING (category_id)
GROUP BY c.category_name ORDER BY items DESC, category;

-- Q4. Order history (view)
SELECT * FROM order_details ORDER BY order_date, buyer;

-- Q5. Total sales per seller
SELECT s.name AS seller, COUNT(*) AS items_sold, SUM(o.sold_price) AS revenue
FROM seller s JOIN item i USING (seller_id)
JOIN orders o USING (item_id)
GROUP BY s.seller_id, s.name ORDER BY revenue DESC;

-- Q6. Buyers who have never ordered (subquery)
SELECT name, city FROM buyer b
WHERE NOT EXISTS (SELECT 1 FROM orders o WHERE o.buyer_id = b.buyer_id)
ORDER BY name;

-- Q7. Items priced above their category average (correlated subquery)
SELECT i.title, i.price FROM item i
WHERE i.price > (SELECT AVG(price) FROM item
                 WHERE category_id = i.category_id)
ORDER BY i.price DESC;

-- Q8. Buyers who spent Rs 1000 or more in total (GROUP BY, HAVING)
SELECT b.name, COUNT(*) AS items_bought, SUM(o.sold_price) AS total_spent
FROM buyer b JOIN orders o USING (buyer_id)
GROUP BY b.buyer_id, b.name
HAVING SUM(o.sold_price) >= 1000
ORDER BY total_spent DESC;

-- Q9. Pending payments
SELECT b.name AS buyer, i.title AS item, o.payment_method, o.payment_status
FROM orders o JOIN buyer b USING (buyer_id)
JOIN item i USING (item_id)
WHERE o.payment_status = 'PENDING';

-- Q10. Update a price, then verify
UPDATE item SET price = 500 WHERE item_id = 8;
SELECT item_id, title, price FROM item WHERE item_id = 8;

-- Q11. Place a new order in a transaction (trigger marks item SOLD)
START TRANSACTION;
INSERT INTO orders (buyer_id, item_id, sold_price, payment_method)
VALUES (4, 7, 180, 'COD');
COMMIT;
SELECT item_id, title, status FROM item WHERE item_id = 7;

-- Q12. Constraint test: ordering an already sold item must fail
INSERT INTO orders (buyer_id, item_id, sold_price, payment_method)
VALUES (5, 1, 900, 'UPI');
