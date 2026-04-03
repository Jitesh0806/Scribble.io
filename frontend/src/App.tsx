// ═══════════════════════════════════════════════════════════════
//  App.tsx — Root Component
//
//  PATTERN: State (frontend view routing)
//  The app phase (LOGIN → LOBBY → GAME) mirrors the server-side
//  GameStateMachine. The Zustand store's `phase` field drives
//  which view renders — a clean State pattern implementation.
//
//  PATTERN: Observer
//  useGameStore() subscribes each view to only the slice of state
//  it needs. Phase changes trigger automatic re-renders.
// ═══════════════════════════════════════════════════════════════

import { useGameStore } from './store/gameStore'
import LoginView  from './components/LoginView'
import LobbyView  from './components/LobbyView'
import GameView   from './components/GameView'
import Toast      from './components/Toast'

export default function App() {
  // Observer: component re-renders only when `phase` changes
  const phase = useGameStore(s => s.phase)

  return (
    <>
      {phase === 'LOGIN'                    && <LoginView />}
      {phase === 'LOBBY'                    && <LobbyView />}
      {(phase === 'GAME_LOBBY'
        || phase === 'SELECTING'
        || phase === 'DRAWING'
        || phase === 'ROUND_END'
        || phase === 'GAME_END')                && <GameView />}
      <Toast />
    </>
  )
}
