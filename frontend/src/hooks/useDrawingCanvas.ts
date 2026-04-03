// ═══════════════════════════════════════════════════════════════
//  hooks/useDrawingCanvas.ts
//
//  PATTERN: Command (client-side DrawCommand)
//  Each stroke is a DrawCommand: recorded to CommandHistory (store),
//  sent to server, and replayable for undo.
//
//  REFACTORING: Extract Method → Custom Hook
//  The original DrawingCanvas inner class mixed mouse handling,
//  rendering, networking, and undo. This hook separates them:
//  • useDrawingCanvas: mouse → stroke command → broadcast
//  • CanvasRenderer (useEffect in component): renders strokes
// ═══════════════════════════════════════════════════════════════

import { useRef, useCallback, useEffect } from 'react';
import { useGameStore, DrawStroke } from '../store/gameStore';
import { wsService } from '../services/WebSocketService';

interface DrawingOptions {
  canDraw: boolean;
}

export function useDrawingCanvas(options: DrawingOptions) {
  const canvasRef = useRef<HTMLCanvasElement>(null);
  const isDown    = useRef(false);
  const lastPos   = useRef({ x: 0, y: 0 });
  const current   = useRef<DrawStroke | null>(null);

  const { brushColor, brushSize, erasing, pushStroke, drawHistory } = useGameStore();

  // ── Get canvas-relative position ────────────────────────────
  const getPos = useCallback((e: MouseEvent | Touch) => {
    const rect = canvasRef.current!.getBoundingClientRect();
    return { x: e.clientX - rect.left, y: e.clientY - rect.top };
  }, []);

  // ── Start stroke (Command: begin DrawCommand) ────────────────
  const startStroke = useCallback((x: number, y: number) => {
    if (!options.canDraw) return;
    isDown.current = true;
    lastPos.current = { x, y };
    current.current = {
      points: [],
      color:  erasing ? '#ffffff' : brushColor,
      size:   brushSize,
    };
  }, [options.canDraw, erasing, brushColor, brushSize]);

  // ── Continue stroke (Command: record segment + render) ───────
  const continueStroke = useCallback((x: number, y: number) => {
    if (!isDown.current || !options.canDraw || !current.current) return;
    const ctx  = canvasRef.current?.getContext('2d');
    if (!ctx) return;

    const color = erasing ? '#ffffff' : brushColor;
    ctx.strokeStyle = color;
    ctx.lineWidth   = brushSize;
    ctx.lineCap     = 'round';
    ctx.lineJoin    = 'round';
    ctx.beginPath();
    ctx.moveTo(lastPos.current.x, lastPos.current.y);
    ctx.lineTo(x, y);
    ctx.stroke();

    // Record point in current stroke (Command accumulation)
    current.current.points.push({
      x1: lastPos.current.x, y1: lastPos.current.y, x2: x, y2: y
    });

    // Broadcast to server
    wsService.send('DRAW', {
      x1: lastPos.current.x, y1: lastPos.current.y,
      x2: x, y2: y,
      color, size: brushSize
    });

    lastPos.current = { x, y };
  }, [options.canDraw, erasing, brushColor, brushSize]);

  // ── End stroke (Command: commit DrawCommand to history) ──────
  const endStroke = useCallback(() => {
    if (!isDown.current) return;
    isDown.current = false;
    if (current.current && current.current.points.length > 0) {
      pushStroke(current.current); // Prototype: clone stored in history
    }
    current.current = null;
  }, [pushStroke]);

  // ── Undo: remove last stroke and redraw all remaining ───────
  const undoLastStroke = useCallback(() => {
    const { undoStroke } = useGameStore.getState();
    undoStroke(); // removes from history

    // Redraw remaining strokes (Prototype replay)
    const ctx = canvasRef.current?.getContext('2d');
    if (!ctx) return;
    ctx.fillStyle = '#ffffff';
    ctx.fillRect(0, 0, canvasRef.current!.width, canvasRef.current!.height);
    const history = useGameStore.getState().drawHistory;
    history.forEach(stroke => replayStroke(ctx, stroke));

    wsService.send('UNDO'); // tell server to sync undo
  }, []);

  // ── Replay a stroke (Command pattern: re-execute) ────────────
  const replayStroke = (ctx: CanvasRenderingContext2D, stroke: DrawStroke) => {
    ctx.strokeStyle = stroke.color;
    ctx.lineWidth   = stroke.size;
    ctx.lineCap     = 'round';
    ctx.lineJoin    = 'round';
    stroke.points.forEach(p => {
      ctx.beginPath();
      ctx.moveTo(p.x1, p.y1);
      ctx.lineTo(p.x2, p.y2);
      ctx.stroke();
    });
  };

  // ── Render strokes received from network (Observer callback) ──
  const renderNetworkStroke = useCallback((stroke: DrawStroke) => {
    const ctx = canvasRef.current?.getContext('2d');
    if (!ctx) return;
    replayStroke(ctx, stroke);
  }, []);

  const clearCanvas = useCallback(() => {
    const ctx = canvasRef.current?.getContext('2d');
    if (!ctx) return;
    ctx.fillStyle = '#ffffff';
    ctx.fillRect(0, 0, canvasRef.current!.width, canvasRef.current!.height);
    useGameStore.getState().clearHistory();
  }, []);

  // ── Mouse event handlers ─────────────────────────────────────
  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;

    const onDown  = (e: MouseEvent) => { const p = getPos(e); startStroke(p.x, p.y); };
    const onMove  = (e: MouseEvent) => { const p = getPos(e); continueStroke(p.x, p.y); };
    const onUp    = ()               => endStroke();

    const onTouch = (e: TouchEvent) => {
      e.preventDefault();
      const t = e.touches[0];
      const p = getPos(t);
      if (e.type === 'touchstart') startStroke(p.x, p.y);
      else continueStroke(p.x, p.y);
    };

    canvas.addEventListener('mousedown',  onDown);
    canvas.addEventListener('mousemove',  onMove);
    canvas.addEventListener('mouseup',    onUp);
    canvas.addEventListener('mouseleave', onUp);
    canvas.addEventListener('touchstart', onTouch, { passive: false });
    canvas.addEventListener('touchmove',  onTouch, { passive: false });
    canvas.addEventListener('touchend',   onUp);

    return () => {
      canvas.removeEventListener('mousedown',  onDown);
      canvas.removeEventListener('mousemove',  onMove);
      canvas.removeEventListener('mouseup',    onUp);
      canvas.removeEventListener('mouseleave', onUp);
      canvas.removeEventListener('touchstart', onTouch);
      canvas.removeEventListener('touchmove',  onTouch);
      canvas.removeEventListener('touchend',   onUp);
    };
  }, [startStroke, continueStroke, endStroke, getPos]);

  return { canvasRef, undoLastStroke, renderNetworkStroke, clearCanvas };
}
