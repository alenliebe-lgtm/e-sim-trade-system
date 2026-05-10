import { randomBytes } from 'crypto';
import { paymentRepository, Payment } from '../db/paymentRepository';
import { PayProvider, CreatePayResult } from '../providers/PayProvider';
import { MockPayProvider } from '../providers/MockPayProvider';
import { publishPaymentSuccess } from './KafkaProducer';

function generatePaymentNo(): string {
  const date = new Date();
  const y = date.getFullYear();
  const M = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  const h = String(date.getHours()).padStart(2, '0');
  const m = String(date.getMinutes()).padStart(2, '0');
  const s = String(date.getSeconds()).padStart(2, '0');
  const rand = randomBytes(4).toString('hex').toUpperCase();
  return `PAY${y}${M}${d}${h}${m}${s}${rand}`;
}

export class PaymentService {
  private provider: PayProvider;

  constructor() {
    this.provider = new MockPayProvider();
  }

  async createPayment(
    orderId: number,
    orderNo: string,
    amount: string,
    method: string
  ): Promise<{ payment: Payment; payResult: CreatePayResult }> {
    const paymentNo = generatePaymentNo();

    const payment = await paymentRepository.create({
      paymentNo,
      orderId,
      orderNo,
      amount,
      method,
    });

    const payResult = await this.provider.createPay({
      paymentNo,
      orderNo,
      amount,
      description: `SIM卡订单 ${orderNo}`,
    });

    return { payment, payResult };
  }

  async getPayment(paymentNo: string): Promise<Payment | null> {
    return paymentRepository.findByPaymentNo(paymentNo);
  }

  async getPaymentByOrderId(orderId: number): Promise<Payment | null> {
    return paymentRepository.findByOrderId(orderId);
  }

  async handleMockCallback(paymentNo: string): Promise<void> {
    const payment = await paymentRepository.findByPaymentNo(paymentNo);
    if (!payment) throw new Error('支付记录不存在');

    if (payment.status !== 'PENDING') return;

    const updated = await paymentRepository.updateStatus(
      paymentNo,
      'SUCCESS',
      `MOCK_TXN_${Date.now()}`
    );

    if (updated) {
      await publishPaymentSuccess({
        orderId: updated.order_id,
        orderNo: paymentNo,
        amount: updated.amount,
        method: updated.method,
        paidAt: updated.paid_at || new Date().toISOString(),
      });
    }
  }
}
