INSERT INTO exam (name, start_time, end_time) VALUES ('示例考试2', NOW(), DATE_ADD(NOW(), INTERVAL 20 MINUTE));
INSERT INTO question (content, options, answer, score) VALUES
('示例题：Java 的主要特性是？', '["A. 面向对象","B. 面向过程","C. 函数式","D. 逻辑式"]', 'A', 5),
('示例题：HTTP 的默认端口是？', '["A. 80","B. 443","C. 8080","D. 21"]', 'A', 5),
('示例题：Vue 是哪个版本是组合式 API 的正式支持？', '["A. 2.x","B. 3.x","C. 1.x","D. 4.x"]', 'B', 5);
