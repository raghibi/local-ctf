package com.localctf.model;

import java.sql.Timestamp;

public class Solve {
    private int id;
    private int userId;
    private int challengeId;
    private Timestamp solvedAt;
    private int awardedPoints;

    public Solve() {
    }

    public Solve(int id, int userId, int challengeId, Timestamp solvedAt, int awardedPoints) {
        this.id = id;
        this.userId = userId;
        this.challengeId = challengeId;
        this.solvedAt = solvedAt;
        this.awardedPoints = awardedPoints;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getChallengeId() {
        return challengeId;
    }

    public void setChallengeId(int challengeId) {
        this.challengeId = challengeId;
    }

    public Timestamp getSolvedAt() {
        return solvedAt;
    }

    public void setSolvedAt(Timestamp solvedAt) {
        this.solvedAt = solvedAt;
    }

    public int getAwardedPoints() {
        return awardedPoints;
    }

    public void setAwardedPoints(int awardedPoints) {
        this.awardedPoints = awardedPoints;
    }
}
