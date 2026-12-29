-- ============================================
-- ORDERS
-- ============================================

CREATE TABLE orders (

                        id BIGSERIAL PRIMARY KEY,

                        order_number VARCHAR(50) NOT NULL UNIQUE,

                        user_id BIGINT,

                        guest_token VARCHAR(255),

                        customer_email VARCHAR(255) NOT NULL,

                        status VARCHAR(30) NOT NULL
                            DEFAULT 'PENDING_PAYMENT',

                        subtotal NUMERIC(12, 2) NOT NULL,

                        shipping_amount NUMERIC(12, 2) NOT NULL
                            DEFAULT 0.00,

                        discount_amount NUMERIC(12, 2) NOT NULL
                            DEFAULT 0.00,

                        total_amount NUMERIC(12, 2) NOT NULL,

                        currency VARCHAR(3) NOT NULL
                            DEFAULT 'EUR',

                        created_at TIMESTAMP NOT NULL
                            DEFAULT CURRENT_TIMESTAMP,

                        updated_at TIMESTAMP NOT NULL
                            DEFAULT CURRENT_TIMESTAMP,

                        CONSTRAINT fk_orders_user
                            FOREIGN KEY (user_id)
                                REFERENCES users(id),

                        CONSTRAINT chk_orders_customer
                            CHECK (
                                user_id IS NOT NULL
                                    OR guest_token IS NOT NULL
                                ),

                        CONSTRAINT chk_orders_subtotal
                            CHECK (subtotal >= 0),

                        CONSTRAINT chk_orders_shipping_amount
                            CHECK (shipping_amount >= 0),

                        CONSTRAINT chk_orders_discount_amount
                            CHECK (discount_amount >= 0),

                        CONSTRAINT chk_orders_total_amount
                            CHECK (total_amount >= 0),

                        CONSTRAINT chk_orders_status
                            CHECK (status IN (
                                              'PENDING_PAYMENT',
                                              'CONFIRMED',
                                              'PROCESSING',
                                              'SHIPPED',
                                              'DELIVERED',
                                              'CANCELLED'
                                ))

);

CREATE INDEX idx_orders_user_id
    ON orders(user_id);

CREATE INDEX idx_orders_guest_token
    ON orders(guest_token);

CREATE INDEX idx_orders_status
    ON orders(status);

CREATE INDEX idx_orders_created_at
    ON orders(created_at);


-- ============================================
-- ORDER ITEMS
-- ============================================

CREATE TABLE order_items (

                             id BIGSERIAL PRIMARY KEY,

                             order_id BIGINT NOT NULL,

                             variant_id BIGINT NOT NULL,

                             product_name VARCHAR(255) NOT NULL,

                             variant_name VARCHAR(255),

                             image_url VARCHAR(1000),

                             quantity INTEGER NOT NULL,

                             unit_price NUMERIC(12, 2) NOT NULL,

                             subtotal NUMERIC(12, 2) NOT NULL,

                             created_at TIMESTAMP NOT NULL
                                 DEFAULT CURRENT_TIMESTAMP,

                             CONSTRAINT fk_order_items_order
                                 FOREIGN KEY (order_id)
                                     REFERENCES orders(id),

                             CONSTRAINT fk_order_items_variant
                                 FOREIGN KEY (variant_id)
                                     REFERENCES product_variants(id),

                             CONSTRAINT chk_order_items_quantity
                                 CHECK (quantity > 0),

                             CONSTRAINT chk_order_items_unit_price
                                 CHECK (unit_price >= 0),

                             CONSTRAINT chk_order_items_subtotal
                                 CHECK (
                                     subtotal = unit_price * quantity
                                     )

);

CREATE INDEX idx_order_items_order_id
    ON order_items(order_id);

CREATE INDEX idx_order_items_variant_id
    ON order_items(variant_id);


-- ============================================
-- ORDER ADDRESSES
-- ============================================

CREATE TABLE order_addresses (

                                 id BIGSERIAL PRIMARY KEY,

                                 order_id BIGINT NOT NULL,

                                 address_type VARCHAR(20) NOT NULL,

                                 first_name VARCHAR(100) NOT NULL,

                                 last_name VARCHAR(100) NOT NULL,

                                 phone VARCHAR(30),

                                 street VARCHAR(255) NOT NULL,

                                 house_number VARCHAR(30) NOT NULL,

                                 address_line_2 VARCHAR(255),

                                 city VARCHAR(100) NOT NULL,

                                 postal_code VARCHAR(20) NOT NULL,

                                 country_code VARCHAR(2) NOT NULL,

                                 created_at TIMESTAMP NOT NULL
                                     DEFAULT CURRENT_TIMESTAMP,

                                 CONSTRAINT fk_order_addresses_order
                                     FOREIGN KEY (order_id)
                                         REFERENCES orders(id),

                                 CONSTRAINT chk_order_addresses_type
                                     CHECK (
                                         address_type IN (
                                                          'SHIPPING',
                                                          'BILLING'
                                             )
                                         ),

                                 CONSTRAINT uk_order_address_type
                                     UNIQUE (order_id, address_type)

);

CREATE INDEX idx_order_addresses_order_id
    ON order_addresses(order_id);