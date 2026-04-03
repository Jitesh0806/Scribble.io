package com.scribble.patterns.behavioral;

import com.scribble.model.DrawStroke;
import com.scribble.model.Player;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Command — DrawCommand
//  Encapsulates a single drawing stroke. Stored in
//  CommandHistory for undo support and reconnect replay.
// ═══════════════════════════════════════════════════════════
public class DrawCommand extends AbstractGameCommand {
    private final DrawStroke stroke;

    public DrawCommand(Player player, DrawStroke stroke) {
        super(player);
        this.stroke = stroke;
    }

    @Override
    public void execute() {
        System.out.printf("[DrawCommand] %s draws stroke at (%.0f,%.0f)→(%.0f,%.0f)%n",
            player.getName(), stroke.x1, stroke.y1, stroke.x2, stroke.y2);
    }

    @Override
    public void undo() {
        System.out.printf("[DrawCommand] Undo stroke by %s%n", player.getName());
        // The canvas undo is handled client-side; server removes from history
    }

    public DrawStroke getStroke() { return stroke; }
}
