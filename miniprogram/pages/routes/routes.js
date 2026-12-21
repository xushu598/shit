const { get } = require('../../utils/request')

Page({
  data: {
    routes: [],
    loading: false
  },

  onShow() {
    this.loadRoutes()
  },

  loadRoutes() {
    this.setData({ loading: true })
    get('/routes').then((data) => {
      this.setData({ routes: data || [], loading: false })
    }).catch(() => {
      this.setData({ loading: false })
    })
  },

  openRoute(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/route-detail/route-detail?id=${id}` })
  }
})
