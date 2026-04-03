package com.scribble.patterns.creational;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Factory / Registry
//  Provides access to specific concrete factories by string type.
// ═══════════════════════════════════════════════════════════
public class GameRoomFactorySelector {
    public static GameRoomFactory get(String type) {
        if ("public".equalsIgnoreCase(type)) {
            return new PublicRoomFactory();
        }
        return new PrivateRoomFactory();
    }
}
