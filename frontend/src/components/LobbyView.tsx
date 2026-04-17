import { useEffect, useState } from 'react'
import { useGameStore } from '../store/gameStore'
import { wsService }    from '../services/WebSocketService'
import PatternsModal    from './PatternsModal'
import styles from './LobbyView.module.css'

export default function LobbyView() {
  const { myName, myColor, myId, setRoom, setPhase, setPlayers, setRound, setTimer, clearChat } = useGameStore()
  const [showPatterns,  setShowPatterns]  = useState(false)
  const [roomCodeInput, setRoomCodeInput] = useState('')
  const [joiningByCode, setJoiningByCode] = useState(false)
  const [busy, setBusy] = useState(false)
  const enterGame = (code: string, isHost: boolean, players: any[], serverState: string) => {
    clearChat()
    setRoom(code, 'private', isHost)
    setRound(1, 3)
    setTimer(80, 80)
    // Map server players to store format
    setPlayers(players.map(p => ({
      id: p.id, name: p.name, avatarColor: p.avatarColor || '#8b5cf6',
      score: p.score || 0, isDrawing: false, hasGuessed: false
    })))
    setPhase(serverState === 'LOBBY' ? 'GAME_LOBBY' : serverState as any)
    setBusy(false)
  }

  // Subscribe to server room events once
  useEffect(() => {
    const unsubCreated = wsService.subscribe('ROOM_CREATED', (e) => {
      enterGame(e.payload.code as string, true, e.payload.players as any[], e.payload.state as string)
    })
    const unsubJoined = wsService.subscribe('ROOM_JOINED', (e) => {
      enterGame(e.payload.code as string, false, e.payload.players as any[], e.payload.state as string)
    })
    return () => { unsubCreated(); unsubJoined() }
  }, [enterGame])

  const createRoom = (type: 'public' | 'private') => {
    if (busy) return
    setBusy(true)
    if (wsService.isConnected()) {
      wsService.send('CREATE_ROOM', { roomType: type, maxPlayers: 8, rounds: 3, drawTime: 80 })
      // Timeout fallback in case server doesn't reply
      setTimeout(() => {
        setBusy(currentBusy => {
          if (currentBusy) enterGame(String(Math.floor(Math.random()*9000+1000)), true, [{id:myId||'me', name:myName||'You', score:0}], 'GAME_LOBBY')
          return false
        })
      }, 2000)
    } else {
      enterGame(String(Math.floor(Math.random()*9000+1000)), true, [{id:myId||'me', name:myName||'You', score:0}], 'GAME_LOBBY')
    }
  }

  const joinByCode = () => {
    const code = roomCodeInput.trim()
    if (!code) return
    if (wsService.isConnected()) {
      wsService.send('JOIN_ROOM', { code })
    } else {
      enterGame(code, false, [{id:myId||'me', name:myName||'You', score:0}], 'GAME_LOBBY')
    }
    setJoiningByCode(false)
    setRoomCodeInput('')
  }

  return (
    <div className={styles.container}>
      <div className={styles.topbar}>
        <span className={styles.topbarLogo}>Scribble.io</span>
        <div className={styles.playerBadge}>
          <div className={styles.avatar} style={{ background: myColor }} />
          <span className={styles.playerName}>{myName}</span>
        </div>
        <button className="btn btn-ghost btn-sm" onClick={() => setShowPatterns(true)}>🧩 Patterns</button>
      </div>

      <div className={styles.content}>
        <h1 className={styles.title}>Game Lobby</h1>
        <p className={styles.sub}>Choose how to play</p>

        <div className={styles.grid}>
          <div className={`${styles.lobbyCard} ${busy ? styles.disabled : ''}`}
               onClick={() => createRoom('private')}
               role="button"
               tabIndex={0}
               onKeyDown={(e) => (e.key === 'Enter' || e.key === ' ') && createRoom('private')}>
            <div className={styles.cardIcon}>🔒</div>
            <div className={styles.cardTitle}>Private Room</div>
            <div className={styles.cardDesc}>Invite friends with a code</div>
            <span className="badge badge-creational" style={{marginTop:8}}>PrivateRoomFactory</span>
          </div>

          <div className={`${styles.lobbyCard} ${busy ? styles.disabled : ''}`}
               onClick={() => createRoom('public')}
               role="button"
               tabIndex={0}
               onKeyDown={(e) => (e.key === 'Enter' || e.key === ' ') && createRoom('public')}>
            <div className={styles.cardIcon}>🌐</div>
            <div className={styles.cardTitle}>Public Room</div>
            <div className={styles.cardDesc}>Open for anyone to join</div>
            <span className="badge badge-creational" style={{marginTop:8}}>PublicRoomFactory</span>
          </div>

          <div className={`${styles.lobbyCard} ${busy ? styles.disabled : ''}`}
               onClick={() => setJoiningByCode(true)}
               role="button"
               tabIndex={0}
               onKeyDown={(e) => (e.key === 'Enter' || e.key === ' ') && setJoiningByCode(true)}>
            <div className={styles.cardIcon}>🎟️</div>
            <div className={styles.cardTitle}>Join by Code</div>
            <div className={styles.cardDesc}>Enter a 4-digit room code</div>
            <span className="badge badge-behavioral" style={{marginTop:8}}>GameFacade.joinRoom()</span>
          </div>

          <div className={styles.lobbyCard}
               onClick={() => alert('No public rooms yet — create one!')}
               role="button"
               tabIndex={0}
               onKeyDown={(e) => (e.key === 'Enter' || e.key === ' ') && alert('No public rooms yet — create one!')}>
            <div className={styles.cardIcon}>📋</div>
            <div className={styles.cardTitle}>Browse Rooms</div>
            <div className={styles.cardDesc}>Find open public games</div>
            <span className="badge badge-architecture" style={{marginTop:8}}>GameRoomRepository</span>
          </div>
        </div>

        {joiningByCode && (
          <div className={styles.joinBox}>
            <input className="form-input" placeholder="Enter room code…"
              value={roomCodeInput} onChange={e => setRoomCodeInput(e.target.value)}
              onKeyDown={e => e.key === 'Enter' && joinByCode()}
              autoFocus maxLength={4} style={{ width:180 }} />
            <button className="btn btn-primary btn-sm" onClick={joinByCode}>Join</button>
            <button className="btn btn-ghost btn-sm" onClick={() => setJoiningByCode(false)}>Cancel</button>
          </div>
        )}

        <div className={styles.patternsPanel}>
          <h3 className={styles.panelTitle}>🧩 Design Patterns Active</h3>
          <div className={styles.badgeGrid}>
            {[
              ['Singleton: GameRoomRegistry','creational'],['Singleton: GameEventBus','creational'],
              ['Factory: GameRoomFactory','creational'],['Builder: Player','creational'],
              ['Prototype: DrawStroke.clone()','creational'],['Facade: GameFacade','structural'],
              ['Decorator: ChatFilterStack','structural'],['Adapter: LegacyProtocol','structural'],
              ['Composite: DrawStroke+Point','structural'],['Observer: GameEventBus','behavioral'],
              ['Command: DrawCommand','behavioral'],['Command: GuessCommand','behavioral'],
              ['Strategy: ScoringStrategy','behavioral'],['State: GameStateMachine','behavioral'],
              ['Chain of Responsibility','behavioral'],['Mediator: GameRoom','behavioral'],
              ['MVC Architecture','architecture'],['Event-Driven','architecture'],
              ['Repository Pattern','architecture'],['Service Layer','architecture'],
            ].map(([label, type]) => (
              <span key={label} className={`badge badge-${type}`}>{label}</span>
            ))}
          </div>
        </div>
      </div>

      {showPatterns && <PatternsModal onClose={() => setShowPatterns(false)} />}
    </div>
  )
}
