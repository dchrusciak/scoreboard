package com.sr.task;

import java.util.List;

import com.sr.task.domain.Fixture;
import com.sr.task.domain.Match;
import com.sr.task.domain.Score;

public interface ScoreBoard {
    void startGame(Fixture fixture);
    void updateScore(Fixture fixture, Score score);
    void finishGame(Fixture fixture);
    List<Match> getSummary();
}
