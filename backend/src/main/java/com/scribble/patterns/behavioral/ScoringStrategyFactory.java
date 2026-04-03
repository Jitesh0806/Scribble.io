package com.scribble.patterns.behavioral;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Strategy — Concrete implementations
//
//  ClassicScoringStrategy:    standard scoring, time-weighted
//  SpeedScoringStrategy:      big rewards for fast guesses
//  TournamentScoringStrategy: flat bonus, no time advantage
//
//  PATTERN: Factory Method (ScoringStrategyFactory)
//  Selects the right strategy at room-creation time.
// ═══════════════════════════════════════════════════════════

// Classic: 500 base, decreasing per extra guesser, time bonus up to 100
class ClassicScoringStrategy implements ScoringStrategy {
    @Override
    public int calculateGuessPoints(int guessOrder, int totalGuessers,
                                    int timeRemaining, int totalTime) {
        int base     = Math.max(500 - guessOrder * 100, 100);
        int timeBonus = (totalTime > 0) ? (int)(100.0 * timeRemaining / totalTime) : 0;
        return base + timeBonus;
    }
    @Override
    public int calculateDrawerBonus(int correctGuesses, int totalGuessers) {
        if (totalGuessers == 0) return 0;
        return (int)(50.0 * correctGuesses / totalGuessers) * 10;  // up to 500
    }
}

// Speed: huge bonus for first guess, drops off sharply
class SpeedScoringStrategy implements ScoringStrategy {
    @Override
    public int calculateGuessPoints(int guessOrder, int totalGuessers,
                                    int timeRemaining, int totalTime) {
        int base = Math.max(1000 - guessOrder * 200, 50);
        int speed = (totalTime > 0) ? (int)(200.0 * timeRemaining / totalTime) : 0;
        return base + speed;
    }
    @Override
    public int calculateDrawerBonus(int correctGuesses, int totalGuessers) {
        return correctGuesses * 75;
    }
}

// Tournament: flat scoring — skill over speed
class TournamentScoringStrategy implements ScoringStrategy {
    @Override
    public int calculateGuessPoints(int guessOrder, int totalGuessers,
                                    int timeRemaining, int totalTime) {
        return 300; // everyone who guesses correctly gets the same
    }
    @Override
    public int calculateDrawerBonus(int correctGuesses, int totalGuessers) {
        return correctGuesses * 50;
    }
}

// Factory: maps strategy name to implementation
public class ScoringStrategyFactory {
    public static ScoringStrategy create(String type) {
        return switch (type.toLowerCase()) {
            case "speed"      -> new SpeedScoringStrategy();
            case "tournament" -> new TournamentScoringStrategy();
            default           -> new ClassicScoringStrategy();
        };
    }
}
