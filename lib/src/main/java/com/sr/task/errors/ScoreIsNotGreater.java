package com.sr.task.errors;

public class ScoreIsNotGreater extends RuntimeException {
    public ScoreIsNotGreater(String message) { super(message); }
}
