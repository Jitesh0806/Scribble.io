import { useRef, useEffect, useState, KeyboardEvent } from 'react'
import { useGameStore } from '../store/gameStore'
import { wsService } from '../services/WebSocketService'
import styles from './ChatPanel.module.css'

export default function ChatPanel() {
  const { messages, addMessage, myName, setPlayers, players, myId, currentWord } = useGameStore()
  const amDrawing = players.find(p => p.id === myId)?.isDrawing || false
  const [input, setInput] = useState('')
  const boxRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    if (boxRef.current) boxRef.current.scrollTop = boxRef.current.scrollHeight
  }, [messages])

  const send = () => {
    const text = input.trim()
    if (!text) return
    setInput('')

    if (wsService.isConnected()) {
      wsService.send('GUESS', { guess: text })
    } else {
      // Demo mode guess checking
      const word = currentWord
      if (!amDrawing && text.toLowerCase() === word?.toLowerCase()) {
        addMessage({ type: 'correct', text: `✓ You guessed it! (+100 pts)` })
        setPlayers(players.map(p =>
          p.id === myId ? { ...p, score: p.score + 100, hasGuessed: true } : p
        ))
      } else {
        addMessage({ type: 'chat', sender: myName, text })
      }
    }
  }

  return (
    <div className={styles.panel}>
      <div className={styles.title}>Chat &amp; Guesses</div>
      <div className={styles.messages} ref={boxRef}>
        {messages.length === 0 && (
          <div className={styles.system}>Game chat will appear here…</div>
        )}
        {messages.map(m => {
          const getMessageClass = (type: string) => {
            if (type === 'correct') return `${styles.msg} ${styles.correct}`
            if (type === 'system') return `${styles.msg} ${styles.system}`
            if (type === 'hint') return `${styles.msg} ${styles.hint}`
            return styles.msg
          }
          return (
          <div key={m.id} className={getMessageClass(m.type)}>
            {m.sender && <span className={styles.sender}>{m.sender}: </span>}
            {m.text}
          </div>
        )})}
      </div>
      <div className={styles.inputRow}>
        <input
          className={styles.input}
          placeholder={amDrawing ? 'You are drawing…' : 'Type your guess…'}
          value={input}
          onChange={e => setInput(e.target.value)}
          onKeyDown={(e: KeyboardEvent<HTMLInputElement>) => e.key === 'Enter' && send()}
          disabled={amDrawing}
        />
        <button className={styles.sendBtn} onClick={send} disabled={amDrawing}>➤</button>
      </div>
    </div>
  )
}
