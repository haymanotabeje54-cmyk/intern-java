import { useEffect, useState, type FormEvent } from 'react';
import { Check, X, ShieldAlert, Trash2, RefreshCw, Plus } from 'lucide-react';
import { api } from '../api';
import type { Attendance } from '../types';
import { StatusBadge } from './StatusBadge';

export function AttendanceView() {
  const [rows, setRows] = useState<Attendance[]>([]);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [studentId, setStudentId] = useState('');
  const [supervisorId, setSupervisorId] = useState('');
  const [date, setDate] = useState(new Date().toISOString().slice(0, 10));
  const [status, setStatus] = useState('PRESENT');

  async function load(filter = statusFilter) {
    setLoading(true);
    setError(null);
    try {
      const data = await api.listAttendance(filter);
      setRows(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load attendance.');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load(statusFilter);
  }, [statusFilter]);

  async function handleCreate(e: FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      await api.createAttendance({
        studentId: Number(studentId),
        supervisorId: Number(supervisorId),
        date,
        status,
      });
      setStudentId('');
      setSupervisorId('');
      await load(statusFilter);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to record attendance.');
    }
  }

  async function handleStatusChange(id: number, nextStatus: string) {
    setError(null);
    try {
      await api.updateAttendanceStatus(id, nextStatus);
      await load(statusFilter);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to update attendance.');
    }
  }

  async function handleDelete(id: number) {
    setError(null);
    try {
      await api.deleteAttendance(id);
      await load(statusFilter);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to delete attendance.');
    }
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
      <div className="page-header" style={{ marginBottom: 0 }}>
        <div>
          <div className="page-eyebrow">Daily Log</div>
          <h1 className="page-title">Attendance</h1>
          <p className="page-desc">
            Record daily internship attendance and update attendance statuses.
          </p>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.625rem' }}>
          <select
            className="select"
            style={{ width: 'auto', minWidth: '140px' }}
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
            aria-label="Filter attendance status"
          >
            <option value="ALL">All Statuses</option>
            <option value="PRESENT">Present</option>
            <option value="ABSENT">Absent</option>
            <option value="LATE">Late</option>
            <option value="EXCUSED">Excused</option>
          </select>
          <button type="button" className="btn" onClick={() => load(statusFilter)} disabled={loading}>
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
                <th>Student ID</th>
                <th>Supervisor ID</th>
                <th>Date</th>
                <th>Status</th>
                <th style={{ textAlign: 'right' }}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {rows.length === 0 ? (
                <tr>
                  <td colSpan={6} style={{ textAlign: 'center', padding: '2rem', color: 'var(--subtle)' }}>
                    {loading ? 'Loading attendance...' : 'No attendance records found.'}
                  </td>
                </tr>
              ) : (
                rows.map((att) => (
                  <tr key={att.id}>
                    <td className="tabular">#{att.id}</td>
                    <td className="tabular">{att.studentId}</td>
                    <td className="tabular">{att.supervisorId}</td>
                    <td className="tabular">{att.date}</td>
                    <td>
                      <StatusBadge status={att.status} />
                    </td>
                    <td style={{ textAlign: 'right' }}>
                      <div style={{ display: 'inline-flex', gap: '0.4rem' }}>
                        <button
                          type="button"
                          className="btn btn-sm"
                          onClick={() => handleStatusChange(att.id, 'PRESENT')}
                        >
                          <Check size={14} />
                          <span>Present</span>
                        </button>
                        <button
                          type="button"
                          className="btn btn-sm"
                          onClick={() => handleStatusChange(att.id, 'ABSENT')}
                        >
                          <X size={14} />
                          <span>Absent</span>
                        </button>
                        <button
                          type="button"
                          className="btn btn-sm"
                          onClick={() => handleStatusChange(att.id, 'EXCUSED')}
                        >
                          <ShieldAlert size={14} />
                          <span>Excused</span>
                        </button>
                        <button
                          type="button"
                          className="btn btn-sm btn-danger"
                          onClick={() => handleDelete(att.id)}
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
        <h2 className="section-title">Record Attendance</h2>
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
            <label className="field-label">Supervisor ID</label>
            <input
              type="number"
              className="input"
              placeholder="e.g. 1"
              value={supervisorId}
              onChange={(e) => setSupervisorId(e.target.value)}
              required
            />
          </div>
          <div className="field">
            <label className="field-label">Date</label>
            <input
              type="date"
              className="input"
              value={date}
              onChange={(e) => setDate(e.target.value)}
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
              <option value="PRESENT">PRESENT</option>
              <option value="ABSENT">ABSENT</option>
              <option value="LATE">LATE</option>
              <option value="EXCUSED">EXCUSED</option>
            </select>
          </div>
          <button type="submit" className="btn btn-primary">
            <Plus size={15} />
            <span>Record Attendance</span>
          </button>
        </form>
      </div>
    </div>
  );
}

