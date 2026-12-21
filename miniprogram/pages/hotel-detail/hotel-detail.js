const { get, post } = require('../../utils/request')

Page({
  data: {
    id: null,
    hotel: null,
    rooms: [],
    selectedRoomId: null,
    selectedRoom: null,
    checkIn: '',
    checkOut: '',
    roomCount: 1,
    guestName: '',
    guestPhone: '',
    remark: '',
    totalPrice: 0,
    submitting: false
  },

  onLoad(options) {
    const id = Number(options.id)
    this.setData({ id })
    this.loadDetail(id)
  },

  loadDetail(id) {
    get(`/hotels/${id}`).then((data) => {
      this.setData({ hotel: data, rooms: data.rooms || [] })
      wx.setNavigationBarTitle({ title: data.name || '非遗主题住宿' })
    }).catch(() => {})
  },

  onCheckInChange(e) {
    this.setData({ checkIn: e.detail.value })
    this.recalc()
  },

  onCheckOutChange(e) {
    this.setData({ checkOut: e.detail.value })
    this.recalc()
  },

  onSelectRoom(e) {
    const id = Number(e.currentTarget.dataset.id)
    const selectedRoom = this.data.rooms.find((room) => room.id === id) || null
    this.setData({ selectedRoomId: id, selectedRoom })
    this.recalc()
  },

  onRoomCountChange(e) {
    this.setData({ roomCount: Number(e.detail.value) || 1 })
    this.recalc()
  },

  onInput(e) {
    const field = e.currentTarget.dataset.field
    this.setData({ [field]: e.detail.value })
  },

  recalc() {
    const { checkIn, checkOut, selectedRoom, roomCount } = this.data
    if (!checkIn || !checkOut || !selectedRoom) {
      this.setData({ totalPrice: 0 })
      return
    }
    const start = new Date(checkIn.replace(/-/g, '/'))
    const end = new Date(checkOut.replace(/-/g, '/'))
    const nights = Math.round((end.getTime() - start.getTime()) / 86400000)
    if (nights > 0) {
      this.setData({ totalPrice: Number(selectedRoom.price) * nights * roomCount })
    } else {
      this.setData({ totalPrice: 0 })
    }
  },

  submit() {
    if (!wx.getStorageSync('token')) {
      wx.navigateTo({ url: '/pages/login/login' })
      return
    }
    const { hotel, selectedRoomId, checkIn, checkOut, roomCount, guestName, guestPhone, remark } = this.data
    if (!selectedRoomId) {
      wx.showToast({ title: '请选择房型', icon: 'none' })
      return
    }
    if (!checkIn || !checkOut) {
      wx.showToast({ title: '请选择入住和离店日期', icon: 'none' })
      return
    }
    if (!guestName || !guestPhone) {
      wx.showToast({ title: '请填写入住人和联系电话', icon: 'none' })
      return
    }

    this.setData({ submitting: true })
    post('/hotel-orders', {
      hotelId: hotel.id,
      roomId: selectedRoomId,
      checkIn,
      checkOut,
      roomCount,
      guestName,
      guestPhone,
      remark
    }).then(() => {
      this.setData({ submitting: false })
      wx.showToast({ title: '已提交预订意向', icon: 'success' })
      setTimeout(() => {
        wx.redirectTo({ url: '/pages/hotel-orders/hotel-orders' })
      }, 600)
    }).catch(() => {
      this.setData({ submitting: false })
    })
  },

  openOrders() {
    wx.navigateTo({ url: '/pages/hotel-orders/hotel-orders' })
  }
})
