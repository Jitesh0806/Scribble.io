package com.scribble.patterns.behavioral;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Chain of Responsibility — Concrete Handlers & Chain Builder
//  Each handler validates one aspect of an incoming message.
//  If a handler rejects a message, it doesn't call passToNext(),
//  stopping execution before it reaches the game logic.
// ═══════════════════════════════════════════════════════════

// 1. Validates that the message has a type
class ValidationHandler extends MessageHandler {
    @Override
    public void handle(ClientMessage message) {
        if (message.type() == null || message.type().isBlank()) {
            System.err.println("[Validation] Dropped message: missing type");
            return; // Chain stops
        }
        passToNext(message);
    }
}

// 2. Implements a Proxy-like rate limit to prevent spam
class RateLimitHandler extends MessageHandler {
    private final Map<String, AtomicInteger> drawCounts = new ConcurrentHashMap<>();
    private long lastReset = System.currentTimeMillis();

    @Override
    public void handle(ClientMessage message) {
        // Only rate limit SET_NAME and DRAW (which can spam quickly)
        if (!"DRAW".equals(message.type())) {
            passToNext(message);
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastReset > 1000) {
            drawCounts.clear();
            lastReset = now;
        }

        String pid = message.player().getId();
        int count = drawCounts.computeIfAbsent(pid, k -> new AtomicInteger(0)).incrementAndGet();

        // Max 60 draw events per second from one player
        if (count > 60) {
            // Drop it silently
            return; // Chain stops
        }
        passToNext(message);
    }
}

// 3. Central logging for all valid messages
class LoggingHandler extends MessageHandler {
    @Override
    public void handle(ClientMessage message) {
        System.out.printf("[Logger] Route: %s -> %s%n", message.player().getName(), message.type());
        passToNext(message);
    }
}

// Chain Builder
public class MessageHandlerChain {
    /**
     * Builds and returns the head of the chain.
     * The `gameController` is the final handler that executes the domain logic.
     */
    public static MessageHandler build(MessageHandler gameController) {
        MessageHandler head = new ValidationHandler();
        head.setNext(new RateLimitHandler())
            .setNext(new LoggingHandler())
            .setNext(gameController);
        return head;
    }
}
