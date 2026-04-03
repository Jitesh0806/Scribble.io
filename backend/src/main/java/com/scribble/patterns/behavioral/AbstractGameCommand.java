package com.scribble.patterns.behavioral;

import com.scribble.model.Player;
import java.time.Instant;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Command — Abstract base
//  Provides common fields (player, timestamp) shared by all
//  concrete command classes (DrawCommand, GuessCommand, etc.)
// ═══════════════════════════════════════════════════════════
public abstract class AbstractGameCommand implements GameCommand {
    protected final Player    player;
    protected final Instant   createdAt;

    protected AbstractGameCommand(Player player) {
        this.player    = player;
        this.createdAt = Instant.now();
    }

    public Player  getPlayer()    { return player; }
    public Instant getCreatedAt() { return createdAt; }
}
