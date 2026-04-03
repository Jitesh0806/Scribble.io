package com.scribble.patterns.behavioral;

import com.scribble.model.Player;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Command — SelectWordCommand
//  Encapsulates the drawer's word selection. Stored in
//  CommandHistory for audit logging.
// ═══════════════════════════════════════════════════════════
public class SelectWordCommand extends AbstractGameCommand {
    private final int choiceIndex;

    public SelectWordCommand(Player player, int choiceIndex) {
        super(player);
        this.choiceIndex = choiceIndex;
    }

    @Override
    public void execute() {
        System.out.printf("[SelectWordCommand] %s selected word choice index %d%n",
            player.getName(), choiceIndex);
    }

    @Override
    public void undo() {
        // Word selection cannot be undone once broadcast
        System.out.println("[SelectWordCommand] Undo not supported for word selection.");
    }

    public int getChoiceIndex() { return choiceIndex; }
}
