-- Made-up sample data. No accounts are included: the app asks you to create the first admin.
INSERT INTO products (name, category, price, stock, reorder_level) VALUES
('Notebook, A5', 'Stationery', 65.00, 40, 10),
('Gel pen set', 'Stationery', 120.00, 25, 8),
('Desk lamp', 'Office', 750.00, 4, 5),
('USB flash drive 32GB', 'Electronics', 320.00, 18, 6),
('Wireless mouse', 'Electronics', 450.00, 12, 5);

INSERT INTO services (name, price) VALUES
('Business consultation', 800.00),
('Device setup', 350.00),
('Document printing and binding', 150.00);

INSERT INTO employees (full_name, position, daily_rate, hired_on) VALUES
('Ramon Villar', 'Sales associate', 610.00, '2024-02-12'),
('Carla Mendoza', 'Inventory clerk', 645.00, '2023-08-01'),
('Jun Ocampo', 'Technician', 700.00, '2025-01-20');
