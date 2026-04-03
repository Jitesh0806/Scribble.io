package com.scribble.patterns.behavioral;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Singleton + Observer (Event Bus)
//
//  Singleton: exactly one EventBus manages all game events
//  globally. Multiple instances would split subscribers —
//  some handlers would never receive events.
//  Uses double-checked locking for thread safety.
//
//  Observer: game logic publishes events; the WebSocket
//  handler and logger subscribe. Zero coupling between
//  producers and consumers.
// ═══════════════════════════════════════════════════════════
public class GameEventBus {

    // ── Singleton ────────────────────────────────────────────
    private static volatile GameEventBus INSTANCE;

    public static GameEventBus getInstance() {
        if (INSTANCE == null) {
            synchronized (GameEventBus.class) {
                if (INSTANCE == null) INSTANCE = new GameEventBus();
            }
        }
        return INSTANCE;
    }

    private GameEventBus() {}

    // ── Observer: subscriber lists ──────────────────────────
    private final List<Consumer<GameEvent>> allListeners    = new CopyOnWriteArrayList<>();
    private final ExecutorService           dispatchPool    = Executors.newCachedThreadPool();

    /** Subscribe to every event regardless of room. */
    public void subscribeAll(Consumer<GameEvent> listener) {
        allListeners.add(listener);
    }
    
    /** Subscribe to a specific event type. */
    public void subscribe(GameEventType type, Consumer<GameEvent> listener) {
        subscribeAll(e -> {
            if (e.getType() == type) listener.accept(e);
        });
    }

    /** Publish a domain event – dispatched on a background thread. */
    public void publish(GameEventType type, String roomCode, Map<String, Object> payload) {
        GameEvent event = new GameEvent(type, roomCode, payload);
        dispatchPool.submit(() -> {
            for (Consumer<GameEvent> l : allListeners) {
                try { l.accept(event); }
                catch (Exception e) {
                    System.err.println("[EventBus] Listener error: " + e.getMessage());
                }
            }
        });
    }

    /** Convenience overload with empty payload. */
    public void publish(GameEventType type, String roomCode) {
        publish(type, roomCode, Map.of());
    }
}
