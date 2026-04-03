package com.scribble.patterns.structural;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Decorator (Component Interface)
//  Defines the standard service interface for processing
//  chat messages before they are broadcasted to the room.
// ═══════════════════════════════════════════════════════════
public interface ChatService {
    String process(String senderId, String senderName, String message);
}
