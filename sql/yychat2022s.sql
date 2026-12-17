-- 实验 19：YYchat 数据库和 user 表
CREATE DATABASE IF NOT EXISTS yychat2022s
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE yychat2022s;

CREATE TABLE IF NOT EXISTS user (
    id INT(11) NOT NULL AUTO_INCREMENT,
    username VARCHAR(20) DEFAULT NULL,
    password VARCHAR(20) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO user (username, password) VALUES
    ('pdh', '123456'),
    ('大海', '你好'),
    ('蓝天', '123'),
    ('白云', '123');
