-- Seed sample data only; do not delete user-created exams on restart
INSERT INTO `exam` (exam_id, name, start_time, end_time) VALUES
(1, '示例考试1', NOW(), DATE_ADD(NOW(), INTERVAL 30 MINUTE))
ON DUPLICATE KEY UPDATE name = '示例考试1';

INSERT INTO `question` (question_id, exam_id, content, options, answer, score) VALUES
(1, 1, '下列哪个是 Java 的输入输出包？', '["A. java.io","B. java.net","C. java.util","D. java.sql"]', 'A', 5),
(2, 1, 'HTML 的全称是？', '["A. HyperText Markup Language","B. HighText Machine Language","C. Hyperlink Markup Language","D. None"]', 'A', 5),
(3, 1, 'CSS 用于？', '["A. 页面结构","B. 页面样式","C. 数据库管理","D. 后端编程"]', 'B', 5)
ON DUPLICATE KEY UPDATE
  exam_id = VALUES(exam_id),
  content = VALUES(content),
  options = VALUES(options),
  answer = VALUES(answer),
  score = VALUES(score);

INSERT INTO `user` (user_id, username, password, role) VALUES
(1, 'admin', 'admin', 'ADMIN'),
(2, 'student', 'student', 'USER'),
(3, 'examadmin', 'admin123', 'ADMIN')
ON DUPLICATE KEY UPDATE
  username = VALUES(username),
  role = VALUES(role);
