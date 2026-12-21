const { get, post } = require('../../utils/request')

Page({
  data: {
    routeId: null,
    route: null,
    progress: null,
    loggedIn: false,
    markers: [],
    mapCenter: null,
    badgeOverlay: null,
    selectedAnswers: {},
    submitting: false,
    loading: false,
    _reloadOnShow: false
  },

  onLoad(options) {
    this.setData({
      routeId: Number(options.id),
      loggedIn: !!wx.getStorageSync('token')
    })
    this.loadDetail()
  },

  onShow() {
    const loggedIn = !!wx.getStorageSync('token')
    if (this.data.routeId && this.data._reloadOnShow) {
      this.setData({ _reloadOnShow: false, loggedIn })
      this.loadDetail()
    } else if (loggedIn !== this.data.loggedIn) {
      this.setData({ loggedIn })
    }
  },

  loadDetail() {
    if (!this.data.routeId) return
    this.setData({ loading: true })

    const detailRequest = get(`/routes/${this.data.routeId}`)
    const progressRequest = this.data.loggedIn
      ? get(`/routes/${this.data.routeId}/progress`).catch((err) => {
          if (err && err.code === 401) {
            this.setData({ loggedIn: false })
          }
          return null
        })
      : Promise.resolve(null)

    Promise.all([detailRequest, progressRequest])
      .then(([detail, progress]) => {
        const decorated = this.decorateRoute(detail, progress)
        this.setData({
          route: decorated,
          progress,
          markers: decorated.markers,
          mapCenter: decorated.mapCenter,
          loading: false
        })
      })
      .catch(() => {
        this.setData({ loading: false })
      })
  },

  decorateRoute(route, progress) {
    if (!route || !route.stops) return route
    const completedTaskIds = new Set(
      progress && progress.completedTaskIds ? progress.completedTaskIds : []
    )
    const markers = route.stops
      .filter((stop) => this.isValidCoordinate(stop))
      .map((stop) => ({
        id: Number(stop.id),
        latitude: Number(stop.latitude),
        longitude: Number(stop.longitude),
        title: stop.name,
        callout: {
          content: stop.name,
          color: '#a9362d',
          fontSize: 13,
          borderRadius: 6,
          padding: 8,
          display: 'ALWAYS'
        }
      }))
    const firstStop = markers[0]
    const mapCenter = firstStop
      ? { latitude: firstStop.latitude, longitude: firstStop.longitude }
      : null

    return {
      ...route,
      markers,
      mapCenter,
      badges: route.badges || [],
      stops: route.stops.map((stop) => ({
        ...stop,
        tasks: (stop.tasks || []).map((task) => ({
          ...task,
          completed: completedTaskIds.has(task.id),
          optionList: this.parseOptions(task.options)
        }))
      }))
    }
  },

  isValidCoordinate(stop) {
    if (!stop) return false
    const longitude = Number(stop.longitude)
    const latitude = Number(stop.latitude)
    return Number.isFinite(longitude)
      && Number.isFinite(latitude)
      && longitude > 0
      && latitude > 0
  },

  parseOptions(options) {
    if (!options) return []
    try {
      const list = JSON.parse(options)
      const labels = ['A', 'B', 'C', 'D', 'E', 'F']
      return list.map((label, index) => ({
        key: labels[index] || String(index),
        label
      }))
    } catch (e) {
      return []
    }
  },

  selectAnswer(e) {
    const { taskId, value } = e.currentTarget.dataset
    this.setData({ [`selectedAnswers.${taskId}`]: value })
  },

  completeRead(e) {
    const { stopId, taskId } = e.currentTarget.dataset
    this.completeTask(stopId, taskId, '')
  },

  submitQuiz(e) {
    const { stopId, taskId } = e.currentTarget.dataset
    const answer = this.data.selectedAnswers[taskId]
    if (!answer) {
      wx.showToast({ title: '请先选择答案', icon: 'none' })
      return
    }
    this.completeTask(stopId, taskId, answer)
  },

  completeTask(stopId, taskId, answer) {
    if (!this.data.loggedIn) {
      this.goLogin()
      return
    }
    if (this.data.submitting) return

    this.setData({ submitting: true })
    post(`/routes/${this.data.routeId}/progress`, {
      routeId: this.data.routeId,
      stopId,
      taskId,
      answer,
      progressType: 'ONLINE_TASK'
    }).then((result) => {
      this.setData({ submitting: false })
      if (result && result.earnedBadge) {
        const badge = (result.newlyEarnedBadges || [])[0] || {}
        this.setData({
          badgeOverlay: {
            name: badge.name || '数字徽章',
            image: badge.image || ''
          }
        })
      } else {
        wx.showToast({ title: '任务完成', icon: 'success' })
      }
      this.loadDetail()
    }).catch(() => {
      this.setData({ submitting: false })
    })
  },

  closeBadgeOverlay() {
    this.setData({ badgeOverlay: null })
  },

  copySource(e) {
    const url = e.currentTarget.dataset.url
    if (!url) return
    wx.setClipboardData({
      data: url,
      success: () => {
        wx.showToast({ title: '来源链接已复制', icon: 'none' })
      }
    })
  },

  openLocation(e) {
    const { stopId } = e.currentTarget.dataset
    const stop = this.data.route.stops.find((item) => Number(item.id) === Number(stopId))
    if (!stop || !this.isValidCoordinate(stop)) return

    wx.openLocation({
      latitude: Number(stop.latitude),
      longitude: Number(stop.longitude),
      name: stop.name,
      address: stop.address || '',
      scale: 16
    })
  },

  onMarkerTap(e) {
    const markerId = e.detail && e.detail.markerId
    const index = this.data.markers.findIndex((item) => item.id === markerId)
    if (index < 0) return
    wx.pageScrollTo({
      selector: `#stop-${markerId}`,
      duration: 300
    })
  },

  goLogin() {
    this.setData({ _reloadOnShow: true })
    wx.navigateTo({ url: '/pages/login/login' })
  },

  onShareAppMessage() {
    const route = this.data.route
    return {
      title: route ? `滁州非遗路线 · ${route.name}` : '滁州非遗主题路线',
      path: `/pages/route-detail/route-detail?id=${this.data.routeId || ''}`
    }
  }
})
