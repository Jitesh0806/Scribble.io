// ══════════════════════════════════════════════
//  TimerRing.tsx
// ══════════════════════════════════════════════
import React from 'react'

export default function TimerRing({ timeLeft, totalTime }: { readonly timeLeft: number; readonly totalTime: number }) {
  const pct    = totalTime > 0 ? timeLeft / totalTime : 0
  const circ   = 2 * Math.PI * 22
  const offset = circ * (1 - pct)
  const urgent = timeLeft <= 15

  return (
    <div style={{ position:'relative', width:52, height:52, flexShrink:0 }}>
      <svg width="52" height="52" viewBox="0 0 52 52" style={{ transform:'rotate(-90deg)' }}>
        <circle cx="26" cy="26" r="22" fill="none" stroke="var(--surface2)" strokeWidth="4"/>
        <circle cx="26" cy="26" r="22" fill="none"
          stroke={urgent ? 'var(--red)' : 'var(--accent2)'}
          strokeWidth="4" strokeLinecap="round"
          strokeDasharray={circ} strokeDashoffset={offset}
          style={{ transition:'stroke-dashoffset 1s linear, stroke .5s' }}/>
      </svg>
      <div style={{
        position:'absolute', inset:0, display:'flex', alignItems:'center', justifyContent:'center',
        fontSize:'.82rem', fontWeight:900, color: urgent ? 'var(--red)':'var(--text)'
      }}>
        {timeLeft}
      </div>
    </div>
  )
}
