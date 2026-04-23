CREATE TABLE promotion_conditions (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    promotion_rule_id   UUID NOT NULL REFERENCES promotion_rules(id) ON DELETE CASCADE,
    condition_type      VARCHAR(50) NOT NULL,
    operator            VARCHAR(20) NOT NULL,
    field               VARCHAR(100) NOT NULL,
    value               TEXT NOT NULL,
    logical_group       VARCHAR(50) NOT NULL DEFAULT 'DEFAULT',
    sort_order          INTEGER NOT NULL DEFAULT 0,
    
    CONSTRAINT chk_condition_type CHECK (
        condition_type IN ('ITEM_QUANTITY', 'MINIMUM_AMOUNT', 'ITEM_SKU', 'ITEM_CATEGORY')
    ),
    CONSTRAINT chk_operator CHECK (
        operator IN ('EQUALS', 'NOT_EQUALS', 'GREATER_THAN', 'GREATER_THAN_EQUALS', 
                     'LESS_THAN', 'LESS_THAN_EQUALS', 'IN', 'NOT_IN', 'BETWEEN')
    )
);

CREATE INDEX idx_promo_conditions_rule_id ON promotion_conditions(promotion_rule_id);
