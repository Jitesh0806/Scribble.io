import { useState, KeyboardEvent } from 'react'
import { useGameStore } from '../store/gameStore'
import { wsService }    from '../services/WebSocketService'
import styles from './LoginView.module.css'

const AVATAR_COLORS = [
  '#ef4444','#f97316','#eab308','#22c55e',
  '#06b6d4','#3b82f6','#8b5cf6','#ec4899',
  '#14b8a6','#f43f5e','#a3e635'
]

export default function LoginView() {
  const [name,        setName]        = useState('')
  const [avatarColor, setAvatarColor] = useState('#8b5cf6')
  const [serverUrl,   setServerUrl]   = useState('ws://localhost:8081')
  const [connecting,  setConnecting]  = useState(false)
  const [status,      setStatus]      = useState('')

  const { setMyInfo, setPhase, setPlayers, addMessage } = useGameStore()

  const enterDemoMode = (playerName: string, color: string) => {
    const id = 'demo-' + Math.random().toString(36).slice(2, 8)
    setMyInfo(id, playerName, color)
    setPlayers([
      { id, name: playerName, avatarColor: color,   score: 0, isDrawing: true,  hasGuessed: false },
      { id: 'p2', name: 'Alice', avatarColor: '#22c55e', score: 0, isDrawing: false, hasGuessed: false },
      { id: 'p3', name: 'Bob',   avatarColor: '#ef4444', score: 0, isDrawing: false, hasGuessed: false },
    ])
    addMessage({ type: 'system', text: '🎮 Running in demo mode — server not connected' })
    setPhase('LOBBY')
    setConnecting(false)
  }

  const connect = async () => {
    const trimmedName = name.trim()
    if (!trimmedName) { setStatus('⚠ Please enter your name'); return }

    setConnecting(true)
    setStatus('Connecting to ' + serverUrl + '…')

    try {
      // Subscribe to NAME_SET BEFORE connecting so we don't miss it
      let resolved = false
      const unsub = wsService.subscribe('NAME_SET', (e) => {
        if (resolved) return
        resolved = true
        unsub()
        const id = (e.payload.id ?? e.payload['id']) as string
        setMyInfo(id, trimmedName, avatarColor)
        setPhase('LOBBY')
        setConnecting(false)
        setStatus('')
      })

      await wsService.connect(serverUrl)
      setStatus('Connected! Identifying…')

      // Send name to server
      wsService.send('SET_NAME', { name: trimmedName, avatarColor })

      // Timeout — if no NAME_SET in 4s, still let them in (demo-like with real connection)
      setTimeout(() => {
        if (!resolved) {
          resolved = true
          unsub()
          // Connected but no NAME_SET — just proceed with local id
          const id = 'player-' + Math.random().toString(36).slice(2, 8)
          setMyInfo(id, trimmedName, avatarColor)
          setPhase('LOBBY')
          setConnecting(false)
          setStatus('')
        }
      }, 4000)

    } catch (err) {
      console.error('Connection failed:', err)
      // Server not reachable — demo mode
      setStatus('⚡ Server not found — starting demo mode')
      setTimeout(() => { enterDemoMode(trimmedName, avatarColor) }, 800)
    }
  }

  const onKey = (e: KeyboardEvent) => { if (e.key === 'Enter') connect() }

  return (
    <div className={styles.container}>
      <div className={styles.logo}>Scribble.io</div>
      <div className={styles.subtitle}>SOFTWARE PATTERNS EDITION</div>

      <div className={`card ${styles.card}`}>
        <div className={styles.formGroup}>
          <label className={styles.label} htmlFor="name-input">Your Name</label>
          <input
            id="name-input"
            className="form-input"
            placeholder="Enter your nickname…"
            value={name}
            onChange={e => setName(e.target.value)}
            onKeyDown={onKey}
            maxLength={20}
            autoFocus
            disabled={connecting}
          />
        </div>

        <div className={styles.formGroup}>
          <div className={styles.label}>Avatar Color</div>
          <div className={styles.colorRow}>
            {AVATAR_COLORS.map(c => (
              <button
                key={c}
                className={`${styles.swatch} ${c === avatarColor ? styles.selected : ''}`}
                style={{ background: c }}
                onClick={() => setAvatarColor(c)}
                disabled={connecting}
              />
            ))}
          </div>
        </div>

        <div className={styles.formGroup}>
          <label className={styles.label} htmlFor="serverUrl-input">
            Server URL
            <span className={styles.labelHint}>{' — leave as-is for local server'}</span>
          </label>
          <input
            id="serverUrl-input"
            className="form-input"
            value={serverUrl}
            onChange={e => setServerUrl(e.target.value)}
            placeholder="ws://localhost:8080"
            disabled={connecting}
          />
        </div>

        {status && (
          <div className={styles.statusMsg}>{status}</div>
        )}

        <button
          className="btn btn-primary"
          style={{ width: '100%', marginTop: 8 }}
          onClick={connect}
          disabled={connecting}
        >
          {connecting
            ? <><span className="spinner">⟳</span> Connecting…</>
            : '🎨 Connect & Play'}
        </button>

        <div className={styles.hints}>
          <div className={styles.hintRow}>
            <span className={styles.hintIcon}>🖥️</span>
            <span><strong>With server:</strong> run <code>.\run.bat</code> in the backend folder, then connect</span>
          </div>
          <div className={styles.hintRow}>
            <span className={styles.hintIcon}>⚡</span>
            <span><strong>Demo mode:</strong> works without a server — just click Connect</span>
          </div>
        </div>
      </div>

      <div className={styles.patternStrip}>
        <span className="badge badge-creational">Singleton</span>
        <span className="badge badge-creational">Factory</span>
        <span className="badge badge-creational">Builder</span>
        <span className="badge badge-structural">Facade</span>
        <span className="badge badge-structural">Decorator</span>
        <span className="badge badge-structural">Adapter</span>
        <span className="badge badge-behavioral">Observer</span>
        <span className="badge badge-behavioral">Command</span>
        <span className="badge badge-behavioral">Strategy</span>
        <span className="badge badge-behavioral">State</span>
        <span className="badge badge-behavioral">Chain</span>
        <span className="badge badge-architecture">MVC</span>
        <span className="badge badge-architecture">Repository</span>
        <span className="badge badge-architecture">Event-Driven</span>
      </div>
    </div>
  )
}
