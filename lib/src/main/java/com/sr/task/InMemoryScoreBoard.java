package com.sr.task;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

import com.sr.task.domain.Fixture;
import com.sr.task.domain.Match;
import com.sr.task.domain.Score;
import com.sr.task.errors.GameAlreadyInProgressException;
import com.sr.task.errors.GameNotFoundException;

public class InMemoryScoreBoard implements ScoreBoard {

    private final ConcurrentMap<Fixture, Match> matches = new ConcurrentHashMap<>();

    @Override
    public void startGame(Fixture fixture) {
        matches.compute(fixture, (key, match) -> {
            if (match != null) {
                throw new GameAlreadyInProgressException("Match is already in progress.");
            }
            return new Match(fixture, new Score(0, 0), System.nanoTime());
        });
    }

    @Override
    public void finishGame(Fixture fixture) {
        if (matches.remove(fixture) == null) {
            throw new GameNotFoundException("Cannot finish a match that is not on the board.");
        }
    }

    @Override
    public void updateScore(Fixture fixture, Score score) {
        throw new UnsupportedOperationException("Unimplemented method 'updateScore'");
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
