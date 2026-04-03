package com.scribble.game;

import com.scribble.model.*;
import com.scribble.patterns.behavioral.*;
import com.scribble.patterns.creational.GameRoomConfig;
import com.scribble.service.TimerService;
import com.scribble.service.WordService;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class GameRoom {
    private final String roomCode;
    private final boolean isPrivate;
    private final int maxPlayers;
    private final int rounds;
    private final int drawTime;
    private final GameStateMachine stateMachine;
    private final ScoringStrategy  scoring;
    private final GameEventBus     eventBus;
    private final TimerService     timerService;
    private final WordService      wordService;
    private final CommandHistory   commandHistory;
    private final List<Player>     players   = new CopyOnWriteArrayList<>();
    private final Map<String,Integer> scores  = new HashMap<>();
    private final Map<String,Boolean> hasGuessed = new HashMap<>();
    private Player host;
    private int    currentRound = 0, currentPlayerIndex = 0;
    private String currentWord  = "";
    private String[] wordChoices = new String[3];

    public GameRoom(GameRoomConfig config, ScoringStrategy scoring,
                    GameEventBus eventBus, TimerService timerService, WordService wordService) {
        this.roomCode = config.roomCode; this.isPrivate = config.isPrivate;
        this.maxPlayers = config.maxPlayers; this.rounds = config.rounds; this.drawTime = config.drawTime;
        this.scoring = scoring; this.eventBus = eventBus;
        this.timerService = timerService; this.wordService = wordService;
        this.stateMachine = new GameStateMachine(); this.commandHistory = new CommandHistory();
        stateMachine.addListener(this::onStateTransition);
    }

    public boolean addPlayer(Player player) {
        if (players.size() >= maxPlayers || stateMachine.getCurrent() != GameState.LOBBY) return false;
        players.add(player); scores.put(player.getId(), 0);
        if (host == null) host = player;
        eventBus.publish(GameEventType.PLAYER_JOINED, roomCode,
            Map.of("playerId", player.getId(), "playerName", player.getName()));
        return true;
    }

    public void removePlayer(Player player) {
        players.remove(player); scores.remove(player.getId());
        if (player == host && !players.isEmpty()) host = players.get(0);
        eventBus.publish(GameEventType.PLAYER_LEFT, roomCode, Map.of("playerId", player.getId()));
    }

    public void startGame(Player requester) {
        if (requester != host || players.size() < 2) return;
        stateMachine.transition(GameState.SELECTING);
        currentRound = 0; currentPlayerIndex = 0; scores.replaceAll((k,v) -> 0);
        eventBus.publish(GameEventType.GAME_STARTED, roomCode, Map.of("totalRounds", rounds));
        nextRound();
    }

    protected final void nextRound() {
        if (currentRound >= rounds) { endGame(); return; }
        currentRound++; hasGuessed.clear();
        eventBus.publish(GameEventType.ROUND_STARTED, roomCode, Map.of("round", currentRound, "totalRounds", rounds));
        Player drawer = players.get(currentPlayerIndex);
        wordChoices = wordService.getRandomChoices(3);
        eventBus.publish(GameEventType.WORD_CHOSEN, roomCode,
            Map.of("targetPlayerId", drawer.getId(), "choices", String.join(",", wordChoices)));
        
        // Start a 15-second timer for word selection with ticks
        int[] wcLeft = {15};
        timerService.scheduleRepeating("word-choice-" + roomCode, 1_000, () -> {
            wcLeft[0]--;
            eventBus.publish(GameEventType.TIMER_TICK, roomCode, Map.of("remaining", wcLeft[0]));
            if (wcLeft[0] <= 0) {
                timerService.cancel("word-choice-" + roomCode);
                autoSelectWord();
            }
        });
    }

    public void onWordSelected(Player player, int choiceIndex) {
        if (players.get(currentPlayerIndex) != player) return;
        timerService.cancel("word-choice-" + roomCode);
        currentWord = wordChoices[choiceIndex];
        stateMachine.transition(GameState.DRAWING);
        eventBus.publish(GameEventType.WORD_CHOSEN, roomCode,
            Map.of("maskedWord", getMasked(0), "wordLength", currentWord.length()));
        startDrawingTimer();
    }

    public void processGuess(Player guesser, String guess) {
        if (hasGuessed.getOrDefault(guesser.getId(), false)) return;
        if (players.get(currentPlayerIndex) == guesser) return;
        if (guess.trim().equalsIgnoreCase(currentWord)) {
            hasGuessed.put(guesser.getId(), true);
            int pts = scoring.calculateGuessPoints(hasGuessed.size()-1, players.size()-1,
                timerService.getRemaining("draw-" + roomCode), drawTime);
            scores.merge(guesser.getId(), pts, Integer::sum); guesser.addScore(pts);
            eventBus.publish(GameEventType.CORRECT_GUESS, roomCode,
                Map.of("playerId", guesser.getId(), "playerName", guesser.getName(), "points", pts));
            eventBus.publish(GameEventType.CHAT_MESSAGE, roomCode,
                Map.of("sender", "System", "message", guesser.getName() + " guessed the word!"));
            if (hasGuessed.size() >= players.size()-1) endRound();
        } else {
            eventBus.publish(GameEventType.CHAT_MESSAGE, roomCode,
                Map.of("sender", guesser.getName(), "message", guess));
        }
    }

    private void startDrawingTimer() {
        int[] elapsed = {0};
        timerService.scheduleRepeating("draw-" + roomCode, 1_000, () -> {
            elapsed[0]++;
            int remaining = drawTime - elapsed[0];
            eventBus.publish(GameEventType.TIMER_TICK, roomCode, Map.of("remaining", remaining));
            if (remaining <= 0 || hasGuessed.size() >= players.size()-1) {
                timerService.cancel("draw-" + roomCode); endRound();
            }
        });
    }

    private void endRound() {
        if (stateMachine.getCurrent() != GameState.DRAWING) return;
        stateMachine.transition(GameState.ROUND_END);
        timerService.cancel("draw-" + roomCode);
        Player drawer = players.get(currentPlayerIndex);
        int bonus = scoring.calculateDrawerBonus(hasGuessed.size(), players.size()-1);
        scores.merge(drawer.getId(), bonus, Integer::sum); drawer.addScore(bonus);
        eventBus.publish(GameEventType.ROUND_ENDED, roomCode, Map.of("word", currentWord, "drawerBonus", bonus));
        currentPlayerIndex = (currentPlayerIndex+1) % players.size();
        
        // Start a 5-second transition timer with ticks
        int[] trLeft = {5};
        timerService.scheduleRepeating("next-round-" + roomCode, 1_000, () -> {
            trLeft[0]--;
            eventBus.publish(GameEventType.TIMER_TICK, roomCode, Map.of("remaining", trLeft[0]));
            if (trLeft[0] <= 0) {
                timerService.cancel("next-round-" + roomCode);
                stateMachine.transition(GameState.SELECTING); nextRound();
            }
        });
    }

    private void endGame() {
        stateMachine.transition(GameState.GAME_END);
        Player winner = players.stream().max(Comparator.comparingInt(p -> scores.getOrDefault(p.getId(),0))).orElse(players.get(0));
        eventBus.publish(GameEventType.GAME_ENDED, roomCode,
            Map.of("winnerId", winner.getId(), "winnerName", winner.getName(), "winnerScore", scores.getOrDefault(winner.getId(),0)));
    }

    private void autoSelectWord() { if (stateMachine.getCurrent() == GameState.SELECTING) onWordSelected(players.get(currentPlayerIndex), 0); }

    private String getMasked(int revealCount) {
        int toReveal = Math.min(revealCount, currentWord.length()/3);
        char[] masked = new char[currentWord.length()]; Arrays.fill(masked, '_');
        Set<Integer> pos = new HashSet<>(); Random rand = new Random();
        while (pos.size() < toReveal) pos.add(rand.nextInt(currentWord.length()));
        for (int p : pos) masked[p] = currentWord.charAt(p);
        return new String(masked);
    }

    private void onStateTransition(GameState from, GameState to) {
        System.out.printf("[Room %s] %s -> %s%n", roomCode, from, to);
    }

    public String    getRoomCode()   { return roomCode; }
    public boolean   isPrivate()     { return isPrivate; }
    public int       getPlayerCount(){ return players.size(); }
    public int       getMaxPlayers() { return maxPlayers; }
    public GameState getState()      { return stateMachine.getCurrent(); }
    public boolean   isHost(Player p){ return p == host; }
    public List<Player> getPlayers() { return players; }
    public CommandHistory getCommandHistory() { return commandHistory; }
}
