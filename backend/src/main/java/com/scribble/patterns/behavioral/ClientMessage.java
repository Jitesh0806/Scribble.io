package com.scribble.patterns.behavioral;

import com.scribble.model.Player;
import java.util.Map;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Chain of Responsibility — Message (request) type
//  A ClientMessage wraps an incoming WebSocket message and
//  carries it through the handler chain.
// ═══════════════════════════════════════════════════════════
public record ClientMessage(Player player, String type, Map<String, Object> data) {}
