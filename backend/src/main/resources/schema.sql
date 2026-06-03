-- Basic schema for exam system
CREATE TABLE IF NOT EXISTS `user` (
  user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) UNIQUE,
  password VARCHAR(100),
  role VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS `question` (
  question_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  content TEXT,
  options TEXT,
  answer VARCHAR(255),
  score INT
);

CREATE TABLE IF NOT EXISTS `exam` (
  exam_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100),
  start_time DATETIME,
  end_time DATETIME
);

CREATE TABLE IF NOT EXISTS `score` (
  score_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  exam_id BIGINT,
  score INT
);

INSERT IGNORE INTO `user` (user_id, username, password, role) VALUES (1,'admin','admin','ADMIN');
