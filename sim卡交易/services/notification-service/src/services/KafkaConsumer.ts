import { Kafka, Consumer } from 'kafkajs';
import pino from 'pino';
import { notificationRepository } from '../db/notificationRepository';
import { webSocketManager } from './WebSocketManager';

const logger = pino({ name: 'notification-service' });

const kafka = new Kafka({
  clientId: 'notification-service',
  brokers: (process.env.KAFKA_BROKERS || 'localhost:9092').split(','),
});

let consumer: Consumer;

interface PaymentSuccessEvent {
  orderId: number;
  orderNo: string;
  amount: string;
  method: string;
  paidAt: string;
}

export async function initKafkaConsumer(): Promise<void> {
  consumer = kafka.consumer({ groupId: 'notification-service-group' });

  try {
    await consumer.connect();
    logger.info('Kafka consumer connected');

    await consumer.subscribe({ topic: 'payment.success', fromBeginning: false });

    await consumer.run({
      eachMessage: async ({ topic, message }) => {
        try {
          if (!message.value) return;

          const event: PaymentSuccessEvent = JSON.parse(message.value.toString());

          switch (topic) {
            case 'payment.success':
              await handlePaymentSuccess(event);
              break;
          }
        } catch (err) {
          logger.error({ err, topic }, 'Error processing Kafka message');
        }
      },
    });

    logger.info('Kafka consumer started');
  } catch (err) {
    logger.error({ err }, 'Failed to init Kafka consumer');
  }
}

async function handlePaymentSuccess(event: PaymentSuccessEvent): Promise<void> {
  // We need userId to create notification. For now, get it from order-service.
  // In a real system, the event would include userId, or we query the order.
  // For simplicity, use a fixed userId lookup via orders table.
  try {
    const { default: pool } = await import('../db/pool');
    const { rows } = await pool.query<{ user_id: number }>(
      'SELECT user_id FROM orders WHERE order_no = $1',
      [event.orderNo]
    );

    if (rows.length === 0) {
      logger.warn({ orderNo: event.orderNo }, 'Order not found for payment success event');
      return;
    }

    const userId = rows[0].user_id;

    await notificationRepository.create({
      userId,
      type: 'PAYMENT_SUCCESS',
      title: '支付成功',
      content: `订单 ${event.orderNo} 已支付成功，金额 ¥${event.amount}`,
      metadata: { orderNo: event.orderNo, amount: event.amount, method: event.method },
    });

    // Push via WebSocket
    webSocketManager.sendToUser(userId, {
      type: 'PAYMENT_SUCCESS',
      orderNo: event.orderNo,
      amount: event.amount,
    });

    logger.info({ userId, orderNo: event.orderNo }, 'Payment success notification sent');
  } catch (err) {
    logger.error({ err, event }, 'Failed to handle payment success');
  }
}
