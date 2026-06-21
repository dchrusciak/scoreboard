package com.sr.task;

import java.util.List;

import com.sr.task.domain.Match;
import com.sr.task.domain.Score;
import com.sr.task.domain.Team;

public interface ScoreBoard {
    void startGame(Team home, Team away);
    void updateScore(Team home, Team away, Score score);
    void finishGame(Team home, Team away);
    List<Match> getSummary();
}