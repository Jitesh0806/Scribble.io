package com.scribble.server;

import com.scribble.model.*;
import com.scribble.patterns.behavioral.*;
import com.scribble.patterns.structural.*;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.Base64;

public class ScribbleServer {
    private static final int PORT = 8080;
    private static final GameEventBus eventBus   = GameEventBus.getInstance();
    private static final GameFacade   gameFacade = new GameFacade();
    static final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    public static void main(String[] args) throws IOException {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║  Scribble.io -- Patterns Edition     ║");
        System.out.println("║  WebSocket server on port " + PORT + "       ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║  Singleton  Factory  Builder         ║");
        System.out.println("║  Facade     Decorator  Adapter       ║");
        System.out.println("║  Observer   Command   Strategy       ║");
        System.out.println("║  State      Chain     Mediator       ║");
        System.out.println("╚══════════════════════════════════════╝");

        eventBus.subscribeAll(event -> {
            String room = event.getRoomCode();
            sessions.values().stream()
                .filter(s -> room.equals(s.getRoomCode()))
                .forEach(s -> {
                    String json = eventToJson(event);
                    // Privacy: Don't send choices to everyone
                    if (event.getType().name().equals("WORD_CHOSEN") && event.getPayload().containsKey("choices")) {
                        String targetId = (String) event.getPayload().get("targetPlayerId");
                        if (targetId != null && !targetId.equals(s.getPlayer().getId())) {
                            // Redact choices for everyone else
                            json = "{\"type\":\"WORD_CHOSEN\"}"; 
                        }
                    }
                    s.send(json);
                });
        });

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            serverSocket.setReuseAddress(true);
            ExecutorService pool = Executors.newCachedThreadPool();
            System.out.println("Server ready. Open http://localhost:3000");
            while (true) {
                Socket socket = serverSocket.accept();
                pool.submit(() -> handleConnection(socket));
            }
        }
    }

    private static void handleConnection(Socket socket) {
        try {
            InputStream  rawIn  = socket.getInputStream();
            OutputStream rawOut = socket.getOutputStream();

            BufferedReader httpReader = new BufferedReader(new InputStreamReader(rawIn, StandardCharsets.UTF_8));
            Map<String,String> headers = new LinkedHashMap<>();
            httpReader.readLine(); // request line
            String line;
            while ((line = httpReader.readLine()) != null && !line.isEmpty()) {
                int colon = line.indexOf(':');
                if (colon > 0)
                    headers.put(line.substring(0, colon).trim().toLowerCase(), line.substring(colon+1).trim());
            }

            String wsKey = headers.get("sec-websocket-key");
            if (wsKey == null) { socket.close(); return; }

            String accept = Base64.getEncoder().encodeToString(
                MessageDigest.getInstance("SHA-1").digest(
                    (wsKey + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").getBytes(StandardCharsets.UTF_8)));

            PrintWriter pw = new PrintWriter(rawOut);
            pw.print("HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\n");
            pw.print("Access-Control-Allow-Origin: *\r\nSec-WebSocket-Accept: " + accept + "\r\n\r\n");
            pw.flush();

            System.out.println("[WS] Client connected: " + socket.getInetAddress());
            handleSession(new WebSocketSession(socket, rawIn, rawOut));

        } catch (Exception e) {
            System.out.println("[WS] Handshake error: " + e.getMessage());
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    private static void handleSession(WebSocketSession session) {
        Player player = new Player.Builder().name("Anonymous").avatarColor("#7c3aed").build();
        session.setPlayer(player);
        sessions.put(player.getId(), session);

        CommandDispatcher dispatcher = new CommandDispatcher(player, gameFacade, eventBus, session);
        MessageHandler    chain      = MessageHandlerChain.build(dispatcher);

        try {
            while (true) {
                String msg = session.readMessage();
                if (msg == null) break;
                Map<String, Object> parsed = parseJson(msg);
                String type = (String) parsed.get("type");
                chain.handle(new ClientMessage(player, type, parsed));
            }
        } catch (Exception e) {
            System.out.println("[WS] Session error: " + e.getMessage());
        } finally {
            sessions.remove(player.getId());
            System.out.println("[WS] Disconnected: " + player.getName());
        }
    }

    static String playersToJson(List<Player> players) {
        StringBuilder sb = new StringBuilder("[");
        for (int i=0; i<players.size(); i++) {
            Player p = players.get(i);
            if(i>0) sb.append(",");
            sb.append(String.format("{\"id\":\"%s\",\"name\":\"%s\",\"avatarColor\":\"%s\",\"score\":%d}",
                p.getId(), p.getName(), p.getAvatarColor(), p.getScore()));
        }
        return sb.append("]").toString();
    }

    static String eventToJson(GameEvent event) {
        StringBuilder sb = new StringBuilder("{\"type\":\"").append(event.getType().name()).append("\"");
        event.getPayload().forEach((k, v) -> {
            sb.append(",\"").append(k).append("\":");
            if (v instanceof String) sb.append("\"").append(v).append("\"");
            else sb.append(v);
        });
        return sb.append("}").toString();
    }

    static Map<String, Object> parseJson(String json) {
        Map<String, Object> map = new LinkedHashMap<>();
        if (json == null || json.isBlank()) return map;
        json = json.trim();
        if (json.startsWith("{")) json = json.substring(1, json.length()-1);
        int i = 0;
        while (i < json.length()) {
            while (i < json.length() && json.charAt(i) <= ' ') i++;
            if (i >= json.length() || json.charAt(i) == '}') break;
            if (json.charAt(i) != '"') { i++; continue; }
            int ks = ++i;
            while (i < json.length() && json.charAt(i) != '"') i++;
            String key = json.substring(ks, i++);
            while (i < json.length() && json.charAt(i) != ':') i++;
            i++;
            while (i < json.length() && json.charAt(i) <= ' ') i++;
            if (i >= json.length()) break;
            char c = json.charAt(i);
            if (c == '"') {
                int vs = ++i;
                while (i < json.length() && json.charAt(i) != '"') { if (json.charAt(i)=='\\') i++; i++; }
                map.put(key, json.substring(vs, i++));
            } else if (c == 't' || c == 'f') {
                map.put(key, c == 't'); i += c=='t'?4:5;
            } else if (c == 'n') {
                map.put(key, null); i+=4;
            } else if (c == '{' || c == '[') {
                int depth=1, start=i++; char open=json.charAt(start), close=open=='{'?'}':']';
                while (i < json.length() && depth>0) { if(json.charAt(i)==open)depth++; else if(json.charAt(i)==close)depth--; i++; }
                map.put(key, json.substring(start, i));
            } else {
                int ns=i; while(i<json.length()&&",}".indexOf(json.charAt(i))<0)i++;
                String num=json.substring(ns,i).trim();
                try{ map.put(key, num.contains(".")?Double.parseDouble(num):Long.parseLong(num)); } catch(NumberFormatException e){ map.put(key,num); }
            }
            while(i<json.length()&&json.charAt(i)!=','&&json.charAt(i)!='}')i++;
            if(i<json.length()&&json.charAt(i)==',')i++;
        }
        return map;
    }
}

class WebSocketSession {
    private final Socket socket; private final InputStream in; private final OutputStream out;
    private Player player; private String roomCode;

    WebSocketSession(Socket socket, InputStream in, OutputStream out) {
        this.socket=socket; this.in=in; this.out=out;
    }
    public void setPlayer(Player p)    { this.player=p; }
    public void setRoomCode(String rc) { this.roomCode=rc; }
    public Player getPlayer()          { return player; }
    public String getRoomCode()        { return roomCode; }
    public Socket getSocket()          { return socket; }

    public String readMessage() throws IOException {
        int b0=in.read(); if(b0<0)return null;
        int b1=in.read(); if(b1<0)return null;
        int opcode=b0&0x0F;
        if(opcode==8)return null; // close
        boolean masked=(b1&0x80)!=0;
        long len=b1&0x7F;
        if(len==126){ len=((in.read()&0xFF)<<8)|(in.read()&0xFF); }
        else if(len==127){ len=0; for(int i=0;i<8;i++)len=(len<<8)|(in.read()&0xFF); }
        byte[] mask=new byte[4];
        if(masked) in.readNBytes(mask,0,4);
        byte[] payload=in.readNBytes((int)len);
        if(masked) for(int i=0;i<payload.length;i++) payload[i]^=mask[i%4];
        return new String(payload, StandardCharsets.UTF_8);
    }

    public synchronized void send(String text) {
        try {
            byte[] payload=text.getBytes(StandardCharsets.UTF_8);
            ByteArrayOutputStream frame=new ByteArrayOutputStream();
            frame.write(0x81);
            if(payload.length<=125){ frame.write(payload.length); }
            else if(payload.length<=65535){ frame.write(126); frame.write((payload.length>>8)&0xFF); frame.write(payload.length&0xFF); }
            else { frame.write(127); for(int i=7;i>=0;i--)frame.write((int)((payload.length>>(8*i))&0xFF)); }
            frame.write(payload);
            out.write(frame.toByteArray());
            out.flush();
        } catch(IOException e){ System.out.println("[WS] Send failed: "+e.getMessage()); }
    }
}

class CommandDispatcher extends MessageHandler {
    private final Player player; private final GameFacade facade;
    private final GameEventBus eventBus; private final WebSocketSession session;
    private final CommandHistory history = new CommandHistory();
    private String currentRoom = null;

    CommandDispatcher(Player player, GameFacade facade, GameEventBus eventBus, WebSocketSession session) {
        this.player=player; this.facade=facade; this.eventBus=eventBus; this.session=session;
    }

    @Override public void handle(ClientMessage message) {
        if(message.type()==null)return;
        System.out.printf("[Dispatcher] %s -> %s%n", player.getName(), message.type());
        switch(message.type()) {
            case "SET_NAME" -> {
                player.setName(str(message,"name","Anonymous"));
                player.setAvatarColor(str(message,"avatarColor","#7c3aed"));
                session.send("{\"type\":\"NAME_SET\",\"id\":\""+player.getId()+"\"}");
            }
            case "CREATE_ROOM" -> {
                String type=str(message,"roomType","private");
                String code=facade.createRoom(player,type,message.data());
                currentRoom=code; session.setRoomCode(code);
                session.send("{\"type\":\"ROOM_CREATED\",\"code\":\""+code+"\",\"isHost\":true,\"state\":\"LOBBY\",\"players\":"+ScribbleServer.playersToJson(List.of(player))+"}");
            }
            case "JOIN_ROOM" -> {
                String code=str(message,"code","");
                if(facade.joinRoom(player,code)) {
                    currentRoom=code; session.setRoomCode(code);
                    String state=facade.getRoomState(code);
                    session.send("{\"type\":\"ROOM_JOINED\",\"code\":\""+code+"\",\"isHost\":false,\"state\":\""+state+"\",\"players\":"+ScribbleServer.playersToJson(facade.getPlayers(code))+"}");
                } else {
                    session.send("{\"type\":\"ERROR\",\"message\":\"Room not found or full\"}");
                }
            }
            case "START_GAME" -> {
                if(currentRoom!=null) facade.startGame(player, currentRoom);
            }
            case "DRAW" -> {
                if(currentRoom!=null) {
                    DrawStroke stroke=new DrawStroke(player.getId());
                    history.record(new DrawCommand(player,stroke));
                    String drawJson=String.format(
                        "{\"type\":\"DRAW_STROKE\",\"drawerId\":\"%s\",\"x1\":%s,\"y1\":%s,\"x2\":%s,\"y2\":%s,\"color\":\"%s\",\"size\":%s}",
                        player.getId(),
                        message.data().getOrDefault("x1",0), message.data().getOrDefault("y1",0),
                        message.data().getOrDefault("x2",0), message.data().getOrDefault("y2",0),
                        message.data().getOrDefault("color","#000000"), message.data().getOrDefault("size",4));
                    ScribbleServer.sessions.values().stream()
                        .filter(s->currentRoom.equals(s.getRoomCode()))
                        .filter(s->!s.getPlayer().getId().equals(player.getId()))
                        .forEach(s->s.send(drawJson));
                }
            }
            case "GUESS","CHAT" -> {
                String text=str(message,"guess",str(message,"message",""));
                if(currentRoom!=null) facade.sendChat(player,currentRoom,text);
            }
            case "SELECT_WORD" -> {
                int idx=num(message,"index",0);
                history.record(new SelectWordCommand(player,idx));
                if(currentRoom!=null) facade.selectWord(player, currentRoom, idx);
            }
            case "CLEAR" -> {
                if(currentRoom!=null)
                    eventBus.publish(GameEventType.CANVAS_CLEARED,currentRoom,Map.of("clearedBy",player.getId()));
            }
            case "LIST_ROOMS" -> session.send("{\"type\":\"ROOM_LIST\",\"rooms\":[]}");
            default -> System.out.println("[Dispatcher] Unknown: "+message.type());
        }
    }
    private String str(ClientMessage m,String k,String d){ Object v=m.data().get(k); return v!=null?v.toString():d; }
    private int    num(ClientMessage m,String k,int d){ Object v=m.data().get(k); if(v instanceof Number n)return n.intValue(); try{return v!=null?Integer.parseInt(v.toString()):d;}catch(NumberFormatException e){return d;} }
}
