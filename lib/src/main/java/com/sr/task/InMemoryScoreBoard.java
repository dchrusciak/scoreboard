package com.sr.task;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

import com.sr.task.domain.Fixture;
import com.sr.task.domain.Match;
import com.sr.task.domain.Score;
import com.sr.task.errors.GameAlreadyInProgressException;
import com.sr.task.errors.GameNotFoundException;
import com.sr.task.errors.ScoreIsNotGreaterException;

public class InMemoryScoreBoard implements ScoreBoard {

    private final ConcurrentMap<Fixture, Match> matches = new ConcurrentHashMap<>();

    @Override
    public void startGame(Fixture fixture) {
        matches.compute(fixture, (key, match) -> {
            if (match != null) {
                throw new GameAlreadyInProgressException("Match is already in progress.");
            }
            return Match.of(fixture, Score.of(0, 0), System.nanoTime());
        });
    }

    @Override
    public void finishGame(Fixture fixture) {
        if (matches.remove(fixture) == null) {
            throw new GameNotFoundException("Cannot finish a match that is not on the board.");
        }
    }

    @Override
    public void updateScore(Fixture fixture, Score newScore) {
        Match updatedMatch = matches.computeIfPresent(fixture, (key, match) -> updateScore(match, newScore));
        Objects.requireNonNull(updatedMatch, "Cannot update score for a match that is not on the board.");
    }

    private Match updateScore(Match existingMatch, Score newScore) {
        if (newScore.total() <= existingMatch.getTotalScore()) {
            throw new ScoreIsNotGreaterException("New score must be greater than the current score.");
        }
        return existingMatch.withUpdatedScore(newScore.home(), newScore.away());
    }

    @Override
    public List<Match> getSummary() {
        return matches.values().stream()
                .sorted(Comparator
                        .comparingInt(Match::getTotalScore).reversed()
                        .thenComparing(Match::startTime, Comparator.reverseOrder()))
                .collect(Collectors.toList());
    }
}
