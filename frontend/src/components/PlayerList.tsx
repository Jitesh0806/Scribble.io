import { useGameStore } from '../store/gameStore'
import styles from './PlayerList.module.css'

export default function PlayerList() {
  const { players, myId } = useGameStore()
  const sorted = [...players].sort((a, b) => b.score - a.score)

  return (
    <div className={styles.panel}>
      <div className={styles.title}>Players</div>
      <div className={styles.list}>
        {sorted.map((p, i) => (
          <div key={p.id} className={`${styles.item} ${p.isDrawing ? styles.drawing : ''}`}>
            <div className={styles.dot} style={{ background: p.avatarColor }} />
            <div className={styles.info}>
              <div className={styles.name}>
                {i === 0 ? '👑 ' : ''}{p.name}{p.id === myId ? ' (you)' : ''}
                {p.isDrawing ? ' ✏️' : ''}
              </div>
              <div className={styles.score}>
                {p.score} pts
                {p.hasGuessed && <span style={{ color:'var(--green)', marginLeft:6 }}>✓</span>}
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}
