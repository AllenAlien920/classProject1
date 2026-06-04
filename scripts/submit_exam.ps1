$ApiBaseUrl = "http://localhost:8080"
$ExamId = 0
$UserId = 1

if ($args.Count -ge 1) {
    $ExamId = [int]$args[0]
}
if ($args.Count -ge 2) {
    $UserId = [int]$args[1]
}

Write-Host "API base: $ApiBaseUrl" -ForegroundColor Cyan
Write-Host "ExamId initial: $ExamId" -ForegroundColor Cyan
Write-Host "UserId initial: $UserId" -ForegroundColor Cyan

$exams = Invoke-RestMethod -Uri "$ApiBaseUrl/api/exams" -Method Get -Headers @{ Accept = 'application/json' }
if (-not $exams) {
    Write-Error "Failed to load exams. Ensure backend is running."
    exit 1
}

if ($ExamId -eq 0 -or $ExamId -eq $null) {
    $exam = $exams[-1]
    $ExamId = [int]$exam.examId
    Write-Host "Selected latest exam ID=$ExamId" -ForegroundColor Yellow
} else {
    $exam = $exams | Where-Object { $_.examId -eq $ExamId }
    if (-not $exam) {
        Write-Error "Exam ID=$ExamId not found. Available IDs: $($exams | ForEach-Object { $_.examId } | Sort-Object -Unique -Join ', ')"
        exit 1
    }
}

$questions = Invoke-RestMethod -Uri "$ApiBaseUrl/api/exams/$ExamId/questions" -Method Get -Headers @{ Accept = 'application/json' }
if (-not $questions) {
    Write-Error "Failed to load questions."
    exit 1
}

$answers = @{}
foreach ($q in $questions) {
    if ($null -ne $q.answer) {
        $answers[$q.questionId.ToString()] = $q.answer
    }
}

Write-Host "Extracted $($answers.Keys.Count) answers." -ForegroundColor Green

$payload = @{ examId = $ExamId; userId = $UserId; answers = $answers }
$response = Invoke-RestMethod -Uri "$ApiBaseUrl/api/submitAnswers" -Method Post -ContentType 'application/json' -Body ($payload | ConvertTo-Json -Depth 10)

Write-Host "Submission response:" -ForegroundColor Green
$response | ConvertTo-Json -Depth 10
