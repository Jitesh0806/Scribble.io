package com.scribble.patterns.behavioral;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Command — Command interface
//  Every player action (draw, guess, select-word) is
//  encapsulated as a Command object. This enables:
//    • Undo (pop from CommandHistory, call undo())
//    • Audit logging (who did what, when)
//    • Replay for reconnecting clients
// ═══════════════════════════════════════════════════════════
public interface GameCommand {
    void execute();
    void undo();
}
