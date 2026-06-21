package com.sr.task.domain;

public record Match(
    Team home, 
    Team away, 
    Score score
) {}
