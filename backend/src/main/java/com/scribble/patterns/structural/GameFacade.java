package com.scribble.patterns.structural;
import com.scribble.model.*;
import com.scribble.patterns.behavioral.*;
import com.scribble.patterns.creational.*;
import com.scribble.game.GameRoom;
import com.scribble.service.WordService;
import com.scribble.service.TimerService;
import java.util.*;
public class GameFacade {
    private final GameRoomRegistry registry = GameRoomRegistry.getInstance();
    private final GameEventBus     eventBus = GameEventBus.getInstance();
    private final ChatService      chatService = ChatServiceFactory.createFiltered();
    private final TimerService     timerService = new TimerService();

    public String createRoom(Player player, String type, Map<String, Object> options) {
        String code = String.format("%04d", new Random().nextInt(10000));
        GameRoomConfig config = GameRoomFactorySelector.get(type).create(code, options);

        // Scoring strategy (Strategy Pattern)
        ScoringStrategy scoring = ScoringStrategyFactory.create("standard");

        // Word service (Abstract Factory Pattern behind the scenes)
        String theme = (String) options.getOrDefault("theme", "standard");
        WordService wordService = new WordService(theme, "medium", config.customWords);

        GameRoom room = new GameRoom(config, scoring, eventBus, timerService, wordService);
        registry.register(code, room);
        room.addPlayer(player);

        return code;
    }

    public boolean joinRoom(Player player, String roomCode) {
        if (!registry.hasRoom(roomCode)) return false;
        GameRoom room = getRoom(roomCode);
        return room != null && room.addPlayer(player);
    }

    public List<Player> getPlayers(String roomCode) {
        GameRoom room = getRoom(roomCode);
        return room != null ? room.getPlayers() : Collections.emptyList();
    }

    public String getRoomState(String roomCode) {
        GameRoom room = getRoom(roomCode);
        return room != null ? room.getState().name() : "LOBBY";
    }

    public void startGame(Player player, String roomCode) {
        GameRoom room = getRoom(roomCode);
        if (room != null) room.startGame(player);
    }

    private GameRoom getRoom(String code) {
        return (GameRoom) registry.getAllRooms().stream()
            .filter(r -> ((GameRoom)r).getRoomCode().equals(code))
            .findFirst().orElse(null);
    }
    public void selectWord(Player player, String roomCode, int index) {
        GameRoom room = getRoom(roomCode);
        if (room != null) room.onWordSelected(player, index);
    }
    public void playerDraw(Player player, String roomCode, DrawStroke stroke) {
        eventBus.publish(GameEventType.DRAW_STROKE, roomCode, Map.of("stroke", stroke.toJson(), "drawerId", player.getId()));
    }
    public void sendChat(Player player, String roomCode, String message) {
        GameRoom room = getRoom(roomCode);
        if (room == null) return;

        String processed = chatService.process(player.getId(), player.getName(), message);
        if (processed != null) {
            room.processGuess(player, processed);
        }
    }
}
