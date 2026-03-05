package com.localctf.dao;

import com.localctf.model.Submission;
import com.localctf.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SubmissionDAO {

    public boolean create(Submission sub) {
        String sql = "INSERT INTO submissions (user_id, challenge_id, submitted_flag, is_correct) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, sub.getUserId());
            stmt.setInt(2, sub.getChallengeId());
            stmt.setString(3, sub.getSubmittedFlag());
            stmt.setBoolean(4, sub.isCorrect());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean hasUserSolved(int userId, int challengeId) {
        String sql = "SELECT COUNT(*) FROM submissions WHERE user_id = ? AND challenge_id = ? AND is_correct = true";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, challengeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Integer> getSolvedChallengeIdsForUser(int userId) {
        List<Integer> solvedIds = new ArrayList<>();
        String sql = "SELECT DISTINCT challenge_id FROM submissions WHERE user_id = ? AND is_correct = true";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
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

    public List<com.localctf.model.SubmissionHistory> getHistoryForUser(int userId) {
        List<com.localctf.model.SubmissionHistory> history = new ArrayList<>();
        String sql = "SELECT c.title, s.submitted_flag, s.is_correct, s.submitted_at " +
                "FROM submissions s " +
                "JOIN challenges c ON s.challenge_id = c.id " +
                "WHERE s.user_id = ? " +
                "ORDER BY s.submitted_at DESC";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    history.add(new com.localctf.model.SubmissionHistory(
                            rs.getString("title"),
                            rs.getString("submitted_flag"),
                            rs.getBoolean("is_correct"),
                            rs.getTimestamp("submitted_at")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return history;
    }

    public boolean recordSolve(int userId, int challengeId, int awardedPoints) {
        String sql = "INSERT IGNORE INTO solves (user_id, challenge_id, awarded_points) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, challengeId);
            stmt.setInt(3, awardedPoints);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
