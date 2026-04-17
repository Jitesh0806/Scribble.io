// ═══════════════════════════════════════════════════════════════
//  Toast.tsx
//
//  PATTERN: Observer (lightweight pub/sub within React)
//  Components call useToast() to get a publish function.
//  The Toast component subscribes to an internal event emitter
//  and renders notifications without prop drilling.
//
//  This mirrors the GameEventBus pattern on the server side —
//  demonstrating the Observer pattern at both layers.
// ═══════════════════════════════════════════════════════════════

import { useState, useEffect, useCallback } from 'react'
import styles from './Toast.module.css'

type ToastType = 'success' | 'error' | 'info' | 'warning'

interface ToastMessage {
  id: string
  text: string
  type: ToastType
}

// ── Simple event emitter (Observer pattern core) ───────────────
type ToastListener = (text: string, type: ToastType) => void
const listeners = new Set<ToastListener>()

const toastEmitter = {
  subscribe:   (fn: ToastListener) => { listeners.add(fn);    return () => listeners.delete(fn) },
  publish:     (text: string, type: ToastType = 'info') => listeners.forEach(fn => fn(text, type)),
}

/** Hook — call anywhere to show a toast */
export function useToast() {
  return useCallback((text: string, type: ToastType = 'info') => {
    toastEmitter.publish(text, type)
  }, [])
}

/** Mount once in App.tsx — renders all active toasts */
export default function Toast() {
  const [toasts, setToasts] = useState<ToastMessage[]>([])

  useEffect(() => {
    const handleToast = (text: string, type: ToastType) => {
      const id = crypto.randomUUID()
      setToasts(prev => [...prev.slice(-4), { id, text, type }])
      setTimeout(() => {
        setToasts(prev => prev.filter(t => t.id !== id))
      }, 3000)
    }
    const unsub = toastEmitter.subscribe(handleToast)
    return () => { unsub(); }
  }, [])

  return (
    <div className={styles.container}>
      {toasts.map(t => (
        <div key={t.id} className={`${styles.toast} ${styles[t.type]}`}>
          {t.type === 'success' && '✓ '}
          {t.type === 'error'   && '✕ '}
          {t.type === 'warning' && '⚠ '}
          {t.text}
        </div>
      ))}
    </div>
  )
}
