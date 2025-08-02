-- 创建数据库
CREATE DATABASE IF NOT EXISTS highway DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- 使用数据库
USE highway;

-- 先删除有外键依赖的表（按依赖顺序从下往上删除）
DROP TABLE IF EXISTS violation_appeals;
DROP TABLE IF EXISTS violations;
DROP TABLE IF EXISTS passage_records;
DROP TABLE IF EXISTS checkpoint_distances;
DROP TABLE IF EXISTS vehicles;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS toll_stations;

-- 创建用户表
CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    balance DECIMAL(10,2) DEFAULT 0.00,
    status ENUM('正常', '冻结') DEFAULT '正常',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 创建车辆表
CREATE TABLE IF NOT EXISTS vehicles (
    id INT PRIMARY KEY AUTO_INCREMENT,
    plate_number VARCHAR(20) NOT NULL UNIQUE,
    type ENUM('小型车', '中型车', '大型车', '货车') NOT NULL,
    user_id INT NOT NULL,
    status ENUM('正常', '禁用') DEFAULT '正常',
    created_at DATETIME NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 创建收费站表
CREATE TABLE IF NOT EXISTS toll_stations (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    location VARCHAR(100) NOT NULL,
    fee DECIMAL(10,2) NOT NULL COMMENT '每公里收费标准',
    status ENUM('正常', '维护中', '关闭') DEFAULT '正常',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 检查点距离表
CREATE TABLE IF NOT EXISTS checkpoint_distances (
    id INT PRIMARY KEY AUTO_INCREMENT,
    start_station_id INT NOT NULL,
    end_station_id INT NOT NULL,
    distance DECIMAL(10,2) NOT NULL COMMENT '单位：公里',
    FOREIGN KEY (start_station_id) REFERENCES toll_stations(id),
    FOREIGN KEY (end_station_id) REFERENCES toll_stations(id)
);

-- 创建通行记录表
CREATE TABLE IF NOT EXISTS passage_records (
    id INT PRIMARY KEY AUTO_INCREMENT,
    vehicle_id INT NOT NULL,
    entry_station_id INT NOT NULL,
    exit_station_id INT,
    entry_plate_number VARCHAR(20) NOT NULL,
    exit_plate_number VARCHAR(20),
    entry_time DATETIME NOT NULL,
    exit_time DATETIME,
    fee DECIMAL(10,2),
    status VARCHAR(20) NOT NULL,
    speed DOUBLE DEFAULT NULL COMMENT '车辆速度(km/h)',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
    FOREIGN KEY (entry_station_id) REFERENCES toll_stations(id),
    FOREIGN KEY (exit_station_id) REFERENCES toll_stations(id)
);

-- 创建违法记录表
CREATE TABLE IF NOT EXISTS violations (
    id INT PRIMARY KEY AUTO_INCREMENT,
    vehicle_id INT NOT NULL,
    violation_type VARCHAR(50) NOT NULL,
    violation_time DATETIME NOT NULL,
    location VARCHAR(100),
    description TEXT,
    fine DECIMAL(10,2),
    points INT,
    status VARCHAR(20) DEFAULT '未处理' COMMENT '未处理/已处理/申诉中/申诉通过/申诉驳回',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id)
);

-- 创建违法申诉表
CREATE TABLE IF NOT EXISTS violation_appeals (
    id INT PRIMARY KEY AUTO_INCREMENT,
    violation_id INT NOT NULL,
    user_id INT NOT NULL,
    appeal_reason TEXT NOT NULL,
    evidence_urls TEXT COMMENT '证据材料URL，多个用逗号分隔',
    admin_id INT,
    admin_reply TEXT,
    status VARCHAR(20) DEFAULT '待处理' COMMENT '待处理/通过/驳回',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (violation_id) REFERENCES violations(id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (admin_id) REFERENCES users(id)
); 