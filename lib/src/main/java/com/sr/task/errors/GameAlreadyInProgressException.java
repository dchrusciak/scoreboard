package com.sr.task.errors;

public class GameAlreadyInProgressException extends RuntimeException {
    public GameAlreadyInProgressException(String message) { super(message); }
}