USE `cz_ich`;

INSERT IGNORE INTO `route_stop`
(`id`, `route_id`, `stop_order`, `name`, `address`, `longitude`, `latitude`, `coordinate_source`, `location_precision`, `project_id`, `description`, `source_url`, `completable`, `status`)
VALUES
(10, 2, 1, '全椒县文化馆', '安徽省滁州市全椒县襄河镇', 118.280520, 32.109171, 'public_web_poi', 'poi', 8, '关联走太平等全椒民俗项目的数字文化节点。', NULL, 1, 1),
(11, 2, 2, '太平桥', '安徽省滁州市全椒县太平桥附近', 118.269400, 32.106110, 'public_web_poi', 'poi', 8, '关联正月十六走太平民俗的数字文化节点。', NULL, 1, 1),
(12, 2, 3, '全椒县非遗保护中心', '安徽省滁州市全椒县', 118.280520, 32.109171, 'public_web_poi', 'poi', 10, '关联全椒民歌等项目的数字文化节点。', NULL, 1, 1),
(13, 3, 1, '琅琊山风景区北门', '安徽省滁州市琅琊区琅琊山风景区', 118.308248, 32.307991, 'public_web_poi', 'poi', 5, '关联琅琊山初九庙会的数字文化节点。', NULL, 1, 1),
(14, 3, 2, '滁州市文化馆', '安徽省滁州市琅琊区', 118.356515, 32.311969, 'public_web_poi', 'poi', 29, '关联滁州剪纸等项目的数字文化节点。', NULL, 1, 1),
(15, 3, 3, '琅琊区文化馆', '安徽省滁州市琅琊区', 118.355825, 32.311728, 'public_web_poi', 'poi', 5, '关联琅琊区庙会民俗的数字文化节点。', NULL, 1, 1);

INSERT IGNORE INTO `route_task`
(`id`, `route_id`, `stop_id`, `title`, `task_type`, `content`, `options`, `answer`, `required`, `sort`, `status`)
VALUES
(10, 2, 10, '认识走太平', 'READ', '阅读走太平简介，了解全椒正月十六民俗。', NULL, NULL, 1, 1, 1),
(11, 2, 11, '了解太平桥民俗', 'READ', '阅读太平桥与走太平民俗的相关内容。', NULL, NULL, 1, 2, 1),
(12, 2, 12, '认识全椒民歌', 'READ', '阅读全椒民歌简介。', NULL, NULL, 1, 3, 1),
(13, 3, 13, '认识琅琊山庙会', 'READ', '阅读琅琊山初九庙会简介。', NULL, NULL, 1, 1, 1),
(14, 3, 14, '认识滁州剪纸', 'READ', '阅读滁州剪纸简介。', NULL, NULL, 1, 2, 1),
(15, 3, 15, '了解琅琊民俗', 'READ', '阅读琅琊区民俗相关内容。', NULL, NULL, 1, 3, 1);

INSERT INTO `badge`
(`id`, `code`, `name`, `description`, `image`, `material`, `design_style`, `design_desc`, `rarity`, `limited`, `total_quantity`, `issued_quantity`, `serial_prefix`, `start_time`, `end_time`, `route_id`, `unlock_type`, `unlock_value`, `status`)
VALUES
(5, 'QJ-TAIPING', '太平如愿', '完成全椒走太平民俗与民间艺术线全部必做任务后获得。', '/assets/badges/qj-taiping.png', '铜质珐琅', '太平桥纹样', '以太平桥轮廓和流水纹样组成，呼应走太平民俗。', '限定', 1, 100, 0, 'QJ-TAIPING-', '2026-10-01 00:00:00', '2026-12-31 23:59:59', 2, 'ALL_REQUIRED', 0, 1),
(6, 'LY-LANGYA', '琅琊云锦', '完成滁州城区与琅琊山民俗工艺线全部必做任务后获得。', '/assets/badges/ly-langya.png', '黄铜鎏金', '琅琊山景', '以琅琊山轮廓和云锦纹样组成，呼应庙会与剪纸。', '限定', 1, 100, 0, 'LY-LANGYA-', '2026-10-01 00:00:00', '2026-12-31 23:59:59', 3, 'ALL_REQUIRED', 0, 1);
