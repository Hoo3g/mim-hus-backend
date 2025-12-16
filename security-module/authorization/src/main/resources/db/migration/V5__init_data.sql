

-- Ensure pgcrypto is enabled for UUID generation
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Insert Roles
INSERT INTO data.roles (id, code, name, meta) VALUES
(gen_random_uuid(), 'ADMIN',   'Administrator', '{"description": "Full system access"}'),
(gen_random_uuid(), 'MANAGER', 'Manager',       '{"description": "Manage users and products"}'),
(gen_random_uuid(), 'USER',    'User',          '{"description": "Regular user access"}'),
(gen_random_uuid(), 'GUEST',   'Guest',         '{"description": "Read-only access"}');


INSERT INTO data.resources (id, code, name, meta) VALUES
(gen_random_uuid(), 'USER_API',    'User Resource',    '{"description": "Manage user-related endpoints"}'),
(gen_random_uuid(), 'PRODUCT_API', 'Product Resource', '{"description": "Manage product-related endpoints"}'),
(gen_random_uuid(), 'ORDER_API',   'Order Resource',   '{"description": "Manage order-related endpoints"}'),
(gen_random_uuid(), 'ALL',         'All Resources',    '{"description": "Wildcard resource for system-wide permissions"}');


-- Insert Actions
INSERT INTO data.actions (id, code, name) VALUES
(gen_random_uuid(), 'READ',    'GET'),
(gen_random_uuid(), 'CREATE',  'POST'),
(gen_random_uuid(), 'UPDATE',  'PUT'),
(gen_random_uuid(), 'DELETE',  'DELETE'),
(gen_random_uuid(), 'ALL',     '*');


-- Insert Permissions (ROLE ↔ RESOURCE ↔ ACTION)

-- Admin = full access
INSERT INTO data.permissions (id, role_id, resource_id, action_id)
SELECT gen_random_uuid(), r.id, res.id, act.id
FROM data.roles r, data.resources res, data.actions act
WHERE r.code = 'ADMIN';

-- Manager = CRUD trên User, Product, Order
INSERT INTO data.permissions (id, role_id, resource_id, action_id)
SELECT gen_random_uuid(), r.id, res.id, act.id
FROM data.roles r, data.resources res, data.actions act
WHERE r.code = 'MANAGER'
  AND res.code IN ('USER_API', 'PRODUCT_API', 'ORDER_API')
  AND act.code IN ('READ', 'CREATE', 'UPDATE', 'DELETE');

-- User = chỉ READ
INSERT INTO data.permissions (id, role_id, resource_id, action_id)
SELECT gen_random_uuid(), r.id, res.id, act.id
FROM data.roles r, data.resources res, data.actions act
WHERE r.code = 'USER'
  AND act.code = 'READ';

-- Guest = chỉ READ product
INSERT INTO data.permissions (id, role_id, resource_id, action_id)
SELECT gen_random_uuid(), r.id, res.id, act.id
FROM data.roles r, data.resources res, data.actions act
WHERE r.code = 'GUEST'
  AND res.code = 'PRODUCT_API'
  AND act.code = 'READ';
