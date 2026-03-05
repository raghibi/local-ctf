package com.localctf.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Challenge {
    private int id;
    private String title;
    private String description;
    private String category;
    private Difficulty difficulty;
    private int points;
    private int initialPoints;
    private int minimumPoints;
    private boolean isActive;
    private Integer competitionId;
    private Timestamp createdAt;
    private int solveCount; // transient - set by DAO for display

    // Relationships
    private List<Hint> hints = new ArrayList<>();
    private List<Flag> flags = new ArrayList<>();

    public Challenge() {
    }

    public Challenge(int id, String title, String description, String category, Difficulty difficulty,
            int points, int initialPoints, int minimumPoints, boolean isActive,
            Integer competitionId, Timestamp createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.difficulty = difficulty;
        this.points = points;
        this.initialPoints = initialPoints;
        this.minimumPoints = minimumPoints;
        this.isActive = isActive;
        this.competitionId = competitionId;
        this.createdAt = createdAt;
    }

    public boolean validateFlag(String input) {
        for (Flag f : flags) {
            if (f.getHash().equals(input)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the text of the first hint, or null if none.
     * Used by BuyHintServlet and challenges.jsp via EL.
     */
    public String getHint() {
        if (hints != null && !hints.isEmpty()) {
            return hints.get(0).getContent();
        }
        return null;
    }

    /**
     * Returns the cost (in XP) to purchase the first hint.
     * The cost is stored as a numeric string in the hint's reveal field;
     * falls back to 10% of the challenge's current points (min 10).
     */
    public int getHintCost() {
        if (hints != null && !hints.isEmpty()) {
            String reveal = hints.get(0).getReveal();
            if (reveal != null && !reveal.isEmpty()) {
                try {
                    return Integer.parseInt(reveal);
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return Math.max(10, points / 10);
    }

    public void updatePoints(int newPoints) {
        this.points = newPoints;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public int getInitialPoints() {
        return initialPoints;
    }

    public void setInitialPoints(int initialPoints) {
        this.initialPoints = initialPoints;
    }

    public int getMinimumPoints() {
        return minimumPoints;
    }

    public void setMinimumPoints(int minimumPoints) {
        this.minimumPoints = minimumPoints;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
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

    public List<Hint> getHints() {
        return hints;
    }

    public void setHints(List<Hint> hints) {
        this.hints = hints;
    }

    public List<Flag> getFlags() {
        return flags;
    }

    public void setFlags(List<Flag> flags) {
        this.flags = flags;
    }

    public int getSolveCount() {
        return solveCount;
    }

    public void setSolveCount(int solveCount) {
        this.solveCount = solveCount;
    }
}
