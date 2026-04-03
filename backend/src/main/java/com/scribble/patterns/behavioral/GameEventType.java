package com.scribble.patterns.behavioral;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Observer (Event Bus)
//  GameEventType enumerates all domain events the system can
//  publish. Using an enum (vs raw Strings) catches typos at
//  compile time and enables exhaustive switch checks.
// ═══════════════════════════════════════════════════════════
public enum GameEventType {
    // Room lifecycle
    PLAYER_JOINED,
    PLAYER_LEFT,

    // Game flow
    GAME_STARTED,
    ROUND_STARTED,
    ROUND_ENDED,
    GAME_ENDED,

    // Turn mechanics
    WORD_CHOSEN,
    CORRECT_GUESS,
    WRONG_GUESS,
    HINT_REVEALED,

    // Drawing
    DRAW_STROKE,
    CANVAS_CLEARED,

    // Timer
    TIMER_TICK,

    // Chat
    CHAT_MESSAGE,

    // Scores
    SCORES_UPDATED,

    // Errors
    ERROR
}
