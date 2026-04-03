package com.scribble.patterns.behavioral;

// ═══════════════════════════════════════════════════════════
//  PATTERN: State
//  GameState is the State enum for the GameStateMachine.
//  Each value represents a valid phase of a game room.
// ═══════════════════════════════════════════════════════════
public enum GameState {
    LOBBY,       // Waiting for players, host can start
    SELECTING,   // Drawer is choosing a word
    DRAWING,     // Active draw / guess round
    ROUND_END,   // Brief pause between rounds (showing results)
    GAME_END     // All rounds done, winner announced
}
