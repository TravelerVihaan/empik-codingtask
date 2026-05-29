CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS coupons
(
    id           UUID         NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    version      INTEGER      NOT NULL DEFAULT 0,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    code         VARCHAR(255) NOT NULL,
    country_code CHAR(2)      NOT NULL,
    usages       INTEGER      NOT NULL DEFAULT 0,
    max_usages   INTEGER      NOT NULL,
    CONSTRAINT chk_coupon_usages     CHECK (usages >= 0),
    CONSTRAINT chk_coupon_max_usages CHECK (max_usages >= 1)
);

CREATE UNIQUE INDEX idx_coupon_code ON coupons (code);

CREATE TABLE IF NOT EXISTS coupon_redemptions
(
    coupon_id UUID         NOT NULL,
    user_id   VARCHAR(255) NOT NULL,
    CONSTRAINT pk_coupon_redemptions PRIMARY KEY (coupon_id, user_id),
    CONSTRAINT fk_redemption_coupon FOREIGN KEY (coupon_id)
    REFERENCES coupons (id)
    ON DELETE CASCADE
    );

CREATE INDEX idx_redemption_user ON coupon_redemptions (user_id);
CREATE INDEX idx_coupon           ON coupon_redemptions (coupon_id);

