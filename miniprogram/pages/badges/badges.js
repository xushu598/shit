const { get } = require('../../utils/request')

Page({
  data: {
    badges: [],
    total: 0,
    earned: 0,
    progressPercent: 0,
    points: 0,
    level: 1,
    loading: false,
    needLogin: false
  },

  onShow() {
    this.loadBadges()
  },

  loadBadges() {
    this.setData({ loading: true, needLogin: false })
    get('/badges/collection').then((data) => {
      const items = (data && data.items) || []
      const total = data && data.total ? data.total : items.length
      const earned = data && data.earned ? data.earned : 0
      const progressPercent = total > 0 ? Math.round(earned / total * 100) : 0
      this.setData({
        badges: items,
        total,
        earned,
        progressPercent,
        points: data.points || 0,
        level: data.level || 1,
        loading: false
      })
    }).catch((err) => {
      this.setData({ loading: false })
      if (err && err.code === 401) {
        this.setData({ needLogin: true })
      }
    })
  },

  goLogin() {
    wx.navigateTo({ url: '/pages/login/login' })
  }
})
