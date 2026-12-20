import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { BellRing, CheckCheck, Send, Trash2 } from 'lucide-react';
import { api } from '../api';
import type { AuthenticatedUser, Notification, SimpleUser } from '../types';
import { StatusBadge } from './StatusBadge';

interface NotificationsViewProps {
  currentUser: AuthenticatedUser;
  onDataChanged: () => void;
}

function normalizeRole(role?: string) {
  const r = (role || '').toUpperCase();
  return r === 'ADMIN' ? 'DEPARTMENT' : r;
}

export function NotificationsView({ currentUser, onDataChanged }: NotificationsViewProps) {
  const role = normalizeRole(currentUser.role);
  const isDepartment = role === 'DEPARTMENT';
  const canSend = role !== 'STUDENT';

  const [scope, setScope] = useState<'mine' | 'all'>('mine');
  const [notifications, setNotifications] = useState<Notification[]>([]);
  const [users, setUsers] = useState<SimpleUser[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  // Send notification form (human-readable recipient dropdown — zero raw ID inputs)
  const [recipientId, setRecipientId] = useState('');
  const [message, setMessage] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [notifData, userData] = await Promise.all([
        api.listNotifications(scope),
        canSend ? api.listUsers() : Promise.resolve([]),
      ]);
      setNotifications(notifData);
      setUsers(userData);
      if (canSend && !recipientId && userData.length > 0) {
        const firstOther = userData.find((u) => u.id !== currentUser.id) || userData[0];
        setRecipientId(String(firstOther.id));
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load notifications.');
    } finally {
      setLoading(false);
    }
  }, [scope, canSend, recipientId, currentUser.id]);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  const unreadCount = notifications.filter((n) => n.status === 'UNREAD').length;

  async function handleSend(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setNotice(null);
    if (!recipientId || !message.trim()) {
      setError('Please select a recipient and enter a message.');
      return;
    }
    setSubmitting(true);
    try {
      const created = await api.createNotification({
        userId: Number(recipientId),
        message: message.trim(),
      });
      setNotice(`Notification delivered to ${created.recipientName}.`);
      setMessage('');
      await loadData();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to send notification.');
    } finally {
      setSubmitting(false);
    }
  }

  async function handleMarkAllRead() {
    setError(null);
    setNotice(null);
    try {
      const result = await api.markAllNotificationsRead();
      setNotice(`Marked ${result.updated} notification(s) as read.`);
      await loadData();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to mark notifications read.');
    }
  }

  async function handleToggleStatus(n: Notification) {
    const next = n.status === 'UNREAD' ? 'READ' : 'UNREAD';
    try {
      await api.updateNotificationStatus(n.id, next);
      await loadData();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to update notification.');
    }
  }

  async function handleDelete(id: number) {
    try {
      await api.deleteNotification(id);
      await loadData();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to delete notification.');
    }
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
      <div className="page-header" style={{ marginBottom: 0 }}>
        <div>
          <div className="page-eyebrow">Event-Driven Alerts & Messages</div>
          <h1 className="page-title">Notifications</h1>
          <p className="page-desc">
            Automatic updates for application decisions, placements, work plans, 5-absence alerts,
            evaluations, and stipend disbursements.
          </p>
        </div>
        <div className="header-actions">
          {isDepartment && (
            <div className="tabs">
              <button
                type="button"
                className={`tab-btn ${scope === 'mine' ? 'active' : ''}`}
                onClick={() => setScope('mine')}
              >
                My Inbox
              </button>
              <button
                type="button"
                className={`tab-btn ${scope === 'all' ? 'active' : ''}`}
                onClick={() => setScope('all')}
              >
                All System Alerts
              </button>
            </div>
          )}
          <button
            type="button"
            className="btn btn-sm"
            disabled={unreadCount === 0}
            onClick={() => void handleMarkAllRead()}
          >
            <CheckCheck size={14} />
            <span>Mark All Read</span>
          </button>
        </div>
      </div>

      {notice && (
        <div className="alert alert-success">
          <span>{notice}</span>
          <button type="button" className="btn btn-sm" onClick={() => setNotice(null)}>
            Dismiss
          </button>
        </div>
      )}

      {error && (
        <div className="alert alert-error">
          <span>{error}</span>
          <button type="button" className="btn btn-sm" onClick={() => setError(null)}>
            Dismiss
          </button>
        </div>
      )}

      {canSend && (
        <section className="card">
          <h2 className="section-title">Send Announcement / Notification</h2>
          <form onSubmit={handleSend} className="form-grid">
            <div className="field">
              <label className="field-label" htmlFor="notif-recipient">
                Recipient
              </label>
              <select
                id="notif-recipient"
                className="select"
                value={recipientId}
                onChange={(e) => setRecipientId(e.target.value)}
                required
              >
                {users.map((u) => (
                  <option key={u.id} value={u.id}>
                    {u.name} ({u.role})
                  </option>
                ))}
              </select>
            </div>
            <div className="field" style={{ gridColumn: 'span 2' }}>
              <label className="field-label" htmlFor="notif-message">
                Message
              </label>
              <input
                id="notif-message"
                type="text"
                className="input"
                placeholder="Write a clear notification or reminder..."
                value={message}
                onChange={(e) => setMessage(e.target.value)}
                required
              />
            </div>
            <button type="submit" className="btn btn-primary" disabled={submitting}>
              <Send size={15} />
              <span>{submitting ? 'Sending...' : 'Send Notification'}</span>
            </button>
          </form>
        </section>
      )}

      <section className="card" style={{ padding: 0 }}>
        <div className="card-head" style={{ padding: '1.25rem 1.25rem 0' }}>
          <h2 className="section-title">
            {scope === 'all' ? 'All System Notifications' : 'My Notifications'} (
            {notifications.length})
          </h2>
          {unreadCount > 0 && (
            <span className="status-label is-warning tabular">{unreadCount} unread</span>
          )}
        </div>
        <div className="table-wrap" style={{ marginTop: '0.75rem' }}>
          <table className="data-table">
            <thead>
              <tr>
                <th>Category</th>
                <th>Message</th>
                {scope === 'all' && <th>Recipient</th>}
                <th>Date</th>
                <th>Status</th>
                <th style={{ textAlign: 'right' }}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {!loading && notifications.length === 0 && (
                <tr>
                  <td
                    colSpan={scope === 'all' ? 6 : 5}
                    style={{ color: 'var(--subtle)', textAlign: 'center', padding: '2rem' }}
                  >
                    You have no notifications right now.
                  </td>
                </tr>
              )}
              {notifications.map((n) => (
                <tr key={n.id} className={n.status === 'UNREAD' ? 'selected' : ''}>
                  <td style={{ whiteSpace: 'nowrap' }}>
                    <span
                      style={{
                        display: 'inline-flex',
                        alignItems: 'center',
                        gap: '0.4rem',
                        fontSize: '0.78rem',
                        fontWeight: 600,
                        color: 'var(--accent-ink)',
                      }}
                    >
                      <BellRing size={13} />
                      {(n.category || 'GENERAL').replace(/_/g, ' ')}
                    </span>
                  </td>
                  <td style={{ maxWidth: '420px', color: 'var(--ink-soft)' }}>{n.message}</td>
                  {scope === 'all' && (
                    <td style={{ whiteSpace: 'nowrap' }}>
                      <div style={{ fontWeight: 600 }}>{n.recipientName || 'User'}</div>
                      <div style={{ fontSize: '0.74rem', color: 'var(--subtle)' }}>
                        {n.recipientRole || ''}
                      </div>
                    </td>
                  )}
                  <td className="tabular" style={{ whiteSpace: 'nowrap', fontSize: '0.8rem' }}>
                    {n.date.replace('T', ' ')}
                  </td>
                  <td>
                    <StatusBadge status={n.status} />
                  </td>
                  <td style={{ textAlign: 'right', whiteSpace: 'nowrap' }}>
                    <div style={{ display: 'inline-flex', gap: '0.35rem' }}>
                      <button
                        type="button"
                        className="btn btn-sm"
                        onClick={() => void handleToggleStatus(n)}
                      >
                        {n.status === 'UNREAD' ? 'Mark Read' : 'Mark Unread'}
                      </button>
                      <button
                        type="button"
                        className="btn btn-sm btn-danger"
                        title="Delete notification"
                        onClick={() => void handleDelete(n.id)}
                      >
                        <Trash2 size={13} />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
}
