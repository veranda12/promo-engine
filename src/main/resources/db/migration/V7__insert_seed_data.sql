-- Insert default Outlet
INSERT INTO outlets (id, code, name, address, city, timezone, is_active)
VALUES ('550e8400-e29b-41d4-a716-446655440001', 'OUTLET-001', 'Outlet Pusat Jakarta', 'Jl. Sudirman 1', 'Jakarta', 'Asia/Jakarta', true)
ON CONFLICT DO NOTHING;

-- Buy X Get Y: Beli 2 Ayam Goreng Gratis 1 Teh Manis
INSERT INTO promotion_rules (id, name, description, promotion_type, status, priority, stackable, max_usage_per_transaction, created_by)
VALUES (
    'a1b2c3d4-0001-0001-0001-000000000001',
    'Beli 2 Ayam Gratis 1 Teh',
    'Beli 2 porsi Ayam Goreng, gratis 1 Teh Manis',
    'BUY_X_GET_Y',
    'ACTIVE',
    10,
    true,
    1,
    '00000000-0000-0000-0000-000000000001'
) ON CONFLICT DO NOTHING;

INSERT INTO promotion_conditions (promotion_rule_id, condition_type, operator, field, value, sort_order)
VALUES
    ('a1b2c3d4-0001-0001-0001-000000000001', 'ITEM_SKU', 'IN', 'item_sku', '["AYAM-GRG-001"]', 1),
    ('a1b2c3d4-0001-0001-0001-000000000001', 'ITEM_QUANTITY', 'GREATER_THAN_EQUALS', 'item_quantity', '2', 2);

INSERT INTO promotion_rewards (promotion_rule_id, reward_type, value, target_item_sku, target_item_name, target_item_quantity, applied_to)
VALUES (
    'a1b2c3d4-0001-0001-0001-000000000001',
    'FREE_ITEM',
    1,
    'TEH-MNS-001',
    'Teh Manis',
    1,
    'SPECIFIC_ITEM'
);

INSERT INTO promotion_schedules (promotion_rule_id, start_date, end_date, active_days, start_time, end_time, timezone)
VALUES (
    'a1b2c3d4-0001-0001-0001-000000000001',
    '2026-04-01',
    '2026-06-30',
    'MON,TUE,WED,THU,FRI',
    '10:00:00',
    '14:00:00',
    'Asia/Jakarta'
);

INSERT INTO promotion_outlet_mappings (promotion_rule_id, outlet_id)
VALUES ('a1b2c3d4-0001-0001-0001-000000000001', '550e8400-e29b-41d4-a716-446655440001');

-- Percentage Discount: Diskon 20% Semua Menu
INSERT INTO promotion_rules (id, name, description, promotion_type, status, priority, stackable, all_outlets, created_by)
VALUES (
    'a1b2c3d4-0002-0002-0002-000000000002',
    'Diskon 20% Semua Menu',
    'Diskon 20% untuk semua item, maksimal diskon Rp 50.000',
    'PERCENTAGE_DISCOUNT',
    'ACTIVE',
    20,
    false,
    true,
    '00000000-0000-0000-0000-000000000001'
) ON CONFLICT DO NOTHING;

INSERT INTO promotion_rewards (promotion_rule_id, reward_type, value, max_discount, applied_to)
VALUES (
    'a1b2c3d4-0002-0002-0002-000000000002',
    'PERCENTAGE_DISCOUNT',
    20.00,
    50000.00,
    'TRANSACTION'
);

INSERT INTO promotion_schedules (promotion_rule_id, start_date, end_date, timezone)
VALUES (
    'a1b2c3d4-0002-0002-0002-000000000002',
    '2026-04-01',
    '2026-12-31',
    'Asia/Jakarta'
);

-- Minimum Purchase: Belanja 100rb Diskon 10rb
INSERT INTO promotion_rules (id, name, description, promotion_type, status, priority, stackable, all_outlets, created_by)
VALUES (
    'a1b2c3d4-0003-0003-0003-000000000003',
    'Belanja 100rb Diskon 10rb',
    'Belanja minimal Rp 100.000, dapat diskon Rp 10.000',
    'MINIMUM_PURCHASE',
    'ACTIVE',
    30,
    true,
    true,
    '00000000-0000-0000-0000-000000000001'
) ON CONFLICT DO NOTHING;

INSERT INTO promotion_conditions (promotion_rule_id, condition_type, operator, field, value, sort_order)
VALUES (
    'a1b2c3d4-0003-0003-0003-000000000003',
    'MINIMUM_AMOUNT',
    'GREATER_THAN_EQUALS',
    'total_amount',
    '100000',
    1
);

INSERT INTO promotion_rewards (promotion_rule_id, reward_type, value, applied_to)
VALUES (
    'a1b2c3d4-0003-0003-0003-000000000003',
    'FIXED_DISCOUNT',
    10000.00,
    'TRANSACTION'
);

INSERT INTO promotion_schedules (promotion_rule_id, start_date, end_date, timezone)
VALUES (
    'a1b2c3d4-0003-0003-0003-000000000003',
    '2026-04-01',
    '2026-12-31',
    'Asia/Jakarta'
);
