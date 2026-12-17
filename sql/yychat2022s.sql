-- 实验 19：YYchat 数据库和 user 表
-- 实验 21：userrelation 用户关系表（relation=1 好友，relation=0 陌生人）
-- 实验 24：message 聊天消息表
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

INSERT IGNORE INTO user (username, password) VALUES
    ('pdh', '123456'),
    ('大海', '你好'),
    ('蓝天', '123'),
    ('白云', '123');

CREATE TABLE IF NOT EXISTS userrelation (
    id INT(11) NOT NULL AUTO_INCREMENT,
    masteruser VARCHAR(20) DEFAULT NULL,
    slaveuser VARCHAR(20) DEFAULT NULL,
    relation INT(11) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_userrelation (masteruser, slaveuser, relation),
    KEY idx_userrelation_slaveuser (slaveuser),
    CONSTRAINT fk_userrelation_master FOREIGN KEY (masteruser) REFERENCES user (username),
    CONSTRAINT fk_userrelation_slave FOREIGN KEY (slaveuser) REFERENCES user (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO userrelation (masteruser, slaveuser, relation) VALUES
    ('pdh', '大海', 1),
    ('pdh', '蓝天', 1),
    ('大海', 'pdh', 1),
    ('蓝天', 'pdh', 1);

CREATE TABLE IF NOT EXISTS message (
    id INT(11) NOT NULL AUTO_INCREMENT,
    sender VARCHAR(20) DEFAULT NULL,
    receiver VARCHAR(20) DEFAULT NULL,
    content VARCHAR(255) DEFAULT NULL,
    sendtime TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
