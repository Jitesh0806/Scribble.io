// ═══════════════════════════════════════════════════════════════
//  PatternsModal.tsx
//  In-game reference for all design patterns implemented.
//  Accessible from both the lobby and the game room.
// ═══════════════════════════════════════════════════════════════

import styles from './PatternsModal.module.css'

interface PatternEntry {
  name:          string
  location:      string
  justification: string
}

const CREATIONAL: PatternEntry[] = [
  {
    name: 'Singleton',
    location: 'GameRoomRegistry, GameEventBus',
    justification: 'Exactly one registry must manage all game rooms globally. Multiple instances would split state — players in different registries become invisible to each other. Uses double-checked locking for thread safety.',
  },
  {
    name: 'Factory Method',
    location: 'GameRoomFactorySelector → PublicRoomFactory / PrivateRoomFactory',
    justification: 'The original scattered new GameRoom() across callers. Factory centralises creation and supports new room types (TournamentRoom) without touching existing code — Open/Closed Principle.',
  },
  {
    name: 'Abstract Factory',
    location: 'WordPoolFactory → StandardWordPoolFactory / PictographicWordPoolFactory',
    justification: 'Different word themes produce families of related word sets (easy/medium/hard). Abstract Factory ensures words within a theme are consistent without mixing categories accidentally.',
  },
  {
    name: 'Builder',
    location: 'Player.Builder, GameRoomConfig.Builder',
    justification: 'GameRoom config has 7+ parameters. The original telescoping constructor new GameRoom(code, host, settings[]) was unreadable. Builder gives named parameters, validation, and safe defaults.',
  },
  {
    name: 'Prototype',
    location: 'DrawStroke.clone()',
    justification: 'Undo history needs snapshots of drawing state without expensive reconstruction. clone() produces a shallow copy of the stroke for the undo stack — efficient and pattern-correct.',
  },
]

const STRUCTURAL: PatternEntry[] = [
  {
    name: 'Facade',
    location: 'GameFacade',
    justification: 'The WebSocket endpoint originally touched GameStateMachine, EventBus, ScoringStrategy, and CommandHistory directly — 6 tight dependencies. Facade reduces this to 1 unified API, hiding all subsystem complexity.',
  },
  {
    name: 'Decorator',
    location: 'LinkBlockDecorator → CapsLockDecorator → ProfanityFilterDecorator → BaseChatService',
    justification: 'Profanity filtering was mixed into the networking handler. Decorator isolates each filter independently and composes them as a stack. Adding a new filter requires only a new wrapper class — zero changes to existing code (Open/Closed Principle).',
  },
  {
    name: 'Adapter',
    location: 'LegacyClientAdapter wraps LegacyPipeProtocol → ModernMessageProtocol',
    justification: 'Original protocol: "DRAW|x1,y1,x2,y2,r,g,b,size" (pipe-delimited TCP). New protocol: JSON over WebSocket. Adapter lets old Java Swing clients connect without modification while the server uses JSON internally.',
  },
  {
    name: 'Composite',
    location: 'DrawStroke (composite) contains DrawPoints (leaves) — both implement Drawable',
    justification: 'A stroke is composed of points, but the canvas renderer treats both uniformly as Drawables. Enables rendering individual points and full strokes with identical code paths.',
  },
  {
    name: 'Proxy',
    location: 'RateLimitHandler in the Chain acts as a rate-limiting proxy',
    justification: 'Controls access to game logic by intercepting draw events exceeding 60fps. The caller does not know about the rate-limit — it appears as a transparent intermediary.',
  },
]

const BEHAVIORAL: PatternEntry[] = [
  {
    name: 'Observer (Event Bus)',
    location: 'GameEventBus.publish() / subscribe()',
    justification: 'Original: game logic called room.broadcast() directly — tight coupling to networking. Event Bus decouples producers from consumers. Game logic fires events; WebSocket handler subscribes to relay; Logger subscribes for analytics. Zero changes to game logic when new consumers are added.',
  },
  {
    name: 'Command',
    location: 'DrawCommand, GuessCommand, SelectWordCommand + CommandHistory',
    justification: 'Original switch statement had direct side effects everywhere. Command encapsulates each player action as a first-class object: enables undo (remove DrawCommand from history), audit logging (who did what, when), and replay for reconnecting players.',
  },
  {
    name: 'Strategy',
    location: 'ClassicScoringStrategy, SpeedScoringStrategy, TournamentScoringStrategy',
    justification: 'Original: one hard-coded calculatePoints() in GameRoom. Different game modes need different rules. Strategy makes algorithms interchangeable at runtime without modifying GameRoom — Open/Closed Principle.',
  },
  {
    name: 'State',
    location: 'GameStateMachine: LOBBY → SELECTING → DRAWING → ROUND_END → GAME_END',
    justification: 'Original used scattered boolean flags (gameActive, isDrawing) creating impossible combinations. State Machine makes every transition explicit — illegal transitions are caught structurally at design time, not at runtime.',
  },
  {
    name: 'Chain of Responsibility',
    location: 'Auth → RateLimit → Validation → Logging → CommandDispatcher',
    justification: 'Incoming messages need sequential validation before reaching game logic. Without CoR all validation was crammed into processMessage() — the original\'s exact problem. Each handler does one thing, and passes or stops the chain.',
  },
  {
    name: 'Mediator',
    location: 'GameRoom — all player interactions route through it',
    justification: 'Players originally called each other\'s sendMessage() directly — N² coupling. Mediator routes all communication through GameRoom, reducing coupling to N×1. Players are decoupled from each other.',
  },
  {
    name: 'Template Method',
    location: 'GameRoom.nextRound() — skeleton algorithm with hooks',
    justification: 'The structure of a round is fixed (select drawer → choose word → draw → end). Subclasses override selectWord() and onRoundEnd() for custom round types without changing the skeleton.',
  },
]

const ARCHITECTURE: PatternEntry[] = [
  {
    name: 'MVC (Model-View-Controller)',
    location: 'Model: Player/GameRoom/DrawStroke · View: React SPA · Controller: ScribbleServer/CommandDispatcher',
    justification: 'The original had zero separation — ClientHandler handled TCP I/O, game logic, scoring, and rendering all at once. MVC separates data (model), UI (React/JSON), and orchestration (controllers), making each layer independently testable.',
  },
  {
    name: 'Event-Driven Architecture',
    location: 'GameEventBus publishes domain events → WebSocket listener delivers to clients',
    justification: 'Decouples game logic from delivery mechanism. Adding Discord bots, REST polling, or analytics requires zero changes to game logic — just subscribe a new listener to the EventBus.',
  },
  {
    name: 'Repository Pattern',
    location: 'GameRoomRepository, PlayerRepository',
    justification: 'The original used raw static ConcurrentHashMap — zero abstraction. Repository abstracts storage so you can swap in-memory HashMap for Redis or PostgreSQL without changing any game logic.',
  },
  {
    name: 'Service Layer',
    location: 'GameService, TimerService, WordService',
    justification: 'Business logic lives in dedicated services, not in the networking handler. Original ClientHandler violated Single Responsibility by handling TCP I/O, game logic, scoring, word selection, and scheduling simultaneously.',
  },
  {
    name: 'Flux / Redux (Frontend)',
    location: 'Zustand store (gameStore.ts) — centralized state with typed actions',
    justification: 'React components need shared game state (players, scores, timer, current word). Without a central store, state would be prop-drilled 5 levels deep or duplicated across components. Single source of truth with predictable mutations.',
  },
]

const REFACTORING = [
  ['ClientHandler doing 15 things',             'Extract Class',                          'CommandDispatcher, SessionManager, BroadcastService'],
  ['Giant switch in processMessage()',           'Replace Conditional with Polymorphism',  'Each command is a Command object with execute()'],
  ['Public mutable fields in GameRoom',          'Encapsulate Field',                      'Private fields with typed accessors; immutable where possible'],
  ['new GameRoom() scattered everywhere',        'Replace Constructor with Factory',       'GameRoomFactorySelector.get(type).create(...)'],
  ['Raw pipe strings "DRAW|x,y,r,g,b,s"',       'Replace Magic Literal with Constant',    'GameEventType enum; typed DrawPoint record'],
  ['Nested Timer/TimerTask inside GameRoom',     'Extract Method + Move Method',           'TimerService owns all scheduling with named keys'],
  ['scores Map leaked to callers',               'Introduce Parameter Object',             'ScoreSnapshot value object'],
  ['Duplicate broadcast logic in 4 places',     'Consolidate Duplicate Code',             'GameEventBus.publish() as single broadcast path'],
  ['Boolean flags: gameActive, isDrawing',       'Replace Type Code with State',           'GameStateMachine with explicit legal transitions'],
  ['calculatePoints() hard-coded in GameRoom',   'Extract Method → Extract Class → Strategy','ScoringStrategy interface with 3 implementations'],
]

interface Props { readonly onClose: () => void }

const Section = ({ title, type, patterns }: { title: string; type: string; patterns: PatternEntry[] }) => (
  <div className={styles.section}>
    <div className={`${styles.sectionTitle} ${styles[type]}`}>{title}</div>
    {patterns.map(p => (
      <div key={p.name} className={styles.card}>
        <div className={styles.cardHeader}>
          <span className={styles.cardName}>{p.name}</span>
          <span className={styles.cardLocation}>{p.location}</span>
        </div>
        <div className={styles.cardJustification}>{p.justification}</div>
      </div>
    ))}
  </div>
)

export default function PatternsModal({ onClose }: Props) {

  return (
    <div
      className={styles.backdrop}
      onClick={e => { if (e.target === e.currentTarget) onClose() }}
      role="button"
      tabIndex={0}
      onKeyDown={e => { if (e.target === e.currentTarget && (e.key === 'Escape' || e.key === 'Enter')) onClose() }}
    >
      <div className={styles.modal}>
        <button className={styles.close} onClick={onClose}>✕</button>
        <h2 className={styles.title}>🧩 Design Patterns Reference</h2>
        <p className={styles.subtitle}>All patterns implemented in the Scribble.io full-stack refactoring</p>

        <Section title="Creational Patterns"   type="creational"   patterns={CREATIONAL} />
        <Section title="Structural Patterns"   type="structural"   patterns={STRUCTURAL} />
        <Section title="Behavioral Patterns"   type="behavioral"   patterns={BEHAVIORAL} />
        <Section title="Architecture Patterns" type="architecture" patterns={ARCHITECTURE} />

        {/* Refactoring table */}
        <div className={styles.section}>
          <div className={`${styles.sectionTitle} ${styles.refactor}`}>Refactoring Techniques Applied</div>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Code Smell (Original)</th>
                <th>Technique</th>
                <th>Result</th>
              </tr>
            </thead>
            <tbody>
              {REFACTORING.map(([smell, tech, result]) => (
                <tr key={smell}>
                  <td style={{ color:'var(--text-muted)', fontStyle:'italic' }}>{smell}</td>
                  <td style={{ color:'var(--accent3)', fontWeight:700 }}>{tech}</td>
                  <td>{result}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  )
}
