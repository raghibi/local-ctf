package com.localctf.model;

public class Hint {
    private int id;
    private int challengeId;
    private String content;
    private String reveal;

    public Hint() {
    }

    public Hint(int id, int challengeId, String content, String reveal) {
        this.id = id;
        this.challengeId = challengeId;
        this.content = content;
        this.reveal = reveal;
    }

    public String reveal() {
        // Logic to return the reveal string if conditions are met
        return reveal;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getChallengeId() {
        return challengeId;
    }

    public void setChallengeId(int challengeId) {
        this.challengeId = challengeId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getReveal() {
        return reveal;
    }

    public void setReveal(String reveal) {
        this.reveal = reveal;
    }
}
