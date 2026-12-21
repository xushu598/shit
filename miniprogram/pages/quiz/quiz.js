const { get, post } = require('../../utils/request')

const LETTERS = ['A', 'B', 'C', 'D', 'E', 'F']

Page({
  data: {
    phase: 'home',        // home 选择难度 / quiz 答题中 / result 结果
    difficulty: null,     // 1/2/3 或 null(全部)
    questions: [],        // 已解析的题目列表（每项 optionList 带 selected 布尔）
    currentIndex: 0,      // 当前题号（从0开始）
    answers: [],          // 数组，answers[i] = 该题用户答案（字母组合）
    loading: false,
    needLogin: false,
    result: null,
    newBadge: null,
    total: 0
  },

  onShow() {
    if (this.data.needLogin && this.data.phase === 'home') {
      this.startQuiz(this.data.difficulty)
    }
  },

  // 选择难度并开始
  onSelectDifficulty(e) {
    const d = e.currentTarget.dataset.difficulty
    const difficulty = d === 'all' ? null : Number(d)
    this.startQuiz(difficulty)
  },

  startQuiz(difficulty) {
    this.setData({ loading: true, needLogin: false, phase: 'home' })
    const params = { count: 10 }
    if (difficulty) params.difficulty = difficulty

    get('/quiz/questions', params).then((data) => {
      if (!data || data.length === 0) {
        wx.showToast({ title: '该难度暂无题目', icon: 'none' })
        this.setData({ loading: false })
        return
      }
      // 解析选项：统一字母 key + selected 布尔（判断题 A=对 B=错）
      const questions = data.map((q) => {
        let rawOptions = []
        try {
          rawOptions = q.options ? JSON.parse(q.options) : []
        } catch (e) {
          rawOptions = []
        }
        const optionList = rawOptions.map((text, i) => ({
          key: LETTERS[i],
          text,
          selected: false
        }))
        return { ...q, optionList }
      })
      this.setData({
        questions,
        total: questions.length,
        currentIndex: 0,
        answers: [],
        difficulty,
        phase: 'quiz',
        result: null,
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
  },

  // 选择选项（当前题）：更新 optionList 的 selected + answers
  onSelect(e) {
    const key = e.currentTarget.dataset.key
    const idx = this.data.currentIndex
    const questions = this.data.questions
    const q = questions[idx]
    if (!q) return

    let newOptionList
    if (q.type === 'multiple') {
      // 多选：toggle 当前点击的选项
      newOptionList = q.optionList.map((opt) =>
        opt.key === key ? { ...opt, selected: !opt.selected } : opt
      )
    } else {
      // 单选 / 判断：只有点击的选项选中
      newOptionList = q.optionList.map((opt) => ({
        ...opt,
        selected: opt.key === key
      }))
    }

    // 更新 questions[idx]
    questions[idx] = { ...q, optionList: newOptionList }

    // 更新 answers[idx]：多选用字母组合，单选/判断用单个字母
    const answers = this.data.answers.slice()
    const selectedKeys = newOptionList.filter((o) => o.selected).map((o) => o.key)
    selectedKeys.sort()
    answers[idx] = selectedKeys.join('')

    this.setData({ questions, answers })
  },

  // 上一题 / 下一题
  onPrev() {
    if (this.data.currentIndex > 0) {
      this.setData({ currentIndex: this.data.currentIndex - 1 })
    }
  },

  onNext() {
    if (this.data.currentIndex < this.data.total - 1) {
      this.setData({ currentIndex: this.data.currentIndex + 1 })
    }
  },

  // 提交答案
  onSubmit() {
    const { questions, answers } = this.data
    // 检查是否全部作答
    const unanswered = questions.findIndex((q, i) => !answers[i])
    if (unanswered > -1) {
      wx.showToast({ title: `第 ${unanswered + 1} 题未作答`, icon: 'none' })
      return
    }

    const submitAnswers = questions.map((q, i) => {
      let userAnswer = answers[i] || ''
      // 判断题：A -> 对, B -> 错
      if (q.type === 'judge') {
        userAnswer = userAnswer === 'A' ? '对' : userAnswer === 'B' ? '错' : ''
      }
      return { questionId: q.id, userAnswer }
    })

    post('/quiz/submit', { answers: submitAnswers }).then((result) => {
      const reviewItems = (result.items || []).map((item) => {
        const question = questions.find((q) => q.id === item.questionId)
        return {
          ...item,
          content: question ? question.content : '',
          userText: this.formatUserAnswer(question, item.userAnswer)
        }
      })
      this.setData({
        phase: 'result',
        result: { ...result, reviewItems },
        newBadge: result.newBadge || null
      })
      wx.showToast({ title: `得分 ${result.score}`, icon: 'none' })
    }).catch(() => {})
  },

  formatUserAnswer(question, answer) {
    if (!question || !answer) return answer || ''
    const selected = question.optionList
      .filter((opt) => answer.indexOf(opt.key) > -1)
      .map((opt) => `${opt.key}.${opt.text}`)
    return selected.length ? selected.join('；') : answer
  },

  // 再来一次
  onRetry() {
    this.setData({
      phase: 'home',
      questions: [],
      answers: [],
      result: null,
      newBadge: null,
      currentIndex: 0
    })
  }
})
