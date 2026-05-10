import pool from './pool';

export interface Notification {
  id: number;
  user_id: number;
  type: string;
  title: string;
  content: string;
  is_read: boolean;
  metadata: Record<string, unknown>;
  created_at: string;
}

export const notificationRepository = {
  async create(input: {
    userId: number;
    type: string;
    title: string;
    content: string;
    metadata?: Record<string, unknown>;
  }): Promise<Notification> {
    const { rows } = await pool.query<Notification>(
      `INSERT INTO notifications (user_id, type, title, content, metadata)
       VALUES ($1, $2, $3, $4, $5)
       RETURNING *`,
      [input.userId, input.type, input.title, input.content, input.metadata || {}]
    );
    return rows[0];
  },

  async findByUserId(
    userId: number,
    page: number,
    size: number
  ): Promise<{ total: number; items: Notification[] }> {
    const offset = (page - 1) * size;

    const countResult = await pool.query<{ count: string }>(
      'SELECT COUNT(*) as count FROM notifications WHERE user_id = $1',
      [userId]
    );
    const total = parseInt(countResult.rows[0].count, 10);

    const { rows } = await pool.query<Notification>(
      'SELECT * FROM notifications WHERE user_id = $1 ORDER BY created_at DESC LIMIT $2 OFFSET $3',
      [userId, size, offset]
    );

    return { total, items: rows };
  },

  async getUnreadCount(userId: number): Promise<number> {
    const { rows } = await pool.query<{ count: string }>(
      'SELECT COUNT(*) as count FROM notifications WHERE user_id = $1 AND is_read = FALSE',
      [userId]
    );
    return parseInt(rows[0].count, 10);
  },

  async markAsRead(ids: number[]): Promise<void> {
    await pool.query(
      'UPDATE notifications SET is_read = TRUE WHERE id = ANY($1)',
      [ids]
    );
  },
};
