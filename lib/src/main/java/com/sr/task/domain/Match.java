package com.sr.task.domain;

public record Match(
    Fixture fixture, 
    Score score,
    long startTime
) {
    public static Match of(Fixture fixture, Score score, long startTime) {
        return new Match(fixture, score, startTime);
    }

    public int getTotalScore() {
        return score.total();
    }

    public Match withUpdatedScore(int newHomeScore, int newAwayScore) {
        return new Match(this.fixture, new Score(newHomeScore, newAwayScore), this.startTime);
    }
}
