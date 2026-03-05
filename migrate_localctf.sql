USE localctf;

CREATE TABLE IF NOT EXISTS competitions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    start_time DATETIME,
    end_time DATETIME,
    is_active BOOLEAN DEFAULT false
);

CREATE TABLE IF NOT EXISTS competition_teams (
    competition_id INT NOT NULL,
    team_id INT NOT NULL,
    FOREIGN KEY (competition_id) REFERENCES competitions(id) ON DELETE CASCADE,
    FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE,
    PRIMARY KEY (competition_id, team_id)
);

ALTER TABLE challenges
    ADD COLUMN IF NOT EXISTS competition_id INT;

SET @fk_exists = (
    SELECT COUNT(*) FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA='localctf' AND TABLE_NAME='challenges'
    AND COLUMN_NAME='competition_id' AND REFERENCED_TABLE_NAME='competitions'
);
SET @sql = IF(@fk_exists = 0,
    'ALTER TABLE challenges ADD CONSTRAINT fk_challenge_comp FOREIGN KEY (competition_id) REFERENCES competitions(id) ON DELETE CASCADE',
    'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SELECT 'Migration complete!' AS status;
