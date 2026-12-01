-- The starting rule set. Rules are data: change them with a new migration (or directly, in an emergency).
insert into fraud_rules (name, rule_type, threshold, window_minutes, match_values, weight, enabled) values
    ('large-amount',      'AMOUNT_ABOVE',     3000,  null, null,          30,  true),
    ('very-large-amount', 'AMOUNT_ABOVE',     10000, null, null,          50,  true),
    ('customer-velocity', 'VELOCITY',         5,     60,   null,          60,  true),
    ('unusual-currency',  'CURRENCY_NOT_IN',  null,  null, 'GBP,USD,EUR', 20,  true),
    ('many-items',        'ITEM_COUNT_ABOVE', 3,     null, null,          10,  true),
    ('blocked-card',      'CARD_TOKEN_IN',    null,  null, 'tok_fraud',   100, true);
