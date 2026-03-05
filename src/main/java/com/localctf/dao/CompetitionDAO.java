package com.localctf.dao;

import com.localctf.model.Challenge;
import com.localctf.model.Competition;
import com.localctf.model.Difficulty;
import com.localctf.model.Team;
import com.localctf.model.User;
import com.localctf.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CompetitionDAO {

    // ----------------------------------------------------------------
    // CRUD
    // ----------------------------------------------------------------

    public int create(String name, Timestamp startTime, Timestamp endTime) {
        String sql = "INSERT INTO competitions (name, start_time, end_time, is_active) VALUES (?, ?, ?, false)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, name);
            stmt.setTimestamp(2, startTime);
            stmt.setTimestamp(3, endTime);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next())
                    return keys.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM competitions WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** Toggle is_active for a competition. */
    public boolean setActive(int id, boolean active) {
        String sql = "UPDATE competitions SET is_active = ? WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBoolean(1, active);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ----------------------------------------------------------------
    // READ
    // ----------------------------------------------------------------

    public Competition getById(int id) {
        String sql = "SELECT * FROM competitions WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Competition c = extractCompetition(rs);
                    c.setChallenges(getChallengesForComp(conn, id));
                    c.setParticipatingTeams(getEnrolledTeams(conn, id));
                    return c;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Competition> getAll() {
        List<Competition> list = new ArrayList<>();
        String sql = "SELECT * FROM competitions ORDER BY start_time DESC";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Competition c = extractCompetition(rs);
                c.setChallenges(getChallengesForComp(conn, c.getId()));
                c.setParticipatingTeams(getEnrolledTeams(conn, c.getId()));
                list.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Returns the single active competition (is_active=true), or null. */
    public Competition getActive() {
        String sql = "SELECT * FROM competitions WHERE is_active = true LIMIT 1";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                Competition c = extractCompetition(rs);
                c.setChallenges(getChallengesForComp(conn, c.getId()));
                c.setParticipatingTeams(getEnrolledTeams(conn, c.getId()));
                return c;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ----------------------------------------------------------------
    // CHALLENGE ASSIGNMENT
    // ----------------------------------------------------------------

    public boolean assignChallenge(int competitionId, int challengeId) {
        String sql = "UPDATE challenges SET competition_id = ? WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, competitionId);
            stmt.setInt(2, challengeId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean unassignChallenge(int challengeId) {
        String sql = "UPDATE challenges SET competition_id = NULL WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, challengeId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ----------------------------------------------------------------
    // TEAM ENROLLMENT
    // ----------------------------------------------------------------

    public boolean enrollTeam(int competitionId, int teamId) {
        String sql = "INSERT IGNORE INTO competition_teams (competition_id, team_id) VALUES (?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, competitionId);
            stmt.setInt(2, teamId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean unenrollTeam(int competitionId, int teamId) {
        String sql = "DELETE FROM competition_teams WHERE competition_id = ? AND team_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, competitionId);
            stmt.setInt(2, teamId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Returns team ranking for a competition:
     * team + sum of points from solves on challenges in that competition.
     */
    public List<Team> getTeamRanking(int competitionId) {
        List<Team> teams = new ArrayList<>();
        String sql = "SELECT t.id, t.name, " +
                "COALESCE(SUM(s.awarded_points), 0) AS comp_score " +
                "FROM competition_teams ct " +
                "JOIN teams t ON ct.team_id = t.id " +
                "LEFT JOIN users u ON u.team_id = t.id " +
                "LEFT JOIN solves s ON s.user_id = u.id " +
                "LEFT JOIN challenges c ON s.challenge_id = c.id AND c.competition_id = ? " +
                "WHERE ct.competition_id = ? " +
                "GROUP BY t.id, t.name " +
                "ORDER BY comp_score DESC";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, competitionId);
            stmt.setInt(2, competitionId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Team t = new Team();
                    t.setId(rs.getInt("id"));
                    t.setName(rs.getString("name"));
                    t.setScore(rs.getInt("comp_score"));
                    // Load members
                    t.setMembers(getMembersForTeam(conn, t.getId()));
                    teams.add(t);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return teams;
    }

    // ----------------------------------------------------------------
    // HELPERS
    // ----------------------------------------------------------------

    private Competition extractCompetition(ResultSet rs) throws SQLException {
        Competition c = new Competition();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        try {
            c.setStartTime(rs.getTimestamp("start_time"));
        } catch (SQLException ignored) {
        }
        try {
            c.setEndTime(rs.getTimestamp("end_time"));
        } catch (SQLException ignored) {
        }
        try {
            c.setActive(rs.getBoolean("is_active"));
        } catch (SQLException ignored) {
        }
        return c;
    }

    private List<Challenge> getChallengesForComp(Connection conn, int compId) throws SQLException {
        List<Challenge> challenges = new ArrayList<>();
        String sql = "SELECT c.*, " +
                "(SELECT COUNT(*) FROM solves s WHERE s.challenge_id = c.id) AS solve_count " +
                "FROM challenges c WHERE c.competition_id = ? AND c.is_active = true " +
                "ORDER BY c.points ASC";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, compId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Challenge ch = extractChallenge(rs);
                    ch.setSolveCount(rs.getInt("solve_count"));
                    challenges.add(ch);
                }
            }
        }
        return challenges;
    }

    private List<Team> getEnrolledTeams(Connection conn, int compId) throws SQLException {
        List<Team> teams = new ArrayList<>();
        String sql = "SELECT t.* FROM competition_teams ct JOIN teams t ON ct.team_id = t.id WHERE ct.competition_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, compId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Team t = new Team();
                    t.setId(rs.getInt("id"));
                    t.setName(rs.getString("name"));
                    teams.add(t);
                }
            }
        }
        return teams;
    }

    private List<User> getMembersForTeam(Connection conn, int teamId) throws SQLException {
        List<User> members = new ArrayList<>();
        String sql = "SELECT id, username, score FROM users WHERE team_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teamId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    User u = new User();
                    u.setId(rs.getInt("id"));
                    u.setUsername(rs.getString("username"));
                    u.setScore(rs.getInt("score"));
                    members.add(u);
                }
            }
        }
        return members;
    }

    private Challenge extractChallenge(ResultSet rs) throws SQLException {
        Challenge c = new Challenge();
        c.setId(rs.getInt("id"));
        c.setTitle(rs.getString("title"));
        c.setDescription(rs.getString("description"));
        c.setCategory(rs.getString("category"));
        c.setPoints(rs.getInt("points"));
        try {
            String diff = rs.getString("difficulty");
            c.setDifficulty(diff != null ? Difficulty.valueOf(diff) : Difficulty.MEDIUM);
        } catch (Exception ignored) {
            c.setDifficulty(Difficulty.MEDIUM);
        }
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
}
