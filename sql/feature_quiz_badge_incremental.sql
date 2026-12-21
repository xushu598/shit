USE `cz_ich`;

INSERT IGNORE INTO `badge`
(`id`, `code`, `name`, `description`, `image`, `material`, `design_style`, `design_desc`, `rarity`, `limited`, `total_quantity`, `issued_quantity`, `serial_prefix`, `start_time`, `end_time`, `route_id`, `unlock_type`, `unlock_value`, `status`)
VALUES
(7, 'QUIZ-80', '滁韵答人', '单次知识测试得分达到 80 分获得。', '/assets/badges/quiz-scholar.png', '铜质珐琅', '知识纹样', '以书卷与问号组合，象征非遗知识挑战。', '限定', 1, 200, 0, 'QUIZ-80-', '2026-10-01 00:00:00', '2026-12-31 23:59:59', NULL, 'QUIZ_SCORE', 80, 1);
