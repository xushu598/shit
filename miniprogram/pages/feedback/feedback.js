const { post } = require('../../utils/request')

const QUESTIONS = [
  '我愿意经常使用这个非遗数字导览小程序。',
  '我觉得这个系统使用起来不复杂。',
  '我可以轻松找到想了解的非遗项目。',
  '完成路线任务并获得徽章让我有成就感。',
  '我愿意把这个小程序推荐给其他人。'
]

Page({
  data: {
    questions: QUESTIONS,
    scores: [0, 0, 0, 0, 0],
    submitting: false,
    needLogin: false
  },

  selectScore(e) {
    const { index, value } = e.currentTarget.dataset
    const scores = this.data.scores.slice()
    scores[index] = Number(value)
    this.setData({ scores })
  },

  submit() {
    if (this.data.scores.some((score) => score === 0)) {
      wx.showToast({ title: '请完成全部题目', icon: 'none' })
      return
    }
    if (!wx.getStorageSync('token')) {
      this.setData({ needLogin: true })
      return
    }

    this.setData({ submitting: true })
    const tasks = this.data.questions.map((question, index) => post('/feedback', {
      type: 'SUS',
      question,
      score: this.data.scores[index]
    }))
    Promise.all(tasks).then(() => {
      this.setData({ submitting: false })
      wx.showToast({ title: '反馈已提交', icon: 'success' })
    }).catch(() => {
      this.setData({ submitting: false })
    })
  },

  goLogin() {
    wx.navigateTo({ url: '/pages/login/login' })
  }
})
