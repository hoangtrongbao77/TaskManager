-- =====================================================================
--  TaskManager - Website Quản Lý Công Việc (JSP/Servlet)
--  CSDL: MySQL / MariaDB (XAMPP). Import bằng phpMyAdmin hoặc:
--        mysql -u root < taskmanager.sql
-- =====================================================================
DROP DATABASE IF EXISTS taskmanager;
CREATE DATABASE taskmanager CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE taskmanager;

-- Người dùng. Mật khẩu lưu dạng SHA-256(salt + password)
CREATE TABLE users (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(50)  NOT NULL UNIQUE,
    password_hash  CHAR(64)     NOT NULL,
    salt           VARCHAR(32)  NOT NULL,
    full_name      VARCHAR(100) NOT NULL,
    email          VARCHAR(100) NOT NULL UNIQUE,
    role           ENUM('USER','ADMIN') NOT NULL DEFAULT 'USER',
    balance        BIGINT       NOT NULL DEFAULT 0,      -- số dư ví (VNĐ)
    premium_until  DATETIME     NULL,                     -- NULL / quá khứ = gói Free
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- CATEGORY: danh mục công việc của từng người dùng
CREATE TABLE categories (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT          NOT NULL,
    name         VARCHAR(100) NOT NULL,
    color        VARCHAR(7)   NOT NULL DEFAULT '#4f46e5',
    description  VARCHAR(255) NULL,
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_cat_user_name (user_id, name),
    CONSTRAINT fk_cat_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- TASK: công việc, thuộc 1 category
CREATE TABLE tasks (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT          NOT NULL,
    category_id  INT          NULL,
    title        VARCHAR(200) NOT NULL,
    description  TEXT         NULL,
    priority     ENUM('LOW','MEDIUM','HIGH')        NOT NULL DEFAULT 'MEDIUM',
    status       ENUM('TODO','IN_PROGRESS','DONE')  NOT NULL DEFAULT 'TODO',
    due_date     DATE         NULL,
    completed_at DATETIME     NULL,                  -- thời điểm chuyển sang DONE
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_task_user FOREIGN KEY (user_id)     REFERENCES users(id)      ON DELETE CASCADE,
    CONSTRAINT fk_task_cat  FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- PRODUCT: gói Premium được bán (admin quản lý)
CREATE TABLE packages (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(100) NOT NULL,
    description    VARCHAR(255) NULL,
    price          BIGINT       NOT NULL,
    duration_days  INT          NOT NULL,
    active         TINYINT(1)   NOT NULL DEFAULT 1,
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Yêu cầu nạp tiền vào ví (admin duyệt)
CREATE TABLE topup_requests (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    user_id       INT          NOT NULL,
    amount        BIGINT       NOT NULL,
    note          VARCHAR(255) NULL,
    status        ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    processed_at  DATETIME     NULL,
    processed_by  INT          NULL,
    CONSTRAINT fk_topup_user  FOREIGN KEY (user_id)      REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_topup_admin FOREIGN KEY (processed_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- Đơn hàng mua gói (lưu lại giá tại thời điểm mua)
CREATE TABLE orders (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    user_id        INT          NOT NULL,
    package_id     INT          NULL,
    package_name   VARCHAR(100) NOT NULL,
    price          BIGINT       NOT NULL,
    duration_days  INT          NOT NULL,
    premium_from   DATETIME     NOT NULL,
    premium_until  DATETIME     NOT NULL,
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_order_user FOREIGN KEY (user_id)    REFERENCES users(id)    ON DELETE CASCADE,
    CONSTRAINT fk_order_pkg  FOREIGN KEY (package_id) REFERENCES packages(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- Lịch sử biến động số dư ví
CREATE TABLE wallet_transactions (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    user_id        INT          NOT NULL,
    amount         BIGINT       NOT NULL,          -- dương: nạp, âm: trừ
    type           ENUM('TOPUP','PURCHASE') NOT NULL,
    ref_id         INT          NULL,              -- id topup_requests hoặc orders
    balance_after  BIGINT       NOT NULL,
    description    VARCHAR(255) NULL,
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_wt_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ===================== DỮ LIỆU MẪU =====================
-- admin / admin123   |   demo / 123456
INSERT INTO users (username, password_hash, salt, full_name, email, role, balance) VALUES
('admin', SHA2(CONCAT('a1b2c3d4e5f60718', 'admin123'), 256), 'a1b2c3d4e5f60718', 'Quản trị viên', 'admin@taskmanager.local', 'ADMIN', 0),
('demo',  SHA2(CONCAT('9f8e7d6c5b4a3921', '123456'),   256), '9f8e7d6c5b4a3921', 'Người dùng Demo', 'demo@taskmanager.local', 'USER', 100000);

INSERT INTO packages (name, description, price, duration_days) VALUES
('Premium 1 tháng', 'Không giới hạn danh mục & công việc, thống kê, xuất CSV', 49000, 30),
('Premium 6 tháng', 'Tiết kiệm 15% so với gói tháng', 249000, 180),
('Premium 1 năm',   'Tiết kiệm 24% - lựa chọn tốt nhất', 449000, 365);

INSERT INTO categories (user_id, name, color, description) VALUES
(2, 'Học tập',   '#2563eb', 'Bài tập, đồ án, ôn thi'),
(2, 'Công việc', '#d97706', 'Việc ở công ty / làm thêm'),
(2, 'Cá nhân',   '#059669', 'Sức khỏe, gia đình, mua sắm');

INSERT INTO tasks (user_id, category_id, title, description, priority, status, due_date) VALUES
(2, 1, 'Hoàn thành đồ án JSP/Servlet', 'Làm phần thanh toán gói Premium', 'HIGH',   'IN_PROGRESS', DATE_ADD(CURDATE(), INTERVAL 5 DAY)),
(2, 1, 'Ôn thi Cơ sở dữ liệu',          'Chương 3 - 6',                     'MEDIUM', 'TODO',        DATE_ADD(CURDATE(), INTERVAL 10 DAY)),
(2, 2, 'Gửi báo cáo tuần',               NULL,                               'HIGH',   'TODO',        DATE_SUB(CURDATE(), INTERVAL 1 DAY)),
(2, 2, 'Họp team sprint',                'Phòng họp tầng 3',                 'LOW',    'DONE',        CURDATE()),
(2, 3, 'Đi tập gym',                     '3 buổi / tuần',                    'LOW',    'TODO',        NULL);
UPDATE tasks SET completed_at = NOW() WHERE status = 'DONE';

INSERT INTO wallet_transactions (user_id, amount, type, balance_after, description) VALUES
(2, 100000, 'TOPUP', 100000, 'Số dư khởi tạo');
