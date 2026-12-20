SET NAMES utf8mb4;
CREATE TABLE IF NOT EXISTS lanes (
  id INT PRIMARY KEY, label VARCHAR(32) NOT NULL
);
CREATE TABLE IF NOT EXISTS cards (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, lane_id INT NOT NULL,
  title VARCHAR(120) NOT NULL, done BOOLEAN NOT NULL DEFAULT FALSE,
  FOREIGN KEY (lane_id) REFERENCES lanes(id)
);
CREATE TABLE IF NOT EXISTS receipts (
  code VARCHAR(64) PRIMARY KEY, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
INSERT IGNORE INTO lanes VALUES (1,'前端'),(2,'后端'),(3,'交付');
INSERT IGNORE INTO cards (id,lane_id,title,done) VALUES
 (1,1,'核对看板信息与移动端布局',TRUE),
 (2,2,'联调任务接口与数据库',TRUE),
 (3,3,'检查上线后的健康状态',FALSE),
 (4,3,'验证数据卷与版本回退',FALSE);
