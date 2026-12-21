USE `cz_ich`;

-- 官方公开图片封面，仅用于本地演示，作品授权状态待确认。
UPDATE `heritage_project` SET `cover_image` = '/assets/covers/fy-drum-performance.jpg' WHERE `id` = 1 AND (`cover_image` IS NULL OR `cover_image` = '');
UPDATE `heritage_project` SET `cover_image` = '/assets/covers/fengyang-folksong.jpg' WHERE `id` = 2 AND (`cover_image` IS NULL OR `cover_image` = '');
UPDATE `heritage_project` SET `cover_image` = '/assets/covers/duangu-mingguang.jpg' WHERE `id` = 3 AND (`cover_image` IS NULL OR `cover_image` = '');
UPDATE `heritage_project` SET `cover_image` = '/assets/covers/langya-temple-fair.jpg' WHERE `id` = 5 AND (`cover_image` IS NULL OR `cover_image` = '');
UPDATE `heritage_project` SET `cover_image` = '/assets/covers/tianchang-filial-culture.jpg' WHERE `id` = 6 AND (`cover_image` IS NULL OR `cover_image` = '');
UPDATE `heritage_project` SET `cover_image` = '/assets/covers/nanqiao-temple-fair.jpg' WHERE `id` = 7 AND (`cover_image` IS NULL OR `cover_image` = '');
UPDATE `heritage_project` SET `cover_image` = '/assets/covers/zoutaiping-quanjiao.jpg' WHERE `id` = 8 AND (`cover_image` IS NULL OR `cover_image` = '');
UPDATE `heritage_project` SET `cover_image` = '/assets/covers/fengshou-luogu.jpg' WHERE `id` = 9 AND (`cover_image` IS NULL OR `cover_image` = '');
UPDATE `heritage_project` SET `cover_image` = '/assets/covers/quanjiao-folksong.jpg' WHERE `id` = 10 AND (`cover_image` IS NULL OR `cover_image` = '');
UPDATE `heritage_project` SET `cover_image` = '/assets/covers/feng-hua-museum.jpg' WHERE `id` = 24 AND (`cover_image` IS NULL OR `cover_image` = '');
UPDATE `heritage_project` SET `cover_image` = '/assets/covers/chuzhou-papercut-museum.jpg' WHERE `id` = 29 AND (`cover_image` IS NULL OR `cover_image` = '');

UPDATE `route` SET `cover_image` = '/assets/covers/fy-drum-museum.jpg' WHERE `id` = 1 AND (`cover_image` IS NULL OR `cover_image` = '');

INSERT IGNORE INTO `source_reference`
(`id`, `biz_type`, `biz_id`, `title`, `url`, `publisher`, `publish_date`, `access_date`, `confidence`, `license_status`, `capture_path`, `remark`)
VALUES
(47, 'project', 1, '滁州市博物馆·滁州剪纸作品展（二）', 'http://ahczww.com/show/zxzl/2022-10-07/9864.html', '滁州市博物馆', '2022-10-07', '2026-12-22', 'official', 'unverified', '/assets/covers/fy-drum-museum.jpg', '官方展览公开图片，作品授权状态待确认。'),
(48, 'project', 24, '滁州市博物馆·滁州剪纸作品展（二）', 'http://ahczww.com/show/zxzl/2022-10-07/9864.html', '滁州市博物馆', '2022-10-07', '2026-12-22', 'official', 'unverified', '/assets/covers/feng-hua-museum.jpg', '官方展览公开图片，作品授权状态待确认。'),
(49, 'project', 29, '滁州市博物馆·滁州剪纸作品展（二）', 'http://ahczww.com/show/zxzl/2022-10-07/9864.html', '滁州市博物馆', '2022-10-07', '2026-12-22', 'official', 'unverified', '/assets/covers/chuzhou-papercut-museum.jpg', '官方展览公开图片，作品授权状态待确认。'),
(50, 'project', 1, '安徽日报数字报·凤阳花鼓代表性传承人表演', 'https://szb.ahnews.com.cn/jhsb/pad/con/202606/12/c1141186.html', '安徽日报', '2026-06-12', '2026-12-22', 'official', 'unverified', '/assets/covers/fy-drum-performance.jpg', '官方媒体公开报道图片，摄影者见原文，授权状态待确认。'),
(51, 'project', 2, '凤阳县非遗项目授牌仪式暨宣传展示汇演', 'https://fynews.gov.cn/FengyangNews/info.aspx?itemid=38793', '凤阳县人民政府', '2019-12-17', '2026-12-22', 'official', 'unverified', '/assets/covers/fengyang-folksong.jpg', '政府网站公开活动图片，摄影者见原文，授权状态待确认。'),
(52, 'project', 3, '明光非遗文化系列展示——端鼓', 'https://www.mgswhg.com/news_36/321.html', '明光市文化馆', '2020-11-21', '2026-12-22', 'official', 'unverified', '/assets/covers/duangu-mingguang.jpg', '文化馆公开图片，摄影者见原文，授权状态待确认。'),
(53, 'project', 5, '2026年琅琊山庙会盛大启幕', 'https://www.chuzhou.gov.cn/zxzx/tpxw/1112742198.html', '滁州市人民政府', '2026-02-26', '2026-12-22', 'official', 'unverified', '/assets/covers/langya-temple-fair.jpg', '政府网站公开活动图片，摄影者见原文，授权状态待确认。'),
(54, 'project', 6, '第五届“中国·秦栏寿昌文化旅游周”开幕', 'http://photo.chuzhou.cn/2025/1020/517458.shtml', '滁州日报社', '2025-10-20', '2026-12-22', 'media', 'unverified', '/assets/covers/tianchang-filial-culture.jpg', '官方媒体公开报道图片，摄影者见原文，授权状态待确认。'),
(55, 'project', 7, '传统庙会新气象 春耕备耕助振兴', 'https://www.chuzhou.gov.cn/zmcz/czyx/1111748359.html', '滁州市人民政府', '2024-03-15', '2026-12-22', 'official', 'unverified', '/assets/covers/nanqiao-temple-fair.jpg', '政府网站公开活动图片，摄影者见原文，授权状态待确认。'),
(56, 'project', 8, '万人走太平 祈福新一年', 'https://www.chuzhou.gov.cn/zxzx/tpxw/1110490024.html', '滁州市人民政府', '2023-02-07', '2026-12-22', 'official', 'unverified', '/assets/covers/zoutaiping-quanjiao.jpg', '政府网站公开活动图片，摄影者见原文，授权状态待确认。'),
(57, 'project', 9, '花鼓灯大赛闹新春', 'http://photo.chuzhou.cn/2026/0228/522768.shtml', '滁州日报社', '2026-02-28', '2026-12-22', 'media', 'unverified', '/assets/covers/fengshou-luogu.jpg', '官方媒体公开报道图片，摄影者见原文，授权状态待确认。'),
(58, 'project', 10, '传承非遗 乐享暑假', 'http://fashion.chuzhou.cn/2020/0714/421692.shtml', '滁州日报社', '2020-07-14', '2026-12-22', 'media', 'unverified', '/assets/covers/quanjiao-folksong.jpg', '官方媒体公开报道图片，摄影者见原文，授权状态待确认。'),
(59, 'route', 1, '滁州市博物馆·滁州剪纸作品展（二）', 'http://ahczww.com/show/zxzl/2022-10-07/9864.html', '滁州市博物馆', '2022-10-07', '2026-12-22', 'official', 'unverified', '/assets/covers/fy-drum-museum.jpg', '路线封面沿用官方展览公开图片，授权状态待确认。');
