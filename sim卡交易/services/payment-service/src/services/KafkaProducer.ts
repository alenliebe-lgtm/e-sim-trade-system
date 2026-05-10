import { Kafka } from 'kafkajs';
import pino from 'pino';

const logger = pino({ name: 'payment-service' });

const kafka = new Kafka({
  clientId: 'payment-service',
  brokers: (process.env.KAFKA_BROKERS || 'localhost:9092').split(','),
});

const producer = kafka.producer();

let connected = false;

export async function initKafkaProducer(): Promise<void> {
  try {
    await producer.connect();
    connected = true;
    logger.info('Kafka producer connected');
  } catch (err) {
    logger.error({ err }, 'Kafka producer connection failed');
  }
}

export async function publishPaymentSuccess(event: {
  orderId: number;
  orderNo: string;
  amount: string;
  method: string;
  paidAt: string;
}): Promise<void> {
  if (!connected) return;

  try {
    await producer.send({
      topic: 'payment.success',
      messages: [
        {
          key: event.orderNo,
          value: JSON.stringify(event),
        },
      ],
    });
    logger.info({ event }, 'payment.success event published');
  } catch (err) {
    logger.error({ err }, 'Failed to publish payment.success event');
  }
}
