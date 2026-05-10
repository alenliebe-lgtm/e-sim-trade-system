export interface CreatePayParams {
  paymentNo: string;
  orderNo: string;
  amount: string;
  description: string;
}

export interface CreatePayResult {
  qrCodeUrl: string;
  payUrl: string;
}

export interface PayStatus {
  success: boolean;
  transactionId: string;
  paidAt: string;
}

export interface CallbackData {
  paymentNo: string;
  transactionId: string;
  amount: string;
  success: boolean;
}

export interface PayProvider {
  getName(): string;
  createPay(params: CreatePayParams): Promise<CreatePayResult>;
  queryPay(paymentNo: string): Promise<PayStatus>;
  verifySignature(headers: Record<string, string>, rawBody: string): boolean;
  parseCallback(rawBody: string): CallbackData;
}
