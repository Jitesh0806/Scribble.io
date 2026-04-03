package com.scribble.model;

import java.util.UUID;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Builder
//  Justification: Player has many optional fields (avatarColor,
//  score, isReady). Builder avoids telescoping constructors and
//  provides readable, validated construction.
// ═══════════════════════════════════════════════════════════
public class Player {
    private final String id;
    private String name;
    private String avatarColor;
    private int score;

    private Player(Builder b) {
        this.id          = UUID.randomUUID().toString();
        this.name        = b.name;
        this.avatarColor = b.avatarColor;
        this.score       = 0;
    }

    // ── Builder ─────────────────────────────────────────────
    public static class Builder {
        private String name        = "Anonymous";
        private String avatarColor = "#7c3aed";

        public Builder name(String name)               { this.name = name; return this; }
        public Builder avatarColor(String avatarColor) { this.avatarColor = avatarColor; return this; }
        public Player  build()                         { return new Player(this); }
    }

    // ── Accessors ────────────────────────────────────────────
    public String getId()          { return id; }
    public String getName()        { return name; }
    public String getAvatarColor() { return avatarColor; }
    public int    getScore()       { return score; }

    public void setName(String name)               { this.name = name; }
    public void setAvatarColor(String avatarColor) { this.avatarColor = avatarColor; }
    public void addScore(int pts)                  { this.score += pts; }
    public void resetScore()                       { this.score = 0; }

    @Override public String toString() {
        return String.format("Player{id=%s, name=%s, score=%d}", id, name, score);
    }
}
