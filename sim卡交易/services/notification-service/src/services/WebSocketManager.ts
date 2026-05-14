import { WebSocketServer, WebSocket } from 'ws';
import { Server, IncomingMessage } from 'http';
import pino from 'pino';

const logger = pino({ name: 'notification-service' });

class WebSocketManager {
  private wss: WebSocketServer | null = null;
  private userSockets: Map<number, Set<WebSocket>> = new Map();

  init(server: Server): void {
    this.wss = new WebSocketServer({ server, path: '/ws' });

    this.wss.on('connection', (ws: WebSocket, req: IncomingMessage) => {
      const userId = this.parseUserId(req.url);
      if (!userId) {
        ws.close(4001, 'Unauthorized');
        return;
      }

      if (!this.userSockets.has(userId)) {
        this.userSockets.set(userId, new Set());
      }
      this.userSockets.get(userId)!.add(ws);

      logger.info({ userId }, 'WebSocket connected');

      ws.on('close', () => {
        const sockets = this.userSockets.get(userId);
        if (sockets) {
          sockets.delete(ws);
          if (sockets.size === 0) {
            this.userSockets.delete(userId);
          }
        }
        logger.info({ userId }, 'WebSocket disconnected');
      });

      ws.on('error', (err: Error) => {
        logger.error({ err, userId }, 'WebSocket error');
      });

      // Send connected message
      ws.send(JSON.stringify({ type: 'CONNECTED', userId }));
    });

    logger.info('WebSocket server initialized on /ws');
  }

  sendToUser(userId: number, data: Record<string, unknown>): void {
    const sockets = this.userSockets.get(userId);
    if (!sockets) return;

    const message = JSON.stringify(data);
    for (const ws of sockets) {
      if (ws.readyState === WebSocket.OPEN) {
        ws.send(message);
      }
    }
  }

  private parseUserId(url: string | undefined): number | null {
    if (!url) return null;
    try {
      const parsed = new URL(url, 'http://localhost');
      const userId = parsed.searchParams.get('userId');
      return userId ? parseInt(userId, 10) : null;
    } catch {
      return null;
    }
  }
}

export const webSocketManager = new WebSocketManager();
