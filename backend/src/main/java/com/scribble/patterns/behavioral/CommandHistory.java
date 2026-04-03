package com.scribble.patterns.behavioral;

import java.util.ArrayDeque;
import java.util.Deque;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Command — CommandHistory (Invoker)
//  Stores executed commands in a bounded stack. Supports:
//    • undo() — reverses the last command
//    • Full audit log via iterator
// ═══════════════════════════════════════════════════════════
public class CommandHistory {
    private static final int MAX_HISTORY = 100;
    private final Deque<GameCommand> history = new ArrayDeque<>();

    /** Record an executed command in the history. */
    public void record(GameCommand command) {
        command.execute();
        history.push(command);
        if (history.size() > MAX_HISTORY) {
            // Trim oldest — convert to list, truncate, re-add
            Object[] arr = history.toArray();
            history.clear();
            for (int i = MAX_HISTORY - 1; i >= 0; i--)
                history.push((GameCommand) arr[i]);
        }
    }

    /** Undo the most recently recorded command. */
    public void undo() {
        if (!history.isEmpty()) history.pop().undo();
    }

    public boolean isEmpty()   { return history.isEmpty(); }
    public int     size()      { return history.size(); }
    public java.util.List<GameCommand> getAll() { return new java.util.ArrayList<>(history); }
}
