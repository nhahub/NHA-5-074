USE ecommerce_db;

SHOW TABLES;

SELECT COUNT(*) AS total_customers FROM customers;
SELECT COUNT(*) AS total_profiles FROM customer_profiles;
SELECT COUNT(*) AS total_products FROM products;
SELECT COUNT(*) AS total_orders FROM orders;

SELECT * FROM products LIMIT 10;
SELECT * FROM customers LIMIT 10;
SELECT * FROM customer_profiles LIMIT 10;
SELECT * FROM orders LIMIT 10;


SELECT product_id, product_name, unit_price, stock_qty
FROM products
WHERE stock_qty < 50
ORDER BY stock_qty ASC;

SELECT product_id, product_name, unit_price
FROM products
ORDER BY unit_price DESC
LIMIT 5;

SELECT product_id, COUNT(*) AS orders_count, SUM(quantity) AS total_qty_sold
FROM orders
GROUP BY product_id;

SELECT c.customer_id, c.age, c.gender, p.full_name, p.city
FROM customers c
LEFT JOIN customer_profiles p ON c.customer_id = p.customer_id
LIMIT 15;

INSERT INTO orders (
    order_id, customer_id, product_id, order_date, quantity,
    unit_price_snapshot, discount_amount, total_amount,
    payment_method, device_type, session_duration_minutes,
    pages_viewed, is_returning_snapshot, delivery_time_days, customer_rating
)
VALUES (
    'ORD_TEST_ERR', 'CUST_NOT_EXIST', 7, CURDATE(), 1,
    13.44, 0.00, 13.44,
    'Credit Card', 'Mobile', 10.00,
    5, FALSE, 3, 5
);

UPDATE orders
SET quantity = -2
WHERE order_id = 'ORD_003462' AND product_id = 7;

DELETE FROM orders WHERE order_id = 'ORD_009001';
DELETE FROM customers WHERE customer_id = 'CUST_09999';


-- ==========================================
-- Operation 1: Place a new order and COMMIT
-- ==========================================

-- Before
SELECT product_id, product_name, stock_qty
FROM products
WHERE product_id = 7;

SELECT customer_id, is_returning_customer
FROM customers
WHERE customer_id = 'CUST_00223';

SELECT order_id, customer_id, product_id, quantity, discount_amount, total_amount
FROM orders
WHERE order_id = 'ORD_009001';

START TRANSACTION;

INSERT INTO orders (
    order_id, customer_id, product_id, order_date, quantity,
    unit_price_snapshot, discount_amount, total_amount,
    payment_method, device_type, session_duration_minutes,
    pages_viewed, is_returning_snapshot, delivery_time_days, customer_rating
)
VALUES (
    'ORD_009001', 'CUST_00223', 7, CURDATE(), 2,
    13.44, 2.00, 1.00,
    'Credit Card', 'Mobile', 15.00,
    7, FALSE, 4, 5
);

COMMIT;

-- After
SELECT product_id, product_name, stock_qty
FROM products
WHERE product_id = 7;

SELECT customer_id, is_returning_customer
FROM customers
WHERE customer_id = 'CUST_00223';

SELECT order_id, customer_id, product_id, quantity, discount_amount, total_amount
FROM orders
WHERE order_id = 'ORD_009001';


-- ==========================================
-- Operation 2: Update order with negative quantity -> ROLLBACK
-- ==========================================

-- Before
SELECT order_id, customer_id, product_id, quantity, payment_method, total_amount
FROM orders
WHERE order_id = 'ORD_003462' AND product_id = 7;

START TRANSACTION;

UPDATE orders
SET payment_method = 'Digital wallet'
WHERE order_id = 'ORD_003462' AND product_id = 7;

UPDATE orders
SET quantity = -3
WHERE order_id = 'ORD_003462' AND product_id = 7;

ROLLBACK;

-- After 
SELECT order_id, customer_id, product_id, quantity, payment_method, total_amount
FROM orders
WHERE order_id = 'ORD_003462' AND product_id = 7;


-- ==========================================
-- Operation 3: Edit customer + SAVEPOINT + 120% discount -> ROLLBACK TO SAVEPOINT
-- ==========================================

-- Before
SELECT customer_id, full_name, city, phone
FROM customer_profiles
WHERE customer_id = 'CUST_03462';

SELECT order_id, product_id, quantity, unit_price_snapshot, discount_amount, total_amount
FROM orders
WHERE order_id = 'ORD_003462' AND product_id = 7;

START TRANSACTION;

UPDATE customer_profiles
SET city = 'Alexandria',
    phone = '+20-10-99998888'
WHERE customer_id = 'CUST_03462';

SAVEPOINT sp_after_customer_edit;

-- 120% discount exceeds order subtotal (4 * 37.19 = 148.76, 120% = 178.51) -> fails
UPDATE orders
SET discount_amount = 178.51
WHERE order_id = 'ORD_003462' AND product_id = 7;

ROLLBACK TO SAVEPOINT sp_after_customer_edit;

COMMIT;

-- After (customer updated, order unchanged)
SELECT customer_id, full_name, city, phone
FROM customer_profiles
WHERE customer_id = 'CUST_03462';

SELECT order_id, product_id, quantity, unit_price_snapshot, discount_amount, total_amount
FROM orders
WHERE order_id = 'ORD_003462' AND product_id = 7;


-- ==========================================
-- Operation 4: Update product price & stock and COMMIT
-- ==========================================

-- Before
SELECT product_id, product_name, unit_price, stock_qty
FROM products
WHERE product_id = 3;

START TRANSACTION;

UPDATE products
SET unit_price = 55.00,
    stock_qty = stock_qty - 2
WHERE product_id = 3;

COMMIT;

-- After
SELECT product_id, product_name, unit_price, stock_qty
FROM products
WHERE product_id = 3;


-- ==========================================
-- Operation 5: Delete profile + SAVEPOINT + Delete referenced customer -> ROLLBACK TO SAVEPOINT
-- ==========================================

-- Before
SELECT customer_id, full_name, city
FROM customer_profiles
WHERE customer_id = 'CUST_00223';

SELECT customer_id, is_returning_customer
FROM customers
WHERE customer_id = 'CUST_03462';

START TRANSACTION;

DELETE FROM customer_profiles
WHERE customer_id = 'CUST_00223';

SAVEPOINT sp_after_profile_delete;

DELETE FROM customers
WHERE customer_id = 'CUST_03462';

ROLLBACK TO SAVEPOINT sp_after_profile_delete;

COMMIT;

-- After
SELECT customer_id, full_name, city
FROM customer_profiles
WHERE customer_id = 'CUST_00223';

SELECT customer_id, is_returning_customer
FROM customers
WHERE customer_id = 'CUST_03462';


-- ==========================================
-- Operation 6: Add new customer + SAVEPOINT + Invalid order -> ROLLBACK TO SAVEPOINT
-- ==========================================

-- Before
SELECT customer_id, is_returning_customer
FROM customers
WHERE customer_id = 'CUST_09999';

SELECT order_id, customer_id, product_id, quantity
FROM orders
WHERE order_id = 'ORD_009999';

START TRANSACTION;


INSERT INTO customers (customer_id, age, gender, is_returning_customer)
VALUES ('CUST_09999', 25, 'Female', FALSE);

SAVEPOINT sp_customer_added;

INSERT INTO orders (
    order_id, customer_id, product_id, order_date, quantity,
    unit_price_snapshot, discount_amount, total_amount,
    payment_method, device_type, session_duration_minutes,
    pages_viewed, is_returning_snapshot, delivery_time_days, customer_rating
)
VALUES (
    'ORD_009999', 'CUST_FAKE_00', 3, CURDATE(), 1,
    55.00, 0.00, 55.00,
    'Credit Card', 'Desktop', 10.00,
    4, FALSE, 3, 5
);

ROLLBACK TO SAVEPOINT sp_customer_added;

COMMIT;

-- After 
SELECT customer_id, is_returning_customer
FROM customers
WHERE customer_id = 'CUST_09999';

SELECT order_id, customer_id, product_id, quantity
FROM orders
WHERE order_id = 'ORD_009999';

