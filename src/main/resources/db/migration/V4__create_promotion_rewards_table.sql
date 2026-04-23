CREATE TABLE promotion_rewards (
    id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    promotion_rule_id     UUID NOT NULL REFERENCES promotion_rules(id) ON DELETE CASCADE,
    reward_type           VARCHAR(50) NOT NULL,
    value                 DECIMAL(15,2) NOT NULL,
    max_discount          DECIMAL(15,2),
    target_item_sku       VARCHAR(100),
    target_item_name      VARCHAR(200),
    target_item_quantity  INTEGER DEFAULT 1,
    applied_to            VARCHAR(50) NOT NULL DEFAULT 'TRANSACTION',
    
    CONSTRAINT chk_reward_type CHECK (
        reward_type IN ('FREE_ITEM', 'PERCENTAGE_DISCOUNT', 'FIXED_DISCOUNT')
    ),
    CONSTRAINT chk_applied_to CHECK (
        applied_to IN ('TRANSACTION', 'SPECIFIC_ITEM', 'CHEAPEST_ITEM')
    ),
    CONSTRAINT chk_value_positive CHECK (value > 0),
    CONSTRAINT chk_max_discount_positive CHECK (max_discount IS NULL OR max_discount > 0)
);

CREATE INDEX idx_promo_rewards_rule_id ON promotion_rewards(promotion_rule_id);
