import { PayProvider, CreatePayParams, CreatePayResult, PayStatus, CallbackData } from './PayProvider';

export class MockPayProvider implements PayProvider {
  getName(): string {
    return 'mock';
  }

  async createPay(params: CreatePayParams): Promise<CreatePayResult> {
    const qrCodeUrl = `https://placehold.co/300x300/333/white?text=QR+${params.paymentNo}`;
    return { qrCodeUrl, payUrl: qrCodeUrl };
  }

  async queryPay(paymentNo: string): Promise<PayStatus> {
    return { success: true, transactionId: `MOCK_TXN_${Date.now()}`, paidAt: new Date().toISOString() };
  }

  verifySignature(_headers: Record<string, string>, _rawBody: string): boolean {
    return true;
  }

  parseCallback(rawBody: string): CallbackData {
    const params = JSON.parse(rawBody);
    return {
      paymentNo: params.paymentNo,
      transactionId: `MOCK_TXN_${Date.now()}`,
      amount: params.amount,
      success: true,
    };
  }
}
