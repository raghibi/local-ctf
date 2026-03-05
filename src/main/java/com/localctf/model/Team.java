package com.localctf.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Team {
    private int id;
    private String name;
    private Integer competitionId;
    private Timestamp createdAt;
    private List<User> members = new ArrayList<>();
    private int score; // computed

    public Team() {
    }

    public Team(int id, String name, Integer competitionId, Timestamp createdAt) {
        this.id = id;
        this.name = name;
        this.competitionId = competitionId;
        this.createdAt = createdAt;
    }

    public void addMember(User user) {
        if (user != null && !members.contains(user)) {
            members.add(user);
            user.setTeamId(this.id);
        }
    }

    public void removeMember(User user) {
        if (user != null && members.contains(user)) {
            members.remove(user);
            user.setTeamId(null);
        }
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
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

    public Integer getCompetitionId() {
        return competitionId;
    }

    public void setCompetitionId(Integer competitionId) {
        this.competitionId = competitionId;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public List<User> getMembers() {
        return members;
    }

    public void setMembers(List<User> members) {
        this.members = members;
    }
}
