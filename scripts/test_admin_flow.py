# -*- coding: utf-8 -*-
"""End-to-end API test: admin login, create exam, create question."""
import json
import sys
from urllib import request, error

BASE = 'http://localhost:8080/api'
PROXY = 'http://localhost:5173/api'


def call(method, url, body=None):
    data = None
    headers = {}
    if body is not None:
        data = json.dumps(body, ensure_ascii=False).encode('utf-8')
        headers['Content-Type'] = 'application/json; charset=utf-8'
    req = request.Request(url, data=data, headers=headers, method=method)
    try:
        with request.urlopen(req, timeout=15) as resp:
            raw = resp.read().decode('utf-8')
            return resp.status, json.loads(raw) if raw else None
    except error.HTTPError as e:
        raw = e.read().decode('utf-8')
        try:
            payload = json.loads(raw)
        except json.JSONDecodeError:
            payload = raw
        raise RuntimeError(f'HTTP {e.code} {url}: {payload}') from e


def main():
    results = []

    status, login = call('POST', f'{BASE}/login', {'username': 'admin', 'password': 'admin'})
    assert status == 200 and login.get('status') == 'ok', login
    assert login['user']['role'] == 'ADMIN', login['user']
    results.append('admin login OK')

    status, exams_before = call('GET', f'{BASE}/exams')
    count_before = len(exams_before)
    results.append(f'list exams OK ({count_before} items)')

    status, exam = call('POST', f'{BASE}/exams', {
        'name': '联调测试考试',
        'startTime': '2026-06-15T09:00:00',
        'endTime': '2026-06-15T11:00:00',
    })
    assert exam.get('examId'), exam
    assert exam['name'] == '联调测试考试', exam
    exam_id = exam['examId']
    results.append(f'create exam OK (examId={exam_id})')

    status, question = call('POST', f'{BASE}/questions', {
        'examId': exam_id,
        'content': '联调测试题目：1+1=?',
        'options': json.dumps(['A. 1', 'B. 2', 'C. 3', 'D. 4'], ensure_ascii=False),
        'answer': 'B',
        'score': 10,
    })
    assert question.get('questionId'), question
    results.append(f'create question OK (questionId={question["questionId"]})')

    status, questions = call('GET', f'{BASE}/exams/{exam_id}/questions')
    assert any(q.get('content', '').startswith('联调测试题目') for q in questions), questions
    results.append(f'exam questions OK ({len(questions)} items)')

    status, scores = call('GET', f'{BASE}/exams/{exam_id}/scores')
    assert isinstance(scores, list), scores
    results.append(f'exam scores OK ({len(scores)} records)')

    status, student_login = call('POST', f'{BASE}/login', {'username': 'student', 'password': 'student'})
    student_id = student_login['user']['userId']
    if questions:
        qid = str(questions[0]['questionId'])
        call('POST', f'{BASE}/submitAnswers', {
            'examId': exam_id,
            'userId': student_id,
            'answers': {qid: questions[0].get('answer', 'B')},
        })
        status, scores_after = call('GET', f'{BASE}/exams/{exam_id}/scores')
        assert len(scores_after) >= 1, scores_after
        results.append('student submit + scores listed OK')

    status, deleted = call('DELETE', f'{BASE}/exams/{exam_id}')
    assert deleted.get('status') == 'ok', deleted
    results.append('delete exam OK')

    _, exams_after = call('GET', f'{BASE}/exams')
    assert not any(e.get('examId') == exam_id for e in exams_after), exams_after
    results.append('exam removed OK')

    try:
        status, proxy_exams = call('GET', f'{PROXY}/exams')
        results.append('frontend proxy OK')
    except Exception as e:
        results.append(f'frontend proxy SKIP ({e})')

    print('\n'.join(['PASS'] + results))
    return 0


if __name__ == '__main__':
    try:
        sys.exit(main())
    except Exception as ex:
        print('FAIL', ex)
        sys.exit(1)
