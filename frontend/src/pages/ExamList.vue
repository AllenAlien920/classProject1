<template>
  <div>
    <div v-if="!selected">
      <div style="margin-bottom: 16px; display: flex; gap: 12px; align-items: center; flex-wrap: wrap;">
        <el-button type="primary" @click="loadExams">刷新考试列表</el-button>
        <template v-if="isAdmin">
          <el-button type="success" @click="openExamDialog">创建考试</el-button>
          <el-button type="warning" @click="openQuestionDialog">新建题目</el-button>
          <el-button @click="openAllScoresDialog">全部提交记录</el-button>
        </template>
      </div>

      <el-table :data="exams" style="width: 100%" row-key="examId">
        <el-table-column type="expand" v-if="isAdmin">
          <template #default="{ row }">
            <div style="padding: 8px 16px;">
              <div v-if="!examQuestions[row.examId]?.length" style="color: #909399;">暂无题目</div>
              <ul v-else style="margin: 0; padding-left: 20px;">
                <li v-for="q in examQuestions[row.examId]" :key="q.questionId" style="margin-bottom: 8px;">
                  {{ q.content }}
                  <el-tag size="small" style="margin-left: 8px;">答案 {{ q.answer }}</el-tag>
                  <el-tag size="small" type="info" style="margin-left: 4px;">{{ q.score }} 分</el-tag>
                </li>
              </ul>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="考试名称" />
        <el-table-column label="开始时间" min-width="160">
          <template #default="{ row }">{{ formatTime(row.startTime) }}</template>
        </el-table-column>
        <el-table-column label="结束时间" min-width="160">
          <template #default="{ row }">{{ formatTime(row.endTime) }}</template>
        </el-table-column>
        <el-table-column v-if="isAdmin" label="题目数" width="80">
          <template #default="{ row }">{{ questionCounts[row.examId] ?? '—' }}</template>
        </el-table-column>
        <el-table-column label="操作" :width="isAdmin ? 340 : 120">
          <template #default="{ row }">
            <el-tooltip v-if="!canStartExam(row)" :content="examEnterTip(row)" placement="top">
              <el-button type="success" size="small" disabled>开始</el-button>
            </el-tooltip>
            <el-button v-else type="success" size="small" @click="startExam(row)">开始</el-button>
            <template v-if="isAdmin">
              <el-button type="info" size="small" @click="openEditExamDialog(row)">编辑</el-button>
              <el-button type="primary" size="small" @click="openScoresDialog(row)">成绩</el-button>
              <el-button type="danger" size="small" @click="confirmDeleteExam(row)">删除</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <el-dialog v-model="showExamDialog" :title="examDialogTitle" width="480px" @closed="resetExamForm">
        <el-form label-width="100px">
          <el-form-item label="考试名称" required>
            <el-input v-model="examForm.name" placeholder="输入考试名称" maxlength="100" show-word-limit />
          </el-form-item>
          <el-form-item label="开始时间" required>
            <el-date-picker
              v-model="examForm.startTime"
              type="datetime"
              placeholder="选择开始时间"
              value-format="YYYY-MM-DDTHH:mm:ss"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="结束时间" required>
            <el-date-picker
              v-model="examForm.endTime"
              type="datetime"
              placeholder="选择结束时间"
              value-format="YYYY-MM-DDTHH:mm:ss"
              style="width: 100%"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showExamDialog = false">取消</el-button>
          <el-button type="primary" :loading="submittingExam" @click="submitExam">保存</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="showScoresDialog" :title="scoresDialogTitle" width="800px">
        <el-table v-loading="loadingScores" :data="examScores" style="width: 100%">
          <el-table-column prop="username" label="学生" min-width="100" />
          <el-table-column prop="score" label="总分" width="70" />
          <el-table-column label="提交时间" min-width="160">
            <template #default="{ row }">{{ formatTime(row.submittedAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="openScoreDetail(row)">答题详情</el-button>
              <el-button type="warning" link @click="openScoreEdit(row)">改分</el-button>
              <el-button type="danger" link @click="confirmDeleteScore(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="!loadingScores && !examScores.length" style="color: #909399; text-align: center; padding: 24px;">
          暂无学生提交记录
        </div>
        <template #footer>
          <el-button @click="showScoresDialog = false">关闭</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="showAllScoresDialog" title="全部提交记录" width="900px">
        <el-table v-loading="loadingAllScores" :data="allScores" style="width: 100%">
          <el-table-column prop="examName" label="考试" min-width="120" show-overflow-tooltip />
          <el-table-column prop="username" label="学生" width="100" />
          <el-table-column prop="score" label="总分" width="70" />
          <el-table-column label="提交时间" min-width="160">
            <template #default="{ row }">{{ formatTime(row.submittedAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="openScoreDetail(row)">答题详情</el-button>
              <el-button type="warning" link @click="openScoreEdit(row)">改分</el-button>
              <el-button type="danger" link @click="confirmDeleteScore(row, true)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="!loadingAllScores && !allScores.length" style="color: #909399; text-align: center; padding: 24px;">
          暂无提交记录
        </div>
        <template #footer>
          <el-button @click="showAllScoresDialog = false">关闭</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="showScoreDetailDialog" title="答题详情" width="720px">
        <div v-if="scoreDetail" style="margin-bottom: 12px;">
          <span>学生：<strong>{{ scoreDetail.username }}</strong></span>
          <span v-if="scoreDetail.examName" style="margin-left: 16px;">考试：<strong>{{ scoreDetail.examName }}</strong></span>
          <span style="margin-left: 16px;">总分：<strong>{{ scoreDetail.score }}</strong></span>
          <span style="margin-left: 16px;">提交时间：<strong>{{ formatTime(scoreDetail.submittedAt) }}</strong></span>
        </div>
        <el-table :data="scoreDetail?.details || []" style="width: 100%">
          <el-table-column prop="questionId" label="题号" width="70" />
          <el-table-column prop="content" label="题目" min-width="180" show-overflow-tooltip />
          <el-table-column prop="userAnswer" label="学生答案" width="90" />
          <el-table-column prop="correctAnswer" label="正确答案" width="90" />
          <el-table-column label="得分" width="100">
            <template #default="{ row }">{{ row.score }} / {{ row.maxScore ?? '—' }}</template>
          </el-table-column>
        </el-table>
        <div v-if="scoreDetail && !scoreDetail.details?.length" style="color: #909399; padding: 16px; text-align: center;">
          该记录无答题明细（可能为旧数据）
        </div>
        <template #footer>
          <el-button @click="showScoreDetailDialog = false">关闭</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="showScoreEditDialog" title="修改成绩" width="720px">
        <template v-if="scoreEditForm">
          <el-form label-width="80px">
            <el-form-item label="学生">
              <span>{{ scoreEditForm.username }}</span>
            </el-form-item>
            <el-form-item label="总分">
              <el-input-number v-model="scoreEditForm.score" :min="0" :max="9999" />
            </el-form-item>
          </el-form>
          <p v-if="scoreEditForm.details?.length" style="font-size: 13px; color: #606266; margin: 0 0 8px;">按题改分（修改后总分将自动重算）</p>
          <el-table v-if="scoreEditForm.details?.length" :data="scoreEditForm.details" size="small">
            <el-table-column prop="questionId" label="题号" width="70" />
            <el-table-column prop="content" label="题目" show-overflow-tooltip />
            <el-table-column label="本题得分" width="140">
              <template #default="{ row }">
                <el-input-number v-model="row.score" :min="0" :max="row.maxScore || 100" size="small" @change="recalcEditTotal" />
              </template>
            </el-table-column>
          </el-table>
        </template>
        <template #footer>
          <el-button @click="showScoreEditDialog = false">取消</el-button>
          <el-button type="primary" :loading="savingScore" @click="saveScoreEdit">保存</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="showQuestionDialog" title="新建题目" width="560px" @closed="resetQuestionForm">
        <el-form label-width="100px">
          <el-form-item label="所属考试" required>
            <el-select v-model="questionForm.examId" placeholder="选择考试" style="width: 100%">
              <el-option
                v-for="exam in exams"
                :key="exam.examId"
                :label="exam.name"
                :value="exam.examId"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="题目内容" required>
            <el-input
              v-model="questionForm.content"
              type="textarea"
              :rows="3"
              placeholder="输入题目内容"
            />
          </el-form-item>
          <el-form-item label="选项" required>
            <el-input
              v-model="questionForm.options"
              type="textarea"
              :rows="4"
              placeholder="一行一个选项，例如：&#10;A. 选项一&#10;B. 选项二"
            />
          </el-form-item>
          <el-form-item label="正确答案" required>
            <el-select v-model="questionForm.answer" placeholder="选择答案" style="width: 120px">
              <el-option label="A" value="A" />
              <el-option label="B" value="B" />
              <el-option label="C" value="C" />
              <el-option label="D" value="D" />
            </el-select>
          </el-form-item>
          <el-form-item label="分值" required>
            <el-input-number v-model="questionForm.score" :min="1" :max="100" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showQuestionDialog = false">取消</el-button>
          <el-button type="primary" :loading="submittingQuestion" @click="submitQuestion">保存</el-button>
        </template>
      </el-dialog>
    </div>
    <div v-else>
      <ExamTaking :exam="selected" :user="user" @finished="onFinished" @close="selected = null" />
    </div>
  </div>
</template>

<script>
import axios from 'axios'
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import ExamTaking from './ExamTaking.vue'
import { isExamActive, isExamEnded, isExamStarted } from '../utils/examTime'

export default {
  props: {
    user: { type: Object, default: null }
  },
  components: { ExamTaking },
  setup(props) {
    const exams = ref([])
    const selected = ref(null)
    const showExamDialog = ref(false)
    const showQuestionDialog = ref(false)
    const showScoresDialog = ref(false)
    const showAllScoresDialog = ref(false)
    const scoresDialogTitle = ref('学生成绩')
    const scoresExam = ref(null)
    const examScores = ref([])
    const allScores = ref([])
    const loadingScores = ref(false)
    const loadingAllScores = ref(false)
    const showScoreDetailDialog = ref(false)
    const scoreDetail = ref(null)
    const showScoreEditDialog = ref(false)
    const scoreEditForm = ref(null)
    const savingScore = ref(false)
    const submittingExam = ref(false)
    const submittingQuestion = ref(false)
    const examQuestions = reactive({})
    const questionCounts = reactive({})

    const editingExamId = ref(null)
    const examForm = reactive({ name: '', startTime: '', endTime: '' })
    const examDialogTitle = computed(() => (editingExamId.value ? '编辑考试' : '创建考试'))
    const questionForm = reactive({
      examId: null,
      content: '',
      options: '',
      answer: 'A',
      score: 5
    })

    const isAdmin = computed(() => props.user?.role === 'ADMIN')

    function formatTime(value) {
      if (!value) return '—'
      return String(value).replace('T', ' ').slice(0, 19)
    }

    function toPickerTime(value) {
      if (!value) return ''
      const s = String(value).replace(' ', 'T')
      if (s.length === 16) return `${s}:00`
      return s.slice(0, 19)
    }

    function resetExamForm() {
      editingExamId.value = null
      examForm.name = ''
      examForm.startTime = ''
      examForm.endTime = ''
    }

    function resetQuestionForm() {
      questionForm.examId = null
      questionForm.content = ''
      questionForm.options = ''
      questionForm.answer = 'A'
      questionForm.score = 5
    }

    function openExamDialog() {
      resetExamForm()
      showExamDialog.value = true
    }

    function openEditExamDialog(exam) {
      resetExamForm()
      editingExamId.value = exam.examId
      examForm.name = exam.name
      examForm.startTime = toPickerTime(exam.startTime)
      examForm.endTime = toPickerTime(exam.endTime)
      showExamDialog.value = true
    }

    function openQuestionDialog(examId = null) {
      resetQuestionForm()
      if (examId != null) questionForm.examId = examId
      if (!exams.value.length) {
        ElMessage.warning('请先创建考试')
        return
      }
      showQuestionDialog.value = true
    }

    async function loadQuestionCount(examId) {
      try {
        const { data } = await axios.get(`/api/exams/${examId}/questions`)
        questionCounts[examId] = data.length
        examQuestions[examId] = data
      } catch {
        questionCounts[examId] = 0
        examQuestions[examId] = []
      }
    }

    async function loadExams() {
      try {
        const { data } = await axios.get('/api/exams')
        exams.value = data
        if (isAdmin.value) {
          for (const exam of data) {
            await loadQuestionCount(exam.examId)
          }
        }
      } catch (e) {
        ElMessage.error(e.response?.data?.message || '加载考试列表失败')
      }
    }

    function canStartExam(exam) {
      return isExamActive(exam)
    }

    function examEnterTip(exam) {
      if (!isExamStarted(exam)) {
        return `考试尚未开始，开始时间：${formatTime(exam.startTime)}`
      }
      if (isExamEnded(exam)) {
        return `考试已结束，结束时间：${formatTime(exam.endTime)}`
      }
      return ''
    }

    function startExam(exam) {
      if (!canStartExam(exam)) {
        ElMessage.warning(examEnterTip(exam))
        return
      }
      selected.value = exam
    }

    function onFinished(result) {
      ElMessage.success('考试完成，得分: ' + result.total)
      selected.value = null
    }

    async function submitExam() {
      if (!examForm.name?.trim() || !examForm.startTime || !examForm.endTime) {
        ElMessage.warning('请填写考试名称和时间')
        return
      }
      if (examForm.endTime <= examForm.startTime) {
        ElMessage.warning('结束时间必须晚于开始时间')
        return
      }
      submittingExam.value = true
      const payload = {
        name: examForm.name.trim(),
        startTime: examForm.startTime,
        endTime: examForm.endTime
      }
      try {
        if (editingExamId.value) {
          await axios.put(`/api/exams/${editingExamId.value}`, payload)
          showExamDialog.value = false
          await loadExams()
          ElMessage.success('考试时间已更新')
        } else {
          const { data } = await axios.post('/api/exams', payload)
          showExamDialog.value = false
          await loadExams()
          ElMessage.success('考试已创建')
          openQuestionDialog(data.examId)
        }
      } catch (e) {
        const msg = e.response?.data?.message || e.message
        ElMessage.error(msg || (editingExamId.value ? '更新失败' : '创建考试失败'))
      } finally {
        submittingExam.value = false
      }
    }

    async function reloadExamScores() {
      if (!scoresExam.value) return
      const { data } = await axios.get(`/api/exams/${scoresExam.value.examId}/scores`)
      examScores.value = data
    }

    async function reloadAllScores() {
      const { data } = await axios.get('/api/scores')
      allScores.value = data
    }

    async function openAllScoresDialog() {
      allScores.value = []
      showAllScoresDialog.value = true
      loadingAllScores.value = true
      try {
        await reloadAllScores()
      } catch (e) {
        ElMessage.error(e.response?.data?.message || '加载提交记录失败')
        showAllScoresDialog.value = false
      } finally {
        loadingAllScores.value = false
      }
    }

    async function openScoresDialog(exam) {
      scoresExam.value = exam
      scoresDialogTitle.value = `学生成绩 — ${exam.name}`
      examScores.value = []
      showScoresDialog.value = true
      loadingScores.value = true
      try {
        await reloadExamScores()
      } catch (e) {
        ElMessage.error(e.response?.data?.message || '加载成绩失败')
        showScoresDialog.value = false
      } finally {
        loadingScores.value = false
      }
    }

    async function openScoreDetail(row) {
      try {
        const { data } = await axios.get(`/api/scores/${row.scoreId}`)
        scoreDetail.value = data
        showScoreDetailDialog.value = true
      } catch (e) {
        ElMessage.error(e.response?.data?.message || '加载答题详情失败')
      }
    }

    async function openScoreEdit(row) {
      try {
        const { data } = await axios.get(`/api/scores/${row.scoreId}`)
        scoreEditForm.value = {
          scoreId: data.scoreId,
          username: data.username,
          score: data.score,
          details: (data.details || []).map((d) => ({ ...d }))
        }
        showScoreEditDialog.value = true
      } catch (e) {
        ElMessage.error(e.response?.data?.message || '加载成绩失败')
      }
    }

    function recalcEditTotal() {
      if (!scoreEditForm.value?.details?.length) return
      scoreEditForm.value.score = scoreEditForm.value.details.reduce(
        (sum, d) => sum + (Number(d.score) || 0),
        0
      )
    }

    async function saveScoreEdit() {
      if (!scoreEditForm.value) return
      savingScore.value = true
      try {
        const body = scoreEditForm.value.details?.length
          ? { details: scoreEditForm.value.details }
          : { score: scoreEditForm.value.score }
        await axios.put(`/api/scores/${scoreEditForm.value.scoreId}`, body)
        showScoreEditDialog.value = false
        if (showAllScoresDialog.value) await reloadAllScores()
        if (scoresExam.value && showScoresDialog.value) await reloadExamScores()
        ElMessage.success('成绩已更新')
      } catch (e) {
        ElMessage.error(e.response?.data?.message || '保存失败')
      } finally {
        savingScore.value = false
      }
    }

    async function confirmDeleteScore(row, fromAllList = false) {
      try {
        await ElMessageBox.confirm(
          `确定删除学生「${row.username}」的考试记录？`,
          '删除记录',
          { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
        )
      } catch {
        return
      }
      try {
        await axios.delete(`/api/scores/${row.scoreId}`)
        if (fromAllList || showAllScoresDialog.value) await reloadAllScores()
        if (scoresExam.value && showScoresDialog.value) await reloadExamScores()
        ElMessage.success('记录已删除')
      } catch (e) {
        ElMessage.error(e.response?.data?.message || '删除失败')
      }
    }

    async function confirmDeleteExam(exam) {
      try {
        await ElMessageBox.confirm(
          `确定删除考试「${exam.name}」？关联题目与成绩记录将一并删除。`,
          '删除考试',
          { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
        )
      } catch {
        return
      }
      try {
        await axios.delete(`/api/exams/${exam.examId}`)
        if (selected.value?.examId === exam.examId) selected.value = null
        delete examQuestions[exam.examId]
        delete questionCounts[exam.examId]
        await loadExams()
        ElMessage.success('考试已删除')
      } catch (e) {
        ElMessage.error(e.response?.data?.message || '删除失败')
      }
    }

    async function submitQuestion() {
      if (!questionForm.examId || !questionForm.content?.trim() || !questionForm.options?.trim()) {
        ElMessage.warning('请填写题目所有字段')
        return
      }
      const options = questionForm.options
        .split(/\r?\n/)
        .map((option) => option.trim())
        .filter((option) => option.length > 0)
      if (options.length < 2) {
        ElMessage.warning('请至少填写两个选项')
        return
      }
      submittingQuestion.value = true
      try {
        await axios.post('/api/questions', {
          examId: questionForm.examId,
          content: questionForm.content.trim(),
          options: JSON.stringify(options),
          answer: questionForm.answer,
          score: questionForm.score
        })
        showQuestionDialog.value = false
        await loadQuestionCount(questionForm.examId)
        ElMessage.success('题目已创建')
      } catch (e) {
        ElMessage.error(e.response?.data?.message || e.message || '创建题目失败')
      } finally {
        submittingQuestion.value = false
      }
    }

    watch(
      () => props.user,
      (u) => {
        if (u) loadExams()
      },
      { immediate: true }
    )

    return {
      exams,
      selected,
      isAdmin,
      showExamDialog,
      showQuestionDialog,
      showScoresDialog,
      showAllScoresDialog,
      scoresDialogTitle,
      examScores,
      allScores,
      loadingScores,
      loadingAllScores,
      showScoreDetailDialog,
      scoreDetail,
      showScoreEditDialog,
      scoreEditForm,
      savingScore,
      submittingExam,
      submittingQuestion,
      examForm,
      examDialogTitle,
      questionForm,
      examQuestions,
      questionCounts,
      formatTime,
      loadExams,
      openExamDialog,
      openEditExamDialog,
      openQuestionDialog,
      canStartExam,
      examEnterTip,
      startExam,
      onFinished,
      submitExam,
      submitQuestion,
      openScoresDialog,
      openAllScoresDialog,
      openScoreDetail,
      openScoreEdit,
      recalcEditTotal,
      saveScoreEdit,
      confirmDeleteScore,
      confirmDeleteExam,
      resetExamForm,
      resetQuestionForm
    }
  }
}
</script>
