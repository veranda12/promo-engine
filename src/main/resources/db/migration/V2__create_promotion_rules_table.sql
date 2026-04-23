CREATE TABLE promotion_rules (
    id                       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name                     VARCHAR(200) NOT NULL,
    description              TEXT,
    promotion_type           VARCHAR(50) NOT NULL,
    status                   VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    priority                 INTEGER NOT NULL DEFAULT 100,
    stackable                BOOLEAN NOT NULL DEFAULT false,
    stack_group              VARCHAR(100),
    all_outlets              BOOLEAN NOT NULL DEFAULT false,
    max_usage_per_transaction INTEGER NOT NULL DEFAULT 1,
    created_by               UUID NOT NULL,
    approved_by              UUID,
    version                  INTEGER NOT NULL DEFAULT 1,
    created_at               TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at               TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    
    CONSTRAINT chk_promotion_type CHECK (
        promotion_type IN ('BUY_X_GET_Y', 'PERCENTAGE_DISCOUNT', 'MINIMUM_PURCHASE')
    ),
    CONSTRAINT chk_status CHECK (
        status IN ('DRAFT', 'PENDING_APPROVAL', 'ACTIVE', 'SUSPENDED', 'EXPIRED', 'ARCHIVED')
    ),
    CONSTRAINT chk_priority CHECK (priority >= 1 AND priority <= 1000)
);

CREATE INDEX idx_promo_rules_status ON promotion_rules(status);
CREATE INDEX idx_promo_rules_type ON promotion_rules(promotion_type);
CREATE INDEX idx_promo_rules_priority ON promotion_rules(priority);
CREATE INDEX idx_promo_rules_status_priority ON promotion_rules(status, priority);
