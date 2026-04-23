-- Insert default API Client to test integration
INSERT INTO api_clients (id, client_name, api_key, api_secret_hash, outlet_id, permissions, is_active)
VALUES (
    '88888888-0000-0000-0000-000000000001', 
    'POS Wahana Sudirman', 
    'key_abc123def456ghi789', 
    'placeholder_hash', 
    '550e8400-e29b-41d4-a716-446655440001', 
    'EVALUATE', 
    true
) ON CONFLICT DO NOTHING;
