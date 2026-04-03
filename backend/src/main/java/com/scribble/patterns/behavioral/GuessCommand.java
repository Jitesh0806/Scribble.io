package com.scribble.patterns.behavioral;

import com.scribble.model.Player;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Command — GuessCommand
//  Encapsulates a player's chat/guess message. Stored in
//  CommandHistory to allow audit trail and replay.
// ═══════════════════════════════════════════════════════════
public class GuessCommand extends AbstractGameCommand {
    private final String message;
    private final String roomCode;

    public GuessCommand(Player player, String roomCode, String message) {
        super(player);
        this.roomCode = roomCode;
        this.message  = message;
    }

    @Override
    public void execute() {
        System.out.printf("[GuessCommand] %s guesses: \"%s\" in room %s%n",
            player.getName(), message, roomCode);
    }

    @Override
    public void undo() {
        // Guesses cannot be undone (already broadcast/processed)
        System.out.printf("[GuessCommand] Undo not supported for guess: %s%n", message);
    }

    public String getMessage() { return message; }
    public String getRoomCode() { return roomCode; }
}
