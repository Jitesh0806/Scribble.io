// ═══════════════════════════════════════════════════════════════
//  WebSocketService.ts — Singleton + Observer + Adapter
// ═══════════════════════════════════════════════════════════════

export type GameEventType =
  | 'PLAYER_JOINED' | 'PLAYER_LEFT'
  | 'GAME_STARTED'  | 'ROUND_STARTED' | 'ROUND_ENDED' | 'GAME_ENDED'
  | 'WORD_CHOSEN'   | 'DRAW_STROKE'   | 'CANVAS_CLEARED'
  | 'CORRECT_GUESS' | 'WRONG_GUESS'   | 'HINT_REVEALED'
  | 'TIMER_TICK'    | 'SCORES_UPDATED'
  | 'CHAT_MESSAGE'  | 'ERROR'
  | 'NAME_SET' | 'ROOM_CREATED' | 'ROOM_JOINED' | 'ROOM_LIST';

export interface GameEvent {
  type:    GameEventType;
  payload: Record<string, unknown>;
}

type Listener = (event: GameEvent) => void;

class WebSocketService {
  private static instance: WebSocketService;
  private ws: WebSocket | null = null;
  private readonly listeners = new Map<string, Set<Listener>>();
  private intentionalClose = false;

  static getInstance(): WebSocketService {
    if (!WebSocketService.instance)
      WebSocketService.instance = new WebSocketService();
    return WebSocketService.instance;
  }

  private constructor() {}

  connect(url: string): Promise<void> {
    return new Promise((resolve, reject) => {
      try {
        this.intentionalClose = false;
        this.ws = new WebSocket(url);

        const timeout = setTimeout(() => {
          if (this.ws?.readyState !== WebSocket.OPEN) {
            this.ws?.close();
            reject(new Error('Connection timeout'));
          }
        }, 5000);

        this.ws.onopen = () => {
          clearTimeout(timeout);
          console.log('[WS] Connected to', url);
          resolve();
        };

        this.ws.onmessage = (e) => {
          console.log('[WS] Received:', e.data);
          this.dispatch(e.data);
        };

        this.ws.onerror = (e) => {
          clearTimeout(timeout);
          console.warn('[WS] Connection error');
          reject(new Error('WebSocket error'));
        };

        this.ws.onclose = () => {
          console.log('[WS] Connection closed');
        };

      } catch (err) {
        reject(err);
      }
    });
  }

  // Observer: subscribe by event type string
  subscribe(type: string, listener: Listener): () => void {
    if (!this.listeners.has(type)) this.listeners.set(type, new Set());
    this.listeners.get(type)!.add(listener);
    return () => this.listeners.get(type)?.delete(listener);
  }

  // Adapter: raw JSON string → typed GameEvent, dispatched to listeners
  private dispatch(raw: string): void {
    try {
      const data = JSON.parse(raw);
      const type = data.type as GameEventType;
      if (!type) return;
      const event: GameEvent = { type, payload: data };
      console.log('[WS] Dispatching event:', type);
      const handlers = this.listeners.get(type);
      handlers?.forEach(h => { try { h(event); } catch (e) { console.error('[WS] Handler error:', e); } });
    } catch {
      console.warn('[WS] Unparseable:', raw);
    }
  }

  send(type: string, payload: Record<string, unknown> = {}): void {
    const msg = JSON.stringify({ type, ...payload });
    if (this.ws?.readyState === WebSocket.OPEN) {
      console.log('[WS] Sending:', msg);
      this.ws.send(msg);
    } else {
      console.warn('[WS] Not connected — cannot send:', type);
    }
  }

  isConnected(): boolean {
    return this.ws?.readyState === WebSocket.OPEN;
  }

  disconnect(): void {
    this.intentionalClose = true;
    this.ws?.close();
    this.ws = null;
  }
}

export const wsService = WebSocketService.getInstance();
