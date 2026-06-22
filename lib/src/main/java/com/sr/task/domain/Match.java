package com.sr.task.domain;

public record Match(
    Fixture fixture, 
    Score score
) {
    public static Match of(Fixture fixture, Score score) {
        return new Match(fixture, score);
    }
}
