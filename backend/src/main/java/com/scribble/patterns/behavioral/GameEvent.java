package com.scribble.patterns.behavioral;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Observer (Event Bus) — Event value-object
//  Immutable carrier for every domain event. The payload is
//  a Map<String,Object> so any event data can be carried
//  without coupling consumers to specific event types.
// ═══════════════════════════════════════════════════════════
public class GameEvent {
    private final GameEventType       type;
    private final String              roomCode;
    private final Map<String, Object> payload;

    public GameEvent(GameEventType type, String roomCode, Map<String, Object> payload) {
        this.type     = type;
        this.roomCode = roomCode;
        this.payload  = Collections.unmodifiableMap(new HashMap<>(payload));
    }

    public GameEventType       getType()     { return type; }
    public String              getRoomCode() { return roomCode; }
    public Map<String, Object> getPayload()  { return payload; }

    @Override public String toString() {
        return String.format("GameEvent{type=%s, room=%s}", type, roomCode);
    }
}
