USE `cz_ich`;

CREATE TABLE IF NOT EXISTS `hotel_room` (
  `id`               BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `hotel_id`         BIGINT        NOT NULL COMMENT '酒店ID',
  `name`             VARCHAR(100)  NOT NULL COMMENT '房型名称',
  `price`            DECIMAL(10,2) NOT NULL COMMENT '每晚参考价',
  `total_rooms`      INT           DEFAULT 0 COMMENT '总房间数',
  `bed_info`         VARCHAR(100)  DEFAULT NULL COMMENT '床型信息',
  `area`             VARCHAR(50)   DEFAULT NULL COMMENT '面积',
  `breakfast`        VARCHAR(20)   DEFAULT '不含早' COMMENT '早餐',
  `cover_image`      VARCHAR(255)  DEFAULT NULL COMMENT '房型图',
  `status`           TINYINT       DEFAULT 1 COMMENT '状态 1上架 0下架',
  `sort`             INT           DEFAULT 0 COMMENT '排序',
  `create_time`      DATETIME      DEFAULT CURRENT_TIMESTAMP,
  `update_time`      DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`          TINYINT       DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_hotel` (`hotel_id`)
) ENGINE = InnoDB COMMENT = '酒店房型';

CREATE TABLE IF NOT EXISTS `hotel_order` (
  `id`           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_no`     VARCHAR(32)   NOT NULL COMMENT '订单号',
  `user_id`      BIGINT        NOT NULL COMMENT '用户ID',
  `hotel_id`     BIGINT        NOT NULL COMMENT '酒店ID',
  `room_id`      BIGINT        NOT NULL COMMENT '房型ID',
  `check_in`     DATE          NOT NULL COMMENT '入住日期',
  `check_out`    DATE          NOT NULL COMMENT '离店日期',
  `nights`       INT           NOT NULL DEFAULT 1 COMMENT '晚数',
  `room_count`   INT           NOT NULL DEFAULT 1 COMMENT '房间数',
  `guest_name`   VARCHAR(50)   DEFAULT NULL COMMENT '入住人',
  `guest_phone`  VARCHAR(20)   DEFAULT NULL COMMENT '联系电话',
  `total_price`  DECIMAL(10,2) NOT NULL COMMENT '订单总价',
  `status`       VARCHAR(20)   DEFAULT 'PENDING' COMMENT 'PENDING/CONFIRMED/CANCELLED',
  `remark`       VARCHAR(255)  DEFAULT NULL COMMENT '备注',
  `create_time`  DATETIME      DEFAULT CURRENT_TIMESTAMP,
  `update_time`  DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`      TINYINT       DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user` (`user_id`),
  KEY `idx_hotel` (`hotel_id`)
) ENGINE = InnoDB COMMENT = '酒店订单';

INSERT IGNORE INTO `hotel_room`
(`id`, `hotel_id`, `name`, `price`, `total_rooms`, `bed_info`, `area`, `breakfast`, `status`, `sort`)
VALUES
(1, 1, '花鼓雅致大床房', 268.00, 20, '1.8米大床', '28㎡', '含双早', 1, 1),
(2, 1, '凤画景观双床房', 328.00, 16, '2张1.2米单人床', '32㎡', '含双早', 1, 2),
(3, 2, '中都文化高级房', 398.00, 18, '1.8米大床', '35㎡', '含双早', 1, 1),
(4, 2, '明文化家庭房', 568.00, 10, '1.8米大床+1.2米单人床', '46㎡', '含三早', 1, 2),
(5, 3, '琅琊山景大床房', 198.00, 12, '1.8米大床', '26㎡', '含双早', 1, 1),
(6, 3, '亭城庭院双床房', 258.00, 10, '2张1.2米单人床', '30㎡', '含双早', 1, 2);
