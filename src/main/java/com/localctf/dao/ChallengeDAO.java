package com.localctf.dao;

import com.localctf.model.Challenge;
import com.localctf.model.Difficulty;
import com.localctf.model.Flag;
import com.localctf.model.Hint;
import com.localctf.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ChallengeDAO {

    // ----------------------------------------------------------------
    // READ
    // ----------------------------------------------------------------

    public List<Challenge> getAll() {
        List<Challenge> challenges = new ArrayList<>();
        String sql = "SELECT * FROM challenges WHERE is_active = true ORDER BY created_at DESC";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Challenge c = extractChallenge(rs);
                c.setFlags(getFlagsForChallenge(conn, c.getId()));
                c.setHints(getHintsForChallenge(conn, c.getId()));
                challenges.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return challenges;
    }

    /** Alias used by AdminDashboardServlet */
    public List<Challenge> getAllChallenges() {
        // Admin sees all challenges, including inactive
        List<Challenge> challenges = new ArrayList<>();
        String sql = "SELECT * FROM challenges ORDER BY created_at DESC";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Challenge c = extractChallenge(rs);
                // Load associated flags and hints for admin view
                c.setFlags(getFlagsForChallenge(conn, c.getId()));
                c.setHints(getHintsForChallenge(conn, c.getId()));
                challenges.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return challenges;
    }

    public Challenge getById(int id) {
        String sql = "SELECT * FROM challenges WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Challenge c = extractChallenge(rs);
                    c.setFlags(getFlagsForChallenge(conn, id));
                    c.setHints(getHintsForChallenge(conn, id));
                    return c;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ----------------------------------------------------------------
    // FLAG CHECK
    // ----------------------------------------------------------------

    /**
     * Checks the submitted flag against the hashed values in the flags table.
     * The schema stores flag hashes, so we compare hash(submittedFlag) or
     * store plain text hashes depending on setup. For now we compare directly.
     */
    public boolean checkFlag(int challengeId, String submittedFlag) {
        String sql = "SELECT hash FROM flags WHERE challenge_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, challengeId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String hash = rs.getString("hash");
                    if (hash != null && hash.equals(submittedFlag)) {
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ----------------------------------------------------------------
    // CREATE
    // ----------------------------------------------------------------

    /**
     * Creates a challenge with its first flag and optional hint.
     * Uses a transaction to ensure all three inserts succeed or none do.
     *
     * @param challenge   the challenge to create (title, description, category,
     *                    difficulty, points, initialPoints, minimumPoints)
     * @param flagValue   the raw flag string, stored as the hash value
     * @param hintContent optional hint text (may be null or empty)
     * @param hintReveal  optional reveal keyword for the hint (may be null)
     * @return true if all inserts succeeded
     */
    public boolean create(Challenge challenge, String flagValue, String hintContent, String hintReveal) {
        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);

            // 1) Insert challenge
            String sqlChallenge = "INSERT INTO challenges " +
                    "(title, description, category, difficulty, points, initial_points, minimum_points, is_active) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, true)";
            int generatedChallengeId;

            try (PreparedStatement stmt = conn.prepareStatement(sqlChallenge, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, challenge.getTitle());
                stmt.setString(2, challenge.getDescription());
                stmt.setString(3, challenge.getCategory());
                stmt.setString(4, challenge.getDifficulty() != null ? challenge.getDifficulty().name() : "MEDIUM");
                stmt.setInt(5, challenge.getPoints());
                stmt.setInt(6, challenge.getInitialPoints() > 0 ? challenge.getInitialPoints() : challenge.getPoints());
                stmt.setInt(7, challenge.getMinimumPoints() > 0 ? challenge.getMinimumPoints() : 100);
                stmt.executeUpdate();
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (!keys.next()) {
                        conn.rollback();
                        return false;
                    }
                    generatedChallengeId = keys.getInt(1);
                }
            }

            // 2) Insert flag into flags table
            if (flagValue != null && !flagValue.isEmpty()) {
                String sqlFlag = "INSERT INTO flags (challenge_id, hash) VALUES (?, ?)";
                try (PreparedStatement stmt = conn.prepareStatement(sqlFlag)) {
                    stmt.setInt(1, generatedChallengeId);
                    stmt.setString(2, flagValue);
                    stmt.executeUpdate();
                }
            } else {
                // Flag is mandatory
                conn.rollback();
                return false;
            }

            // 3) Insert hint (optional)
            if (hintContent != null && !hintContent.trim().isEmpty()) {
                String sqlHint = "INSERT INTO hints (challenge_id, content, reveal) VALUES (?, ?, ?)";
                try (PreparedStatement stmt = conn.prepareStatement(sqlHint)) {
                    stmt.setInt(1, generatedChallengeId);
                    stmt.setString(2, hintContent.trim());
                    stmt.setString(3, hintReveal); // may be null
                    stmt.executeUpdate();
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignore) {
                }
            }
        }
    }

    // ----------------------------------------------------------------
    // DELETE
    // ----------------------------------------------------------------

    public boolean delete(int id) {
        // ON DELETE CASCADE in schema handles flags and hints automatically
        String sql = "DELETE FROM challenges WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ----------------------------------------------------------------
    // HELPERS
    // ----------------------------------------------------------------

    private Challenge extractChallenge(ResultSet rs) throws SQLException {
        Challenge c = new Challenge();
        c.setId(rs.getInt("id"));
        c.setTitle(rs.getString("title"));
        c.setDescription(rs.getString("description"));
        c.setCategory(rs.getString("category"));
        c.setPoints(rs.getInt("points"));
        try {
            c.setInitialPoints(rs.getInt("initial_points"));
        } catch (SQLException ignored) {
        }
        try {
            c.setMinimumPoints(rs.getInt("minimum_points"));
        } catch (SQLException ignored) {
        }
        try {
            c.setActive(rs.getBoolean("is_active"));
        } catch (SQLException ignored) {
        }
        try {
            c.setCreatedAt(rs.getTimestamp("created_at"));
        } catch (SQLException ignored) {
        }

        String diffStr = null;
        try {
            diffStr = rs.getString("difficulty");
        } catch (SQLException ignored) {
        }
        if (diffStr != null) {
            try {
                c.setDifficulty(Difficulty.valueOf(diffStr));
            } catch (IllegalArgumentException ignored) {
                c.setDifficulty(Difficulty.MEDIUM);
            }
        } else {
            c.setDifficulty(Difficulty.MEDIUM);
        }

        Integer compId = null;
        try {
            int cid = rs.getInt("competition_id");
            if (!rs.wasNull())
                compId = cid;
        } catch (SQLException ignored) {
        }
        c.setCompetitionId(compId);

        return c;
    }

    private List<Flag> getFlagsForChallenge(Connection conn, int challengeId) throws SQLException {
        List<Flag> flags = new ArrayList<>();
        String sql = "SELECT * FROM flags WHERE challenge_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, challengeId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Flag f = new Flag();
                    f.setId(rs.getInt("id"));
                    f.setChallengeId(rs.getInt("challenge_id"));
                    f.setHash(rs.getString("hash"));
                    flags.add(f);
                }
            }
        }
        return flags;
    }

    private List<Hint> getHintsForChallenge(Connection conn, int challengeId) throws SQLException {
        List<Hint> hints = new ArrayList<>();
        String sql = "SELECT * FROM hints WHERE challenge_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, challengeId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Hint h = new Hint();
                    h.setId(rs.getInt("id"));
                    h.setChallengeId(rs.getInt("challenge_id"));
                    h.setContent(rs.getString("content"));
                    try {
                        h.setReveal(rs.getString("reveal"));
                    } catch (SQLException ignored) {
                    }
                    hints.add(h);
                }
            }
        }
        return hints;
    }
}
