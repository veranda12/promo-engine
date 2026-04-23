CREATE TABLE api_clients (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    client_name     VARCHAR(200) NOT NULL,
    api_key         VARCHAR(64) NOT NULL UNIQUE,
    api_secret_hash VARCHAR(256) NOT NULL,
    outlet_id       UUID REFERENCES outlets(id),
    permissions     VARCHAR(200) NOT NULL DEFAULT 'EVALUATE',
    is_active       BOOLEAN NOT NULL DEFAULT true,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    last_used_at    TIMESTAMP WITH TIME ZONE
);

CREATE UNIQUE INDEX idx_api_clients_key ON api_clients(api_key);
CREATE INDEX idx_api_clients_active ON api_clients(is_active);

CREATE TABLE evaluation_audit_logs (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    request_id          VARCHAR(100) NOT NULL,
    outlet_id           UUID NOT NULL,
    api_client_id       UUID,
    request_payload     JSONB NOT NULL,
    response_payload    JSONB NOT NULL,
    rules_evaluated     INTEGER NOT NULL DEFAULT 0,
    rules_applied       INTEGER NOT NULL DEFAULT 0,
    total_discount      DECIMAL(15,2) NOT NULL DEFAULT 0,
    duration_ms         BIGINT NOT NULL DEFAULT 0,
    status              VARCHAR(30) NOT NULL DEFAULT 'SUCCESS',
    error_message       TEXT,
    evaluated_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    
    CONSTRAINT chk_audit_status CHECK (status IN ('SUCCESS', 'ERROR', 'TIMEOUT', 'PARTIAL'))
);

CREATE INDEX idx_audit_outlet_date ON evaluation_audit_logs(outlet_id, evaluated_at);
CREATE INDEX idx_audit_request_id ON evaluation_audit_logs(request_id);
CREATE INDEX idx_audit_evaluated_at ON evaluation_audit_logs(evaluated_at);

CREATE TABLE rule_change_logs (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    promotion_rule_id   UUID NOT NULL REFERENCES promotion_rules(id),
    change_type         VARCHAR(30) NOT NULL,
    field_changed       VARCHAR(100),
    old_value           JSONB,
    new_value           JSONB,
    changed_by          UUID NOT NULL,
    reason              TEXT,
    changed_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    
    CONSTRAINT chk_change_type CHECK (
        change_type IN ('CREATED', 'UPDATED', 'STATUS_CHANGED', 'APPROVED', 'REJECTED', 'DELETED')
    )
);

CREATE INDEX idx_change_log_rule_id ON rule_change_logs(promotion_rule_id);
CREATE INDEX idx_change_log_changed_at ON rule_change_logs(changed_at);
CREATE INDEX idx_change_log_changed_by ON rule_change_logs(changed_by);

-- Triggers for updated_at
CREATE OR REPLACE FUNCTION update_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_outlets_updated_at
    BEFORE UPDATE ON outlets
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at();

CREATE TRIGGER trg_promo_rules_updated_at
    BEFORE UPDATE ON promotion_rules
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at();
