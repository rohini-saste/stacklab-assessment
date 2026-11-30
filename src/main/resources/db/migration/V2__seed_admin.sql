-- ============================================================
-- V2__seed_admin.sql
-- Seeds one default admin user (password: Admin@123)
-- BCrypt hash of "Admin@123" with strength 12
-- ============================================================

INSERT INTO users (email, password, full_name, role, is_active)
VALUES (
    'admin@stacklab.com',
    '$2a$12$mVkXmTODR5K6vDmFxHiRyuLkGm1r3OtNEO4cP7K5TZqCjVVkLWFkC',
    'System Administrator',
    'ADMIN',
    TRUE
)
ON CONFLICT (email) DO NOTHING;
