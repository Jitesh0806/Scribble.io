package com.scribble.model;

import java.util.Map;

// Value-object: a snapshot of scores at a point in time.
// Introduced to avoid leaking the mutable scores map (Encapsulate Field refactoring).
public record ScoreSnapshot(Map<String, Integer> scores) {
    public int get(String playerId) { return scores.getOrDefault(playerId, 0); }
}
