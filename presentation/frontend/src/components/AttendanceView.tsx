import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react';
import { AlertTriangle, CalendarCheck2, Trash2 } from 'lucide-react';
import { api } from '../api';
import type { Attendance, AuthenticatedUser, Student } from '../types';
import { StatusBadge } from './StatusBadge';

interface AttendanceViewProps {
  currentUser: AuthenticatedUser;
  onDataChanged: () => void;
}

const FILTERS = ['ALL', 'PRESENT', 'LATE', 'EXCUSED', 'ABSENT'];

function normalizeRole(role?: string) {
  const r = (role || '').toUpperCase();
  return r === 'ADMIN' ? 'DEPARTMENT' : r;
}

export function AttendanceView({ currentUser, onDataChanged }: AttendanceViewProps) {
  const role = normalizeRole(currentUser.role);
  const canRecord = role === 'SUPERVISOR' || role === 'DEPARTMENT';

  const [records, setRecords] = useState<Attendance[]>([]);
  const [students, setStudents] = useState<Student[]>([]);
  const [filter, setFilter] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  // Record attendance form (dropdown of assigned interns — no numeric IDs)
  const [studentId, setStudentId] = useState('');
  const [date, setDate] = useState(new Date().toISOString().slice(0, 10));
  const [status, setStatus] = useState('PRESENT');
  const [note, setNote] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [attData, stuData] = await Promise.all([
        api.listAttendance(filter),
        api.listStudents(),
      ]);
      setRecords(attData);
      setStudents(stuData);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load attendance.');
    } finally {
      setLoading(false);
    }
  }, [filter]);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  const placedStudents = useMemo(
    () => students.filter((s) => Boolean(s.placementId)),
    [students],
  );

  useEffect(() => {
    if (canRecord && placedStudents.length > 0 && !studentId) {
      setStudentId(String(placedStudents[0].id));
    }
  }, [canRecord, placedStudents, studentId]);

  const stats = useMemo(() => {
    const present = records.filter((r) => r.status === 'PRESENT').length;
    const late = records.filter((r) => r.status === 'LATE').length;
    const excused = records.filter((r) => r.status === 'EXCUSED').length;
    const absent = records.filter((r) => r.status === 'ABSENT').length;
    const atRisk = students.filter((s) => s.attendanceFlag === 'AT_RISK').length;
    const failed = students.filter((s) => s.attendanceFlag === 'FAILED_ABSENCE_RULE').length;
    return { present, late, excused, absent, atRisk, failed };
  }, [records, students]);

  async function handleRecord(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setNotice(null);
    if (!studentId) {
      setError('Please select an assigned intern.');
      return;
    }
    setSubmitting(true);
    try {
      const created = await api.createAttendance({
        studentId: Number(studentId),
        date,
        status,
        note: note.trim() || undefined,
      });
      const absCount = created.studentAbsences ?? 0;
      const alertSuffix =
        absCount >= 5
          ? ' Automatic Grade F rule triggered (5+ absences).'
          : absCount === 4
            ? ' Warning sent (4 absences — 1 away from automatic fail).'
            : '';
      setNotice(`Recorded ${created.status} for ${created.studentName} on ${created.date}.${alertSuffix}`);
      setNote('');
      await loadData();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to record attendance.');
    } finally {
      setSubmitting(false);
    }
  }

  async function handleStatusChange(id: number, nextStatus: string) {
    setError(null);
    setNotice(null);
    try {
      await api.updateAttendanceStatus(id, nextStatus);
      setNotice(`Attendance updated to ${nextStatus}.`);
      await loadData();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to update attendance.');
    }
  }

  async function handleDelete(id: number) {
    setError(null);
    setNotice(null);
    try {
      await api.deleteAttendance(id);
      setNotice('Attendance entry removed.');
      await loadData();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to remove attendance.');
    }
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
      <div className="page-header" style={{ marginBottom: 0 }}>
        <div>
          <div className="page-eyebrow">5-Absence Automatic Fail Policy</div>
          <h1 className="page-title">Attendance</h1>
          <p className="page-desc">
            {canRecord
              ? 'Log daily attendance for assigned interns. Four unexcused absences trigger a warning; five absences automatically trigger Grade F.'
              : 'Track daily industrial attachment attendance logs and standing against the 5-absence limit.'}
          </p>
        </div>
        <div className="tabs">
          {FILTERS.map((item) => (
            <button
              key={item}
              type="button"
              className={`tab-btn ${filter === item ? 'active' : ''}`}
              onClick={() => setFilter(item)}
            >
              {item === 'ALL' ? 'All' : item[0] + item.slice(1).toLowerCase()}
            </button>
          ))}
        </div>
      </div>

      {(stats.failed > 0 || stats.atRisk > 0) && (
        <div className="alert alert-error">
          <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.5rem' }}>
            <AlertTriangle size={16} />
            <span>
              <strong>5-Absence Policy Alert:</strong> {stats.failed} student(s) flagged with automatic
              Grade F (5+ absences) and {stats.atRisk} student(s) at risk (3–4 absences).
            </span>
          </span>
        </div>
      )}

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
        <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: '0.35rem' }}>
          <span className="field-label">Present</span>
          <span className="font-display tabular" style={{ fontSize: '1.85rem', fontWeight: 600, color: 'var(--success)' }}>
            {stats.present}
          </span>
        </div>
        <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: '0.35rem' }}>
          <span className="field-label">Late</span>
          <span className="font-display tabular" style={{ fontSize: '1.85rem', fontWeight: 600, color: 'var(--warning)' }}>
            {stats.late}
          </span>
        </div>
        <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: '0.35rem' }}>
          <span className="field-label">Excused</span>
          <span className="font-display tabular" style={{ fontSize: '1.85rem', fontWeight: 600, color: 'var(--accent-ink)' }}>
            {stats.excused}
          </span>
        </div>
        <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: '0.35rem' }}>
          <span className="field-label">Unexcused Absent</span>
          <span className="font-display tabular" style={{ fontSize: '1.85rem', fontWeight: 600, color: 'var(--danger)' }}>
            {stats.absent}
          </span>
        </div>
      </div>

      {canRecord && (
        <section className="card">
          <h2 className="section-title">Record Daily Attendance</h2>
          <form onSubmit={handleRecord} className="form-grid">
            <div className="field">
              <label className="field-label" htmlFor="att-student">
                Assigned Intern
              </label>
              <select
                id="att-student"
                className="select"
                value={studentId}
                onChange={(e) => setStudentId(e.target.value)}
                required
              >
                <option value="">Select intern...</option>
                {placedStudents.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.name} ({s.absences ?? 0}/5 abs) — {s.companyName}
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label className="field-label" htmlFor="att-date">
                Date
              </label>
              <input
                id="att-date"
                type="date"
                className="input"
                value={date}
                onChange={(e) => setDate(e.target.value)}
                required
              />
            </div>
            <div className="field">
              <label className="field-label" htmlFor="att-status">
                Status
              </label>
              <select
                id="att-status"
                className="select"
                value={status}
                onChange={(e) => setStatus(e.target.value)}
              >
                <option value="PRESENT">Present</option>
                <option value="LATE">Late</option>
                <option value="EXCUSED">Excused</option>
                <option value="ABSENT">Absent (counts toward 5-limit)</option>
              </select>
            </div>
            <div className="field">
              <label className="field-label" htmlFor="att-note">
                Note (optional)
              </label>
              <input
                id="att-note"
                type="text"
                className="input"
                placeholder="e.g. Sprint meeting attended"
                value={note}
                onChange={(e) => setNote(e.target.value)}
              />
            </div>
            <button type="submit" className="btn btn-primary" disabled={submitting || placedStudents.length === 0}>
              <CalendarCheck2 size={15} />
              <span>{submitting ? 'Saving...' : 'Save Attendance'}</span>
            </button>
          </form>
        </section>
      )}

      <section className="card" style={{ padding: 0 }}>
        <div className="card-head" style={{ padding: '1.25rem 1.25rem 0' }}>
          <h2 className="section-title">Attendance Register ({records.length})</h2>
        </div>
        <div className="table-wrap" style={{ marginTop: '0.75rem' }}>
          <table className="data-table">
            <thead>
              <tr>
                <th>Student</th>
                <th>Company</th>
                <th>Date</th>
                <th>Status</th>
                <th>Note</th>
                <th>Running Absences</th>
                {canRecord && <th style={{ textAlign: 'right' }}>Actions</th>}
              </tr>
            </thead>
            <tbody>
              {!loading && records.length === 0 && (
                <tr>
                  <td
                    colSpan={canRecord ? 7 : 6}
                    style={{ color: 'var(--subtle)', textAlign: 'center', padding: '2rem' }}
                  >
                    No attendance records found.
                  </td>
                </tr>
              )}
              {records.map((rec) => (
                <tr key={rec.id}>
                  <td>
                    <div style={{ fontWeight: 600, color: 'var(--ink)' }}>{rec.studentName}</div>
                    <div style={{ fontSize: '0.75rem', color: 'var(--subtle)' }}>
                      {rec.studentNumber || '—'}
                    </div>
                  </td>
                  <td>{rec.companyName || 'Assigned Company'}</td>
                  <td className="tabular" style={{ whiteSpace: 'nowrap' }}>
                    {rec.date}
                  </td>
                  <td>
                    {canRecord ? (
                      <select
                        className="select"
                        style={{ height: '2rem', fontSize: '0.78rem', width: 'auto', minWidth: '112px' }}
                        value={rec.status}
                        onChange={(e) => void handleStatusChange(rec.id, e.target.value)}
                      >
                        <option value="PRESENT">Present</option>
                        <option value="LATE">Late</option>
                        <option value="EXCUSED">Excused</option>
                        <option value="ABSENT">Absent</option>
                      </select>
                    ) : (
                      <StatusBadge status={rec.status} />
                    )}
                  </td>
                  <td style={{ color: 'var(--muted)', fontSize: '0.82rem' }}>{rec.note || '—'}</td>
                  <td className="tabular" style={{ whiteSpace: 'nowrap' }}>
                    <div style={{ fontWeight: 600 }}>{rec.studentAbsences ?? 0} / 5 abs</div>
                    {rec.studentAttendanceFlag && <StatusBadge status={rec.studentAttendanceFlag} />}
                  </td>
                  {canRecord && (
                    <td style={{ textAlign: 'right' }}>
                      <button
                        type="button"
                        className="btn btn-sm btn-danger"
                        onClick={() => void handleDelete(rec.id)}
                      >
                        <Trash2 size={13} />
                        <span>Delete</span>
                      </button>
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
