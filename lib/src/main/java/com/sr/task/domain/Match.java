package com.sr.task.domain;

public record Match(
    Fixture fixture, 
    Score score,
    long startTime
) {
    public int getTotalScore() {
        return score.total();
    }

    public static Match of(Fixture fixture, Score score, long startTime) {
        return new Match(fixture, score, startTime);
    }
}
