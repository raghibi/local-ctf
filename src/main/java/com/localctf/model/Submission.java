package com.localctf.model;

import java.sql.Timestamp;

public class Submission {
    private int id;
    private int userId;
    private int challengeId;
    private String submittedFlag;
    private boolean isCorrect;
    private Timestamp submittedAt;

    public Submission() {
    }

    public Submission(int id, int userId, int challengeId, String submittedFlag, boolean isCorrect,
            Timestamp submittedAt) {
        this.id = id;
        this.userId = userId;
        this.challengeId = challengeId;
        this.submittedFlag = submittedFlag;
        this.isCorrect = isCorrect;
        this.submittedAt = submittedAt;
    }

    public void processSubmission() {
        // Logic to process the submission would go here or be delegated to a service
    }

    public void triggerDynamicDecay() {
        // Logic to trigger dynamic scoring decay if correct
    }

    // Getters and Setters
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

    public String getSubmittedFlag() {
        return submittedFlag;
    }

    public void setSubmittedFlag(String submittedFlag) {
        this.submittedFlag = submittedFlag;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public void setCorrect(boolean isCorrect) {
        this.isCorrect = isCorrect;
    }

    public Timestamp getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(Timestamp submittedAt) {
        this.submittedAt = submittedAt;
    }
}
