package com.scribble;

import com.scribble.model.*;
import com.scribble.patterns.behavioral.*;
import com.scribble.patterns.creational.*;
import com.scribble.patterns.structural.*;
import org.junit.jupiter.api.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

// ═══════════════════════════════════════════════════════════════
//  Unit Tests — one test class per pattern
//  Demonstrates that each pattern is testable in isolation
//  (impossible in the original monolithic design)
// ═══════════════════════════════════════════════════════════════

class PatternTests {

    // ────────────────────────────────────────────────────────────
    //  BUILDER PATTERN
    // ────────────────────────────────────────────────────────────
    @Nested
    @DisplayName("Builder Pattern — Player.Builder")
    class BuilderTests {

        @Test
        @DisplayName("Valid player builds successfully")
        void buildsWithRequiredFields() {
            Player p = new Player.Builder()
                .name("Alice")
                .avatarColor("#ff0000")
                .build();

            assertEquals("Alice", p.getName());
            assertEquals("#ff0000", p.getAvatarColor());
            assertEquals("none", p.getAvatarAccessory()); // default
            assertNotNull(p.getId());
        }

        @Test
        @DisplayName("Missing name throws IllegalStateException")
        void missingNameThrows() {
            assertThrows(IllegalStateException.class, () ->
                new Player.Builder().build()
            );
        }

        @Test
        @DisplayName("Default avatar color applied when omitted")
        void defaultAvatarColor() {
            Player p = new Player.Builder().name("Bob").build();
            assertEquals("#FF5733", p.getAvatarColor());
        }
    }

    // ────────────────────────────────────────────────────────────
    //  SINGLETON PATTERN
    // ────────────────────────────────────────────────────────────
    @Nested
    @DisplayName("Singleton Pattern — GameEventBus")
    class SingletonTests {

        @Test
        @DisplayName("getInstance() always returns same object")
        void sameInstance() {
            GameEventBus a = GameEventBus.getInstance();
            GameEventBus b = GameEventBus.getInstance();
            assertSame(a, b, "Singleton must return identical reference");
        }

        @Test
        @DisplayName("Events published in one reference are received by all")
        void sharedState() {
            GameEventBus bus = GameEventBus.getInstance();
            AtomicInteger count = new AtomicInteger(0);

            bus.subscribe(GameEventType.CHAT_MESSAGE, e -> count.incrementAndGet());
            bus.publish(GameEventType.CHAT_MESSAGE, "room1", Map.of("sender","x","message","hi"));

            assertTrue(count.get() >= 1);
        }
    }

    // ────────────────────────────────────────────────────────────
    //  OBSERVER PATTERN
    // ────────────────────────────────────────────────────────────
    @Nested
    @DisplayName("Observer Pattern — GameEventBus")
    class ObserverTests {

        @Test
        @DisplayName("All subscribers notified on publish")
        void multipleSubscribersNotified() {
            GameEventBus bus = GameEventBus.getInstance();
            List<String> log = new ArrayList<>();

            bus.subscribe(GameEventType.ROUND_STARTED, e -> log.add("listener1"));
            bus.subscribe(GameEventType.ROUND_STARTED, e -> log.add("listener2"));
            bus.publish(GameEventType.ROUND_STARTED, "room99", Map.of("round",1));

            assertTrue(log.contains("listener1"));
            assertTrue(log.contains("listener2"));
        }

        @Test
        @DisplayName("Event payload is delivered correctly")
        void payloadDelivered() {
            GameEventBus bus = GameEventBus.getInstance();
            List<Object> received = new ArrayList<>();

            bus.subscribe(GameEventType.CORRECT_GUESS, e -> received.add(e.get("points")));
            bus.publish(GameEventType.CORRECT_GUESS, "room1", Map.of("points", 100, "playerId","p1"));

            assertEquals(100, received.get(received.size() - 1));
        }
    }

    // ────────────────────────────────────────────────────────────
    //  STRATEGY PATTERN
    // ────────────────────────────────────────────────────────────
    @Nested
    @DisplayName("Strategy Pattern — ScoringStrategy")
    class StrategyTests {

        @Test
        @DisplayName("Classic strategy: first guesser gets 100 pts")
        void classicFirstGuess() {
            ScoringStrategy classic = ScoringStrategyFactory.create("classic");
            int pts = classic.calculateGuessPoints(0, 4, 60, 80);
            assertEquals(100, pts);
        }

        @Test
        @DisplayName("Classic strategy: minimum 50 points enforced")
        void classicMinPoints() {
            ScoringStrategy classic = ScoringStrategyFactory.create("classic");
            int pts = classic.calculateGuessPoints(10, 4, 5, 80); // 100 - 100 = below 50
            assertEquals(50, pts);
        }

        @Test
        @DisplayName("Speed strategy: more time remaining = more points")
        void speedStrategyTimeBonus() {
            ScoringStrategy speed = ScoringStrategyFactory.create("speed");
            int early = speed.calculateGuessPoints(0, 4, 79, 80); // guessed immediately
            int late  = speed.calculateGuessPoints(0, 4, 5,  80); // guessed last second
            assertTrue(early > late, "Faster guess should earn more in speed mode");
        }

        @Test
        @DisplayName("Tournament strategy: all guessers get same points")
        void tournamentFlatPoints() {
            ScoringStrategy tournament = ScoringStrategyFactory.create("tournament");
            int first  = tournament.calculateGuessPoints(0, 4, 60, 80);
            int second = tournament.calculateGuessPoints(1, 4, 40, 80);
            assertEquals(first, second, "Tournament scoring is flat");
        }

        @Test
        @DisplayName("Strategy is interchangeable at runtime")
        void strategySwappable() {
            ScoringStrategy[] strategies = {
                ScoringStrategyFactory.create("classic"),
                ScoringStrategyFactory.create("speed"),
                ScoringStrategyFactory.create("tournament")
            };
            // All strategies implement the same interface — no cast needed
            for (ScoringStrategy s : strategies) {
                int pts = s.calculateGuessPoints(0, 4, 60, 80);
                assertTrue(pts > 0, "All strategies must return positive points");
            }
        }
    }

    // ────────────────────────────────────────────────────────────
    //  STATE PATTERN
    // ────────────────────────────────────────────────────────────
    @Nested
    @DisplayName("State Pattern — GameStateMachine")
    class StateTests {

        @Test
        @DisplayName("Starts in LOBBY state")
        void initialState() {
            GameStateMachine sm = new GameStateMachine();
            assertEquals(GameState.LOBBY, sm.getCurrent());
        }

        @Test
        @DisplayName("Valid transitions succeed")
        void validTransitions() {
            GameStateMachine sm = new GameStateMachine();
            assertDoesNotThrow(() -> sm.transition(GameState.SELECTING));
            assertDoesNotThrow(() -> sm.transition(GameState.DRAWING));
            assertDoesNotThrow(() -> sm.transition(GameState.ROUND_END));
            assertDoesNotThrow(() -> sm.transition(GameState.GAME_END));
        }

        @Test
        @DisplayName("Invalid transition throws IllegalStateException")
        void invalidTransitionThrows() {
            GameStateMachine sm = new GameStateMachine();
            // Can't jump from LOBBY directly to DRAWING
            assertThrows(IllegalStateException.class, () ->
                sm.transition(GameState.DRAWING)
            );
        }

        @Test
        @DisplayName("State change listeners are notified")
        void listenerNotified() {
            GameStateMachine sm = new GameStateMachine();
            List<String> log = new ArrayList<>();

            sm.addListener((from, to) -> log.add(from + "→" + to));
            sm.transition(GameState.SELECTING);

            assertEquals("LOBBY→SELECTING", log.get(0));
        }
    }

    // ────────────────────────────────────────────────────────────
    //  DECORATOR PATTERN
    // ────────────────────────────────────────────────────────────
    @Nested
    @DisplayName("Decorator Pattern — Chat Filter Stack")
    class DecoratorTests {

        private final ChatService filtered = ChatServiceFactory.createFiltered();

        @Test
        @DisplayName("Clean message passes through unmodified")
        void cleanMessagePasses() {
            String result = filtered.process("p1", "Alice", "hello world");
            assertEquals("hello world", result);
        }

        @Test
        @DisplayName("Profanity filter blocks bad words")
        void profanityBlocked() {
            String result = filtered.process("p1", "Alice", "badword1 here");
            assertNull(result, "Profanity should be blocked (null)");
        }

        @Test
        @DisplayName("URL blocker stops links")
        void urlBlocked() {
            String result = filtered.process("p1", "Alice", "visit http://spam.com for free stuff");
            assertNull(result, "URLs should be blocked");
        }

        @Test
        @DisplayName("Caps-lock spam is lowercased, not blocked")
        void capsLockLowered() {
            String result = filtered.process("p1", "Alice", "THIS IS SHOUTING");
            assertNotNull(result);
            assertEquals("this is shouting", result);
        }
    }

    // ────────────────────────────────────────────────────────────
    //  FACTORY METHOD PATTERN
    // ────────────────────────────────────────────────────────────
    @Nested
    @DisplayName("Factory Method — GameRoomFactorySelector")
    class FactoryTests {

        @Test
        @DisplayName("Public room factory produces non-private room")
        void publicRoomIsPublic() {
            GameRoomConfig config = GameRoomFactorySelector.get("public")
                .create("1234", Map.of("maxPlayers", 8, "rounds", 3, "drawTime", 80));
            assertFalse(config.isPrivate);
        }

        @Test
        @DisplayName("Private room factory produces private room")
        void privateRoomIsPrivate() {
            GameRoomConfig config = GameRoomFactorySelector.get("private")
                .create("5678", Map.of());
            assertTrue(config.isPrivate);
        }

        @Test
        @DisplayName("Unknown room type throws")
        void unknownTypeThrows() {
            assertThrows(IllegalArgumentException.class, () ->
                GameRoomFactorySelector.get("tournament")
            );
        }
    }

    // ────────────────────────────────────────────────────────────
    //  COMMAND PATTERN
    // ────────────────────────────────────────────────────────────
    @Nested
    @DisplayName("Command Pattern — CommandHistory")
    class CommandTests {

        @Test
        @DisplayName("Commands are recorded in history")
        void commandsRecorded() {
            CommandHistory history = new CommandHistory();
            Player player = new Player.Builder().name("Alice").build();

            DrawCommand cmd = new DrawCommand(player, new DrawStroke(player.getId()));
            history.record(cmd);

            assertEquals(1, history.getAll().size());
            assertEquals("DRAW", history.getAll().get(0).getType());
        }

        @Test
        @DisplayName("History is capped at 500 commands")
        void historyCapped() {
            CommandHistory history = new CommandHistory();
            Player player = new Player.Builder().name("Bob").build();

            for (int i = 0; i < 600; i++) {
                history.record(new DrawCommand(player, new DrawStroke(player.getId())));
            }

            assertTrue(history.getAll().size() <= 500, "History must be bounded");
        }

        @Test
        @DisplayName("DrawStroke can be cloned for undo (Prototype)")
        void strokeClonedForUndo() {
            DrawStroke original = new DrawStroke("player1");
            DrawStroke clone    = original.clone();

            assertNotSame(original, clone, "Clone must be a different object");
        }
    }
}
