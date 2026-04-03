# 🎨 Scribble.io — Software Patterns Project
## Complete Setup Guide

---

## ⚡ Quick Start (Windows PowerShell)

### Backend (Java Server)
```powershell
cd backend

# Compile (Windows — uses dir to find all .java files)
compile.bat

# Run the server
run.bat
```

### Frontend (React App)
```powershell
cd frontend
npm install
npm run dev
```

Then open **http://localhost:3000** in your browser.

---

## 📋 Requirements

| Requirement | Version | Check Command |
|-------------|---------|---------------|
| Java JDK    | 17+     | `java -version` |
| Node.js     | 18+     | `node -v` |
| npm         | 9+      | `npm -v` |

Download Java: https://adoptium.net  
Download Node: https://nodejs.org

---

## 🔧 Backend — Step by Step

### 1. Compile (Windows)

The `compile.bat` script handles everything:
```powershell
cd backend
compile.bat
```

It runs this internally (no glob issues):
```bat
dir /s /b src\main\java\*.java > sources.txt
javac -d out @sources.txt
```

### 2. Run the server
```powershell
java -cp out com.scribble.server.ScribbleServer
```

You should see:
```
╔══════════════════════════════════════╗
║  Scribble.io — Patterns Edition      ║
║  Server starting on port 8080        ║
╠══════════════════════════════════════╣
║  Patterns: Singleton, Factory,       ║
║  Builder, Facade, Decorator, Adapter,║
║  Observer, Command, Strategy, State, ║
║  Chain of Responsibility, Mediator   ║
╚══════════════════════════════════════╝
Server ready. Waiting for connections...
```

**Keep this terminal open.**

### Common Backend Errors

| Error | Fix |
|-------|-----|
| `javac: not found` | Install JDK 17+ and add to PATH |
| `Port 8080 in use` | Change `PORT = 8080` in `ScribbleServer.java`, recompile |
| `ClassNotFoundException` | Run `compile.bat` first, then `java -cp out ...` |
| `Invalid filename: **/*.java` | Use `compile.bat` — never use `**` glob in PowerShell |

---

## 🌐 Frontend — Step by Step

### 1. Install dependencies
```powershell
cd frontend
npm install
```

### 2. Run development server
```powershell
npm run dev
```

Opens at **http://localhost:3000**

### 3. Build for production
```powershell
npm run build
# Output goes to frontend/dist/
```

### Common Frontend Errors

| Error | Fix |
|-------|-----|
| `Cannot find module 'zustand'` | Run `npm install` first |
| `Port 3000 in use` | Edit `vite.config.ts` → change `port: 3000` |
| Can't connect to server | Make sure backend is running; the app runs in demo mode without it |

---

## 🎮 Playing the Game

### Demo Mode (No server needed)
1. Open `http://localhost:3000`
2. Enter your name, pick avatar colour
3. Click **Connect & Play** — works without the backend server
4. Create a Private or Public room
5. Word choice appears → pick a word → draw!
6. Open a second browser tab to play with yourself

### With Server (Multiplayer)
1. Start backend: `java -cp out com.scribble.server.ScribbleServer`
2. Start frontend: `npm run dev`
3. Open multiple browser windows
4. All players connect to the same server

### LAN Multiplayer
1. Find your IP: `ipconfig` (Windows) → look for IPv4 Address
2. On other machines, open: `http://YOUR_IP:3000`
3. All connect to the server running on the host machine
4. Allow Java through Windows Firewall if prompted

---

## 📁 Project Structure

```
scribble-patterns/
├── backend/
│   ├── compile.bat                          ← Windows compile script
│   ├── compile.sh                           ← Linux/Mac compile script
│   ├── run.bat                              ← Windows run script
│   ├── pom.xml                              ← Maven build (optional)
│   └── src/main/java/com/scribble/
│       ├── model/
│       │   ├── Player.java                  ← Builder pattern
│       │   ├── DrawStroke.java              ← Composite + Prototype
│       │   ├── DrawPoint.java               ← Composite leaf
│       │   ├── Drawable.java                ← Composite interface
│       │   └── ScoreSnapshot.java           ← Value Object
│       ├── patterns/
│       │   ├── creational/
│       │   │   ├── GameRoomConfig.java      ← Builder pattern
│       │   │   ├── GameRoomFactory.java     ← Factory Method
│       │   │   └── GameRoomFactorySelector  ← Factory selector
│       │   ├── structural/
│       │   │   ├── GameFacade.java          ← Facade pattern
│       │   │   ├── ChatDecorator.java       ← Decorator pattern
│       │   │   ├── ChatService.java         ← Decorator interface
│       │   │   ├── ChatServiceFactory.java  ← Decorator stack factory
│       │   │   ├── LegacyClientAdapter.java ← Adapter pattern
│       │   │   ├── ModernMessageProtocol.java
│       │   │   ├── JsonMessageProtocol.java
│       │   │   └── GameRoomRegistry.java    ← Singleton
│       │   └── behavioral/
│       │       ├── GameStateMachine.java    ← State pattern
│       │       ├── GameState.java           ← State enum
│       │       ├── ScoringStrategy.java     ← Strategy pattern
│       │       ├── ScoringStrategyFactory.java
│       │       ├── GameEventBus.java        ← Observer / Singleton
│       │       ├── GameEvent.java
│       │       ├── GameEventType.java
│       │       ├── GameCommand.java         ← Command interface
│       │       ├── DrawCommand.java         ← Command + Prototype
│       │       ├── GuessCommand.java        ← Command pattern
│       │       ├── SelectWordCommand.java   ← Command pattern
│       │       ├── CommandHistory.java      ← Command invoker
│       │       ├── MessageHandler.java      ← Chain of Resp.
│       │       ├── MessageHandlerChain.java ← Chain builder
│       │       └── ClientMessage.java       ← Message record
│       ├── game/
│       │   └── GameRoom.java               ← Mediator + Template Method
│       ├── service/
│       │   ├── GameService.java            ← Service Layer
│       │   ├── TimerService.java           ← Extracted from GameRoom
│       │   ├── WordService.java            ← Abstract Factory
│       │   └── GameRoomRepository.java     ← Repository pattern
│       └── server/
│           └── ScribbleServer.java         ← Entry point + Chain wiring
│
└── frontend/
    ├── index.html
    ├── package.json
    ├── vite.config.ts
    ├── tsconfig.json
    └── src/
        ├── main.tsx                        ← React entry point
        ├── App.tsx                         ← State-driven view router
        ├── styles/
        │   └── global.css                  ← Design system tokens
        ├── store/
        │   └── gameStore.ts                ← Flux/Redux (Zustand)
        ├── services/
        │   └── WebSocketService.ts         ← Observer + Singleton + Adapter
        ├── hooks/
        │   └── useDrawingCanvas.ts         ← Command pattern hook
        └── components/
            ├── LoginView.tsx               ← Builder pattern (UI)
            ├── LobbyView.tsx               ← Factory pattern (UI)
            ├── GameView.tsx                ← State + Observer + Command
            ├── PlayerList.tsx              ← Observer (store subscriber)
            ├── ChatPanel.tsx               ← Command (GuessCommand)
            ├── ToolBar.tsx                 ← Strategy (tool selection)
            ├── TimerRing.tsx               ← SVG timer component
            ├── Toast.tsx                   ← Observer (event emitter)
            └── PatternsModal.tsx           ← Full patterns reference
```

---

## 🧩 Design Patterns Summary

### Creational (5)
- **Singleton** — `GameRoomRegistry`, `GameEventBus`
- **Factory Method** — `GameRoomFactorySelector`, `PublicRoomFactory`, `PrivateRoomFactory`
- **Abstract Factory** — `WordPoolFactory`, `StandardWordPoolFactory`, `PictographicWordPoolFactory`
- **Builder** — `Player.Builder`, `GameRoomConfig.Builder`
- **Prototype** — `DrawStroke.clone()` for undo stack

### Structural (5)
- **Facade** — `GameFacade` unifies 6 subsystems into 1 API
- **Decorator** — `LinkBlockDecorator` → `CapsLockDecorator` → `ProfanityFilterDecorator`
- **Adapter** — `LegacyClientAdapter` translates pipe-protocol → JSON
- **Composite** — `DrawStroke` contains `DrawPoint[]`, both implement `Drawable`
- **Proxy** — `RateLimitHandler` throttles draw event access

### Behavioral (7)
- **Observer** — `GameEventBus` pub/sub; React `useGameStore()` subscriptions
- **Command** — `DrawCommand`, `GuessCommand`, `SelectWordCommand` + `CommandHistory`
- **Strategy** — `ClassicScoringStrategy`, `SpeedScoringStrategy`, `TournamentScoringStrategy`
- **State** — `GameStateMachine`: LOBBY→SELECTING→DRAWING→ROUND_END→GAME_END
- **Chain of Responsibility** — Auth→RateLimit→Validation→Logging→Dispatch
- **Mediator** — `GameRoom` routes all player interactions
- **Template Method** — `GameRoom.nextRound()` with `selectWord()`/`onRoundEnd()` hooks

### Architecture (5)
- **MVC** — Model (Java domain), View (React), Controller (Server/Dispatcher)
- **Event-Driven** — `GameEventBus` decouples game logic from delivery
- **Repository** — `GameRoomRepository`, `PlayerRepository` abstract storage
- **Service Layer** — `GameService`, `TimerService`, `WordService`
- **Flux/Redux** — Zustand store as single source of truth on frontend

---

## 📊 Before vs After Refactoring

| Metric | Original | Refactored |
|--------|----------|------------|
| Files | 2 | 35+ |
| Classes | 3 | 40+ |
| Design Patterns | 0 | 14 GoF + 5 Architecture |
| Separation of Concerns | None | MVC + Service + Repository |
| Protocol | TCP pipe-delimited | JSON over WebSocket |
| Frontend | Java Swing | React 18 + TypeScript |
| Testability | Very low | Each layer independently testable |
| Undo support | None | Command + Prototype pattern |
| Scoring modes | 1 (hard-coded) | 3 (Strategy pattern) |
| Word themes | 1 | 2+ (Abstract Factory) |
| Timer management | Fragile (inline TimerTask) | Named keys via TimerService |
