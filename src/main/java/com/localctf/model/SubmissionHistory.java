package com.localctf.model;

import java.sql.Timestamp;

public class SubmissionHistory {
    private String challengeTitle;
    private String submittedFlag;
    private boolean isCorrect;
    private Timestamp submittedAt;

    public SubmissionHistory(String challengeTitle, String submittedFlag, boolean isCorrect, Timestamp submittedAt) {
        this.challengeTitle = challengeTitle;
        this.submittedFlag = submittedFlag;
        this.isCorrect = isCorrect;
        this.submittedAt = submittedAt;
    }

    public String getChallengeTitle() {
        return challengeTitle;
    }

    public String getSubmittedFlag() {
        return submittedFlag;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public Timestamp getSubmittedAt() {
        return submittedAt;
    }
}
