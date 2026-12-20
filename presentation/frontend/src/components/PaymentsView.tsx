import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react';
import { Check, CreditCard, ShieldCheck, Trash2, X } from 'lucide-react';
import { api } from '../api';
import type { AuthenticatedUser, Payment, Student } from '../types';
import { StatusBadge } from './StatusBadge';

interface PaymentsViewProps {
  currentUser: AuthenticatedUser;
  onDataChanged: () => void;
}

function normalizeRole(role?: string) {
  const r = (role || '').toUpperCase();
  return r === 'ADMIN' ? 'DEPARTMENT' : r;
}

function formatEtb(amount: number) {
  return `${Number(amount || 0).toLocaleString('en-US', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })} ETB`;
}

export function PaymentsView({ currentUser, onDataChanged }: PaymentsViewProps) {
  const role = normalizeRole(currentUser.role);
  const isFinance = role === 'FINANCE';

  const [payments, setPayments] = useState<Payment[]>([]);
  const [students, setStudents] = useState<Student[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  // Finance initiation form (dropdowns only — no raw Student ID)
  const [studentId, setStudentId] = useState('');
  const [amount, setAmount] = useState('3500');
  const [period, setPeriod] = useState('Month 2 Stipend');
  const [method, setMethod] = useState('Bank Transfer');
  const [reference, setReference] = useState(`PAY-2026-00${Math.floor(4 + Math.random() * 6)}`);
  const [notes, setNotes] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [payData, stuData] = await Promise.all([
        api.listPayments(),
        isFinance ? api.listStudents() : Promise.resolve([]),
      ]);
      setPayments(payData);
      setStudents(stuData);
      if (isFinance && !studentId && stuData.length > 0) {
        setStudentId(String(stuData[0].id));
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load payments.');
    } finally {
      setLoading(false);
    }
  }, [isFinance, studentId]);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  const metrics = useMemo(() => {
    const paidSum = payments
      .filter((p) => p.status === 'PAID')
      .reduce((sum, p) => sum + Number(p.amount || 0), 0);
    const pendingCount = payments.filter((p) => p.status === 'PENDING').length;
    const verifiedCount = payments.filter((p) => p.status === 'VERIFIED').length;
    const paidCount = payments.filter((p) => p.status === 'PAID').length;
    return { paidSum, pendingCount, verifiedCount, paidCount };
  }, [payments]);

  async function handleCreatePayment(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setNotice(null);
    if (!studentId) {
      setError('Please select a student recipient.');
      return;
    }
    const parsedAmount = Number(amount);
    if (!Number.isFinite(parsedAmount) || parsedAmount <= 0) {
      setError('Amount must be greater than zero.');
      return;
    }
    setSubmitting(true);
    try {
      const created = await api.createPayment({
        studentId: Number(studentId),
        amount: parsedAmount,
        period: period.trim() || 'Monthly Stipend',
        method,
        reference: reference.trim(),
        notes: notes.trim() || undefined,
      });
      setNotice(
        `Initiated ${created.reference} (${formatEtb(created.amount)}) for ${created.studentName}. Student notified.`,
      );
      setReference(`PAY-2026-${String(payments.length + 10).padStart(3, '0')}`);
      setNotes('');
      await loadData();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to create payment.');
    } finally {
      setSubmitting(false);
    }
  }

  async function handleStatusUpdate(id: number, status: 'VERIFIED' | 'PAID' | 'FAILED') {
    setError(null);
    setNotice(null);
    try {
      const updated = await api.updatePaymentStatus(id, status);
      setNotice(
        `Payment ${updated.reference} marked ${status}. ${updated.studentName} has been notified.`,
      );
      await loadData();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to update payment status.');
    }
  }

  async function handleDelete(id: number) {
    setError(null);
    setNotice(null);
    try {
      await api.deletePayment(id);
      setNotice('Payment record deleted.');
      await loadData();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to delete payment.');
    }
  }

  if (role !== 'FINANCE' && role !== 'DEPARTMENT' && role !== 'STUDENT') {
    return (
      <div className="card">
        <h2 className="section-title">Payments & Stipends</h2>
        <p className="page-desc">
          Stipend payment records are accessible only to Finance staff, the Department Coordinator,
          and individual students.
        </p>
      </div>
    );
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
      <div className="page-header" style={{ marginBottom: 0 }}>
        <div>
          <div className="page-eyebrow">Unique Reference Verification</div>
          <h1 className="page-title">Payments & Stipends</h1>
          <p className="page-desc">
            {isFinance
              ? 'Initiate student stipend disbursements with unique transaction references, verify entries, and confirm payout.'
              : 'Review internship stipend payment statuses, transaction references, and disbursement dates.'}
          </p>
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

      <div className="kpi-grid">
        <div className="kpi-card is-hero" style={{ cursor: 'default' }}>
          <div className="kpi-label">Total Disbursed</div>
          <div className="kpi-value" style={{ fontSize: 'clamp(1.35rem, 2.2vw, 1.95rem)' }}>
            {formatEtb(metrics.paidSum)}
          </div>
          <div className="kpi-foot">{metrics.paidCount} paid disbursement(s)</div>
        </div>
        <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: '0.35rem' }}>
          <span className="field-label">Pending Verification</span>
          <span className="font-display tabular" style={{ fontSize: '1.95rem', fontWeight: 600, color: 'var(--warning)' }}>
            {metrics.pendingCount}
          </span>
        </div>
        <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: '0.35rem' }}>
          <span className="field-label">Verified Ready</span>
          <span className="font-display tabular" style={{ fontSize: '1.95rem', fontWeight: 600, color: 'var(--accent-ink)' }}>
            {metrics.verifiedCount}
          </span>
        </div>
        <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: '0.35rem' }}>
          <span className="field-label">Confirmed Paid</span>
          <span className="font-display tabular" style={{ fontSize: '1.95rem', fontWeight: 600, color: 'var(--success)' }}>
            {metrics.paidCount}
          </span>
        </div>
      </div>

      {isFinance && (
        <section className="card">
          <h2 className="section-title">Initiate Student Stipend Payment</h2>
          <form onSubmit={handleCreatePayment} className="form-grid">
            <div className="field">
              <label className="field-label" htmlFor="pay-student">
                Student Recipient
              </label>
              <select
                id="pay-student"
                className="select"
                value={studentId}
                onChange={(e) => setStudentId(e.target.value)}
                required
              >
                <option value="">Select student...</option>
                {students.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.name} ({s.studentNumber})
                    {s.companyName ? ` · ${s.companyName}` : ''}
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label className="field-label" htmlFor="pay-amount">
                Amount (ETB)
              </label>
              <input
                id="pay-amount"
                type="number"
                min={1}
                step="0.01"
                className="input tabular"
                value={amount}
                onChange={(e) => setAmount(e.target.value)}
                required
              />
            </div>
            <div className="field">
              <label className="field-label" htmlFor="pay-period">
                Payment Period
              </label>
              <input
                id="pay-period"
                type="text"
                className="input"
                placeholder="e.g. Month 2 Stipend"
                value={period}
                onChange={(e) => setPeriod(e.target.value)}
                required
              />
            </div>
            <div className="field">
              <label className="field-label" htmlFor="pay-method">
                Payment Method
              </label>
              <select
                id="pay-method"
                className="select"
                value={method}
                onChange={(e) => setMethod(e.target.value)}
              >
                <option value="Bank Transfer">Bank Transfer</option>
                <option value="Telebirr">Telebirr</option>
                <option value="Check">Check</option>
              </select>
            </div>
            <div className="field">
              <label className="field-label" htmlFor="pay-reference">
                Unique Reference
              </label>
              <input
                id="pay-reference"
                type="text"
                className="input tabular"
                placeholder="PAY-2026-004"
                value={reference}
                onChange={(e) => setReference(e.target.value)}
                required
              />
            </div>
            <div className="field">
              <label className="field-label" htmlFor="pay-notes">
                Notes (optional)
              </label>
              <input
                id="pay-notes"
                type="text"
                className="input"
                placeholder="Account or verification note"
                value={notes}
                onChange={(e) => setNotes(e.target.value)}
              />
            </div>
            <button type="submit" className="btn btn-primary" disabled={submitting}>
              <CreditCard size={15} />
              <span>{submitting ? 'Initiating...' : 'Record Payment'}</span>
            </button>
          </form>
        </section>
      )}

      <section className="card" style={{ padding: 0 }}>
        <div className="card-head" style={{ padding: '1.25rem 1.25rem 0' }}>
          <h2 className="section-title">Transaction Ledger ({payments.length})</h2>
        </div>
        <div className="table-wrap" style={{ marginTop: '0.75rem' }}>
          <table className="data-table">
            <thead>
              <tr>
                <th>Reference</th>
                <th>Student</th>
                <th>Period / Method</th>
                <th>Amount</th>
                <th>Date</th>
                <th>Status</th>
                <th>Verified By</th>
                {isFinance && <th style={{ textAlign: 'right' }}>Actions</th>}
              </tr>
            </thead>
            <tbody>
              {!loading && payments.length === 0 && (
                <tr>
                  <td
                    colSpan={isFinance ? 8 : 7}
                    style={{ color: 'var(--subtle)', textAlign: 'center', padding: '2rem' }}
                  >
                    No stipend payment records found.
                  </td>
                </tr>
              )}
              {payments.map((p) => (
                <tr key={p.id}>
                  <td className="tabular" style={{ fontWeight: 700, color: 'var(--ink)' }}>
                    {p.reference}
                  </td>
                  <td>
                    <div style={{ fontWeight: 600, color: 'var(--ink)' }}>{p.studentName}</div>
                    <div style={{ fontSize: '0.75rem', color: 'var(--subtle)' }}>
                      {p.companyName || p.studentNumber || '—'}
                    </div>
                  </td>
                  <td>
                    <div>{p.period || 'Monthly Stipend'}</div>
                    <div style={{ fontSize: '0.75rem', color: 'var(--subtle)' }}>
                      {p.method || 'Bank Transfer'}
                    </div>
                  </td>
                  <td className="tabular" style={{ fontWeight: 600, whiteSpace: 'nowrap' }}>
                    {formatEtb(p.amount)}
                  </td>
                  <td className="tabular" style={{ whiteSpace: 'nowrap' }}>
                    {p.date}
                  </td>
                  <td>
                    <StatusBadge status={p.status} />
                  </td>
                  <td style={{ color: 'var(--subtle)', fontSize: '0.82rem' }}>
                    {p.verifiedByName || '—'}
                  </td>
                  {isFinance && (
                    <td style={{ textAlign: 'right', whiteSpace: 'nowrap' }}>
                      <div style={{ display: 'inline-flex', gap: '0.35rem' }}>
                        {p.status === 'PENDING' && (
                          <button
                            type="button"
                            className="btn btn-sm"
                            onClick={() => void handleStatusUpdate(p.id, 'VERIFIED')}
                          >
                            <ShieldCheck size={13} />
                            <span>Verify</span>
                          </button>
                        )}
                        {(p.status === 'PENDING' || p.status === 'VERIFIED') && (
                          <button
                            type="button"
                            className="btn btn-sm btn-primary"
                            onClick={() => void handleStatusUpdate(p.id, 'PAID')}
                          >
                            <Check size={13} />
                            <span>Mark Paid</span>
                          </button>
                        )}
                        {p.status !== 'FAILED' && p.status !== 'PAID' && (
                          <button
                            type="button"
                            className="btn btn-sm btn-danger"
                            onClick={() => void handleStatusUpdate(p.id, 'FAILED')}
                          >
                            <X size={13} />
                            <span>Fail</span>
                          </button>
                        )}
                        <button
                          type="button"
                          className="btn btn-sm"
                          title="Delete transaction"
                          onClick={() => void handleDelete(p.id)}
                        >
                          <Trash2 size={13} />
                        </button>
                      </div>
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
}
