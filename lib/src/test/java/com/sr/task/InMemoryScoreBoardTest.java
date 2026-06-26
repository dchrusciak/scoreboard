package com.sr.task;

import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.sr.task.domain.Fixture;
import com.sr.task.domain.Match;
import com.sr.task.domain.Score;
import com.sr.task.domain.Team;
import com.sr.task.errors.GameAlreadyInProgressException;
import com.sr.task.errors.GameNotFoundException;
import com.sr.task.errors.ScoreIsNotGreaterException;

class InMemoryScoreBoardTest {

    private InMemoryScoreBoard scoreBoard;
    private final Team mexico = Team.of("Mexico");
    private final Team canada = Team.of("Canada");
    private final Team france = Team.of("France");
    private final Team germany = Team.of("Germany");
    private final Team england = Team.of("England");
    private final Team argentina = Team.of("Argentina");


    @BeforeEach
    void setUp() {
        scoreBoard = new InMemoryScoreBoard();
    }

    @Test
    void shouldThrowWhenStartingAlreadyInProgressGame() {
        Fixture fixture = Fixture.of(england, germany);
        scoreBoard.startGame(fixture);
        assertThrows(
            GameAlreadyInProgressException.class, 
            () ->  scoreBoard.startGame(fixture)
        );
    }

    @Test
    void shouldThrowWhenFinishingNonExistedGame() {
        scoreBoard.startGame(Fixture.of(england, germany));
        assertThrows(
            GameNotFoundException.class, 
            () ->  scoreBoard.finishGame(Fixture.of(france, argentina))
        );
    }

    @Test
    void shouldStartGameWithZeroScore() {
        scoreBoard.startGame(Fixture.of(england, france));
        List<Match> summary = scoreBoard.getSummary();
        assertEquals(1, summary.size());
        assertEquals(0, summary.get(0).score().home());
        assertEquals(0, summary.get(0).score().away());
    }

    @Test
    void shouldFinishGameAndRemoveFromSummary() {
        Fixture fixture = Fixture.of(germany, argentina);
        scoreBoard.startGame(fixture);
        scoreBoard.finishGame(fixture);
        assertTrue(scoreBoard.getSummary().isEmpty());        
    }

    @Test
    void shouldThrowWhenNewScoreNotProgress() {
        Fixture fixture = Fixture.of(england, germany);
        scoreBoard.startGame(fixture);
        scoreBoard.updateScore(fixture, Score.of(2, 0));
        assertThrows(
            ScoreIsNotGreaterException.class, 
            () ->  scoreBoard.updateScore(fixture, Score.of(1, 0))
        );
    }

    @Test
    void shouldReturnSummaryOrderedByTotalScoreAndThenByMostRecent() {
        scoreBoard.startGame(Fixture.of(germany, france));
        scoreBoard.startGame(Fixture.of(mexico, canada));
        scoreBoard.startGame(Fixture.of(argentina, england));

        scoreBoard.updateScore(Fixture.of(mexico,    canada),  Score.of(0, 1));
        scoreBoard.updateScore(Fixture.of(argentina, england), Score.of(1, 0));
        scoreBoard.updateScore(Fixture.of(germany,   france),  Score.of(1, 0));
        scoreBoard.updateScore(Fixture.of(argentina, england), Score.of(1, 1));
        scoreBoard.updateScore(Fixture.of(germany,   france),  Score.of(1, 1));
        scoreBoard.updateScore(Fixture.of(mexico,    canada),  Score.of(0, 2));
        scoreBoard.updateScore(Fixture.of(argentina, england), Score.of(2, 1));

        var summary = scoreBoard.getSummary();
        assertEquals(summary.get(0).fixture(), Fixture.of(argentina, england));
        assertEquals(summary.get(0).score(), Score.of(2, 1));
        assertEquals(summary.get(1).fixture(), Fixture.of(mexico, canada));
        assertEquals(summary.get(1).score(), Score.of(0, 2));
        assertEquals(summary.get(2).fixture(), Fixture.of(germany, france));
        assertEquals(summary.get(2).score(), Score.of(1, 1));
    }

    @Test
    void shouldHandleConcurrentScoreUpdatesProperly() throws InterruptedException {
        scoreBoard.startGame(Fixture.of(mexico, canada));
        final int threadCount = 10000;
        Score score = Score.of(0, 0);
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < threadCount; i++) {
                boolean isHomeGoal = i % 2 == 0;
                score = isHomeGoal ? score.homeGoal() : score.awayGoal();
                final Score scoreToSubmit = score;              
                executor.submit(() -> scoreBoard.updateScore(Fixture.of(mexico, canada), scoreToSubmit));
            }            
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Concurrency test timeout");
        }
        Match match = scoreBoard.getSummary().get(0);
        assertEquals(5000, match.score().home());
        assertEquals(5000, match.score().away());
        assertEquals(10000, match.score().total());
    }

    @Test
    void shouldPreventConcurrentGameStarts() throws InterruptedException {
        final int threadCount = 100;
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger exceptionCount = new AtomicInteger(0);    
        CyclicBarrier startBarrier = new CyclicBarrier(threadCount);
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < threadCount; i++) {
                executor.submit(() -> {
                    try {
                        startBarrier.await();
                        scoreBoard.startGame(Fixture.of(mexico, canada));
                        successCount.incrementAndGet();
                    } catch (GameAlreadyInProgressException e) {
                        exceptionCount.incrementAndGet();
                    } catch (Exception e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }            
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Concurrency test timeout");
        }
        assertEquals(1, successCount.get(), "Only one thread should successfully start the game");
        assertEquals(99, exceptionCount.get(), "Other threads should fail with exception");
        assertEquals(1, scoreBoard.getSummary().size());
    }
}
