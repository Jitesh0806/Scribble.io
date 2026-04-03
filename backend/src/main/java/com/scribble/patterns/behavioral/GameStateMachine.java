package com.scribble.patterns.behavioral;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;

// ═══════════════════════════════════════════════════════════
//  PATTERN: State
//  Manages valid state transitions for a game room. Illegal
//  transitions (e.g., DRAWING -> LOBBY) are rejected, making
//  impossible game states structurally unrepresentable.
//
//  Replaces scattered boolean flags (gameActive, isDrawing)
//  that created impossible flag combinations.
// ═══════════════════════════════════════════════════════════
public class GameStateMachine {

    // Legal transition table
    private static final Map<GameState, Set<GameState>> TRANSITIONS = new EnumMap<>(GameState.class);
    static {
        TRANSITIONS.put(GameState.LOBBY,     EnumSet.of(GameState.SELECTING));
        TRANSITIONS.put(GameState.SELECTING, EnumSet.of(GameState.DRAWING, GameState.ROUND_END));
        TRANSITIONS.put(GameState.DRAWING,   EnumSet.of(GameState.ROUND_END, GameState.GAME_END));
        TRANSITIONS.put(GameState.ROUND_END, EnumSet.of(GameState.SELECTING, GameState.GAME_END));
        TRANSITIONS.put(GameState.GAME_END,  EnumSet.of(GameState.LOBBY));   // for rematch
    }

    private GameState current = GameState.LOBBY;
    private final List<BiConsumer<GameState, GameState>> listeners = new ArrayList<>();

    /** Attempt a state transition. Returns true if accepted. */
    public synchronized boolean transition(GameState next) {
        Set<GameState> allowed = TRANSITIONS.getOrDefault(current, EnumSet.noneOf(GameState.class));
        if (!allowed.contains(next)) {
            System.out.printf("[StateMachine] REJECTED %s -> %s%n", current, next);
            return false;
        }
        GameState prev = current;
        current = next;
        System.out.printf("[StateMachine] %s -> %s%n", prev, next);
        listeners.forEach(l -> l.accept(prev, next));
        return true;
    }

    public GameState getCurrent() { return current; }

    /** Register a listener that is called on every successful transition. */
    public void addListener(BiConsumer<GameState, GameState> listener) {
        listeners.add(listener);
    }
}
