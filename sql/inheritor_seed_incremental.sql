USE `cz_ich`;

-- 补充部分未收录项目，便于关联传承人。
INSERT IGNORE INTO `heritage_project`
(`id`, `name`, `category_id`, `region_id`, `level`, `batch`, `protection_unit`, `description`, `status`)
VALUES
(65, '水口十番锣鼓', 2, 7, '市级', NULL, NULL, '来安县水口一带的传统锣鼓音乐，需官方逐项核验。', 1),
(66, '潘村农庄丰收锣鼓', 2, 6, '市级', NULL, NULL, '明光潘村一带的传统锣鼓音乐，需官方逐项核验。', 1),
(67, '章广吹打乐', 2, 5, '市级', NULL, NULL, '南谯区章广一带的传统吹打乐，需官方逐项核验。', 1),
(68, '荷花灯', 3, 3, '市级', NULL, NULL, '全椒县传统灯舞，需官方逐项核验。', 1),
(69, '南曹双龙', 3, 6, '市级', NULL, NULL, '明光南曹一带的传统龙舞，需官方逐项核验。', 1),
(70, '小磨麻油制作技艺', 8, 9, '市级', NULL, NULL, '定远地方小磨麻油制作技艺，需官方逐项核验。', 1),
(71, '儒林根雕技艺', 8, 3, '市级', NULL, NULL, '全椒地方根雕制作技艺，需官方逐项核验。', 1),
(72, '定远卤鹅制作技艺', 8, 9, '市级', NULL, NULL, '定远地方卤鹅制作技艺，需官方逐项核验。', 1),
(73, '明光魏氏艾草制品制作技艺', 9, 6, '市级', NULL, NULL, '明光地方艾草制品制作技艺，需官方逐项核验。', 1),
(74, '滁州撂石锁', 6, 4, '市级', NULL, NULL, '滁州琅琊区传统体育游艺项目，需官方逐项核验。', 1);

-- 国家级、省级推荐、第五批市级及补助表去重后的传承人。
-- 性别、出生年份、照片和联系方式未在原始材料中核实，统一留空。
INSERT IGNORE INTO `inheritor`
(`id`, `name`, `gender`, `birth_year`, `level`, `heritage_project_id`, `region_id`, `biography`, `avatar`, `status`)
VALUES
(1, '孙凤城', 0, NULL, '国家级', 1, 2, NULL, NULL, 1),
(2, '欧家玲', 0, NULL, '国家级', 2, 2, NULL, NULL, 1),
(3, '穆星', 0, NULL, '省级', 2, 2, NULL, NULL, 1),
(4, '周熙婷', 0, NULL, '省级', 2, 4, NULL, NULL, 1),
(5, '王艳', 0, NULL, '省级', 10, 3, NULL, NULL, 1),
(6, '高静', 0, NULL, '省级', 1, 4, NULL, NULL, 1),
(7, '葛强凤', 0, NULL, '省级', 1, 2, NULL, NULL, 1),
(8, '邓凡兰', 0, NULL, '省级', 1, 2, NULL, NULL, 1),
(9, '熊观霞', 0, NULL, '省级', 1, 2, NULL, NULL, 1),
(10, '朱咏梅', 0, NULL, '省级', 29, 6, NULL, NULL, 1),
(11, '陈海珍', 0, NULL, '省级', 24, 2, NULL, NULL, 1),
(12, '杨宗菊', 0, NULL, '省级', 15, 7, NULL, NULL, 1),
(13, '李登霞', 0, NULL, '省级', 16, 2, NULL, NULL, 1),
(14, '姚运田', 0, NULL, '市级', 13, 9, NULL, NULL, 1),
(15, '张翘', 0, NULL, '市级', 65, 7, NULL, NULL, 1),
(16, '张店良', 0, NULL, '市级', 66, 6, NULL, NULL, 1),
(17, '毕世华', 0, NULL, '市级', 67, 5, NULL, NULL, 1),
(18, '张井洋', 0, NULL, '市级', 12, 2, NULL, NULL, 1),
(19, '王整财', 0, NULL, '市级', 12, 2, NULL, NULL, 1),
(20, '王克美', 0, NULL, '市级', 47, 8, NULL, NULL, 1),
(21, '杨华刚', 0, NULL, '市级', 18, 9, NULL, NULL, 1),
(22, '孙萍', 0, NULL, '市级', 68, 3, NULL, NULL, 1),
(23, '颜眉洁', 0, NULL, '市级', 28, 7, NULL, NULL, 1),
(24, '李光金', 0, NULL, '市级', 22, 7, NULL, NULL, 1),
(25, '范用明', 0, NULL, '市级', 69, 6, NULL, NULL, 1),
(26, '唐家善', 0, NULL, '市级', 29, 2, NULL, NULL, 1),
(27, '张玲', 0, NULL, '市级', 29, 9, NULL, NULL, 1),
(28, '杨菲', 0, NULL, '市级', 29, 6, NULL, NULL, 1),
(29, '刘晓翠', 0, NULL, '市级', 25, 5, NULL, NULL, 1),
(30, '尹成飞', 0, NULL, '市级', 39, 3, NULL, NULL, 1),
(31, '马家山', 0, NULL, '市级', 39, 2, NULL, NULL, 1),
(32, '马光德', 0, NULL, '市级', 70, 9, NULL, NULL, 1),
(33, '史松涛', 0, NULL, '市级', 71, 3, NULL, NULL, 1),
(34, '王远', 0, NULL, '市级', 72, 9, NULL, NULL, 1),
(35, '葛家兵', 0, NULL, '市级', 48, 8, NULL, NULL, 1),
(36, '巨良方', 0, NULL, '市级', 40, 2, NULL, NULL, 1),
(37, '李付磊', 0, NULL, '市级', 27, 6, NULL, NULL, 1),
(38, '魏升', 0, NULL, '市级', 73, 6, NULL, NULL, 1),
(39, '尹树桐', 0, NULL, '市级', 49, 8, NULL, NULL, 1),
(40, '付冰', 0, NULL, '市级', 74, 4, NULL, NULL, 1),
(41, '何吉平', 0, NULL, '市级', 41, 2, NULL, NULL, 1),
(42, '孙丽娜', 0, NULL, '市级', 1, 2, NULL, NULL, 1),
(43, '王学武', 0, NULL, '市级', 2, 2, NULL, NULL, 1),
(44, '任传奇', 0, NULL, '市级', 2, 2, NULL, NULL, 1),
(45, '刘云刚', 0, NULL, '市级', 24, 2, NULL, NULL, 1),
(46, '王新华', 0, NULL, '市级', 16, 2, NULL, NULL, 1),
(47, '钱中华', 0, NULL, '市级', 32, 2, NULL, NULL, 1),
(48, '许良美', 0, NULL, '市级', 36, 2, NULL, NULL, 1),
(49, '胡家云', 0, NULL, '市级', 36, 2, NULL, NULL, 1),
(50, '姚登兆', 0, NULL, '市级', 37, 2, NULL, NULL, 1),
(51, '罗树伦', 0, NULL, '市级', 38, 2, NULL, NULL, 1),
(52, '朱元良', 0, NULL, '市级', 6, 8, NULL, NULL, 1),
(53, '张永朝', 0, NULL, '市级', 23, 8, NULL, NULL, 1),
(54, '后学田', 0, NULL, '市级', 23, 8, NULL, NULL, 1),
(55, '张春根', 0, NULL, '市级', 26, 8, NULL, NULL, 1),
(56, '金利财', 0, NULL, '市级', 45, 8, NULL, NULL, 1),
(57, '何镔', 0, NULL, '市级', 46, 8, NULL, NULL, 1);

-- 补充项目来源与传承人批次来源。传承人批次以用户提供的公示/补助表为准，待官方最终核验。
INSERT IGNORE INTO `source_reference`
(`id`, `biz_type`, `biz_id`, `title`, `url`, `publisher`, `publish_date`, `access_date`, `confidence`, `license_status`, `capture_path`, `remark`)
VALUES
(36, 'project', 65, '滁州传承人公示中出现的项目补充', NULL, '待核验', NULL, '2026-10-23', 'unverified', 'unverified', NULL, '由传承人公示材料反推项目名称，待官方逐项核验。'),
(37, 'project', 66, '滁州传承人公示中出现的项目补充', NULL, '待核验', NULL, '2026-10-23', 'unverified', 'unverified', NULL, '由传承人公示材料反推项目名称，待官方逐项核验。'),
(38, 'project', 67, '滁州传承人公示中出现的项目补充', NULL, '待核验', NULL, '2026-10-23', 'unverified', 'unverified', NULL, '由传承人公示材料反推项目名称，待官方逐项核验。'),
(39, 'project', 68, '滁州传承人公示中出现的项目补充', NULL, '待核验', NULL, '2026-10-23', 'unverified', 'unverified', NULL, '由传承人公示材料反推项目名称，待官方逐项核验。'),
(40, 'project', 69, '滁州传承人公示中出现的项目补充', NULL, '待核验', NULL, '2026-10-23', 'unverified', 'unverified', NULL, '由传承人公示材料反推项目名称，待官方逐项核验。'),
(41, 'project', 70, '滁州传承人公示中出现的项目补充', NULL, '待核验', NULL, '2026-10-23', 'unverified', 'unverified', NULL, '由传承人公示材料反推项目名称，待官方逐项核验。'),
(42, 'project', 71, '滁州传承人公示中出现的项目补充', NULL, '待核验', NULL, '2026-10-23', 'unverified', 'unverified', NULL, '由传承人公示材料反推项目名称，待官方逐项核验。'),
(43, 'project', 72, '滁州传承人公示中出现的项目补充', NULL, '待核验', NULL, '2026-10-23', 'unverified', 'unverified', NULL, '由传承人公示材料反推项目名称，待官方逐项核验。'),
(44, 'project', 73, '滁州传承人公示中出现的项目补充', NULL, '待核验', NULL, '2026-10-23', 'unverified', 'unverified', NULL, '由传承人公示材料反推项目名称，待官方逐项核验。'),
(45, 'project', 74, '滁州传承人公示中出现的项目补充', NULL, '待核验', NULL, '2026-10-23', 'unverified', 'unverified', NULL, '由传承人公示材料反推项目名称，待官方逐项核验。'),
(46, 'inheritor', 0, '滁州国家级/省级/市级传承人公示与补助信息', NULL, '待核验', NULL, '2026-10-23', 'unverified', 'unverified', NULL, '用户提供的2023/2024传承人公示及补助名单，去重后入库，待官方最终核验。');
