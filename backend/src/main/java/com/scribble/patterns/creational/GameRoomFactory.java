package com.scribble.patterns.creational;

import java.util.Map;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Factory Method
//  Defines the interface for creating GameRoom configs. Allows
//  subclasses to alter the type of room created (e.g. standard vs private).
// ═══════════════════════════════════════════════════════════
public interface GameRoomFactory {
    GameRoomConfig create(String code, Map<String, Object> options);
}

// Concrete Factory for private rooms
class PrivateRoomFactory implements GameRoomFactory {
    @Override
    public GameRoomConfig create(String code, Map<String, Object> options) {
        return new GameRoomConfig.Builder(code)
            .setPrivate(true)
            .setMaxPlayers(parse(options.get("maxPlayers"), 8))
            .setRounds(parse(options.get("rounds"), 3))
            .setDrawTime(parse(options.get("drawTime"), 80))
            .build();
    }
    private int parse(Object v, int def) {
        if(v instanceof Number n) return n.intValue();
        if(v instanceof String s) {
            try { return Integer.parseInt(s); } catch (Exception e) { return def; }
        }
        return def;
    }
}

// Concrete Factory for public matchmaking rooms
class PublicRoomFactory implements GameRoomFactory {
    @Override
    public GameRoomConfig create(String code, Map<String, Object> options) {
        return new GameRoomConfig.Builder(code)
            .setPrivate(false)
            .setMaxPlayers(10)
            .setRounds(4)
            .setDrawTime(60) // faster games for public
            .build();
    }
}
