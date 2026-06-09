-- ============================================
-- MovieUS 数据库初始化脚本
-- 数据库课程设计 #85
-- ============================================

CREATE DATABASE IF NOT EXISTS movieus
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE movieus;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    nickname    VARCHAR(50),
    email       VARCHAR(100),
    avatar      VARCHAR(255) COMMENT '头像URL',
    gender      TINYINT      DEFAULT 0 COMMENT '0未知 1男 2女',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. 管理员表
CREATE TABLE IF NOT EXISTS admin (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        TINYINT      DEFAULT 1 COMMENT '1普通管理员 2超级管理员',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. 电影分类表
CREATE TABLE IF NOT EXISTS category (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(50) NOT NULL UNIQUE,
    sort_order INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. 电影/视频表
CREATE TABLE IF NOT EXISTS movie (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    title        VARCHAR(200) NOT NULL COMMENT '标题',
    description  TEXT         COMMENT '简介',
    cover_url    VARCHAR(255) COMMENT '封面图URL',
    video_url    VARCHAR(255) COMMENT '视频文件URL',
    director     VARCHAR(100) COMMENT '导演',
    actors       VARCHAR(500) COMMENT '主演，逗号分隔',
    release_year INT          COMMENT '上映年份',
    region       VARCHAR(50)  COMMENT '地区',
    duration     INT          COMMENT '时长(分钟)',
    view_count   BIGINT       DEFAULT 0 COMMENT '播放量',
    avg_rating   DECIMAL(2,1) DEFAULT 0 COMMENT '平均评分',
    status       TINYINT      DEFAULT 1 COMMENT '1上架 0下架',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. 电影-分类关联表
CREATE TABLE IF NOT EXISTS movie_category (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_id    BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    UNIQUE KEY uk_movie_category (movie_id, category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. 主题曲表
CREATE TABLE IF NOT EXISTS soundtrack (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_id  BIGINT       NOT NULL,
    title     VARCHAR(200) NOT NULL COMMENT '歌曲名',
    artist    VARCHAR(100) COMMENT '演唱者',
    audio_url VARCHAR(255) NOT NULL COMMENT '音频URL',
    cover_url VARCHAR(255) COMMENT '封面URL'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 7. 收藏表
CREATE TABLE IF NOT EXISTS favorite (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT NOT NULL,
    movie_id    BIGINT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_movie (user_id, movie_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 8. 评论表
CREATE TABLE IF NOT EXISTS comment (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT   NOT NULL,
    movie_id    BIGINT   NOT NULL,
    content     TEXT     NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 9. 评分表（推荐算法核心数据）
CREATE TABLE IF NOT EXISTS rating (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       NOT NULL,
    movie_id    BIGINT       NOT NULL,
    score       DECIMAL(2,1) NOT NULL COMMENT '1-5分',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_movie (user_id, movie_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 10. 用户行为表（隐式反馈）
CREATE TABLE IF NOT EXISTS user_behavior (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT,
    movie_id    BIGINT NOT NULL,
    behavior    VARCHAR(20) NOT NULL COMMENT 'view/click/search/play_complete',
    duration    INT     DEFAULT 0 COMMENT '观看时长(秒)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ==================== 初始化数据 ====================

-- 插入默认管理员（密码：admin123，BCrypt加密）
INSERT INTO admin (username, password, role) VALUES
('admin', '$2a$10$3mgm99Om.zj4mbRwJEepSuzJIPOblIRGCdJ2c91Rs2tdBUDXB1FVy', 2);

-- 插入默认分类
INSERT INTO category (name, sort_order) VALUES
('动作', 1), ('喜剧', 2), ('科幻', 3), ('爱情', 4),
('恐怖', 5), ('动画', 6), ('纪录片', 7), ('悬疑', 8),
('战争', 9), ('奇幻', 10), ('犯罪', 11), ('冒险', 12);

-- 插入示例用户（密码：123456）
INSERT INTO user (username, password, nickname, email) VALUES
('demo', '$2a$10$DsadeChtA3m0X6u9cF6chOG/F8GtzsveA5MgeIKxcUkbcp7CVf.Ci', 'Demo用户', 'demo@example.com'),
('testuser', '$2a$10$DsadeChtA3m0X6u9cF6chOG/F8GtzsveA5MgeIKxcUkbcp7CVf.Ci', '测试用户', 'test@example.com');
