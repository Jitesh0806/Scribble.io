package com.scribble.patterns.behavioral;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Strategy
//  ScoringStrategy defines the algorithm interface for
//  calculating points. Implementations are interchangeable
//  at runtime — game rooms can use different scoring rules
//  without modifying GameRoom (Open/Closed Principle).
// ═══════════════════════════════════════════════════════════
public interface ScoringStrategy {

    /**
     * Points awarded to a guesser when they guess correctly.
     *
     * @param guessOrder     0-based rank (0 = first to guess)
     * @param totalGuessers  total players who can guess (excl. drawer)
     * @param timeRemaining  seconds left on the draw timer
     * @param totalTime      total seconds of the draw timer
     * @return points to award
     */
    int calculateGuessPoints(int guessOrder, int totalGuessers,
                             int timeRemaining, int totalTime);

    /**
     * Bonus points awarded to the drawer at round end,
     * based on how many players guessed correctly.
     *
     * @param correctGuesses number of correct guesses
     * @param totalGuessers  total players who could guess
     * @return bonus points for the drawer
     */
    int calculateDrawerBonus(int correctGuesses, int totalGuessers);
}
