package com.localctf.dao;

import com.localctf.util.DatabaseUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HintDAO {

    public boolean purchaseHint(int userId, int challengeId) {
        String sql = "INSERT INTO user_hints (user_id, challenge_id) VALUES (?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, challengeId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean hasUserPurchasedHint(int userId, int challengeId) {
        String sql = "SELECT COUNT(*) FROM user_hints WHERE user_id = ? AND challenge_id = ?";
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

    public List<Integer> getPurchasedHintChallengeIds(int userId) {
        List<Integer> hintIds = new ArrayList<>();
        String sql = "SELECT challenge_id FROM user_hints WHERE user_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    hintIds.add(rs.getInt("challenge_id"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return hintIds;
    }
}
