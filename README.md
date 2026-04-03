# 🎨 Scribble.io — Software Patterns Project

> A multiplayer drawing & guessing game refactored as a full-stack application demonstrating **Design Patterns**, **Architecture Patterns**, and **Refactoring Techniques**.

---

## 📐 Project Architecture

```
scribble-patterns/
├── backend/                    # Java Spring-Boot-style server
│   └── src/main/java/com/scribble/
│       ├── patterns/           # GoF Design Patterns
│       │   ├── creational/     # Factory, Singleton, Builder
│       │   ├── structural/     # Facade, Decorator, Adapter
│       │   └── behavioral/     # Observer, Command, Strategy, State
│       ├── architecture/       # Architecture Patterns
│       ├── server/             # WebSocket server layer
│       ├── game/               # Game logic
│       ├── model/              # Domain models
│       └── service/            # Business services
└── frontend/                   # React + TypeScript SPA
    └── src/
        ├── components/         # UI Components
        ├── hooks/              # Custom React hooks
        ├── services/           # WebSocket + API services
        └── store/              # State management (Flux/Redux pattern)
```

---

## 🧩 Design Patterns Implemented

### Creational Patterns

| Pattern | Location | Justification |
|---------|----------|---------------|
| **Singleton** | `GameRoomRegistry` | Exactly one registry must manage all game rooms globally; prevents duplicate state |
| **Factory Method** | `GameRoomFactory` | Decouples room creation logic from the client; supports Public/Private/Custom room types |
| **Abstract Factory** | `WordPoolFactory` | Different difficulty levels produce matching word sets without hard-coding |
| **Builder** | `GameRoomBuilder` | Game rooms have many optional parameters (rounds, time, custom words); Builder prevents telescoping constructors |
| **Prototype** | `DrawCommandPrototype` | Draw strokes can be cloned for undo history without expensive reconstruction |

### Structural Patterns

| Pattern | Location | Justification |
|---------|----------|---------------|
| **Facade** | `GameFacade` | Provides a simple unified API over complex subsystems (networking, game logic, scoring) |
| **Decorator** | `FilteredChatDecorator` | Wraps chat service with profanity filtering; open/closed principle — new filters add without changing core |
| **Adapter** | `LegacyClientAdapter` | Allows old pipe-delimited TCP protocol to coexist with new WebSocket JSON protocol |
| **Composite** | `DrawingStroke` | A stroke is composed of DrawPoints; treated uniformly as a Drawable |
| **Proxy** | `AuthenticatedClientProxy` | Rate-limits draw events and validates player actions before forwarding |

### Behavioral Patterns

| Pattern | Location | Justification |
|---------|----------|---------------|
| **Observer** | `GameEventBus` | Players (observers) subscribe to game events; decouples game logic from UI delivery |
| **Command** | `DrawCommand`, `GuessCommand` | Encapsulates player actions as objects; enables undo, replay, and audit logging |
| **Strategy** | `ScoringStrategy` | Scoring rules (base, speed-bonus, streak) are interchangeable without altering `GameRoom` |
| **State** | `GameStateMachine` | Game transitions (LOBBY → SELECTING → DRAWING → ROUND_END → GAME_END) are explicit states |
| **Template Method** | `AbstractRound` | `nextRound()` is the skeleton; subclasses override `selectWord()` and `onRoundEnd()` |
| **Chain of Responsibility** | `MessageHandlerChain` | Incoming messages pass through a chain: auth → rate-limit → command dispatch → error handler |
| **Mediator** | `GameRoom` (refactored) | Players don't talk directly; everything routes through the room mediator |

---

## 🏛️ Architecture Patterns

### Model-View-Controller (MVC) — Backend

```
Model:   Player, GameRoom, DrawStroke, Score
View:    WebSocket message serialization (JSON)
Controller: GameController, RoomController
```
**Justification:** Separates data (model) from presentation (JSON responses) and orchestration (controllers). Makes unit testing each layer independently possible.

### Event-Driven Architecture

```
GameEventBus → publishes events → EventListeners update clients
```
**Justification:** The original code directly called `broadcast()` everywhere, coupling game logic to networking. Event-driven decouples these: game logic fires events, listeners handle delivery.

### Repository Pattern

```
GameRoomRepository, PlayerRepository
```
**Justification:** Abstracts storage; swap in-memory HashMap for Redis without changing game logic.

### Service Layer Pattern

```
GameService → uses → GameRoomRepository, ScoringService, WordService
```
**Justification:** Business logic lives in services, not in the networking handler (the original `ClientHandler` did everything).

---

## 🔧 Refactoring Techniques Applied

### From Original Code → Refactored Code

| Smell | Technique | Result |
|-------|-----------|--------|
| `ClientHandler` did 15 things | **Extract Class** | Separate classes: `CommandDispatcher`, `SessionManager`, `BroadcastService` |
| Giant switch in `processMessage()` | **Replace Conditional with Polymorphism** | Each command is a `Command` object with an `execute()` method |
| `GameRoom` had public mutable fields | **Encapsulate Field** | Private fields with accessors; immutable where possible |
| Direct `new GameRoom()` scattered | **Replace Constructor with Factory** | `GameRoomFactory.create(type, config)` |
| Raw pipe-delimited strings everywhere | **Replace Magic Literal with Constant** | `Protocol.DRAW`, `Protocol.GUESS` enums |
| Timer tasks deeply nested | **Extract Method** + **Move Method** | `TimerService` owns all scheduling logic |
| `scores` Map leaked to callers | **Introduce Parameter Object** | `ScoreSnapshot` value object |
| Duplicate `broadcast` logic | **Consolidate Duplicate Code** | Single `BroadcastService.broadcast(room, event)` |
| No separation of concerns in `DrawingCanvas` | **Separate Query from Modifier** | `DrawingEngine` (mutation) vs `CanvasRenderer` (query) |

---

## 🚀 Quick Start

### Backend
```bash
cd backend
javac -cp ".:lib/*" src/main/java/com/scribble/**/*.java -d out/
java -cp "out:lib/*" com.scribble.server.ScribbleServer
```

### Frontend
```bash
cd frontend
npm install
npm run dev
# Open http://localhost:3000
```

---

## 🌐 Technology Stack

| Layer | Technology | Pattern Role |
|-------|------------|--------------|
| Backend | Java 17, WebSocket (javax.websocket) | Server, Game Engine |
| Protocol | JSON over WebSocket | Adapter (from old pipe-delimited) |
| Frontend | React 18, TypeScript | MVC View layer |
| State Mgmt | Zustand (Flux pattern) | Observer, Command |
| Styling | CSS Modules + Custom Properties | Component pattern |
| Build | Vite | — |
