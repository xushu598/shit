// 统一请求封装
const app = getApp()

// 后端接口前缀
const API_PREFIX = '/api'

function request(options) {
  return new Promise((resolve, reject) => {
    const token = app.globalData.token || wx.getStorageSync('token')
    const data = {}
    Object.keys(options.data || {}).forEach((key) => {
      if (options.data[key] !== undefined) {
        data[key] = options.data[key]
      }
    })
    wx.request({
      url: app.globalData.baseUrl + API_PREFIX + options.url,
      method: options.method || 'GET',
      data,
      timeout: options.timeout || 10000,
      header: {
        'Content-Type': 'application/json',
        Authorization: token ? 'Bearer ' + token : ''
      },
      success(res) {
        const body = res.data
        if (res.statusCode === 401 || (body && body.code === 401)) {
          app.globalData.token = ''
          app.globalData.userInfo = null
          wx.removeStorageSync('token')
          wx.showToast({ title: '请先登录', icon: 'none' })
          reject(body || { code: 401, message: '未登录或登录已过期' })
          return
        }

        if (res.statusCode === 403 || (body && body.code === 403)) {
          wx.showToast({ title: (body && body.message) || '无权限访问', icon: 'none' })
          reject(body || { code: 403, message: '无权限访问' })
          return
        }

        if (body && body.code === 200) {
          resolve(body.data)
        } else {
          wx.showToast({
            title: (body && body.message) || '请求失败',
            icon: 'none'
          })
          reject(body)
        }
      },
      fail(err) {
        const title = err && err.errMsg && err.errMsg.indexOf('timeout') >= 0
          ? '请求超时'
          : '网络错误'
        wx.showToast({ title, icon: 'none' })
        console.error('wx.request failed:', options.url, err)
        reject(err)
      }
    })
  })
}

module.exports = {
  get(url, data) {
    return request({ url, method: 'GET', data })
  },
  post(url, data) {
    return request({ url, method: 'POST', data })
  },
  del(url) {
    return request({ url, method: 'DELETE' })
  },
  setBaseUrl(baseUrl) {
    app.globalData.baseUrl = baseUrl
    wx.setStorageSync('apiBaseUrl', baseUrl)
  }
}
