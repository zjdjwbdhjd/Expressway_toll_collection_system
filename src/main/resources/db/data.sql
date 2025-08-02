INSERT INTO users (username, password, role, balance, status) VALUES
('admin', 'admin123', 'ADMIN', 0.00, '正常'),
('user1', '123456', 'USER', 1000.00, '正常'),
('user2', '123456', 'USER', 500.00, '冻结');

INSERT INTO vehicles (user_id, plate_number, type, status, created_at) VALUES
(2, '京A12345', '小型车', '正常', NOW()),
(2, '京B67890', '中型车', '正常', NOW()),
(2, '京C11111', '大型车', '正常', NOW()),
(3, '京D22222', '小型车', '正常', NOW()),
(3, '京E33333', '货车', '禁用', NOW());

DELETE FROM toll_stations;
INSERT INTO toll_stations (id, name, location, fee, status) VALUES
(1, '北京南站', '北京市大兴区', 0.5, '正常'),
(2, '天津西站', '天津市西青区', 0.6, '正常'),
(3, '廊坊北站', '河北省廊坊市', 0.4, '正常'),
(4, '北京东站', '北京市朝阳区', 0.5, '正常'),
(5, '天津南站', '天津市津南区', 0.6, '正常');

INSERT INTO passage_records (
    vehicle_id, 
    entry_station_id, 
    exit_station_id, 
    entry_plate_number,
    exit_plate_number, 
    entry_time, 
    exit_time, 
    fee, 
    status
) VALUES
(1, 1, 2, '京A12345', '京A12345', '2024-01-15 10:00:00', '2024-01-15 11:30:00', 50.00, '已支付'),
(1, 2, 3, '京A12345', '京A12345', '2024-01-16 14:00:00', '2024-01-16 15:30:00', 45.00, '已支付'),
(1, 3, 4, '京A12345', '京A12345', '2024-01-17 09:00:00', '2024-01-17 10:30:00', 60.00, '未支付'),
(2, 1, 3, '京B67890', '京B67890', '2024-01-18 13:00:00', '2024-01-18 14:30:00', 55.00, '已支付'),
(2, 2, 4, '京B67890', '京B67890', '2024-01-19 16:00:00', '2024-01-19 17:30:00', 65.00, '未支付');

INSERT INTO violations (vehicle_id, violation_type, description, fine, location, violation_time, status, points) VALUES 
(1, '超速', '车速超过限速40%', 200.00, '京港澳高速K102处', '2024-01-15 14:30:00', '未处理', 6),
(1, '占用应急车道', '在应急车道停车休息', 150.00, '京沪高速K45处', '2024-01-16 09:15:00', '未处理', 3),
(2, '超载', '超载30%', 300.00, '京哈高速K78处', '2024-01-17 11:20:00', '申诉中', 12),
(2, '违规变道', '连续变道', 100.00, '京沈高速K25处', '2024-01-18 16:45:00', '未处理', 3),
(3, '闯红灯', '闯红灯', 200.00, '京台高速K60处', '2024-01-19 13:10:00', '已处理', 6),
(1, '不按规定车道行驶', '货车占用客车道', 150.00, '京港澳高速K150处', '2024-01-20 10:30:00', '未处理', 3),
(2, '违规停车', '高速路应急车道停车', 150.00, '京沪高速K90处', '2024-01-21 15:20:00', '已处理', 3),
(3, '逆行', '高速路逆行', 500.00, '京哈高速K120处', '2024-01-22 09:40:00', '未处理', 12),
(1, '故意遮挡号牌', '遮挡号牌逃避监控', 200.00, '京沈高速K40处', '2024-01-23 14:15:00', '申诉中', 12),
(2, '疲劳驾驶', '连续驾驶超过4小时', 200.00, '京台高速K70处', '2024-01-24 11:50:00', '未处理', 6);

INSERT INTO violations (vehicle_id, violation_type, description, fine, location, violation_time, status, points) VALUES 
(4, '超速', '车速超过限速60%', 300.00, '京港澳高速K110处', '2024-01-15 15:30:00', '未处理', 12),
(4, '违规变道', '急变车道', 100.00, '京沪高速K55处', '2024-01-16 10:15:00', '未处理', 3),
(5, '超载', '超载40%', 350.00, '京哈高速K88处', '2024-01-17 12:20:00', '未处理', 12);

INSERT INTO violation_appeals (violation_id, user_id, appeal_reason, status, created_at) VALUES
(3, 2, '我没有超载，这是误判', '待处理', '2024-01-17 14:30:00'),
(9, 1, '号牌没有遮挡，是摄像头角度问题', '待处理', '2024-01-23 16:45:00');

UPDATE passage_records 
SET speed = FLOOR(60 + RAND() * 40)  -- 随机生成60-100之间的速度
WHERE speed IS NULL;

-- 添加24小时内的通行记录测试数据（包含不同场景）
INSERT INTO passage_records (vehicle_id, entry_station_id, exit_station_id, entry_plate_number, 
    exit_plate_number, entry_time, exit_time, fee, status, speed) 
SELECT 
    FLOOR(1 + RAND() * 5),  -- vehicle_id 1-5
    station_id,  -- 使用指定的收费站
    FLOOR(1 + RAND() * 5),  -- random exit_station_id
    CONCAT('京', CHAR(65 + FLOOR(RAND() * 26)), FLOOR(10000 + RAND() * 90000)),
    CONCAT('京', CHAR(65 + FLOOR(RAND() * 26)), FLOOR(10000 + RAND() * 90000)),
    CASE 
        WHEN MOD(hour_num, 24) BETWEEN 7 AND 9 THEN -- 早高峰
            DATE_SUB(NOW(), INTERVAL hour_num HOUR)
        WHEN MOD(hour_num, 24) BETWEEN 17 AND 19 THEN -- 晚高峰
            DATE_SUB(NOW(), INTERVAL hour_num HOUR)
        ELSE -- 平峰期
            DATE_SUB(NOW(), INTERVAL hour_num HOUR)
    END,
    DATE_SUB(NOW(), INTERVAL (hour_num - 1) HOUR),
    FLOOR(50 + RAND() * 150),
    '已支付',
    CASE  -- 根据不同时段设置不同的速度范围
        WHEN MOD(hour_num, 24) BETWEEN 7 AND 9 THEN FLOOR(30 + RAND() * 30)  -- 高峰期低速
        WHEN MOD(hour_num, 24) BETWEEN 17 AND 19 THEN FLOOR(30 + RAND() * 30)  -- 高峰期低速
        WHEN MOD(hour_num, 24) BETWEEN 23 AND 5 THEN FLOOR(100 + RAND() * 40)  -- 夜间超速
        ELSE FLOOR(60 + RAND() * 40)  -- 平峰期正常速度
    END
FROM 
    (SELECT 1 AS hour_num UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION 
     SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION 
     SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION 
     SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20 UNION 
     SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24) hours,
    (SELECT 1 AS station_id UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5) stations
WHERE 
    -- 为不同收费站设置不同的拥堵场景
    (station_id = 1 AND MOD(hour_num, 24) BETWEEN 7 AND 9)  -- 1号站早高峰拥堵
    OR (station_id = 2 AND MOD(hour_num, 24) BETWEEN 17 AND 19)  -- 2号站晚高峰拥堵
    OR (station_id = 3)  -- 3号站全天正常
    OR (station_id = 4 AND MOD(hour_num, 24) BETWEEN 12 AND 14)  -- 4号站午高峰轻度拥堵
    OR (station_id = 5 AND MOD(hour_num, 24) BETWEEN 20 AND 22);  -- 5号站夜间正常

-- 添加最近5分钟的实时测试数据（模拟当前状态）
INSERT INTO passage_records (vehicle_id, entry_station_id, exit_station_id, entry_plate_number,
    exit_plate_number, entry_time, exit_time, fee, status, speed)
SELECT 
    FLOOR(1 + RAND() * 5),
    station_id,
    FLOOR(1 + RAND() * 5),
    CONCAT('京', CHAR(65 + FLOOR(RAND() * 26)), FLOOR(10000 + RAND() * 90000)),
    CONCAT('京', CHAR(65 + FLOOR(RAND() * 26)), FLOOR(10000 + RAND() * 90000)),
    DATE_SUB(NOW(), INTERVAL FLOOR(RAND() * 5) MINUTE),
    DATE_SUB(NOW(), INTERVAL FLOOR(RAND() * 5) MINUTE),
    FLOOR(50 + RAND() * 150),
    '已支付',
    CASE station_id
        WHEN 1 THEN FLOOR(20 + RAND() * 20)  -- 1号站严重拥堵（低速）
        WHEN 2 THEN FLOOR(40 + RAND() * 20)  -- 2号站轻度拥堵
        WHEN 3 THEN FLOOR(60 + RAND() * 40)  -- 3号站正常
        WHEN 4 THEN FLOOR(130 + RAND() * 20)  -- 4号站超速
        ELSE FLOOR(60 + RAND() * 40)  -- 5号站正常
    END
FROM 
    (SELECT 1 AS station_id UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5) stations,
    (SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5) v
WHERE
    -- 为不同收费站设置不同的车流量
    (station_id = 1 AND RAND() < 0.8)  -- 1号站高车流量
    OR (station_id = 2 AND RAND() < 0.6)  -- 2号站中等车流量
    OR (station_id = 3 AND RAND() < 0.4)  -- 3号站正常车流量
    OR (station_id = 4 AND RAND() < 0.7)  -- 4号站较高车流量
    OR (station_id = 5 AND RAND() < 0.3);  -- 5号站低车流量