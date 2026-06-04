#!/usr/bin/env bash
set -euo pipefail

API_BASE=${API_BASE:-http://localhost:8080}
EXAM_ID=${EXAM_ID:-0}
USER_ID=${USER_ID:-1}

curl_json() {
  curl -sSf "$1"
}

exams=$(curl_json "$API_BASE/api/exams")
if [ -z "$exams" ]; then
  echo "未从 $API_BASE/api/exams 获取到考试列表。请确认后端已启动。" >&2
  exit 1
fi

if [ "$EXAM_ID" -eq 0 ]; then
  EXAM_ID=$(printf '%s' "$exams" | python - <<'PY'
import json,sys
exams=json.load(sys.stdin)
print(exams[-1]['examId'])
PY
)
  echo "自动选择最新考试 ID=$EXAM_ID"
fi

questions=$(curl_json "$API_BASE/api/exams/$EXAM_ID/questions")
if [ -z "$questions" ]; then
  echo "未获取到考试题目。请确认 $API_BASE/api/exams/$EXAM_ID/questions 可访问。" >&2
  exit 1
fi

answers=$(printf '%s' "$questions" | python - <<'PY'
import json,sys
qs=json.load(sys.stdin)
answers={str(q['questionId']): q['answer'] for q in qs if q.get('answer') is not None}
print(json.dumps(answers, ensure_ascii=False))
PY
)

payload=$(python - <<'PY'
import json,sys
examId=int(sys.argv[1])
userId=int(sys.argv[2])
answers=json.loads(sys.argv[3])
print(json.dumps({"examId": examId, "userId": userId, "answers": answers}, ensure_ascii=False))
PY
"$EXAM_ID" "$USER_ID" "$answers"
)

echo "提交考试: examId=$EXAM_ID userId=$USER_ID 答案数=$(printf '%s' "$answers" | python -c 'import json,sys; print(len(json.load(sys.stdin)))')"

curl -sSf -X POST "$API_BASE/api/submitAnswers" \
  -H 'Content-Type: application/json' \
  -d "$payload" | python -m json.tool
