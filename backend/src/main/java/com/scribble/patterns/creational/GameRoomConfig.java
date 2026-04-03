package com.scribble.patterns.creational;

import java.util.Map;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Builder
//  Contains configuration for creating a GameRoom. Reduces
//  constructor parameter explosion and provides sane defaults.
// ═══════════════════════════════════════════════════════════
public class GameRoomConfig {
    public final String roomCode;
    public final boolean isPrivate;
    public final int maxPlayers;
    public final int rounds;
    public final int drawTime;
    public final Map<String, String> customWords;

    private GameRoomConfig(Builder builder) {
        this.roomCode    = builder.roomCode;
        this.isPrivate   = builder.isPrivate;
        this.maxPlayers  = builder.maxPlayers;
        this.rounds      = builder.rounds;
        this.drawTime    = builder.drawTime;
        this.customWords = builder.customWords;
    }

    public static class Builder {
        private String roomCode;
        private boolean isPrivate   = false;
        private int maxPlayers      = 8;
        private int rounds          = 3;
        private int drawTime        = 80;
        private Map<String, String> customWords = Map.of();

        public Builder(String roomCode) { this.roomCode = roomCode; }

        public Builder setPrivate(boolean isPrivate) { this.isPrivate = isPrivate; return this; }
        public Builder setMaxPlayers(int maxPlayers) { this.maxPlayers = Math.min(Math.max(2, maxPlayers), 20); return this; }
        public Builder setRounds(int rounds)         { this.rounds = Math.min(Math.max(1, rounds), 10); return this; }
        public Builder setDrawTime(int drawTime)     { this.drawTime = Math.min(Math.max(30, drawTime), 180); return this; }
        public Builder setCustomWords(Map<String, String> words) { this.customWords = words == null ? Map.of() : words; return this; }

        public GameRoomConfig build() { return new GameRoomConfig(this); }
    }
}
