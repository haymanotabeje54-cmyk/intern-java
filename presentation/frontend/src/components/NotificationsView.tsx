import { useEffect, useState, type FormEvent } from 'react';
import { Check, MailOpen, Trash2, RefreshCw, Send } from 'lucide-react';
import { api } from '../api';
import type { AuthenticatedUser, Notification } from '../types';
import { StatusBadge } from './StatusBadge';

interface NotificationsViewProps {
  currentUser: AuthenticatedUser;
}

export function NotificationsView({ currentUser }: NotificationsViewProps) {
  const [rows, setRows] = useState<Notification[]>([]);
  const [scope, setScope] = useState<'mine' | 'all'>('mine');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [userId, setUserId] = useState(currentUser.id ? String(currentUser.id) : '');
  const [message, setMessage] = useState('');

  async function load(nextScope = scope) {
    setLoading(true);
    setError(null);
    try {
      const data = await api.listNotifications(nextScope);
      setRows(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load notifications.');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load(scope);
  }, [scope]);

  async function handleCreate(e: FormEvent) {
    e.preventDefault();
    if (!message.trim()) return;
    setError(null);
    try {
      await api.createNotification({
        userId: userId ? Number(userId) : currentUser.id,
        message: message.trim(),
        status: 'UNREAD',
      });
      setMessage('');
      await load(scope);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to send notification.');
    }
  }

  async function handleStatusChange(id: number, nextStatus: string) {
    setError(null);
    try {
      await api.updateNotificationStatus(id, nextStatus);
      await load(scope);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to update notification.');
    }
  }

  async function handleDelete(id: number) {
    setError(null);
    try {
      await api.deleteNotification(id);
      await load(scope);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to delete notification.');
    }
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
      <div className="page-header" style={{ marginBottom: 0 }}>
        <div>
          <div className="page-eyebrow">Inbox</div>
          <h1 className="page-title">Notifications</h1>
          <p className="page-desc">
            View system alerts, mark notifications as read, or send a new notification.
          </p>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.625rem' }}>
          <div className="tabs">
            <button
              type="button"
              className={`tab-btn ${scope === 'mine' ? 'active' : ''}`}
              onClick={() => setScope('mine')}
            >
              My Notifications
            </button>
            <button
              type="button"
              className={`tab-btn ${scope === 'all' ? 'active' : ''}`}
              onClick={() => setScope('all')}
            >
              All
            </button>
          </div>
          <button type="button" className="btn" onClick={() => load(scope)} disabled={loading}>
            <RefreshCw size={15} />
            <span>Refresh</span>
          </button>
        </div>
      </div>

      {error && (
        <div className="alert alert-error">
          <span>{error}</span>
        </div>
      )}

      <div className="card" style={{ padding: 0 }}>
        <div className="table-wrap">
          <table className="data-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>User ID</th>
                <th>Message</th>
                <th>Date</th>
                <th>Status</th>
                <th style={{ textAlign: 'right' }}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {rows.length === 0 ? (
                <tr>
                  <td colSpan={6} style={{ textAlign: 'center', padding: '2rem', color: 'var(--subtle)' }}>
                    {loading ? 'Loading notifications...' : 'No notifications found.'}
                  </td>
                </tr>
              ) : (
                rows.map((n) => (
                  <tr key={n.id}>
                    <td className="tabular">#{n.id}</td>
                    <td className="tabular">{n.userId}</td>
                    <td>{n.message}</td>
                    <td className="tabular">{n.date ? n.date.replace('T', ' ').slice(0, 16) : ''}</td>
                    <td>
                      <StatusBadge status={n.status} />
                    </td>
                    <td style={{ textAlign: 'right' }}>
                      <div style={{ display: 'inline-flex', gap: '0.4rem' }}>
                        <button
                          type="button"
                          className="btn btn-sm"
                          onClick={() => handleStatusChange(n.id, 'READ')}
                        >
                          <Check size={14} />
                          <span>Read</span>
                        </button>
                        <button
                          type="button"
                          className="btn btn-sm"
                          onClick={() => handleStatusChange(n.id, 'UNREAD')}
                        >
                          <MailOpen size={14} />
                          <span>Unread</span>
                        </button>
                        <button
                          type="button"
                          className="btn btn-sm btn-danger"
                          onClick={() => handleDelete(n.id)}
                        >
                          <Trash2 size={14} />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      <div className="card">
        <h2 className="section-title">Send Notification</h2>
        <form onSubmit={handleCreate} className="form-grid">
          <div className="field" style={{ maxWidth: '180px' }}>
            <label className="field-label">Recipient User ID</label>
            <input
              type="number"
              className="input"
              placeholder="e.g. 1"
              value={userId}
              onChange={(e) => setUserId(e.target.value)}
              required
            />
          </div>
          <div className="field" style={{ gridColumn: 'span 2' }}>
            <label className="field-label">Message</label>
            <input
              type="text"
              className="input"
              placeholder="Notification message..."
              value={message}
              onChange={(e) => setMessage(e.target.value)}
              required
            />
          </div>
          <button type="submit" className="btn btn-primary">
            <Send size={15} />
            <span>Send Notification</span>
          </button>
        </form>
      </div>
    </div>
  );
}

