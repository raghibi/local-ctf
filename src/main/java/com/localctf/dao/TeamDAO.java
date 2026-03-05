package com.localctf.dao;

import com.localctf.model.Team;
import com.localctf.model.User;
import com.localctf.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeamDAO {

    /** Create a new team and return its generated ID, or -1 on failure. */
    public int create(String name) {
        String sql = "INSERT INTO teams (name) VALUES (?)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, name);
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

    /** Assign a user to a team (or clear team with teamId=null). */
    public boolean setUserTeam(int userId, Integer teamId) {
        String sql = teamId == null
                ? "UPDATE users SET team_id = NULL WHERE id = ?"
                : "UPDATE users SET team_id = ? WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (teamId == null) {
                stmt.setInt(1, userId);
            } else {
                stmt.setInt(1, teamId);
                stmt.setInt(2, userId);
            }
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public Team getById(int id) {
        String sql = "SELECT * FROM teams WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Team t = extractTeam(rs);
                    t.setMembers(getMembersForTeam(conn, id));
                    t.setScore(getTeamScore(conn, id));
                    return t;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Team getByName(String name) {
        String sql = "SELECT * FROM teams WHERE name = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Team t = extractTeam(rs);
                    t.setScore(getTeamScore(conn, t.getId()));
                    return t;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Returns all teams with members + computed scores, sorted by score desc. */
    public List<Team> getAll() {
        List<Team> teams = new ArrayList<>();
        String sql = "SELECT * FROM teams ORDER BY name ASC";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Team t = extractTeam(rs);
                t.setMembers(getMembersForTeam(conn, t.getId()));
                t.setScore(getTeamScore(conn, t.getId()));
                teams.add(t);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        // sort by score desc
        teams.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));
        return teams;
    }

    // ---- helpers ----

    private Team extractTeam(ResultSet rs) throws SQLException {
        Team t = new Team();
        t.setId(rs.getInt("id"));
        t.setName(rs.getString("name"));
        try {
            int cid = rs.getInt("competition_id");
            if (!rs.wasNull())
                t.setCompetitionId(cid);
        } catch (SQLException ignored) {
        }
        try {
            t.setCreatedAt(rs.getTimestamp("created_at"));
        } catch (SQLException ignored) {
        }
        return t;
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

    /** Sum of awarded_points from solves for all members of the team. */
    private int getTeamScore(Connection conn, int teamId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(s.awarded_points), 0) " +
                "FROM solves s JOIN users u ON s.user_id = u.id WHERE u.team_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teamId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next())
                    return rs.getInt(1);
            }
        }
        return 0;
    }

    public List<Integer> getTeamSolves(int teamId) {
        List<Integer> solvedIds = new ArrayList<>();
        String sql = "SELECT DISTINCT s.challenge_id FROM solves s JOIN users u ON s.user_id = u.id WHERE u.team_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teamId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    solvedIds.add(rs.getInt("challenge_id"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return solvedIds;
    }
}
