import pool from './pool';

export interface Payment {
  id: number;
  payment_no: string;
  order_id: number;
  amount: string;
  method: string;
  status: string;
  transaction_id: string | null;
  paid_at: string | null;
  created_at: string;
  updated_at: string;
}

export interface CreatePaymentInput {
  paymentNo: string;
  orderId: number;
  orderNo: string;
  amount: string;
  method: string;
}

export const paymentRepository = {
  async create(input: CreatePaymentInput): Promise<Payment> {
    const { rows } = await pool.query<Payment>(
      `INSERT INTO payments (payment_no, order_id, amount, method, status)
       VALUES ($1, $2, $3, $4, 'PENDING')
       RETURNING *`,
      [input.paymentNo, input.orderId, input.amount, input.method]
    );
    return rows[0];
  },

  async findByPaymentNo(paymentNo: string): Promise<Payment | null> {
    const { rows } = await pool.query<Payment>(
      'SELECT * FROM payments WHERE payment_no = $1',
      [paymentNo]
    );
    return rows[0] || null;
  },

  async findByOrderId(orderId: number): Promise<Payment | null> {
    const { rows } = await pool.query<Payment>(
      'SELECT * FROM payments WHERE order_id = $1 ORDER BY created_at DESC LIMIT 1',
      [orderId]
    );
    return rows[0] || null;
  },

  async updateStatus(
    paymentNo: string,
    status: string,
    transactionId?: string
  ): Promise<Payment | null> {
    const { rows } = await pool.query<Payment>(
      `UPDATE payments
       SET status = $1,
           transaction_id = COALESCE($2, transaction_id),
           paid_at = CASE WHEN $1 = 'SUCCESS' THEN NOW() ELSE paid_at END,
           updated_at = NOW()
       WHERE payment_no = $3
       RETURNING *`,
      [status, transactionId || null, paymentNo]
    );
    return rows[0] || null;
  },
};
