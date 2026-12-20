import { useEffect, useState, type FormEvent } from 'react';
import { Check, Trash2, RefreshCw, Plus } from 'lucide-react';
import { api } from '../api';
import type { Payment } from '../types';
import { StatusBadge } from './StatusBadge';

export function PaymentsView() {
  const [rows, setRows] = useState<Payment[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [studentId, setStudentId] = useState('');
  const [amount, setAmount] = useState('');
  const [date, setDate] = useState(new Date().toISOString().slice(0, 10));
  const [status, setStatus] = useState('PENDING');
  const [reference, setReference] = useState('');

  async function load() {
    setLoading(true);
    setError(null);
    try {
      const data = await api.listPayments();
      setRows(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load payments.');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function handleCreate(e: FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      await api.createPayment({
        studentId: Number(studentId),
        amount: Number(amount),
        date,
        status,
        reference: reference.trim(),
      });
      setStudentId('');
      setAmount('');
      setReference('');
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to record payment.');
    }
  }

  async function handleStatusChange(id: number, nextStatus: string) {
    setError(null);
    try {
      await api.updatePaymentStatus(id, nextStatus);
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to update payment.');
    }
  }

  async function handleDelete(id: number) {
    setError(null);
    try {
      await api.deletePayment(id);
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to delete payment.');
    }
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
      <div className="page-header" style={{ marginBottom: 0 }}>
        <div>
          <div className="page-eyebrow">Finance</div>
          <h1 className="page-title">Payments</h1>
          <p className="page-desc">
            Track student internship stipends, fees, and payment references.
          </p>
        </div>
        <button type="button" className="btn" onClick={load} disabled={loading}>
          <RefreshCw size={15} />
          <span>Refresh</span>
        </button>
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
                <th>Student ID</th>
                <th>Amount</th>
                <th>Date</th>
                <th>Reference</th>
                <th>Status</th>
                <th style={{ textAlign: 'right' }}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {rows.length === 0 ? (
                <tr>
                  <td colSpan={7} style={{ textAlign: 'center', padding: '2rem', color: 'var(--subtle)' }}>
                    {loading ? 'Loading payments...' : 'No payments recorded.'}
                  </td>
                </tr>
              ) : (
                rows.map((p) => (
                  <tr key={p.id}>
                    <td className="tabular">#{p.id}</td>
                    <td className="tabular">{p.studentId}</td>
                    <td className="tabular">{Number(p.amount).toFixed(2)}</td>
                    <td className="tabular">{p.date}</td>
                    <td className="tabular">{p.reference}</td>
                    <td>
                      <StatusBadge status={p.status} />
                    </td>
                    <td style={{ textAlign: 'right' }}>
                      <div style={{ display: 'inline-flex', gap: '0.4rem' }}>
                        <button
                          type="button"
                          className="btn btn-sm"
                          onClick={() => handleStatusChange(p.id, 'PAID')}
                        >
                          <Check size={14} />
                          <span>Mark Paid</span>
                        </button>
                        <button
                          type="button"
                          className="btn btn-sm btn-danger"
                          onClick={() => handleDelete(p.id)}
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
        <h2 className="section-title">Record Payment</h2>
        <form onSubmit={handleCreate} className="form-grid">
          <div className="field">
            <label className="field-label">Student ID</label>
            <input
              type="number"
              className="input"
              placeholder="e.g. 1"
              value={studentId}
              onChange={(e) => setStudentId(e.target.value)}
              required
            />
          </div>
          <div className="field">
            <label className="field-label">Amount</label>
            <input
              type="number"
              step="0.01"
              className="input"
              placeholder="e.g. 1500.00"
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
              required
            />
          </div>
          <div className="field">
            <label className="field-label">Payment Date</label>
            <input
              type="date"
              className="input"
              value={date}
              onChange={(e) => setDate(e.target.value)}
              required
            />
          </div>
          <div className="field">
            <label className="field-label">Reference</label>
            <input
              type="text"
              className="input"
              placeholder="PAY-2026-001"
              value={reference}
              onChange={(e) => setReference(e.target.value)}
              required
            />
          </div>
          <div className="field">
            <label className="field-label">Status</label>
            <select
              className="select"
              value={status}
              onChange={(e) => setStatus(e.target.value)}
            >
              <option value="PENDING">PENDING</option>
              <option value="PAID">PAID</option>
              <option value="FAILED">FAILED</option>
            </select>
          </div>
          <button type="submit" className="btn btn-primary">
            <Plus size={15} />
            <span>Record Payment</span>
          </button>
        </form>
      </div>
    </div>
  );
}

