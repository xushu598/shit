USE `cz_ich`;

-- 徽章材质、设计、限时限量、编号字段
ALTER TABLE `badge`
  ADD COLUMN `material` VARCHAR(50) DEFAULT NULL COMMENT '材质',
  ADD COLUMN `design_style` VARCHAR(50) DEFAULT NULL COMMENT '设计风格',
  ADD COLUMN `design_desc` TEXT COMMENT '设计说明',
  ADD COLUMN `rarity` VARCHAR(20) DEFAULT '普通' COMMENT '稀有度',
  ADD COLUMN `limited` TINYINT DEFAULT 0 COMMENT '是否限量 1是 0否',
  ADD COLUMN `total_quantity` INT DEFAULT 0 COMMENT '发行总量，0表示不限量',
  ADD COLUMN `issued_quantity` INT DEFAULT 0 COMMENT '已发放数量',
  ADD COLUMN `serial_prefix` VARCHAR(20) DEFAULT NULL COMMENT '编号前缀',
  ADD COLUMN `start_time` DATETIME DEFAULT NULL COMMENT '开始时间',
  ADD COLUMN `end_time` DATETIME DEFAULT NULL COMMENT '结束时间';

ALTER TABLE `user_badge`
  ADD COLUMN `serial_no` VARCHAR(50) DEFAULT NULL COMMENT '用户获得的徽章编号';

-- 更新已有徽章为限时限量示例
UPDATE `badge`
SET material = '铜质珐琅',
    design_style = '凤阳花鼓双条',
    design_desc = '以凤阳花鼓双条为核心元素，采用朱砂、鎏金和墨色配色。',
    rarity = '限定',
    limited = 1,
    total_quantity = 200,
    issued_quantity = 0,
    serial_prefix = 'FY-DRUM-',
    start_time = '2026-10-01 00:00:00',
    end_time = '2026-12-31 23:59:59'
WHERE id = 1;

-- 酒店推荐
CREATE TABLE IF NOT EXISTS `hotel` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`        VARCHAR(100) NOT NULL COMMENT '酒店名称',
  `region_id`   BIGINT       DEFAULT NULL COMMENT '地域ID',
  `route_id`    BIGINT       DEFAULT NULL COMMENT '推荐路线ID',
  `stop_id`     BIGINT       DEFAULT NULL COMMENT '最近点位ID',
  `address`     VARCHAR(255) DEFAULT NULL COMMENT '地址',
  `cover_image` VARCHAR(255) DEFAULT NULL COMMENT '封面图',
  `price_min`   DECIMAL(10,2) DEFAULT NULL COMMENT '最低参考价',
  `price_max`   DECIMAL(10,2) DEFAULT NULL COMMENT '最高参考价',
  `phone`       VARCHAR(30)  DEFAULT NULL COMMENT '联系电话',
  `description` TEXT COMMENT '推荐说明',
  `source_url`  VARCHAR(500) DEFAULT NULL COMMENT '来源链接',
  `status`      TINYINT      DEFAULT 1 COMMENT '状态 1上架 0下架',
  `sort`        INT          DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`     TINYINT      DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_region` (`region_id`),
  KEY `idx_route` (`route_id`)
) ENGINE = InnoDB COMMENT = '酒店推荐';

-- 酒店订阅
CREATE TABLE IF NOT EXISTS `hotel_subscription` (
  `id`             BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`        BIGINT   NOT NULL COMMENT '用户ID',
  `hotel_id`       BIGINT   NOT NULL COMMENT '酒店ID',
  `status`         TINYINT  DEFAULT 1 COMMENT '1已订阅 0已取消',
  `subscribe_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `create_time`    DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time`    DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`        TINYINT  DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_hotel` (`user_id`, `hotel_id`),
  KEY `idx_hotel` (`hotel_id`)
) ENGINE = InnoDB COMMENT = '酒店订阅';

-- 演示酒店数据，仅用于功能联调，不代表真实价格或授权
INSERT INTO `hotel`
(`id`, `name`, `region_id`, `route_id`, `stop_id`, `address`, `cover_image`, `price_min`, `price_max`, `phone`, `description`, `source_url`, `status`, `sort`)
VALUES
(1, '凤阳花鼓主题酒店（演示）', 2, 1, 1, '安徽省滁州市凤阳县新城区', NULL, 268.00, 568.00, NULL, '演示酒店推荐，用于验证订阅流程，不构成真实预订信息。', NULL, 1, 1),
(2, '明中都文化酒店（演示）', 2, 1, 3, '安徽省滁州市凤阳县府城镇', NULL, 328.00, 688.00, NULL, '演示酒店推荐，用于验证订阅流程，不构成真实预订信息。', NULL, 1, 2),
(3, '琅琊山民宿（演示）', 4, 3, NULL, '安徽省滁州市琅琊区', NULL, 198.00, 458.00, NULL, '演示酒店推荐，用于验证订阅流程，不构成真实预订信息。', NULL, 1, 3);
