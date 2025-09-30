-- Insert products
INSERT INTO products (name, price, stock_quantity) VALUES
('Laptop', 1200.00, 10),
('Headphones', 150.00, 25),
('Keyboard', 75.50, 30),
('Monitor', 300.00, 12);

-- Insert orders
INSERT INTO orders (customer_id, status, total_amount) VALUES
(1, 'COMPLETED', 1425.50),
(2, 'PENDING', 300.00),
(3, 'CANCELLED', 150.00);

-- Insert order items
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(1, 1, 1, 1200.00),   -- 1x Laptop
(1, 3, 3, 75.50),     -- 3x Keyboard
(2, 4, 1, 300.00),    -- 1x Monitor
(3, 2, 1, 150.00);    -- 1x Headphones

-- Insert payments
INSERT INTO payments (order_id, amount, status) VALUES
(1, 1425.50, 1),  -- Paid
(2, 0.00, 0),     -- Not paid
(3, 0.00, 0);     -- Cancelled
