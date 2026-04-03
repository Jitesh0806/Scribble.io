package com.scribble.patterns.behavioral;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Chain of Responsibility — Abstract Handler
//  Each MessageHandler in the chain processes a ClientMessage
//  or passes it to the next handler. Handlers are linked
//  at startup and can terminate the chain by not calling next.
// ═══════════════════════════════════════════════════════════
public abstract class MessageHandler {
    protected MessageHandler next;

    public MessageHandler setNext(MessageHandler next) {
        this.next = next;
        return next; // enables fluent chaining: a.setNext(b).setNext(c)
    }

    public abstract void handle(ClientMessage message);

    protected void passToNext(ClientMessage message) {
        if (next != null) next.handle(message);
    }
}
