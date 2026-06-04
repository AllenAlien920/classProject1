<template>
  <div v-if="exam">
    <h2>{{ exam.name }}</h2>
    <div style="color: red; font-weight: bold;">倒计时: {{ minutes }}:{{ seconds }}</div>
    <el-divider />
    <div v-for="q in questions" :key="q.questionId" class="question">
      <div><strong>{{ q.questionId }}. {{ q.content }}</strong></div>
      <el-radio-group v-model="answers[q.questionId]">
        <el-radio v-for="(opt, idx) in parseOptions(q.options)" :key="idx" :label="optionKey(idx)">{{ opt }}</el-radio>
      </el-radio-group>
    </div>
    <el-button type="primary" @click="submit">提交试卷</el-button>
    <el-button @click="$emit('close')">退出</el-button>

    <el-dialog v-model="showResult" title="成绩">
      <div style="margin-bottom: 16px;"><strong>总分: {{ result.total }}</strong></div>
      <el-table :data="result.details">
        <el-table-column prop="questionId" label="题目ID"/>
        <el-table-column prop="userAnswer" label="你的答案"/>
        <el-table-column prop="score" label="得分"/>
        <el-table-column prop="correctAnswer" label="正确答案"/>
      </el-table>
      <template #footer>
        <el-button @click="showResult = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import axios from 'axios'

export default {
  props: ['exam', 'user'],
  emits: ['finished','close'],
  setup(props, { emit }) {
    const questions = ref([])
    const answers = reactive({})
    const duration = ref(600) // default 10 minutes
    const remaining = ref(duration.value)
    const timer = ref(null)
    const showResult = ref(false)
    const result = reactive({ total: 0, details: [] })

    function parseOptions(opts) {
      try { return JSON.parse(opts) } catch (e) { return [] }
    }
    function optionKey(idx) { return ['A','B','C','D'][idx] || String.fromCharCode(65+idx) }

    async function loadQuestions() {
      const res = await axios.get('/api/exams/' + props.exam.examId + '/questions')
      questions.value = res.data
      // init answers
      questions.value.forEach(q => { answers[q.questionId] = null })
    }

    function startTimer() {
      // if exam has endTime, compute remaining
      if (props.exam && props.exam.endTime) {
        const end = new Date(props.exam.endTime).getTime()
        const now = Date.now()
        const sec = Math.floor((end - now) / 1000)
        if (sec > 0) remaining.value = sec
      }
      timer.value = setInterval(() => {
        remaining.value -= 1
        if (remaining.value <= 0) { clearInterval(timer.value); submit() }
      }, 1000)
    }

    const minutes = computed(() => String(Math.floor(remaining.value/60)).padStart(2,'0'))
    const seconds = computed(() => String(remaining.value%60).padStart(2,'0'))

    async function submit() {
      const payload = { examId: props.exam.examId, userId: props.user ? props.user.userId : null, answers: {} }
      for (const k in answers) { if (answers[k]) payload.answers[k] = answers[k] }
      const res = await axios.post('/api/submitAnswers', payload)
      if (res.data && !res.data.error) {
        result.total = res.data.total
        result.details = res.data.details
        showResult.value = true
        emit('finished', res.data)
      } else {
        alert('提交失败')
      }
    }

    onMounted(async () => { await loadQuestions(); startTimer() })
    watch(() => props.exam, async () => { await loadQuestions() })
    return { questions, answers, parseOptions, optionKey, submit, minutes, seconds, showResult, result }
  }
}
</script>

<style scoped>
.question { margin-bottom: 16px }
</style>
