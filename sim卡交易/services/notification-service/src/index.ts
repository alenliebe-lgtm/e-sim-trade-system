import express from 'express';
import http from 'http';
import { createNotificationRoutes } from './routes/notificationRoutes';
import { initKafkaConsumer } from './services/KafkaConsumer';
import { webSocketManager } from './services/WebSocketManager';

const app = express();
const PORT = process.env.PORT || 3002;

app.use(express.json());

app.use('/api/notifications', createNotificationRoutes());

app.get('/health', (_req, res) => {
  res.json({ status: 'UP', service: 'notification-service' });
});

const server = http.createServer(app);

webSocketManager.init(server);

async function start() {
  await initKafkaConsumer();

  server.listen(PORT, () => {
    console.log(`Notification Service running on port ${PORT}`);
  });
}

start().catch(console.error);
