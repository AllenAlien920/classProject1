-- Basic schema for exam system
CREATE TABLE IF NOT EXISTS `user` (
  user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) UNIQUE,
  password VARCHAR(100),
  role VARCHAR(20)
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `question` (
  question_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  exam_id BIGINT DEFAULT NULL,
  content TEXT,
  options TEXT,
  answer VARCHAR(255),
  score INT
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Upgrade legacy DBs created before exam_id existed
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'question' AND COLUMN_NAME = 'exam_id'
);
SET @ddl := IF(@col_exists = 0, 'ALTER TABLE `question` ADD COLUMN exam_id BIGINT DEFAULT NULL', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS `exam` (
  exam_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100),
  start_time DATETIME,
  end_time DATETIME
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `score` (
  score_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  exam_id BIGINT,
  score INT,
  details_json LONGTEXT,
  submitted_at DATETIME
) DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET @score_col_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'score' AND COLUMN_NAME = 'details_json'
);
SET @score_ddl := IF(@score_col_exists = 0, 'ALTER TABLE `score` ADD COLUMN details_json LONGTEXT', 'SELECT 1');
PREPARE score_stmt FROM @score_ddl;
EXECUTE score_stmt;
DEALLOCATE PREPARE score_stmt;

SET @score_mod_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'score' AND COLUMN_NAME = 'details_json'
    AND DATA_TYPE != 'longtext'
);
SET @score_mod_ddl := IF(@score_mod_exists > 0, 'ALTER TABLE `score` MODIFY COLUMN details_json LONGTEXT', 'SELECT 1');
PREPARE score_mod_stmt FROM @score_mod_ddl;
EXECUTE score_mod_stmt;
DEALLOCATE PREPARE score_mod_stmt;

SET @submitted_col_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'score' AND COLUMN_NAME = 'submitted_at'
);
SET @submitted_ddl := IF(@submitted_col_exists = 0, 'ALTER TABLE `score` ADD COLUMN submitted_at DATETIME', 'SELECT 1');
PREPARE submitted_stmt FROM @submitted_ddl;
EXECUTE submitted_stmt;
DEALLOCATE PREPARE submitted_stmt;

ALTER TABLE `user` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `question` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `exam` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `score` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

INSERT IGNORE INTO `user` (user_id, username, password, role) VALUES
(1, 'admin', 'admin', 'ADMIN'),
(3, 'examadmin', 'admin123', 'ADMIN');
