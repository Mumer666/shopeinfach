CREATE TABLE carts(
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    guest_token VARCHAR(128),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP,

    CONSTRAINT fk_cart_user
                  FOREIGN KEY (user_id)
                  REFERENCES users(id)
                  ON DELETE CASCADE ,

    CONSTRAINT chk_cart_owner
                  CHECK (
                      (user_id IS NOT NULL AND guest_token IS NULL )
                      OR
                      (user_id IS NULL  AND guest_token IS NOT NULL )
                      )
);

-- One registered customer can have one cart.
CREATE UNIQUE INDEX uk_cart_user
    ON carts(user_id)
    WHERE user_id IS NOT NULL;


-- Each guest token identifies one cart.
CREATE UNIQUE INDEX uk_cart_guest_token
    ON carts(guest_token)
    WHERE guest_token IS NOT NULL;

CREATE TABLE cart_items(
    id BIGSERIAL PRIMARY KEY,
    cart_id BIGINT NOT NULL,
    variant_id BIGINT NOT NULL,
    quantity INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_cart_item_cart
                       FOREIGN KEY (cart_id)
                       REFERENCES carts(id)
                       ON DELETE CASCADE,

    CONSTRAINT fk_cart_item_variant
        FOREIGN KEY (variant_id)
            REFERENCES product_variants(id),
    CONSTRAINT chk_cart_item_quantity
        CHECK (quantity > 0),

    CONSTRAINT uk_cart_variant
        UNIQUE (cart_id, variant_id)
);

-- Indexes for common cart queries.
CREATE INDEX idx_cart_items_cart_id
    ON cart_items(cart_id);

CREATE INDEX idx_cart_items_variant_id
    ON cart_items(variant_id);