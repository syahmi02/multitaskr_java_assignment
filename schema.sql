-- Multitaskr database schema.
--
-- Reconstructed from the queries in formHandling/*.java, since the project
-- shipped without any DDL. Kept outside the web root deliberately so the
-- container never serves it.
--
-- Run with:  mysql -u root -p < schema.sql

CREATE DATABASE IF NOT EXISTS login_info
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE login_info;

CREATE TABLE IF NOT EXISTS users (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(64)  NOT NULL,
    email    VARCHAR(190) NOT NULL,
    -- PBKDF2 hash produced by formHandling.Passwords, stored as
    -- pbkdf2$<iterations>$<salt-base64>$<hash-base64>. The plain text is
    -- never written to this column.
    password VARCHAR(255) NOT NULL,
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT uq_users_username UNIQUE (username)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS comments (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    -- Nullable so comments predating these columns stay readable
    full_name    VARCHAR(120) NULL,
    email        VARCHAR(190) NULL,
    comment_text TEXT NOT NULL,
    created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- If you already had a comments table from before full_name and email existed:
--
-- ALTER TABLE comments
--     ADD COLUMN full_name VARCHAR(120) NULL AFTER id,
--     ADD COLUMN email     VARCHAR(190) NULL AFTER full_name;

-- If you already had a users table from before uq_users_username existed,
-- CREATE TABLE IF NOT EXISTS above is a no-op and will not add it:
--
-- ALTER TABLE users ADD CONSTRAINT uq_users_username UNIQUE (username);

-- Backs todo.jsp. Used to live only in the browser's localStorage, which
-- meant it was not really tied to an account: it never followed a user
-- between devices, and two accounts sharing a browser saw and overwrote
-- the same list.
CREATE TABLE IF NOT EXISTS tasks (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    user_id    INT NOT NULL,
    task_text  VARCHAR(500) NOT NULL,
    done       BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tasks_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Backs planner.jsp, one row per plan item. day_of_week is 1 = Monday
-- through 7 = Sunday, matching the order the DAYS array is rendered in.
CREATE TABLE IF NOT EXISTS plans (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL,
    day_of_week TINYINT NOT NULL,
    plan_text   VARCHAR(500) NOT NULL,
    done        BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_plans_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_plans_day CHECK (day_of_week BETWEEN 1 AND 7)
) ENGINE=InnoDB;
