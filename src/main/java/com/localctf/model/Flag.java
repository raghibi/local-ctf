package com.localctf.model;

public class Flag {
    private int id;
    private int challengeId;
    private String hash;

    public Flag() {
    }

    public Flag(int id, int challengeId, String hash) {
        this.id = id;
        this.challengeId = challengeId;
        this.hash = hash;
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

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }
}
