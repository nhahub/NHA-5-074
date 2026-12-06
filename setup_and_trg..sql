
CREATE DATABASE IF NOT EXISTS ecommerce_db;
USE ecommerce_db;

-- 1. CUSTOMERS 
CREATE TABLE IF NOT EXISTS customers (
    customer_id           VARCHAR(20)      NOT NULL,
    age                   TINYINT UNSIGNED NOT NULL,
    gender                VARCHAR(20)      NOT NULL,
    is_returning_customer BOOLEAN          NOT NULL DEFAULT FALSE,
    created_at            TIMESTAMP        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_customers PRIMARY KEY (customer_id),
    CONSTRAINT chk_customers_age CHECK (age BETWEEN 15 AND 100),
    CONSTRAINT chk_customers_gender CHECK (CHAR_LENGTH(TRIM(gender)) > 0)
) ENGINE=InnoDB;

-- 1.1 CUSTOMER_PROFILES 
CREATE TABLE IF NOT EXISTS customer_profiles (
    customer_id   VARCHAR(20)  NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    phone         VARCHAR(30)  NULL,
    city          VARCHAR(60)  NULL,
    country       VARCHAR(60)  NULL,
    address       VARCHAR(200) NULL,
    registered_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_customer_profiles PRIMARY KEY (customer_id),
    CONSTRAINT chk_cp_name CHECK (CHAR_LENGTH(TRIM(full_name)) > 0),
    CONSTRAINT fk_cp_customer FOREIGN KEY (customer_id)
        REFERENCES customers (customer_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- 2. CATEGORIES 
CREATE TABLE IF NOT EXISTS categories (
    category_id        INT UNSIGNED NOT NULL AUTO_INCREMENT,
    category_name      VARCHAR(60)  NOT NULL,
    parent_category_id INT UNSIGNED NULL,
    CONSTRAINT pk_categories PRIMARY KEY (category_id),
    CONSTRAINT uq_categories_name UNIQUE (category_name),
    CONSTRAINT chk_categories_name CHECK (CHAR_LENGTH(TRIM(category_name)) > 0),
    CONSTRAINT fk_categories_parent FOREIGN KEY (parent_category_id)
        REFERENCES categories (category_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL
) ENGINE=InnoDB;

-- 3. PRODUCTS
CREATE TABLE IF NOT EXISTS products (
    product_id   INT UNSIGNED   NOT NULL AUTO_INCREMENT,
    category_id  INT UNSIGNED   NOT NULL,
    product_name VARCHAR(120)   NOT NULL,
    unit_price   DECIMAL(10, 2) NOT NULL,
    stock_qty    INT UNSIGNED   NOT NULL DEFAULT 100,
    CONSTRAINT pk_products PRIMARY KEY (product_id),
    CONSTRAINT uq_products_name UNIQUE (product_name),
    CONSTRAINT chk_products_name CHECK (CHAR_LENGTH(TRIM(product_name)) > 0),
    CONSTRAINT chk_products_unit_price CHECK (unit_price > 0.00),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id)
        REFERENCES categories (category_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 4. SUPPLIERS
CREATE TABLE IF NOT EXISTS suppliers (
    supplier_id   INT UNSIGNED NOT NULL AUTO_INCREMENT,
    supplier_name VARCHAR(120) NOT NULL,
    contact_email VARCHAR(120) NULL,
    phone         VARCHAR(30)  NULL,
    country       VARCHAR(60)  NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_suppliers PRIMARY KEY (supplier_id),
    CONSTRAINT uq_suppliers_name UNIQUE (supplier_name),
    CONSTRAINT chk_suppliers_name CHECK (CHAR_LENGTH(TRIM(supplier_name)) > 0)
) ENGINE=InnoDB;

-- 5. PRODUCT_SUPPLIERS (Many-to-Many bridge)
CREATE TABLE IF NOT EXISTS product_suppliers (
    product_id  INT UNSIGNED NOT NULL,
    supplier_id INT UNSIGNED NOT NULL,
    CONSTRAINT pk_product_suppliers PRIMARY KEY (product_id, supplier_id),
    CONSTRAINT fk_ps_product FOREIGN KEY (product_id)
        REFERENCES products (product_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_ps_supplier FOREIGN KEY (supplier_id)
        REFERENCES suppliers (supplier_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 6. ORDERS 
CREATE TABLE IF NOT EXISTS orders (
    order_id                 VARCHAR(20)      NOT NULL,
    customer_id              VARCHAR(20)      NOT NULL,
    product_id               INT UNSIGNED     NOT NULL,
    order_date               DATE             NOT NULL,
    quantity                 INT UNSIGNED     NOT NULL,
    unit_price_snapshot      DECIMAL(10, 2)   NOT NULL,
    discount_amount          DECIMAL(10, 2)   NULL,
    total_amount             DECIMAL(12, 2)   NOT NULL,
    payment_method           VARCHAR(40)      NOT NULL,
    device_type              VARCHAR(20)      NOT NULL,
    session_duration_minutes DECIMAL(6, 2)    NULL,
    pages_viewed             INT UNSIGNED     NOT NULL,
    is_returning_snapshot    BOOLEAN          NOT NULL DEFAULT FALSE,
    delivery_time_days       INT UNSIGNED     NOT NULL,
    customer_rating          TINYINT UNSIGNED NULL,
    CONSTRAINT pk_orders PRIMARY KEY (order_id, product_id),
    CONSTRAINT chk_orders_quantity CHECK (quantity >= 1),
    CONSTRAINT chk_orders_unit_price CHECK (unit_price_snapshot > 0.00),
    CONSTRAINT chk_orders_discount_nonneg CHECK (
        discount_amount IS NULL OR discount_amount >= 0.00
    ),
    CONSTRAINT chk_orders_total_positive CHECK (total_amount > 0.00),
    CONSTRAINT chk_orders_payment_method CHECK (CHAR_LENGTH(TRIM(payment_method)) > 0),
    CONSTRAINT chk_orders_device_type CHECK (CHAR_LENGTH(TRIM(device_type)) > 0),
    CONSTRAINT chk_orders_session_duration CHECK (
        session_duration_minutes IS NULL OR session_duration_minutes >= 0.00
    ),
    CONSTRAINT chk_orders_pages_viewed CHECK (pages_viewed >= 1),
    CONSTRAINT chk_orders_delivery_days CHECK (delivery_time_days >= 1),
    CONSTRAINT chk_orders_rating CHECK (
        customer_rating IS NULL OR customer_rating BETWEEN 1 AND 5
    ),
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id)
        REFERENCES customers (customer_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_orders_product FOREIGN KEY (product_id)
        REFERENCES products (product_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;


DELIMITER $$

CREATE TRIGGER trg_orders_before_insert
BEFORE INSERT ON orders
FOR EACH ROW
BEGIN
    DECLARE v_gross_subtotal DECIMAL(12, 2);
    DECLARE v_discount       DECIMAL(10, 2);
    DECLARE v_stock_qty      INT;

    SELECT stock_qty INTO v_stock_qty
    FROM products
    WHERE product_id = NEW.product_id;

    IF v_stock_qty IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Error: Referenced product does not exist.';
    END IF;

    IF NEW.quantity > v_stock_qty THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Error: Ordered quantity exceeds available product stock.';
    END IF;

    SET v_gross_subtotal = NEW.unit_price_snapshot * NEW.quantity;
    SET v_discount = COALESCE(NEW.discount_amount, 0.00);

    IF v_discount > v_gross_subtotal THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Error: Discount_Amount cannot exceed Unit_Price * Quantity.';
    END IF;

    SET NEW.total_amount = v_gross_subtotal - v_discount;

    IF NEW.total_amount <= 0.00 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Error: Total_Amount must be strictly greater than zero.';
    END IF;
END$$

CREATE TRIGGER trg_orders_before_update
BEFORE UPDATE ON orders
FOR EACH ROW
BEGIN
    DECLARE v_gross_subtotal DECIMAL(12, 2);
    DECLARE v_discount       DECIMAL(10, 2);

    SET v_gross_subtotal = NEW.unit_price_snapshot * NEW.quantity;
    SET v_discount = COALESCE(NEW.discount_amount, 0.00);

    IF v_discount > v_gross_subtotal THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Error: Discount_Amount cannot exceed Unit_Price * Quantity.';
    END IF;

    SET NEW.total_amount = v_gross_subtotal - v_discount;

    IF NEW.total_amount <= 0.00 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Error: Total_Amount must be strictly greater than zero.';
    END IF;
END$$

CREATE TRIGGER trg_orders_after_insert
AFTER INSERT ON orders
FOR EACH ROW
BEGIN
    DECLARE v_order_count INT;

    UPDATE products
    SET stock_qty = stock_qty - NEW.quantity
    WHERE product_id = NEW.product_id;

    SELECT COUNT(DISTINCT order_id) INTO v_order_count
    FROM orders
    WHERE customer_id = NEW.customer_id;

    IF v_order_count > 1 THEN
        UPDATE customers
        SET is_returning_customer = TRUE
        WHERE customer_id = NEW.customer_id;
    END IF;
END$$

DELIMITER ;


