const { get, post, del } = require('../../utils/request')

Page({
  data: {
    hotels: [],
    routes: [],
    keyword: '',
    routeId: null,
    loading: false,
    needLogin: false
  },

  onShow() {
    this.loadRoutes()
    this.loadHotels()
  },

  loadRoutes() {
    get('/routes').then((data) => {
      this.setData({ routes: data || [] })
    }).catch(() => {})
  },

  loadHotels() {
    this.setData({ loading: true, needLogin: false })
    const params = {}
    if (this.data.keyword) {
      params.keyword = this.data.keyword
    }
    if (this.data.routeId) {
      params.routeId = this.data.routeId
    }
    get('/hotels/search', params).then((data) => {
      this.setData({ hotels: data || [], loading: false })
    }).catch((err) => {
      this.setData({ loading: false })
      if (err && err.code === 401) {
        this.setData({ needLogin: true })
      }
    })
  },

  onSearchInput(e) {
    this.setData({ keyword: e.detail.value })
  },

  onSearchConfirm() {
    this.loadHotels()
  },

  onSelectRoute(e) {
    const routeId = e.currentTarget.dataset.id || null
    this.setData({ routeId })
    this.loadHotels()
  },

  openHotel(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/hotel-detail/hotel-detail?id=${id}` })
  },

  openOrders() {
    wx.navigateTo({ url: '/pages/hotel-orders/hotel-orders' })
  },

  toggleSubscribe(e) {
    if (!wx.getStorageSync('token')) {
      this.setData({ needLogin: true })
      return
    }

    const { id, subscribed } = e.currentTarget.dataset
    const isSubscribed = subscribed === true || subscribed === 'true'
    const request = isSubscribed ? del(`/hotels/${id}/subscribe`) : post(`/hotels/${id}/subscribe`, {})
    request.then(() => {
      wx.showToast({
        title: isSubscribed ? '已取消订阅' : '订阅成功',
        icon: 'none'
      })
      this.loadHotels()
    }).catch(() => {})
  },

  goLogin() {
    wx.navigateTo({ url: '/pages/login/login' })
  }
})
