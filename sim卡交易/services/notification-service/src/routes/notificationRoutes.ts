import { Router, Request, Response } from 'express';
import { notificationRepository } from '../db/notificationRepository';

export function createNotificationRoutes(): Router {
  const router = Router();

  // Get user notifications (paginated)
  router.get('/', async (req: Request, res: Response) => {
    try {
      const userId = parseInt(req.headers['x-user-id'] as string, 10);
      if (!userId) {
        res.status(401).json({ code: 40100, message: '未登录', data: null, timestamp: Date.now() });
        return;
      }

      const page = parseInt(req.query.page as string || '1', 10);
      const size = parseInt(req.query.size as string || '20', 10);

      const { total, items } = await notificationRepository.findByUserId(userId, page, size);

      res.json({
        code: 200,
        message: 'success',
        data: {
          total,
          page,
          size,
          items: items.map((n) => ({
            id: n.id,
            type: n.type,
            title: n.title,
            content: n.content,
            isRead: n.is_read,
            metadata: n.metadata,
            createdAt: n.created_at,
          })),
        },
        timestamp: Date.now(),
      });
    } catch (err: any) {
      res.status(500).json({ code: 50000, message: err.message, data: null, timestamp: Date.now() });
    }
  });

  // Get unread count
  router.get('/unread-count', async (req: Request, res: Response) => {
    try {
      const userId = parseInt(req.headers['x-user-id'] as string, 10);
      if (!userId) {
        res.status(401).json({ code: 40100, message: '未登录', data: null, timestamp: Date.now() });
        return;
      }

      const count = await notificationRepository.getUnreadCount(userId);
      res.json({ code: 200, message: 'success', data: { count }, timestamp: Date.now() });
    } catch (err: any) {
      res.status(500).json({ code: 50000, message: err.message, data: null, timestamp: Date.now() });
    }
  });

  // Mark notifications as read
  router.post('/read', async (req: Request, res: Response) => {
    try {
      const { ids } = req.body;
      if (!Array.isArray(ids) || ids.length === 0) {
        res.status(400).json({ code: 40000, message: '无效的通知ID列表', data: null, timestamp: Date.now() });
        return;
      }

      await notificationRepository.markAsRead(ids);
      res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
    } catch (err: any) {
      res.status(500).json({ code: 50000, message: err.message, data: null, timestamp: Date.now() });
    }
  });

  return router;
}
