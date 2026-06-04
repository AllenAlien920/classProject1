export function parseExamDateTime(value) {
  if (!value) return null
  const d = new Date(String(value).replace(' ', 'T'))
  return Number.isNaN(d.getTime()) ? null : d
}

export function isExamStarted(exam) {
  const start = parseExamDateTime(exam?.startTime)
  if (!start) return true
  return Date.now() >= start.getTime()
}

export function isExamEnded(exam) {
  const end = parseExamDateTime(exam?.endTime)
  if (!end) return false
  return Date.now() >= end.getTime()
}

/** 在考试时间窗口内：已开始且未结束 */
export function isExamActive(exam) {
  return isExamStarted(exam) && !isExamEnded(exam)
}

export function remainingSecondsUntilEnd(exam) {
  const end = parseExamDateTime(exam?.endTime)
  if (!end) return null
  return Math.floor((end.getTime() - Date.now()) / 1000)
}
