$ApiBaseUrl = "http://localhost:8080"
$ExamId = 0
$UserId = 1

if ($args.Count -ge 1) {
    $ExamId = [int]$args[0]
}
if ($args.Count -ge 2) {
    $UserId = [int]$args[1]
}

function Get-JsonResponse([string]$url) {
    Write-Host "GET $url" -ForegroundColor Cyan
    Invoke-RestMethod -Uri $url -Method Get -Headers @{ Accept = 'application/json' }
}

$exams = Get-JsonResponse "$ApiBaseUrl/api/exams"
if (-not $exams) {
    Write-Error "未从 $ApiBaseUrl/api/exams 获取到考试列表。请确认后端已启动。"
    exit 1
}

if ($ExamId -eq 0 -or $ExamId -eq $null) {
    $exam = $exams[-1]
    $ExamId = [int]$exam.examId
    Write-Host "自动选择最新考试 ID=$ExamId" -ForegroundColor Yellow
} else {
    $exam = $exams | Where-Object { $_.examId -eq $ExamId }
    if (-not $exam) {
        Write-Error "考试 ID=$ExamId 未找到。可用考试: $($exams | ForEach-Object { $_.examId } | Sort-Object -Unique -Join ', ')"
        exit 1
    }
}

$questions = Get-JsonResponse "$ApiBaseUrl/api/exams/$ExamId/questions"
if (-not $questions) {
    Write-Error "未获取到考试题目。请确认 /api/exams/$ExamId/questions 可访问。"
    exit 1
}

$answers = @{}
foreach ($q in $questions) {
    if ($null -ne $q.answer) {
        $answers[$q.questionId.ToString()] = $q.answer
    }
}

$payload = [ordered]@{
    examId  = $ExamId
    userId  = $UserId
    answers = $answers
}

Write-Host "提交考试: examId=$ExamId userId=$UserId 答案数量=$($answers.Keys.Count)" -ForegroundColor Green
$response = Invoke-RestMethod -Uri "$ApiBaseUrl/api/submitAnswers" -Method Post -ContentType 'application/json' -Body ($payload | ConvertTo-Json -Depth 10)

Write-Host "--- 提交结果 ---" -ForegroundColor Green
$response | ConvertTo-Json -Depth 10

if ($response.scoreId -ne $null) {
    Write-Host "已生成 scoreId=$($response.scoreId) 总分=$($response.total)" -ForegroundColor Green
}
