package com.localctf.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Competition {
    private int id;
    private String name;
    private Timestamp startTime;
    private Timestamp endTime;
    private boolean isActive;

    // In-memory representation of relationship
    private List<Team> participatingTeams = new ArrayList<>();
    private List<Challenge> challenges = new ArrayList<>();

    public Competition() {
    }

    public Competition(int id, String name, Timestamp startTime, Timestamp endTime, boolean isActive) {
        this.id = id;
        this.name = name;
        this.startTime = startTime;
        this.endTime = endTime;
        this.isActive = isActive;
    }

    public void addChallenge(Challenge challenge) {
        if (challenge != null && !challenges.contains(challenge)) {
            challenges.add(challenge);
            challenge.setCompetitionId(this.id);
        }
    }

    public void removeChallenge(Challenge challenge) {
        if (challenge != null && challenges.contains(challenge)) {
            challenges.remove(challenge);
            challenge.setCompetitionId(null);
        }
    }

    /**
     * Returns true if this competition is active AND the current time
     * is between start_time and end_time (or if no times are set).
     */
    public boolean isRunning() {
        if (!isActive)
            return false;
        long now = System.currentTimeMillis();
        if (startTime != null && now < startTime.getTime())
            return false;
        if (endTime != null && now > endTime.getTime())
            return false;
        return true;
    }

    /** Returns milliseconds remaining until end, or 0 if ended / no end set. */
    public long getMillisRemaining() {
        if (endTime == null)
            return 0;
        long remaining = endTime.getTime() - System.currentTimeMillis();
        return Math.max(0, remaining);
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Timestamp getStartTime() {
        return startTime;
    }

    public void setStartTime(Timestamp startTime) {
        this.startTime = startTime;
    }

    public Timestamp getEndTime() {
        return endTime;
    }

    public void setEndTime(Timestamp endTime) {
        this.endTime = endTime;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }

    public List<Team> getParticipatingTeams() {
        return participatingTeams;
    }

    public void setParticipatingTeams(List<Team> participatingTeams) {
        this.participatingTeams = participatingTeams;
    }

    public List<Challenge> getChallenges() {
        return challenges;
    }

    public void setChallenges(List<Challenge> challenges) {
        this.challenges = challenges;
    }
}
