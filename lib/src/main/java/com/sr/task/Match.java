package com.sr.task;

public record Match(
    String homeTeam, 
    String awayTeam, 
    int homeScore, 
    int awayScore
) {}
