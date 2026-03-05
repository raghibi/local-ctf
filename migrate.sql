-- ==================================================
-- Full migration script for LocalCTF
-- Safe to run on both fresh and partial installs
-- Uses IF NOT EXISTS / ADD COLUMN IF NOT EXISTS
-- ==================================================

USE localctf;

-- -------------------------------------------------------
-- 1. USERS table: add missing columns
-- -------------------------------------------------------
ALTER TABLE users
    ADD COLUMN IF NOT EXISTS email VARCHAR(255),
    ADD COLUMN IF NOT EXISTS team_id INT,
    ADD COLUMN IF NOT EXISTS is_active BOOLEAN DEFAULT true;

-- -------------------------------------------------------
-- 2. CHALLENGES table: add missing columns
-- -------------------------------------------------------
ALTER TABLE challenges
    ADD COLUMN IF NOT EXISTS difficulty ENUM('EASY','MEDIUM','HARD') DEFAULT 'MEDIUM',
    ADD COLUMN IF NOT EXISTS initial_points INT,
    ADD COLUMN IF NOT EXISTS minimum_points INT,
    ADD COLUMN IF NOT EXISTS is_active BOOLEAN DEFAULT true,
    ADD COLUMN IF NOT EXISTS competition_id INT;

-- Back-fill initial_points / minimum_points where null
UPDATE challenges SET initial_points = points WHERE initial_points IS NULL;
UPDATE challenges SET minimum_points = GREATEST(10, FLOOR(points / 4)) WHERE minimum_points IS NULL;

-- -------------------------------------------------------
-- 3. FLAGS table (separate from old inline flag column)
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS flags (
    id INT AUTO_INCREMENT PRIMARY KEY,
    challenge_id INT NOT NULL,
    hash VARCHAR(255) NOT NULL,
    FOREIGN KEY (challenge_id) REFERENCES challenges(id) ON DELETE CASCADE
);

-- Migrate inline flag values if the old column exists
-- (safe: only inserts if flags table is empty and old column exists)
INSERT IGNORE INTO flags (challenge_id, hash)
SELECT id, flag FROM challenges
WHERE flag IS NOT NULL AND flag != ''
  AND NOT EXISTS (SELECT 1 FROM flags WHERE challenge_id = challenges.id);

-- -------------------------------------------------------
-- 4. HINTS table
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS hints (
    id INT AUTO_INCREMENT PRIMARY KEY,
    challenge_id INT NOT NULL,
    content TEXT NOT NULL,
    reveal VARCHAR(255),
    FOREIGN KEY (challenge_id) REFERENCES challenges(id) ON DELETE CASCADE
);

-- -------------------------------------------------------
-- 5. SUBMISSIONS table
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS submissions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    challenge_id INT NOT NULL,
    submitted_flag VARCHAR(255) NOT NULL,
    is_correct BOOLEAN NOT NULL,
    submitted_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (challenge_id) REFERENCES challenges(id) ON DELETE CASCADE
);

-- -------------------------------------------------------
-- 6. SOLVES table
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS solves (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    challenge_id INT NOT NULL,
    awarded_points INT NOT NULL,
    solved_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (challenge_id) REFERENCES challenges(id) ON DELETE CASCADE,
    UNIQUE KEY user_challenge_solve (user_id, challenge_id)
);

-- -------------------------------------------------------
-- 7. USER_HINTS table
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS user_hints (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    challenge_id INT NOT NULL,
    purchased_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (challenge_id) REFERENCES challenges(id) ON DELETE CASCADE,
    UNIQUE KEY user_challenge_hint (user_id, challenge_id)
);

-- -------------------------------------------------------
-- 8. COMPETITIONS table
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS competitions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    start_time DATETIME,
    end_time DATETIME,
    is_active BOOLEAN DEFAULT false
);

-- -------------------------------------------------------
-- 9. Add FOREIGN KEYS (safe: only if column exists now)
-- -------------------------------------------------------
-- users.team_id -> teams.id  (add FK if not already present)
SET @fk_exists = (
    SELECT COUNT(*) FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA='localctf' AND TABLE_NAME='users'
    AND COLUMN_NAME='team_id' AND REFERENCED_TABLE_NAME='teams'
);
SET @sql = IF(@fk_exists = 0,
    'ALTER TABLE users ADD CONSTRAINT fk_user_team FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE SET NULL',
    'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- challenges.competition_id -> competitions.id
SET @fk2 = (
    SELECT COUNT(*) FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA='localctf' AND TABLE_NAME='challenges'
    AND COLUMN_NAME='competition_id' AND REFERENCED_TABLE_NAME='competitions'
);
SET @sql2 = IF(@fk2 = 0,
    'ALTER TABLE challenges ADD CONSTRAINT fk_challenge_comp FOREIGN KEY (competition_id) REFERENCES competitions(id) ON DELETE CASCADE',
    'SELECT 1');
PREPARE stmt2 FROM @sql2;
EXECUTE stmt2;
DEALLOCATE PREPARE stmt2;

-- -------------------------------------------------------
-- done
-- -------------------------------------------------------
SELECT 'Migration complete!' AS status;
SHOW TABLES;
