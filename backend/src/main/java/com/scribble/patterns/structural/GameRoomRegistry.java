package com.scribble.patterns.structural;

import com.scribble.game.GameRoom;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Singleton
//  Centralized registry to manage all active game rooms.
//  Ensures that across the entire server, there is only one
//  place that tracks active rooms.
// ═══════════════════════════════════════════════════════════
public class GameRoomRegistry {

    private static volatile GameRoomRegistry INSTANCE;

    public static GameRoomRegistry getInstance() {
        if (INSTANCE == null) {
            synchronized (GameRoomRegistry.class) {
                if (INSTANCE == null) {
                    INSTANCE = new GameRoomRegistry();
                }
            }
        }
        return INSTANCE;
    }

    private final Map<String, GameRoom> rooms = new ConcurrentHashMap<>();

    private GameRoomRegistry() {}

    public void register(String code, GameRoom room) {
        rooms.put(code, room);
    }

    public GameRoom getRoom(String code) {
        return rooms.get(code);
    }

    public boolean hasRoom(String code) {
        return rooms.containsKey(code);
    }

    public void unregister(String code) {
        rooms.remove(code);
    }

    public Collection<GameRoom> getAllRooms() {
        return rooms.values();
    }
}
