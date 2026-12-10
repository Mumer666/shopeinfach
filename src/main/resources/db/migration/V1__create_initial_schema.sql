
-- ============================================
-- 1. IDENTITY MODULE
-- ============================================

CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       first_name VARCHAR(100) NOT NULL,
                       last_name VARCHAR(100) NOT NULL,
                       email VARCHAR(150) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       enabled BOOLEAN NOT NULL DEFAULT TRUE,
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE roles (
                       id BIGSERIAL PRIMARY KEY,
                       name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE user_roles (
                            user_id BIGINT NOT NULL,
                            role_id BIGINT NOT NULL,

                            PRIMARY KEY (user_id, role_id),

                            CONSTRAINT fk_user_roles_user
                                FOREIGN KEY (user_id) REFERENCES users(id),

                            CONSTRAINT fk_user_roles_role
                                FOREIGN KEY (role_id) REFERENCES roles(id)
);

-- Initial application roles
INSERT INTO roles (name) VALUES
                             ('ROLE_CUSTOMER'),
                             ('ROLE_ADMIN');


-- ============================================
-- 2. CATALOG MODULE
-- ============================================

CREATE TABLE categories (
                            id BIGSERIAL PRIMARY KEY,
                            name VARCHAR(100) NOT NULL,
                            description TEXT,
                            parent_id BIGINT,
                            active BOOLEAN NOT NULL DEFAULT TRUE,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                            CONSTRAINT fk_category_parent
                                FOREIGN KEY (parent_id) REFERENCES categories(id),

                            CONSTRAINT uq_category_name_parent
                                UNIQUE (name, parent_id)
);

CREATE TABLE brands (
                        id BIGSERIAL PRIMARY KEY,
                        name VARCHAR(100) NOT NULL UNIQUE,
                        description TEXT,
                        active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE products (
                          id BIGSERIAL PRIMARY KEY,
                          name VARCHAR(200) NOT NULL,
                          description TEXT,
                          category_id BIGINT NOT NULL,
                          brand_id BIGINT NOT NULL,
                          active BOOLEAN NOT NULL DEFAULT TRUE,
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                          CONSTRAINT fk_product_category
                              FOREIGN KEY (category_id) REFERENCES categories(id),

                          CONSTRAINT fk_product_brand
                              FOREIGN KEY (brand_id) REFERENCES brands(id)
);


-- ============================================
-- 3. PRODUCT VARIANTS
-- ============================================

CREATE TABLE product_variants (
                                  id BIGSERIAL PRIMARY KEY,
                                  product_id BIGINT NOT NULL,
                                  sku VARCHAR(100) NOT NULL UNIQUE,
                                  price NUMERIC(12, 2) NOT NULL,
                                  active BOOLEAN NOT NULL DEFAULT TRUE,
                                  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                  CONSTRAINT fk_variant_product
                                      FOREIGN KEY (product_id) REFERENCES products(id),

                                  CONSTRAINT chk_variant_price
                                      CHECK (price >= 0)
);

CREATE TABLE variant_attributes (
                                    id BIGSERIAL PRIMARY KEY,
                                    variant_id BIGINT NOT NULL,
                                    attribute_name VARCHAR(100) NOT NULL,
                                    attribute_value VARCHAR(150) NOT NULL,

                                    CONSTRAINT fk_attribute_variant
                                        FOREIGN KEY (variant_id)
                                            REFERENCES product_variants(id)
                                            ON DELETE CASCADE,

                                    CONSTRAINT uq_variant_attribute
                                        UNIQUE (variant_id, attribute_name)
);


-- ============================================
-- 4. INVENTORY MODULE
-- ============================================

CREATE TABLE inventory (
                           id BIGSERIAL PRIMARY KEY,
                           variant_id BIGINT NOT NULL UNIQUE,
                           available_quantity INTEGER NOT NULL DEFAULT 0,
                           reserved_quantity INTEGER NOT NULL DEFAULT 0,
                           low_stock_threshold INTEGER NOT NULL DEFAULT 5,
                           updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                           CONSTRAINT fk_inventory_variant
                               FOREIGN KEY (variant_id)
                                   REFERENCES product_variants(id),

                           CONSTRAINT chk_inventory_available
                               CHECK (available_quantity >= 0),

                           CONSTRAINT chk_inventory_reserved
                               CHECK (reserved_quantity >= 0),

                           CONSTRAINT chk_inventory_threshold
                               CHECK (low_stock_threshold >= 0)
);


-- ============================================
-- 5. PRODUCT IMAGES
-- ============================================

CREATE TABLE product_images (
                                id BIGSERIAL PRIMARY KEY,
                                product_id BIGINT NOT NULL,
                                variant_id BIGINT,
                                image_url VARCHAR(1000) NOT NULL,
                                is_primary BOOLEAN NOT NULL DEFAULT FALSE,
                                display_order INTEGER NOT NULL DEFAULT 0,

                                CONSTRAINT fk_image_product
                                    FOREIGN KEY (product_id)
                                        REFERENCES products(id)
                                        ON DELETE CASCADE,

                                CONSTRAINT fk_image_variant
                                    FOREIGN KEY (variant_id)
                                        REFERENCES product_variants(id)
                                        ON DELETE SET NULL,

                                CONSTRAINT chk_image_display_order
                                    CHECK (display_order >= 0)
);


-- ============================================
-- 6. DATABASE INDEXES
-- ============================================

CREATE INDEX idx_products_category
    ON products(category_id);

CREATE INDEX idx_products_brand
    ON products(brand_id);

CREATE INDEX idx_products_name
    ON products(name);

CREATE INDEX idx_variants_product
    ON product_variants(product_id);

CREATE INDEX idx_variant_attributes_name_value
    ON variant_attributes(attribute_name, attribute_value);

CREATE INDEX idx_inventory_variant
    ON inventory(variant_id);

CREATE INDEX idx_product_images_product
    ON product_images(product_id);

CREATE INDEX idx_users_email
    ON users(email);
