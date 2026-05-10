import express from 'express';
import { PaymentService } from './services/PaymentService';
import { createPaymentRoutes } from './routes/paymentRoutes';
import { initKafkaProducer } from './services/KafkaProducer';

const app = express();
const PORT = process.env.PORT || 3001;

app.use(express.json());

const paymentService = new PaymentService();

app.use('/api/payments', createPaymentRoutes(paymentService));

app.get('/health', (_req, res) => {
  res.json({ status: 'UP', service: 'payment-service' });
});

async function start() {
  await initKafkaProducer();

  app.listen(PORT, () => {
    console.log(`Payment Service running on port ${PORT}`);
  });
}

start().catch(console.error);
