-- Safely truncate remaining tables
TRUNCATE TABLE
    payments,
    order_items,
    orders,
    cart_items,
    cart,
    addresses,
    coupons,
    users
RESTART IDENTITY CASCADE;

-- Seed Demo User (password is 'password')
INSERT INTO users (id, name, email, password, phone, avatar, role) VALUES
('u1', 'Aarav Sharma', 'demo@zestigo.com', '$2a$10$Lk9nT.bz6Zb1zqoSm9ELZevOR630V9Wt2m6RIzqrBn1h6Cqd60k76', '+91 98765 43210', NULL, 'ROLE_USER');

-- Seed Coupons
INSERT INTO coupons (code, description, type, value, min_order, active) VALUES
('FLAT100', 'Flat ₹100 off your order', 'flat', 100.00, 299.00, TRUE),
('FREEDEL', 'Free delivery on orders above ₹199', 'flat', 40.00, 199.00, TRUE),
('HALF50', '50% off up to ₹120', 'percent', 50.00, 199.00, TRUE),
('BOGO', 'Buy 1 Get 1 Free on select items', 'percent', 50.00, 249.00, TRUE),
('FESTIVE25', 'Festival special: 25% off your order', 'percent', 25.00, 249.00, TRUE);

-- Seed saved addresses for the demo user
INSERT INTO addresses (id, user_id, label, line, is_default, latitude, longitude, place_id) VALUES
('a1', 'u1', 'Home', '12, 4th Block, Koramangala, Bengaluru', TRUE, 12.9352, 77.6245, 'ChIJF5-RgAkWrjsR1PMyoMEq37c'),
('a2', 'u1', 'Work', 'Prestige Tech Park, Marathahalli, Bengaluru', FALSE, 12.9591, 77.6974, 'ChIJ2-N0xAUXrjsRKBqUYmPXQkE');
