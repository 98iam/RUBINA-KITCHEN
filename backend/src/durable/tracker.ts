import { DurableObject } from 'cloudflare:workers';

export class OrderTrackerDO extends DurableObject {
  async fetch(request: Request): Promise<Response> {
    const url = new URL(request.url);

    if (request.headers.get('Upgrade') === 'websocket') {
      const pair = new WebSocketPair();
      const [client, server] = Object.values(pair);
      this.ctx.acceptWebSocket(server);
      return new Response(null, { status: 101, webSocket: client });
    }

    if (request.method === 'POST' && url.pathname === '/broadcast') {
      const payload = await request.text();
      for (const ws of this.ctx.getWebSockets()) {
        try {
          ws.send(payload);
        } catch {
          // Ignore closed sockets
        }
      }
      return new Response('ok');
    }

    return new Response('Not found', { status: 404 });
  }

  webSocketMessage(_ws: WebSocket, message: string | ArrayBuffer) {
    // Echo ping/pong or forward driver GPS pings if sent over WS
    if (typeof message === 'string' && message === 'ping') {
      _ws.send('pong');
    }
  }
}
