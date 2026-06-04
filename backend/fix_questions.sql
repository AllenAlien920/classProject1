UPDATE exam SET name='示例考试' WHERE exam_id=1;

UPDATE question SET content='下列哪个是 Java 的输入输出包？', options='["A. java.io","B. java.net","C. java.util","D. java.sql"]', answer='A', score=5 WHERE question_id=1;

UPDATE question SET content='HTML 的全称是？', options='["A. HyperText Markup Language","B. HighText Machine Language","C. Hyperlink Markup Language","D. None"]', answer='A', score=5 WHERE question_id=2;

UPDATE question SET content='CSS 用于？', options='["A. 页面结构","B. 页面样式","C. 数据库管理","D. 后端编程"]', answer='B', score=5 WHERE question_id=3;
