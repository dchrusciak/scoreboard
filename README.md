# ScoreBoard

The main logic is in [InMemoryScoreBoard](lib/src/main/java/com/sr/task/InMemoryScoreBoard.java)

# Tests

To run tests use:

```
./gradlew test
```

# Assumptions

I assumed that the key issue in that task was resolving concurrent updates of match scores. For this purpose, I used ConcurrentHashMap, which guarantees thread safety. Perhaps a better solution would be to use CQRS and event-sourcing (with HomeGoalEvent, AwayGoalEvent), but the ScoreBoard class interface doesn't allow that. I also considered using [Apache Pekko Framework](https://github.com/apache/pekko) and actors model, but the task specifies to keep it simple. Furthermore, I added validation to the updateScore() method that the next score must be greater than the previous one, in case the scores arrive in reverse order.
