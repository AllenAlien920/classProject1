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
    <el-button type="primary" :loading="submitting" :disabled="submitting" @click="submit(false)">提交试卷</el-button>
    <el-button :disabled="submitting" @click="$emit('close')">退出</el-button>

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
import { ref, reactive, computed, onMounted, onUnmounted, watch } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { isExamEnded, isExamStarted, remainingSecondsUntilEnd } from '../utils/examTime'

export default {
  props: ['exam', 'user'],
  emits: ['finished', 'close'],
  setup(props, { emit }) {
    const questions = ref([])
    const answers = reactive({})
    const remaining = ref(600)
    const timer = ref(null)
    const submitting = ref(false)
    const showResult = ref(false)
    const result = reactive({ total: 0, details: [] })

    function parseOptions(opts) {
      try { return JSON.parse(opts) } catch (e) { return [] }
    }
    function optionKey(idx) { return ['A', 'B', 'C', 'D'][idx] || String.fromCharCode(65 + idx) }

    function stopTimer() {
      if (timer.value) {
        clearInterval(timer.value)
        timer.value = null
      }
    }

    function ensureCanEnter() {
      if (!isExamStarted(props.exam)) {
        ElMessage.warning('考试尚未开始')
        emit('close')
        return false
      }
      if (isExamEnded(props.exam)) {
        ElMessage.warning('考试已结束')
        emit('close')
        return false
      }
      return true
    }

    async function loadQuestions() {
      const res = await axios.get('/api/exams/' + props.exam.examId + '/questions')
      questions.value = res.data
      questions.value.forEach((q) => { answers[q.questionId] = null })
    }

    function syncRemainingFromExam() {
      const sec = remainingSecondsUntilEnd(props.exam)
      if (sec != null && sec >= 0) {
        remaining.value = sec
      }
    }

    function startTimer() {
      stopTimer()
      syncRemainingFromExam()
      timer.value = setInterval(() => {
        const sec = remainingSecondsUntilEnd(props.exam)
        if (sec != null) {
          remaining.value = Math.max(0, sec)
          if (sec <= 0) {
            stopTimer()
            submit(true)
          }
          return
        }
        if (isExamEnded(props.exam)) {
          stopTimer()
          submit(true)
          return
        }
        remaining.value -= 1
        if (remaining.value <= 0) {
          stopTimer()
          submit(true)
        }
      }, 1000)
    }

    const minutes = computed(() => String(Math.floor(remaining.value / 60)).padStart(2, '0'))
    const seconds = computed(() => String(remaining.value % 60).padStart(2, '0'))

    async function submit(auto = false) {
      if (submitting.value) return
      if (!isExamStarted(props.exam)) {
        ElMessage.warning('考试尚未开始')
        return
      }
      submitting.value = true
      stopTimer()
      const payload = {
        examId: props.exam.examId,
        userId: props.user ? props.user.userId : null,
        answers: {}
      }
      for (const k in answers) {
        if (answers[k]) payload.answers[k] = answers[k]
      }
      try {
        const res = await axios.post('/api/submitAnswers', payload)
        if (res.data && !res.data.error) {
          result.total = res.data.total
          result.details = res.data.details
          showResult.value = true
          emit('finished', res.data)
          if (auto) ElMessage.info('考试时间到，已自动提交')
        } else {
          ElMessage.error(res.data?.error || '提交失败')
        }
      } catch (e) {
        const msg = e.response?.status === 403
          ? (e.response?.data?.message || '考试已结束，无法提交')
          : '提交失败'
        ElMessage.error(msg)
        if (auto) emit('close')
      } finally {
        submitting.value = false
      }
    }

    async function initExam() {
      if (!ensureCanEnter()) return
      try {
        await loadQuestions()
        if (isExamEnded(props.exam)) {
          await submit(true)
          return
        }
        startTimer()
      } catch (e) {
        const msg = e.response?.status === 403
          ? (e.response?.data?.message || '当前无法进入考试')
          : (e.response?.data?.message || '加载题目失败')
        ElMessage.error(msg)
        emit('close')
      }
    }

    onMounted(() => { initExam() })
    onUnmounted(() => { stopTimer() })
    watch(() => props.exam, () => { initExam() })

    return {
      questions,
      answers,
      parseOptions,
      optionKey,
      submit,
      submitting,
      minutes,
      seconds,
      showResult,
      result
    }
  }
}
</script>

<style scoped>
.question { margin-bottom: 16px }
</style>
