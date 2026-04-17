import { useEffect, useRef, useState } from 'react'
import { useGameStore, PlayerState } from '../store/gameStore'
import { wsService }    from '../services/WebSocketService'
import TimerRing        from './TimerRing'
import PlayerList       from './PlayerList'
import ChatPanel        from './ChatPanel'
import ToolBar          from './ToolBar'
import PatternsModal    from './PatternsModal'
import styles from './GameView.module.css'

export default function GameView() {
  const store = useGameStore()
  const {
    myId, roomCode, isHost,
    round, totalRounds, timeLeft, totalTime,
    currentWord, players, phase,
    setPhase, setRound, setTimer, setWordMask, setCurrentWord,
    setPlayers, markGuessed, addMessage, clearHistory, undoStroke,
    brushColor, brushSize,
  } = store

  // ── Refs ──────────────────────────────────────────────────────
  const canvasRef        = useRef<HTMLCanvasElement>(null)
  const isMouseDown      = useRef(false)
  const lastPos          = useRef({ x: 0, y: 0 })
  const strokeHistory    = useRef<Array<{points:any[], color:string, size:number}>>([])

  // ── Local state ────────────────────────────────────────────────
  const [showWordChoice, setShowWordChoice] = useState(false)
  const [wordChoices,    setWordChoices]    = useState<string[]>([])
  const [showRoundEnd,   setShowRoundEnd]   = useState(false)
  const [roundEndWord,   setRoundEndWord]   = useState('')
  const [showPatterns,   setShowPatterns]   = useState(false)
  const [amDrawing,      setAmDrawing]      = useState(false)

  // ── Canvas setup ──────────────────────────────────────────────
  useEffect(() => {
    const canvas = canvasRef.current
    if (!canvas) return
    const resize = () => {
      const p = canvas.parentElement!
      const toolbar = p.querySelector('#toolbar') as HTMLElement
      const toolbarH = toolbar ? toolbar.offsetHeight : 60
      canvas.width  = p.clientWidth  - 32
      canvas.height = p.clientHeight - toolbarH - 32
      const ctx = canvas.getContext('2d')!
      ctx.fillStyle = '#ffffff'
      ctx.fillRect(0, 0, canvas.width, canvas.height)
      strokeHistory.current.forEach(s => replayStroke(ctx, s))
    }
    resize()
    const ro = new ResizeObserver(resize)
    ro.observe(canvas.parentElement!)
    return () => ro.disconnect()
  }, [])

  // ── WebSocket observers ────────────────────────────────────────
  useEffect(() => {
    if (!wsService.isConnected()) return
    const subs = [
      wsService.subscribe('PLAYER_JOINED', (e) => {
        const currentPlayers = useGameStore.getState().players
        if (currentPlayers.some(p => p.id === e.payload.playerId)) return
        const newPlayer: PlayerState = {
          id: e.payload.playerId as string,
          name: e.payload.playerName as string,
          avatarColor: e.payload.avatarColor as string || '#8b5cf6',
          score: 0, isDrawing: false, hasGuessed: false
        }
        setPlayers([...currentPlayers, newPlayer])
        addMessage({ type:'system', text:`👋 ${e.payload.playerName} joined the room!` })
      }),
      wsService.subscribe('PLAYER_LEFT', (e) => {
        const currentPlayers = useGameStore.getState().players
        setPlayers(currentPlayers.filter(p => p.id !== e.payload.playerId))
        addMessage({ type:'system', text:`🚪 Someone left the room.` })
      }),
      wsService.subscribe('GAME_STARTED', (e) => {
        setPhase('SELECTING')
        setRound(1, e.payload.totalRounds as number)
        clearHistory()
        strokeHistory.current = []
        addMessage({ type:'system', text:`🎮 The game has started! Total rounds: ${e.payload.totalRounds}` })
      }),
      wsService.subscribe('ROUND_STARTED', (e) => {
        setPhase('SELECTING')
        setRound(e.payload.round as number, e.payload.totalRounds as number)
        clearCanvas()
        setShowRoundEnd(false)
        const currentPlayers = useGameStore.getState().players
        setPlayers(currentPlayers.map(p => ({ ...p, isDrawing: false, hasGuessed: false })))
      }),
      wsService.subscribe('WORD_CHOSEN', (e) => {
        if (e.payload.choices) {
          // I am the drawer
          setWordChoices((e.payload.choices as string).split(','))
          setShowWordChoice(true)
          setAmDrawing(true)
          // Mark me as drawing
          const currentPlayers = useGameStore.getState().players
          setPlayers(currentPlayers.map(p => ({ ...p, isDrawing: p.id === myId })))
        } else if (e.payload.maskedWord) {
          // Someone else is drawing
          setWordMask(e.payload.maskedWord as string, e.payload.wordLength as number)
          setPhase('DRAWING')
          setAmDrawing(false)
          setShowWordChoice(false)
          // Mark the other player as drawing
          const currentPlayers = useGameStore.getState().players
          setPlayers(currentPlayers.map(p => ({ ...p, isDrawing: p.id === e.payload.selectedBy })))
        }
      }),
      wsService.subscribe('TIMER_TICK', (e) => {
        setTimer(e.payload.remaining as number, 80)
      }),
      wsService.subscribe('ROUND_ENDED', (e) => {
        setPhase('ROUND_END')
        setRoundEndWord(e.payload.word as string)
        setShowRoundEnd(true)
        addMessage({ type:'system', text:`⏱ Round over! The word was: "${e.payload.word}"` })
      }),
      wsService.subscribe('GAME_ENDED', (e) => {
        setPhase('GAME_END')
        addMessage({ type:'system', text:`🏆 Game over! Winner: ${e.payload.winnerName} with ${e.payload.winnerScore} pts` })
      }),
      wsService.subscribe('DRAW_STROKE', (e) => {
        if (e.payload.drawerId === myId) return
        const ctx = canvasRef.current?.getContext('2d')
        if (!ctx) return
        const s = { x1: Number(e.payload.x1), y1: Number(e.payload.y1),
                   x2: Number(e.payload.x2), y2: Number(e.payload.y2),
                   color: e.payload.color as string, size: Number(e.payload.size) }
        drawSegment(ctx, s)
      }),
      wsService.subscribe('CANVAS_CLEARED', () => clearCanvas()),
      wsService.subscribe('CHAT_MESSAGE',   (e) => {
        addMessage({ type:'chat', sender: e.payload.sender as string, text: e.payload.message as string })
      }),
      wsService.subscribe('CORRECT_GUESS',  (e) => {
        markGuessed(e.payload.playerId as string)
        addMessage({ type:'correct', text:`✓ ${e.payload.playerName} guessed it! (+${e.payload.points} pts)` })
      }),
    ]
    return () => subs.forEach(u => u())
  }, [myId, setPlayers, setPhase, setRound, setTimer, setWordMask, addMessage, markGuessed])

  // ── Handlers ──────────────────────────────────────────────────
  const onStartGame = () => {
    if (isHost && wsService.isConnected()) {
      wsService.send('START_GAME', {})
    }
  }

  const pickWord = (word: string) => {
    setShowWordChoice(false)
    setCurrentWord(word)
    setWordMask(word, word.length)
    setPhase('DRAWING')
    addMessage({ type:'system', text:`✏️ Your turn to draw: "${word}"` })
    
    if (wsService.isConnected())
      wsService.send('SELECT_WORD', { index: wordChoices.indexOf(word) })
  }

  const clearCanvas = () => {
    const canvas = canvasRef.current
    if (!canvas) return
    const ctx = canvas.getContext('2d')!
    ctx.fillStyle = '#ffffff'
    ctx.fillRect(0, 0, canvas.width, canvas.height)
    strokeHistory.current = []
  }

  const handleClear = () => {
    clearCanvas()
    if (wsService.isConnected()) wsService.send('CLEAR', {})
  }

  const handleMouseDown = (e: React.MouseEvent) => {
    if (!amDrawing || phase !== 'DRAWING') return
    isMouseDown.current = true
    const rect = canvasRef.current!.getBoundingClientRect()
    lastPos.current = { x: e.clientX - rect.left, y: e.clientY - rect.top }
  }

  const handleMouseMove = (e: React.MouseEvent) => {
    if (!isMouseDown.current || !amDrawing || phase !== 'DRAWING') return
    const rect = canvasRef.current!.getBoundingClientRect()
    const x = e.clientX - rect.left
    const y = e.clientY - rect.top
    const ctx = canvasRef.current!.getContext('2d')!

    const stroke = { x1: lastPos.current.x, y1: lastPos.current.y, x2: x, y2: y, color: brushColor, size: brushSize }
    drawSegment(ctx, stroke)
    
    if (wsService.isConnected()) wsService.send('DRAW', stroke)
    
    lastPos.current = { x, y }
  }

  const stopDrawing = () => { isMouseDown.current = false }

  const drawSegment = (ctx: CanvasRenderingContext2D, s: any) => {
    ctx.beginPath()
    ctx.strokeStyle = s.color
    ctx.lineWidth = s.size
    ctx.lineCap = 'round'
    ctx.moveTo(s.x1, s.y1)
    ctx.lineTo(s.x2, s.y2)
    ctx.stroke()
  }

  const replayStroke = (ctx: CanvasRenderingContext2D, s: any) => {
    s.points.forEach((p: any) => drawSegment(ctx, p))
  }

  return (
    <div className={styles.container}>
      {/* Header */}
      <div className={styles.header}>
        <div style={{ display:'flex', alignItems:'center', gap:10 }}>
          <div className={styles.roundLabel}>Round {round} / {totalRounds}</div>
          <div className="badge badge-structural" style={{ fontSize:'.7rem', padding:'4px 8px' }}>Room: {roomCode}</div>
        </div>
        <div className={styles.wordDisplay}>
          {(() => {
            if (phase !== 'DRAWING') return 'SCRIBBLE';
            return amDrawing ? currentWord.toUpperCase() : store.wordMask;
          })()}
        </div>
        <div className={styles.headerRight}>
          <TimerRing timeLeft={timeLeft} totalTime={totalTime} />
          <button className="btn btn-ghost btn-sm" onClick={() => setShowPatterns(true)} title="Design Patterns">🧩</button>
          <button className="btn btn-ghost btn-sm" onClick={() => {
            wsService.send('LEAVE_ROOM', {})
            store.setPhase('LOBBY')
          }}>Leave</button>
        </div>
      </div>

      {/* Body */}
      <div className={styles.body}>
        <PlayerList />

        <div className={styles.canvasArea}>
          <canvas
            ref={canvasRef}
            className={`${styles.canvas} ${amDrawing ? '' : styles.canvasDisabled}`}
            onMouseDown={handleMouseDown}
            onMouseMove={handleMouseMove}
            onMouseUp={stopDrawing}
            onMouseLeave={stopDrawing}
          />
          <ToolBar 
            canDraw={amDrawing && phase === 'DRAWING'} 
            onUndo={() => {
              const s = undoStroke()
              if (s && wsService.isConnected()) wsService.send('UNDO', {})
            }} 
            onClear={handleClear} 
          />

          {/* Overlays */}
          {phase === 'GAME_LOBBY' && (
            <div className={styles.overlay}>
              <h2>Waiting for players...</h2>
              {isHost ? (
                <button className="btn btn-primary" onClick={onStartGame} disabled={players.length < 2}>
                  Start Game ({players.length} players)
                </button>
              ) : (
                <p>Host will start the game soon</p>
              )}
            </div>
          )}

          {showWordChoice && phase === 'SELECTING' && (
            <div className={styles.overlay}>
              <h2>Choose a word</h2>
              <div className={styles.wordChoices}>
                {wordChoices.map(w => (
                  <button key={w} className={styles.wordChoiceBtn} onClick={() => pickWord(w)}>{w}</button>
                ))}
              </div>
            </div>
          )}

          {showRoundEnd && (
            <div className={styles.overlay}>
              <p>The word was</p>
              <h2 className={styles.roundEndWord}>{roundEndWord.toUpperCase()}</h2>
              <div className={styles.roundScores}>
                {[...players].sort((a,b)=>b.score-a.score).map(p => (
                   <div key={p.id} className={styles.scoreRow}>
                     <span>{p.name}</span>
                     <span>{p.score} pts</span>
                   </div>
                ))}
              </div>
            </div>
          )}

          {phase === 'GAME_END' && (
            <div className={styles.overlay}>
              <h2>Game Over!</h2>
              <button className="btn btn-primary" onClick={() => setPhase('LOBBY')}>Back to Lobby</button>
            </div>
          )}
        </div>

        <ChatPanel />
      </div>

      <div
        className={styles.patternTab}
        onClick={() => setShowPatterns(true)}
        role="button"
        tabIndex={0}
        onKeyDown={(e) => (e.key === 'Enter' || e.key === ' ') && setShowPatterns(true)}
      >
        DESIGN PATTERNS
      </div>

      {showPatterns && <PatternsModal onClose={() => setShowPatterns(false)} />}
    </div>
  )
}
