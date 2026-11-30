-- ============================================================
-- V1__init_schema.sql
-- Initial schema: users, projects, tasks, notifications, activity_logs
-- ============================================================

-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ===================== USERS =====================
CREATE TABLE users (
    id          BIGSERIAL PRIMARY KEY,
    uuid        UUID        NOT NULL DEFAULT gen_random_uuid() UNIQUE,
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    full_name   VARCHAR(255) NOT NULL,
    role        VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN','MANAGER','EMPLOYEE')),
    is_active   BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_email   ON users(email);
CREATE INDEX idx_users_role    ON users(role);
CREATE INDEX idx_users_active  ON users(is_active);

-- ===================== PROJECTS =====================
CREATE TABLE projects (
    id          BIGSERIAL PRIMARY KEY,
    uuid        UUID        NOT NULL DEFAULT gen_random_uuid() UNIQUE,
    name        VARCHAR(255) NOT NULL,
    description TEXT,
    status      VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE'
                             CHECK (status IN ('ACTIVE','ARCHIVED')),
    manager_id  BIGINT       REFERENCES users(id) ON DELETE SET NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_projects_status     ON projects(status);
CREATE INDEX idx_projects_manager_id ON projects(manager_id);

-- ===================== TASKS =====================
CREATE TABLE tasks (
    id              BIGSERIAL PRIMARY KEY,
    uuid            UUID        NOT NULL DEFAULT gen_random_uuid() UNIQUE,
    title           VARCHAR(255) NOT NULL,
    description     TEXT,
    status          VARCHAR(20)  NOT NULL DEFAULT 'TO_DO'
                                 CHECK (status IN ('TO_DO','IN_PROGRESS','REVIEW','COMPLETED')),
    priority        VARCHAR(10)  NOT NULL DEFAULT 'MEDIUM'
                                 CHECK (priority IN ('LOW','MEDIUM','HIGH','CRITICAL')),
    project_id      BIGINT       NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    assignee_id     BIGINT       REFERENCES users(id) ON DELETE SET NULL,
    deadline        DATE,
    completed_at    TIMESTAMPTZ,
    is_overdue      BOOLEAN      NOT NULL DEFAULT FALSE,
    version         BIGINT       NOT NULL DEFAULT 0,  -- optimistic locking
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_tasks_project_id   ON tasks(project_id);
CREATE INDEX idx_tasks_assignee_id  ON tasks(assignee_id);
CREATE INDEX idx_tasks_status       ON tasks(status);
CREATE INDEX idx_tasks_priority     ON tasks(priority);
CREATE INDEX idx_tasks_deadline     ON tasks(deadline);
CREATE INDEX idx_tasks_is_overdue   ON tasks(is_overdue);
-- Composite index for common filter patterns
CREATE INDEX idx_tasks_assignee_status ON tasks(assignee_id, status);
CREATE INDEX idx_tasks_project_status  ON tasks(project_id, status);

-- ===================== NOTIFICATIONS =====================
CREATE TABLE notifications (
    id          BIGSERIAL PRIMARY KEY,
    uuid        UUID        NOT NULL DEFAULT gen_random_uuid() UNIQUE,
    user_id     BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    task_id     BIGINT       REFERENCES tasks(id) ON DELETE SET NULL,
    type        VARCHAR(50)  NOT NULL,
    message     TEXT         NOT NULL,
    is_read     BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notifications_user_id  ON notifications(user_id);
CREATE INDEX idx_notifications_is_read  ON notifications(user_id, is_read);
CREATE INDEX idx_notifications_task_id  ON notifications(task_id);

-- ===================== ACTIVITY LOGS =====================
CREATE TABLE activity_logs (
    id              BIGSERIAL PRIMARY KEY,
    uuid            UUID        NOT NULL DEFAULT gen_random_uuid() UNIQUE,
    entity_type     VARCHAR(50)  NOT NULL,  -- 'TASK', 'PROJECT', 'USER'
    entity_id       BIGINT       NOT NULL,
    action          VARCHAR(100) NOT NULL,  -- 'CREATED', 'ASSIGNED', 'STATUS_CHANGED', etc.
    performed_by_id BIGINT       REFERENCES users(id) ON DELETE SET NULL,
    old_value       TEXT,
    new_value       TEXT,
    description     TEXT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_activity_entity     ON activity_logs(entity_type, entity_id);
CREATE INDEX idx_activity_performer  ON activity_logs(performed_by_id);
CREATE INDEX idx_activity_created_at ON activity_logs(created_at DESC);
