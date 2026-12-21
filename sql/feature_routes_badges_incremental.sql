USE `cz_ich`;

UPDATE `badge`
SET `image` = '/assets/badges/fy-drum.png'
WHERE `id` = 1;

INSERT INTO `route`
(`id`, `code`, `name`, `theme`, `region_id`, `description`, `is_featured`, `status`, `sort`)
VALUES
(4, 'CZ-TC-01', '天长匠心与医药文化线', '天官画、传统技艺与传统医药', 8, '围绕天长天官画、秦栏卤鹅、千秋宴和传统医药内容组织的数字文化路线。', 0, 1, 4),
(5, 'CZ-LA-01', '来安灯舞与地方戏曲线', '传统灯舞、戏曲与地方技艺', 7, '围绕来安洪山戏、手狮灯、秧歌灯和雷官戏曲马灯等内容组织的数字文化路线。', 0, 1, 5),
(6, 'CZ-DY-01', '定远民间音乐与技艺线', '民歌、锣鼓与传统技艺', 9, '围绕定远民歌、九梓锣鼓、池河雪片糕和三和千张等内容组织的数字文化路线。', 0, 1, 6);

INSERT IGNORE INTO `route_stop`
(`id`, `route_id`, `stop_order`, `name`, `address`, `longitude`, `latitude`, `coordinate_source`, `location_precision`, `project_id`, `description`, `source_url`, `completable`, `status`)
VALUES
(4, 4, 1, '天长市文化馆', '安徽省天长市', 119.012585, 32.695081, 'public_web_poi', 'poi', 23, '关联天官画、天长民歌等项目的数字文化节点。', NULL, 1, 1),
(5, 4, 2, '天长传统技艺展示点', '安徽省天长市', 119.004817, 32.667571, 'public_web_poi', 'county', 45, '关联秦栏卤鹅、千秋宴和传统医药等项目的数字文化节点。', NULL, 1, 1),
(6, 5, 1, '来安县文化馆', '安徽省来安县', 118.441913, 32.456067, 'public_web_poi', 'poi', 15, '关联洪山戏、来安灯舞等项目的数字文化节点。', NULL, 1, 1),
(7, 5, 2, '独山乡传统灯舞展示点', '安徽省来安县独山乡', 118.661962, 32.442007, 'public_web_poi', 'approximate', 17, '关联手狮灯、秧歌灯等来安灯舞项目的数字文化节点。', NULL, 1, 1),
(8, 6, 1, '定远县文化馆', '安徽省定远县', 117.691150, 32.529669, 'public_web_poi', 'poi', 50, '关联定远民歌、九梓锣鼓等项目的数字文化节点。', NULL, 1, 1),
(9, 6, 2, '池河镇传统技艺展示点', '安徽省定远县池河镇', 117.945290, 32.521420, 'public_web_poi', 'approximate', 56, '关联池河雪片糕、三和千张等定远传统技艺的数字文化节点。', NULL, 1, 1);

INSERT IGNORE INTO `route_task`
(`id`, `route_id`, `stop_id`, `title`, `task_type`, `content`, `options`, `answer`, `required`, `sort`, `status`)
VALUES
(4, 4, 4, '认识天官画', 'READ', '阅读天官画简介，了解天长传统美术的基本特点。', NULL, NULL, 1, 1, 1),
(5, 4, 5, '了解天长匠心文化', 'READ', '阅读秦栏卤鹅、千秋宴和传统医药相关内容。', NULL, NULL, 1, 2, 1),
(6, 5, 6, '认识来安传统戏曲', 'READ', '阅读洪山戏简介，了解来安传统戏曲。', NULL, NULL, 1, 1, 1),
(7, 5, 7, '认识来安灯舞', 'READ', '阅读手狮灯、秧歌灯等内容，了解来安传统灯舞。', NULL, NULL, 1, 2, 1),
(8, 6, 8, '认识定远民歌', 'READ', '阅读定远民歌与九梓锣鼓简介。', NULL, NULL, 1, 1, 1),
(9, 6, 9, '认识定远传统技艺', 'READ', '阅读池河雪片糕、三和千张等定远传统技艺内容。', NULL, NULL, 1, 2, 1);

INSERT INTO `badge`
(`id`, `code`, `name`, `description`, `image`, `material`, `design_style`, `design_desc`, `rarity`, `limited`, `total_quantity`, `issued_quantity`, `serial_prefix`, `start_time`, `end_time`, `route_id`, `unlock_type`, `unlock_value`, `status`)
VALUES
(2, 'TC-CRAFT', '天长匠心', '完成天长匠心与医药文化线全部必做任务后获得。', '/assets/badges/tc-craft.png', '铜质珐琅', '天官纹样', '以天官画轮廓和鎏金纹样组成，象征天长传统技艺。', '限定', 1, 100, 0, 'TC-CRAFT-', '2026-10-01 00:00:00', '2026-12-31 23:59:59', 4, 'ALL_REQUIRED', 0, 1),
(3, 'LA-LIGHT', '来安灯影', '完成来安灯舞与地方戏曲线全部必做任务后获得。', '/assets/badges/la-light.png', '铜质烤漆', '灯舞剪影', '以花灯与舞者剪影为设计元素，突出来安灯舞。', '限定', 1, 100, 0, 'LA-LIGHT-', '2026-10-01 00:00:00', '2026-12-31 23:59:59', 5, 'ALL_REQUIRED', 0, 1),
(4, 'DY-RHYTHM', '定远鼓韵', '完成定远民间音乐与技艺线全部必做任务后获得。', '/assets/badges/dy-rhythm.png', '黄铜鎏金', '锣鼓韵律', '以鼓、锣和祥云纹样组成，呼应定远民间音乐。', '限定', 1, 100, 0, 'DY-RHYTHM-', '2026-10-01 00:00:00', '2026-12-31 23:59:59', 6, 'ALL_REQUIRED', 0, 1);
