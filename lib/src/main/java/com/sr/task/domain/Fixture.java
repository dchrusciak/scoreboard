package com.sr.task.domain;

public record Fixture(
    Team homeTeam, 
    Team awayTeam
) {
    public static Fixture of(Team homeTeam, Team awayTeam) {
        return new Fixture(homeTeam, awayTeam);
    }
    
    public Fixture {
        if (homeTeam == null || awayTeam == null) {
            throw new IllegalArgumentException("Teams cannot be null");
        }
        if (homeTeam.equals(awayTeam)) {
            throw new IllegalArgumentException("A team cannot play against itself");
        }
    }

    @Override
    public String toString() {
        return String.format("%s - %s", homeTeam, awayTeam);
    }
}
