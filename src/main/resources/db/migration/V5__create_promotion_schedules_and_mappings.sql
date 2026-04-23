CREATE TABLE promotion_schedules (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    promotion_rule_id   UUID NOT NULL UNIQUE REFERENCES promotion_rules(id) ON DELETE CASCADE,
    start_date          DATE NOT NULL,
    end_date            DATE NOT NULL,
    active_days         VARCHAR(100) NOT NULL DEFAULT 'MON,TUE,WED,THU,FRI,SAT,SUN', 
    start_time          TIME NOT NULL DEFAULT '00:00:00',
    end_time            TIME NOT NULL DEFAULT '23:59:59',
    timezone            VARCHAR(50) NOT NULL DEFAULT 'Asia/Jakarta',
    
    CONSTRAINT chk_date_range CHECK (end_date >= start_date),
    CONSTRAINT chk_time_range CHECK (end_time > start_time OR (start_time = '00:00:00' AND end_time = '23:59:59'))
);

CREATE INDEX idx_promo_schedules_rule_id ON promotion_schedules(promotion_rule_id);
CREATE INDEX idx_promo_schedules_dates ON promotion_schedules(start_date, end_date);

CREATE TABLE promotion_outlet_mappings (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    promotion_rule_id   UUID NOT NULL REFERENCES promotion_rules(id) ON DELETE CASCADE,
    outlet_id           UUID NOT NULL REFERENCES outlets(id) ON DELETE CASCADE,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    
    CONSTRAINT uq_promo_outlet UNIQUE (promotion_rule_id, outlet_id)
);

CREATE INDEX idx_promo_outlet_rule_id ON promotion_outlet_mappings(promotion_rule_id);
CREATE INDEX idx_promo_outlet_outlet_id ON promotion_outlet_mappings(outlet_id);
