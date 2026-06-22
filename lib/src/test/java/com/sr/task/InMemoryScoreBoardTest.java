package com.sr.task;

import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.sr.task.domain.Fixture;
import com.sr.task.domain.Team;
import com.sr.task.errors.GameAlreadyInProgressException;
import com.sr.task.errors.GameNotFoundException;

class InMemoryScoreBoardTest {

    private InMemoryScoreBoard scoreBoard;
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
}
