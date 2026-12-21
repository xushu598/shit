USE `cz_ich`;

CREATE TABLE IF NOT EXISTS `user_feedback` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT       DEFAULT NULL COMMENT '用户ID，匿名问卷可为空',
  `type`        VARCHAR(30)  DEFAULT 'SUS' COMMENT '类型 SUS/usage',
  `question`    VARCHAR(255) DEFAULT NULL COMMENT '问题或指标名称',
  `score`       INT          DEFAULT NULL COMMENT '评分',
  `comment`     VARCHAR(500) DEFAULT NULL COMMENT '主观反馈',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
  `deleted`     TINYINT      DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_type` (`type`)
) ENGINE = InnoDB COMMENT = '用户反馈与SUS评测';
