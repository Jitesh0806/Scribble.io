import { useGameStore } from '../store/gameStore'
import styles from './ToolBar.module.css'

const COLORS = ['#000000','#ffffff','#ef4444','#f97316','#eab308',
  '#22c55e','#06b6d4','#3b82f6','#8b5cf6','#ec4899','#6b7280']

export default function ToolBar({ canDraw, onUndo, onClear }:
  { readonly canDraw: boolean; readonly onUndo: () => void; readonly onClear: () => void }) {

  const { brushColor, brushSize, erasing, setBrushColor, setBrushSize, setErasing } = useGameStore()

  const wrap = (fn: () => void) => () => { if (canDraw) fn() }

  return (
    <div className={`${styles.toolbar} ${canDraw ? '' : styles.disabled}`}>
      {/* Color palette */}
      <div className={styles.palette}>
        {COLORS.map(c => (
          <button
            key={c}
            className={`${styles.swatch} ${c === brushColor && !erasing ? styles.active : ''}`}
            style={{ background: c, border: c === '#ffffff' ? '2px solid #475569' : undefined }}
            onClick={wrap(() => { setBrushColor(c); setErasing(false) })}
          />
        ))}
      </div>

      <div className={styles.sep} />

      {/* Brush sizes */}
      <div className={styles.sizes}>
        {([4,10,18] as const).map(s => {
          const getDotSize = (size: number) => {
            if (size < 8) return 6;
            if (size < 14) return 10;
            return 14;
          };
          return (
          <button
            key={s}
            className={`${styles.sizeBtn} ${brushSize === s && !erasing ? styles.active : ''}`}
            onClick={wrap(() => { setBrushSize(s); setErasing(false) })}
          >
            <div className={styles.dot} style={{ width: getDotSize(s), height: getDotSize(s) }} />
          </button>
        )})}
      </div>

      <div className={styles.sep} />

      <button
        className={`${styles.toolBtn} ${erasing ? styles.active : ''}`}
        onClick={wrap(() => setErasing(!erasing))}
      >🧹 Eraser</button>

      <button className={styles.toolBtn} onClick={wrap(onClear)}>🗑️ Clear</button>
      <button className={styles.toolBtn} onClick={wrap(onUndo)}>↩ Undo</button>
    </div>
  )
}
