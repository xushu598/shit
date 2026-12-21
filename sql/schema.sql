-- =============================================================
-- 滁州非遗数字导览与徽章系统 - 数据库建表脚本
-- 数据库: cz_ich  字符集: utf8mb4  引擎: InnoDB
-- =============================================================

CREATE DATABASE IF NOT EXISTS `cz_ich` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `cz_ich`;

-- -------------------------------------------------------------
-- 1. 非遗分类表 (category)
--    非遗十大类目，支持层级
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`        VARCHAR(50)  NOT NULL COMMENT '分类名称',
  `code`        VARCHAR(20)  DEFAULT NULL COMMENT '分类编码',
  `parent_id`   BIGINT       DEFAULT 0 COMMENT '父分类ID，0为顶级',
  `sort`        INT          DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_parent` (`parent_id`)
) ENGINE = InnoDB COMMENT = '非遗分类';

-- -------------------------------------------------------------
-- 2. 地域表 (region)
--    滁州市 -> 区县，层级结构
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `region`;
CREATE TABLE `region` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`        VARCHAR(50)  NOT NULL COMMENT '地域名称',
  `code`        VARCHAR(20)  DEFAULT NULL COMMENT '地域编码',
  `parent_id`   BIGINT       DEFAULT 0 COMMENT '父地域ID，0为顶级',
  `level`       TINYINT      DEFAULT 1 COMMENT '层级 1市 2区县 3乡镇',
  `sort`        INT          DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_parent` (`parent_id`)
) ENGINE = InnoDB COMMENT = '地域';

-- -------------------------------------------------------------
-- 3. 非遗项目表 (heritage_project)
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `heritage_project`;
CREATE TABLE `heritage_project` (
  `id`               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`             VARCHAR(100) NOT NULL COMMENT '项目名称',
  `category_id`      BIGINT       DEFAULT NULL COMMENT '分类ID',
  `region_id`        BIGINT       DEFAULT NULL COMMENT '地域ID',
  `level`            VARCHAR(20)  DEFAULT NULL COMMENT '级别：国家级/省级/市级/县级',
  `batch`            VARCHAR(50)  DEFAULT NULL COMMENT '批次',
  `protection_unit`  VARCHAR(100) DEFAULT NULL COMMENT '保护单位',
  `description`      TEXT COMMENT '项目简介',
  `cover_image`      VARCHAR(255) DEFAULT NULL COMMENT '封面图',
  `status`           TINYINT      DEFAULT 1 COMMENT '状态 1上架 0下架',
  `view_count`       INT          DEFAULT 0 COMMENT '浏览量',
  `create_time`      DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`          TINYINT      DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_region`   (`region_id`)
) ENGINE = InnoDB COMMENT = '非遗项目';

-- -------------------------------------------------------------
-- 4. 传承人表 (inheritor)
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `inheritor`;
CREATE TABLE `inheritor` (
  `id`                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`                VARCHAR(50)  NOT NULL COMMENT '姓名',
  `gender`              TINYINT      DEFAULT 0 COMMENT '性别 0未知 1男 2女',
  `birth_year`          VARCHAR(10)  DEFAULT NULL COMMENT '出生年份',
  `level`               VARCHAR(20)  DEFAULT NULL COMMENT '级别：国家级/省级/市级/县级',
  `heritage_project_id` BIGINT       DEFAULT NULL COMMENT '关联非遗项目ID',
  `region_id`           BIGINT       DEFAULT NULL COMMENT '地域ID',
  `biography`           TEXT COMMENT '简介/传承谱系',
  `avatar`              VARCHAR(255) DEFAULT NULL COMMENT '照片',
  `status`              TINYINT      DEFAULT 1 COMMENT '状态 1正常 0停用',
  `create_time`         DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`         DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`             TINYINT      DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_project` (`heritage_project_id`),
  KEY `idx_region`  (`region_id`)
) ENGINE = InnoDB COMMENT = '传承人';

-- -------------------------------------------------------------
-- 5. 图谱关系表 (graph_relation)
--    数字图谱的"边"，连接任意两类节点
--    节点类型: heritage / inheritor / region / category
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `graph_relation`;
CREATE TABLE `graph_relation` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `source_type`   VARCHAR(20)  NOT NULL COMMENT '源节点类型 heritage/inheritor/region/category',
  `source_id`     BIGINT       NOT NULL COMMENT '源节点ID',
  `target_type`   VARCHAR(20)  NOT NULL COMMENT '目标节点类型',
  `target_id`     BIGINT       NOT NULL COMMENT '目标节点ID',
  `relation_type` VARCHAR(20)  DEFAULT NULL COMMENT '关系类型 belongs_to/inherits/located_in',
  `relation_name` VARCHAR(50)  DEFAULT NULL COMMENT '关系名称(展示用)',
  `weight`        INT          DEFAULT 1 COMMENT '关系权重',
  `create_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted`       TINYINT      DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_source` (`source_type`, `source_id`),
  KEY `idx_target` (`target_type`, `target_id`)
) ENGINE = InnoDB COMMENT = '图谱关系';

-- -------------------------------------------------------------
-- 6. 用户表 (user)
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`    VARCHAR(50)  NOT NULL COMMENT '用户名',
  `password`    VARCHAR(100) NOT NULL COMMENT '密码(加密存储)',
  `nickname`    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
  `avatar`      VARCHAR(255) DEFAULT NULL COMMENT '头像',
  `openid`      VARCHAR(64)  DEFAULT NULL COMMENT '微信openid',
  `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  `role`        VARCHAR(20)  DEFAULT 'user' COMMENT '角色 admin/user',
  `points`      INT          DEFAULT 0 COMMENT '总积分',
  `status`      TINYINT      DEFAULT 1 COMMENT '状态 1正常 0禁用',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_openid` (`openid`)
) ENGINE = InnoDB COMMENT = '用户';

-- -------------------------------------------------------------
-- 7. 积分记录表 (points_record)
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `points_record`;
CREATE TABLE `points_record` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT       NOT NULL COMMENT '用户ID',
  `points`      INT          NOT NULL COMMENT '积分变化(正负)',
  `type`        VARCHAR(20)  DEFAULT NULL COMMENT '类型 quiz测试',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '说明',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE = InnoDB COMMENT = '积分记录';

-- -------------------------------------------------------------
-- 8. 题目表 (question)
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `question`;
CREATE TABLE `question` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `content`     TEXT         NOT NULL COMMENT '题目内容',
  `type`        VARCHAR(20)  NOT NULL COMMENT '题型 single单选/multiple多选/judge判断',
  `options`     TEXT COMMENT '选项(JSON数组字符串)',
  `answer`      VARCHAR(255) NOT NULL COMMENT '正确答案',
  `analysis`    TEXT COMMENT '解析',
  `category_id` BIGINT       DEFAULT NULL COMMENT '关联非遗分类ID',
  `difficulty`  TINYINT      DEFAULT 1 COMMENT '难度 1易 2中 3难',
  `status`      TINYINT      DEFAULT 1 COMMENT '状态 1启用 0停用',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`)
) ENGINE = InnoDB COMMENT = '题库';

-- -------------------------------------------------------------
-- 9. 答题记录表 (quiz_record)
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `quiz_record`;
CREATE TABLE `quiz_record` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT       NOT NULL COMMENT '用户ID',
  `question_id` BIGINT       NOT NULL COMMENT '题目ID',
  `user_answer` VARCHAR(255) DEFAULT NULL COMMENT '用户答案',
  `is_correct`  TINYINT      DEFAULT 0 COMMENT '是否正确 1是 0否',
  `score`       INT          DEFAULT 0 COMMENT '得分',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_user`     (`user_id`),
  KEY `idx_question` (`question_id`)
) ENGINE = InnoDB COMMENT = '答题记录';

-- -------------------------------------------------------------
-- 10. 资料来源表 (source_reference)
--     记录项目、传承人、路线、点位等数据的公开来源与可信度
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `source_reference`;
CREATE TABLE `source_reference` (
  `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `biz_type`       VARCHAR(20)  NOT NULL COMMENT '关联类型 project/inheritor/route/route_stop',
  `biz_id`         BIGINT       NOT NULL COMMENT '关联业务ID',
  `title`          VARCHAR(255) NOT NULL COMMENT '来源标题',
  `url`            VARCHAR(500) DEFAULT NULL COMMENT '来源网址',
  `publisher`      VARCHAR(100) DEFAULT NULL COMMENT '发布单位',
  `publish_date`   VARCHAR(50)  DEFAULT NULL COMMENT '发布日期',
  `access_date`    DATE         DEFAULT NULL COMMENT '访问日期',
  `confidence`     VARCHAR(20)  DEFAULT 'unverified' COMMENT '可信度 official/media/map/unverified',
  `license_status` VARCHAR(20)  DEFAULT 'unverified' COMMENT '媒体授权 authorized/public_domain/unverified/not_required',
  `capture_path`   VARCHAR(255) DEFAULT NULL COMMENT '网页截图或PDF归档路径',
  `remark`         VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `create_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`        TINYINT      DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_biz` (`biz_type`, `biz_id`)
) ENGINE = InnoDB COMMENT = '资料来源';

-- -------------------------------------------------------------
-- 11. 主题路线表 (route)
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `route`;
CREATE TABLE `route` (
  `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `code`           VARCHAR(20)  NOT NULL COMMENT '路线编码',
  `name`           VARCHAR(100) NOT NULL COMMENT '路线名称',
  `theme`          VARCHAR(100) DEFAULT NULL COMMENT '主题',
  `region_id`      BIGINT       DEFAULT NULL COMMENT '地域ID',
  `description`    TEXT COMMENT '路线介绍',
  `cover_image`    VARCHAR(255) DEFAULT NULL COMMENT '封面图',
  `is_featured`    TINYINT      DEFAULT 0 COMMENT '是否推荐 1是 0否',
  `status`         TINYINT      DEFAULT 1 COMMENT '状态 1发布 0草稿',
  `sort`           INT          DEFAULT 0 COMMENT '排序',
  `create_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`        TINYINT      DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`),
  KEY `idx_region` (`region_id`)
) ENGINE = InnoDB COMMENT = '主题路线';

-- -------------------------------------------------------------
-- 12. 路线点位表 (route_stop)
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `route_stop`;
CREATE TABLE `route_stop` (
  `id`                 BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `route_id`           BIGINT        NOT NULL COMMENT '路线ID',
  `stop_order`         INT           DEFAULT 0 COMMENT '点位顺序',
  `name`               VARCHAR(100)  NOT NULL COMMENT '点位名称',
  `address`            VARCHAR(255)  DEFAULT NULL COMMENT '公开地址',
  `longitude`          DECIMAL(10,6) DEFAULT NULL COMMENT 'GCJ-02经度',
  `latitude`           DECIMAL(10,6) DEFAULT NULL COMMENT 'GCJ-02纬度',
  `coordinate_source`  VARCHAR(50)   DEFAULT NULL COMMENT '坐标来源',
  `location_precision` VARCHAR(20)   DEFAULT 'approximate' COMMENT '精度 poin/approximate/county',
  `project_id`         BIGINT        DEFAULT NULL COMMENT '关联主要非遗项目',
  `description`        TEXT COMMENT '点位介绍',
  `source_url`         VARCHAR(500)  DEFAULT NULL COMMENT '来源地址',
  `completable`        TINYINT       DEFAULT 1 COMMENT '是否可完成路线任务 1是 0否',
  `status`             TINYINT       DEFAULT 1 COMMENT '状态 1启用 0停用',
  `create_time`        DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`        DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`            TINYINT       DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_route` (`route_id`),
  KEY `idx_project` (`project_id`)
) ENGINE = InnoDB COMMENT = '路线点位';

-- -------------------------------------------------------------
-- 13. 路线任务表 (route_task)
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `route_task`;
CREATE TABLE `route_task` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `route_id`    BIGINT       NOT NULL COMMENT '路线ID',
  `stop_id`     BIGINT       NOT NULL COMMENT '点位ID',
  `title`       VARCHAR(255) NOT NULL COMMENT '任务标题',
  `task_type`   VARCHAR(20)  DEFAULT 'READ' COMMENT '任务类型 READ/QUIZ/SCAN',
  `content`     TEXT COMMENT '任务说明',
  `options`     TEXT COMMENT '选项JSON',
  `answer`      VARCHAR(255) DEFAULT NULL COMMENT '正确答案',
  `required`    TINYINT      DEFAULT 1 COMMENT '是否必做 1是 0否',
  `sort`        INT          DEFAULT 0 COMMENT '排序',
  `status`      TINYINT      DEFAULT 1 COMMENT '状态 1启用 0停用',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_route` (`route_id`),
  KEY `idx_stop` (`stop_id`)
) ENGINE = InnoDB COMMENT = '路线任务';

-- -------------------------------------------------------------
-- 14. 数字徽章表 (badge)
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `badge`;
CREATE TABLE `badge` (
  `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `code`           VARCHAR(30)  NOT NULL COMMENT '徽章编码',
  `name`           VARCHAR(100) NOT NULL COMMENT '徽章名称',
  `description`    VARCHAR(255) DEFAULT NULL COMMENT '徽章说明',
  `image`          VARCHAR(255) DEFAULT NULL COMMENT '徽章图片',
  `route_id`       BIGINT       DEFAULT NULL COMMENT '关联路线',
  `unlock_type`    VARCHAR(20)  DEFAULT 'ALL_REQUIRED' COMMENT '解锁方式 ALL_REQUIRED/TASK_COUNT',
  `unlock_value`   INT          DEFAULT 0 COMMENT '解锁阈值',
  `status`         TINYINT      DEFAULT 1 COMMENT '状态 1启用 0停用',
  `create_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`        TINYINT      DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`),
  KEY `idx_route` (`route_id`)
) ENGINE = InnoDB COMMENT = '数字徽章';

-- -------------------------------------------------------------
-- 15. 路线进度表 (route_progress)
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `route_progress`;
CREATE TABLE `route_progress` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`       BIGINT       NOT NULL COMMENT '用户ID',
  `route_id`      BIGINT       NOT NULL COMMENT '路线ID',
  `stop_id`       BIGINT       NOT NULL COMMENT '点位ID',
  `task_id`       BIGINT       NOT NULL COMMENT '任务ID',
  `progress_type` VARCHAR(20)  DEFAULT 'ONLINE_TASK' COMMENT '完成方式 ONLINE_TASK/DEMO_QR/ADMIN_MANUAL',
  `answer`        VARCHAR(255) DEFAULT NULL COMMENT '用户提交答案',
  `create_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '完成时间',
  `deleted`       TINYINT      DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_task` (`user_id`, `task_id`),
  KEY `idx_user_route` (`user_id`, `route_id`),
  KEY `idx_route_stop` (`route_id`, `stop_id`)
) ENGINE = InnoDB COMMENT = '路线进度';

-- -------------------------------------------------------------
-- 16. 用户徽章表 (user_badge)
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `user_badge`;
CREATE TABLE `user_badge` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT   NOT NULL COMMENT '用户ID',
  `badge_id`    BIGINT   NOT NULL COMMENT '徽章ID',
  `earned_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '获得时间',
  `status`      TINYINT  DEFAULT 1 COMMENT '状态 1已获得 0已回收',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted`     TINYINT  DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_badge` (`user_id`, `badge_id`),
  KEY `idx_badge` (`badge_id`)
) ENGINE = InnoDB COMMENT = '用户徽章';

-- -------------------------------------------------------------
-- 17. 收藏表 (favorite)
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT      NOT NULL COMMENT '用户ID',
  `biz_type`    VARCHAR(20) NOT NULL COMMENT '收藏类型 project/route',
  `biz_id`      BIGINT      NOT NULL COMMENT '收藏业务ID',
  `create_time` DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  `deleted`     TINYINT     DEFAULT 0 COMMENT '逻辑删除 0正常 1删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_favorite` (`user_id`, `biz_type`, `biz_id`)
) ENGINE = InnoDB COMMENT = '收藏';
