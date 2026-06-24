package com.sr.task.domain;

public record Score(
    int home, 
    int away
) {
    public static Score of(int home, int away) {
        return new Score(home, away);
    }

    public Score {
        if (home < 0 || away < 0) {
            throw new IllegalArgumentException("Scores cannot be negative");
        }
    }

    public Score homeGoal() {
        return new Score(home + 1, away);
    }

    public Score awayGoal() {
        return new Score(home, away + 1);
    }

    @Override
    public String toString() {
        return String.format("%d:%d", home, away);
    }

    public int total() {
        return home + away;
    }
}
