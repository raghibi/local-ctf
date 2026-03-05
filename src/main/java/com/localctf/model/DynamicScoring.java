package com.localctf.model;

public class DynamicScoring {
    private double decayRate;

    public DynamicScoring(double decayRate) {
        this.decayRate = decayRate;
    }

    public int calculateNewPoints(Challenge challenge, int submissionCount) {
        if (submissionCount == 0) {
            return challenge.getInitialPoints();
        }

        // Simple exponential decay formula example
        int newPoints = (int) Math.max(
                challenge.getMinimumPoints(),
                challenge.getInitialPoints() * Math.pow(1 - decayRate, submissionCount));
        return newPoints;
    }

    public void applyDecay(Challenge challenge, int submissionCount) {
        int newPoints = calculateNewPoints(challenge, submissionCount);
        challenge.updatePoints(newPoints);
    }

    public double getDecayRate() {
        return decayRate;
    }

    public void setDecayRate(double decayRate) {
        this.decayRate = decayRate;
    }
}
