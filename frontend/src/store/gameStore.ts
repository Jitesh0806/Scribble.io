// ═══════════════════════════════════════════════════════════════
//  store/gameStore.ts
//
//  PATTERN: Flux / Redux (centralized state management)
//  Justification: React components need shared game state
//  (players, scores, timer, current word). Without a central
//  store, every component would need props drilled 5 levels deep
//  or maintain its own stale copy.
//
//  Zustand provides a lightweight Flux-like store:
//  • Single source of truth (one store object)
//  • State mutations only via defined actions
//  • Components subscribe to slices — no unnecessary re-renders
//
//  PATTERN: Observer (React)
//  Components that call useGameStore() automatically re-render
//  when subscribed state changes — classic Observer.
// ═══════════════════════════════════════════════════════════════

import { create } from 'zustand';

// ── Domain types ───────────────────────────────────────────────

export type GamePhase =
  | 'LOGIN' | 'LOBBY' | 'GAME_LOBBY' | 'SELECTING' | 'DRAWING' | 'ROUND_END' | 'GAME_END';

export interface PlayerState {
  id:            string;
  name:          string;
  avatarColor:   string;
  score:         number;
  isDrawing:     boolean;
  hasGuessed:    boolean;
}

export interface ChatMessage {
  id:      string;
  type:    'chat' | 'correct' | 'system' | 'hint';
  sender?: string;
  text:    string;
}

export interface DrawStroke {
  points: Array<{x1:number; y1:number; x2:number; y2:number}>;
  color:  string;
  size:   number;
}

// ── Store state shape ──────────────────────────────────────────

interface GameState {
  // Auth
  myId:        string;
  myName:      string;
  myColor:     string;

  // Room
  roomCode:    string;
  roomType:    'public' | 'private';
  isHost:      boolean;

  // Game
  phase:       GamePhase;
  round:       number;
  totalRounds: number;
  timeLeft:    number;
  totalTime:   number;
  wordMask:    string;
  wordLength:  number;
  currentWord: string;   // only set for drawer

  // Players & scores
  players:     PlayerState[];

  // Chat
  messages:    ChatMessage[];

  // Drawing (Command pattern: undo history)
  drawHistory: DrawStroke[];

  // Tool state
  brushColor:  string;
  brushSize:   number;
  erasing:     boolean;
}

interface GameActions {
  // Auth
  setMyInfo: (id: string, name: string, color: string) => void;

  // Room
  setRoom: (code: string, type: 'public' | 'private', isHost: boolean) => void;
  clearRoom: () => void;

  // Phase (mirrors GameStateMachine on server)
  setPhase: (phase: GamePhase) => void;

  // Game data
  setRound:    (round: number, total: number) => void;
  setTimer:    (remaining: number, total: number) => void;
  setWordMask: (mask: string, length: number) => void;
  setCurrentWord: (word: string) => void;

  // Players
  setPlayers:  (players: PlayerState[]) => void;
  markGuessed: (playerId: string) => void;

  // Chat (Decorator: messages filtered before reaching store)
  addMessage: (msg: Omit<ChatMessage, 'id'>) => void;
  clearChat:  () => void;

  // Drawing — Command pattern: push/pop undo stack
  pushStroke:  (stroke: DrawStroke) => void;
  undoStroke:  () => DrawStroke | undefined;
  clearHistory: () => void;

  // Tools
  setBrushColor: (color: string) => void;
  setBrushSize:  (size: number) => void;
  setErasing:    (on: boolean) => void;
}

// ── Initial state ──────────────────────────────────────────────

const initial: GameState = {
  myId:        '',
  myName:      '',
  myColor:     '#7c3aed',
  roomCode:    '',
  roomType:    'private',
  isHost:      false,
  phase:       'LOGIN',
  round:       0,
  totalRounds: 3,
  timeLeft:    80,
  totalTime:   80,
  wordMask:    '',
  wordLength:  0,
  currentWord: '',
  players:     [],
  messages:    [],
  drawHistory: [],
  brushColor:  '#000000',
  brushSize:   4,
  erasing:     false,
};

// ── Store ──────────────────────────────────────────────────────

export const useGameStore = create<GameState & GameActions>((set, get) => ({
  ...initial,

  setMyInfo: (id, name, color) => set({ myId: id, myName: name, myColor: color }),

  setRoom: (code, type, isHost) => set({
    roomCode: code, roomType: type, isHost, phase: 'LOBBY'
  }),
  clearRoom: () => set({
    roomCode: '', isHost: false, phase: 'LOBBY',
    players: [], messages: [], drawHistory: [], currentWord: ''
  }),

  setPhase: (phase) => set({ phase }),

  setRound:    (round, total)   => set({ round, totalRounds: total }),
  setTimer:    (remaining, total) => set({ timeLeft: remaining, totalTime: total }),
  setWordMask: (mask, length)   => set({ wordMask: mask, wordLength: length }),
  setCurrentWord: (word)        => set({ currentWord: word }),

  setPlayers:  (players) => set({ players }),
  markGuessed: (id)      => set(s => ({
    players: s.players.map(p => p.id === id ? { ...p, hasGuessed: true } : p)
  })),

  addMessage: (msg) => set(s => ({
    messages: [...s.messages.slice(-199), { ...msg, id: crypto.randomUUID() }]
  })),
  clearChat: () => set({ messages: [] }),

  // Command pattern: push/pop stroke for undo
  pushStroke: (stroke) => set(s => ({
    drawHistory: [...s.drawHistory.slice(-49), stroke] // cap at 50
  })),
  undoStroke: () => {
    const history = get().drawHistory;
    if (history.length === 0) return undefined;
    const last = history[history.length - 1];
    set({ drawHistory: history.slice(0, -1) });
    return last;
  },
  clearHistory: () => set({ drawHistory: [] }),

  setBrushColor: (color) => set({ brushColor: color, erasing: false }),
  setBrushSize:  (size)  => set({ brushSize: size }),
  setErasing:    (on)    => set({ erasing: on }),
}));
