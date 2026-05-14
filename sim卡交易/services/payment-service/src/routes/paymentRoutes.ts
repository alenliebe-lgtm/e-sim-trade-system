import { Router, Request, Response } from 'express';
import { PaymentService } from '../services/PaymentService';

export function createPaymentRoutes(paymentService: PaymentService): Router {
  const router = Router();

  // Create payment
  router.post('/', async (req: Request, res: Response) => {
    try {
      const { orderId, orderNo, amount, method } = req.body;

      if (!orderId || !orderNo || !amount || !method) {
        res.status(400).json({ code: 40000, message: '缺少必要参数', data: null, timestamp: Date.now() });
        return;
      }

      const validMethods = ['ALIPAY', 'WECHAT', 'BALANCE'];
      if (!validMethods.includes(method)) {
        res.status(400).json({ code: 40000, message: '不支持的支付方式', data: null, timestamp: Date.now() });
        return;
      }

      const { payment, payResult } = await paymentService.createPayment(
        orderId, orderNo, amount, method
      );

      res.json({
        code: 200,
        message: 'success',
        data: {
          paymentNo: payment.payment_no,
          orderId: payment.order_id,
          amount: payment.amount,
          method: payment.method,
          status: payment.status,
          qrCodeUrl: payResult.qrCodeUrl,
          payUrl: payResult.payUrl,
          createdAt: payment.created_at,
        },
        timestamp: Date.now(),
      });
    } catch (err: any) {
      res.status(500).json({ code: 50000, message: err.message, data: null, timestamp: Date.now() });
    }
  });

  // Query payment status
  router.get('/:paymentNo', async (req: Request, res: Response) => {
    try {
      const payment = await paymentService.getPayment(req.params.paymentNo as string);
      if (!payment) {
        res.status(404).json({ code: 40403, message: '支付记录不存在', data: null, timestamp: Date.now() });
        return;
      }

      res.json({
        code: 200,
        message: 'success',
        data: {
          paymentNo: payment.payment_no,
          orderId: payment.order_id,
          amount: payment.amount,
          method: payment.method,
          status: payment.status,
          transactionId: payment.transaction_id,
          paidAt: payment.paid_at,
          createdAt: payment.created_at,
        },
        timestamp: Date.now(),
      });
    } catch (err: any) {
      res.status(500).json({ code: 50000, message: err.message, data: null, timestamp: Date.now() });
    }
  });

  // Mock callback - triggers payment success (dev only)
  router.post('/mock-callback/:paymentNo', async (req: Request, res: Response) => {
    try {
      await paymentService.handleMockCallback(req.params.paymentNo as string);
      res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
    } catch (err: any) {
      res.status(500).json({ code: 50000, message: err.message, data: null, timestamp: Date.now() });
    }
  });

  // Alipay callback endpoint (Phase 2)
  router.post('/alipay/notify', async (_req: Request, res: Response) => {
    res.send('success');
  });

  // WeChat callback endpoint (Phase 2)
  router.post('/wechat/notify', async (_req: Request, res: Response) => {
    res.json({ code: 'SUCCESS', message: '成功' });
  });

  return router;
}
