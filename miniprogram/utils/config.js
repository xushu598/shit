// 后端服务地址。
// 当前为电脑局域网 IP，开发工具和同一 Wi-Fi 下的真机均可访问。
// 若电脑 IP 变化，请改为新的局域网 IP 或已备案 HTTPS 域名。
const DEFAULT_BASE_URL = 'http://127.0.0.1:8081'

// 酒店地图能力配置。
// 当前只做“打开地图导航”，不调用 WebService，因此无需强制 Key。
// 若后续接入周边搜索或路径规划，可改为高德/腾讯 Key 并补充请求域名。
const HOTEL_MAP_PROVIDER = 'tencent'
const HOTEL_MAP_KEY = ''

module.exports = {
  DEFAULT_BASE_URL,
  HOTEL_MAP_PROVIDER,
  HOTEL_MAP_KEY
}
