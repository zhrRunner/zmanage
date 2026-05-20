CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    display_name VARCHAR(50) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS employees (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    gender VARCHAR(10) NOT NULL DEFAULT '男',
    phone VARCHAR(30),
    address VARCHAR(255),
    position VARCHAR(20) NOT NULL,
    reference_salary DECIMAL(10,2) NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT '在职',
    hire_date DATE,
    dismiss_date DATE,
    remark VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_employee_status (status),
    INDEX idx_employee_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS banquets (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    banquet_date DATE NOT NULL,
    start_time TIME,
    host_name VARCHAR(50) NOT NULL,
    phone VARCHAR(30),
    address VARCHAR(255),
    category VARCHAR(20) NOT NULL,
    table_count INT NOT NULL DEFAULT 0,
    price_per_table DECIMAL(10,2) NOT NULL DEFAULT 0,
    total_income DECIMAL(12,2) NOT NULL DEFAULT 0,
    payment_status VARCHAR(20) NOT NULL DEFAULT '未收款',
    other_expense DECIMAL(12,2) NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT '未开始',
    remark VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_banquet_date (banquet_date),
    INDEX idx_banquet_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS attendance_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    banquet_id BIGINT NOT NULL,
    employee_id BIGINT,
    employee_name VARCHAR(50) NOT NULL,
    position VARCHAR(20) NOT NULL,
    daily_salary DECIMAL(10,2) NOT NULL DEFAULT 0,
    is_settled TINYINT(1) NOT NULL DEFAULT 0,
    settled_at DATETIME,
    remark VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_attendance_banquet (banquet_id),
    INDEX idx_attendance_employee (employee_id),
    INDEX idx_attendance_settled (is_settled),
    CONSTRAINT fk_attendance_banquet FOREIGN KEY (banquet_id) REFERENCES banquets(id) ON DELETE CASCADE,
    CONSTRAINT fk_attendance_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
