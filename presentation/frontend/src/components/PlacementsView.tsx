import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react';
import { Briefcase, Calendar, Trash2 } from 'lucide-react';
import { api } from '../api';
import type {
  AuthenticatedUser,
  Company,
  CompanySupervisor,
  Mentor,
  Placement,
  Student,
} from '../types';
import { StatusBadge } from './StatusBadge';

interface PlacementsViewProps {
  currentUser: AuthenticatedUser;
  onDataChanged: () => void;
}

function normalizeRole(role?: string) {
  const r = (role || '').toUpperCase();
  return r === 'ADMIN' ? 'DEPARTMENT' : r;
}

function computeEndDate(startDate: string, weeks = 16) {
  const d = new Date(`${startDate}T00:00:00Z`);
  if (Number.isNaN(d.getTime())) return '';
  d.setUTCDate(d.getUTCDate() + weeks * 7);
  return d.toISOString().slice(0, 10);
}

export function PlacementsView({ currentUser, onDataChanged }: PlacementsViewProps) {
  const role = normalizeRole(currentUser.role);
  const isDepartment = role === 'DEPARTMENT';

  const [placements, setPlacements] = useState<Placement[]>([]);
  const [students, setStudents] = useState<Student[]>([]);
  const [companies, setCompanies] = useState<Company[]>([]);
  const [mentors, setMentors] = useState<Mentor[]>([]);
  const [supervisors, setSupervisors] = useState<CompanySupervisor[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  // Assignment form state (human-readable dropdowns only)
  const [studentId, setStudentId] = useState('');
  const [companyId, setCompanyId] = useState('');
  const [mentorId, setMentorId] = useState('');
  const [supervisorId, setSupervisorId] = useState('');
  const [startDate, setStartDate] = useState(new Date().toISOString().slice(0, 10));
  const [submitting, setSubmitting] = useState(false);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const placementData = await api.listPlacements();
      setPlacements(placementData);
      if (isDepartment) {
        const [studData, compData, mentorData, supData] = await Promise.all([
          api.listStudents(),
          api.listCompanies(),
          api.listMentors(),
          api.listSupervisors(),
        ]);
        setStudents(studData);
        setCompanies(compData);
        setMentors(mentorData);
        setSupervisors(supData);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load placements.');
    } finally {
      setLoading(false);
    }
  }, [isDepartment]);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  const unplacedStudents = useMemo(
    () => students.filter((s) => !s.placementId),
    [students],
  );

  const availableSupervisors = useMemo(() => {
    if (!companyId) return supervisors;
    const matched = supervisors.filter((sup) => String(sup.companyId) === companyId);
    return matched.length > 0 ? matched : supervisors;
  }, [supervisors, companyId]);

  useEffect(() => {
    if (isDepartment && unplacedStudents.length > 0 && !studentId) {
      setStudentId(String(unplacedStudents[0].id));
    }
  }, [isDepartment, unplacedStudents, studentId]);

  useEffect(() => {
    if (isDepartment && companies.length > 0 && !companyId) {
      const open = companies.find((c) => (c.availableSlots ?? 0) > 0) || companies[0];
      setCompanyId(String(open.id));
    }
  }, [isDepartment, companies, companyId]);

  useEffect(() => {
    if (isDepartment && mentors.length > 0 && !mentorId) {
      setMentorId(String(mentors[0].id));
    }
  }, [isDepartment, mentors, mentorId]);

  useEffect(() => {
    if (!isDepartment) return;
    const companySup = supervisors.find((s) => String(s.companyId) === companyId);
    if (companySup) {
      setSupervisorId(String(companySup.id));
    } else if (supervisors.length > 0 && !supervisors.some((s) => String(s.id) === supervisorId)) {
      setSupervisorId(String(supervisors[0].id));
    }
  }, [isDepartment, companyId, supervisors, supervisorId]);

  async function handleAssign(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setNotice(null);
    if (!studentId || !companyId) {
      setError('Please select a student and a partner company.');
      return;
    }
    setSubmitting(true);
    try {
      const created = await api.createPlacement({
        studentId: Number(studentId),
        companyId: Number(companyId),
        mentorId: mentorId ? Number(mentorId) : null,
        supervisorId: supervisorId ? Number(supervisorId) : null,
        startDate,
      });
      setNotice(
        `Assigned ${created.studentName} to ${created.companyName} (${created.durationWeeks} weeks · ${created.creditHours} credits). Student, mentor, and supervisor notified.`,
      );
      setStudentId('');
      await loadData();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to assign placement.');
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDelete(id: number) {
    setError(null);
    setNotice(null);
    try {
      await api.deletePlacement(id);
      setNotice('Placement record removed.');
      await loadData();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to remove placement.');
    }
  }

  const projectedEnd = computeEndDate(startDate, 16);

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
      <div className="page-header" style={{ marginBottom: 0 }}>
        <div>
          <div className="page-eyebrow">16 Weeks · 30 Credit Hours</div>
          <h1 className="page-title">Placements</h1>
          <p className="page-desc">
            {isDepartment
              ? 'Assign unplaced students to partner companies with an academic mentor and company supervisor. Duration and credit hours apply automatically.'
              : 'View active industrial attachment assignments, timelines, mentor pairings, and attendance standing.'}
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

      {isDepartment && (
        <section className="card">
          <div className="card-head">
            <h2 className="section-title">Assign Student to Company</h2>
            <span className="status-label is-accent tabular">
              <Calendar size={14} />
              Ends {projectedEnd || '—'} (16 wks · 30 cr)
            </span>
          </div>
          <form onSubmit={handleAssign} className="form-grid">
            <div className="field">
              <label className="field-label" htmlFor="place-student">
                Unplaced Student
              </label>
              <select
                id="place-student"
                className="select"
                value={studentId}
                onChange={(e) => setStudentId(e.target.value)}
                required
              >
                <option value="">
                  {unplacedStudents.length === 0 ? 'All students are placed' : 'Select student...'}
                </option>
                {unplacedStudents.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.name} ({s.studentNumber}) · {s.departmentName}
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label className="field-label" htmlFor="place-company">
                Partner Company
              </label>
              <select
                id="place-company"
                className="select"
                value={companyId}
                onChange={(e) => setCompanyId(e.target.value)}
                required
              >
                <option value="">Select company...</option>
                {companies.map((c) => (
                  <option key={c.id} value={c.id} disabled={(c.availableSlots ?? 0) <= 0}>
                    {c.name} ({c.availableSlots ?? 0}/{c.totalSlots ?? 0} slots open)
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label className="field-label" htmlFor="place-mentor">
                Academic Mentor
              </label>
              <select
                id="place-mentor"
                className="select"
                value={mentorId}
                onChange={(e) => setMentorId(e.target.value)}
              >
                <option value="">Select mentor...</option>
                {mentors.map((m) => (
                  <option key={m.id} value={m.id}>
                    {m.name} ({m.departmentName})
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label className="field-label" htmlFor="place-supervisor">
                Company Supervisor
              </label>
              <select
                id="place-supervisor"
                className="select"
                value={supervisorId}
                onChange={(e) => setSupervisorId(e.target.value)}
              >
                <option value="">Auto-assign / select...</option>
                {availableSupervisors.map((sup) => (
                  <option key={sup.id} value={sup.id}>
                    {sup.name} ({sup.companyName})
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label className="field-label" htmlFor="place-start">
                Start Date
              </label>
              <input
                id="place-start"
                type="date"
                className="input"
                value={startDate}
                onChange={(e) => setStartDate(e.target.value)}
                required
              />
            </div>
            <button
              type="submit"
              className="btn btn-primary"
              disabled={submitting || unplacedStudents.length === 0}
            >
              <Briefcase size={15} />
              <span>{submitting ? 'Assigning...' : 'Assign Placement'}</span>
            </button>
          </form>
        </section>
      )}

      <section className="card" style={{ padding: 0 }}>
        <div className="card-head" style={{ padding: '1.25rem 1.25rem 0' }}>
          <h2 className="section-title">Active Placements ({placements.length})</h2>
        </div>
        <div className="table-wrap" style={{ marginTop: '0.75rem' }}>
          <table className="data-table">
            <thead>
              <tr>
                <th>Student</th>
                <th>Partner Company</th>
                <th>Academic Mentor</th>
                <th>Supervisor</th>
                <th>Duration</th>
                <th>Absences</th>
                <th>Status</th>
                {isDepartment && <th style={{ textAlign: 'right' }}>Action</th>}
              </tr>
            </thead>
            <tbody>
              {!loading && placements.length === 0 && (
                <tr>
                  <td
                    colSpan={isDepartment ? 8 : 7}
                    style={{ color: 'var(--subtle)', textAlign: 'center', padding: '2rem' }}
                  >
                    No placement records available for your account.
                  </td>
                </tr>
              )}
              {placements.map((p) => {
                const absences = p.absences ?? 0;
                return (
                  <tr key={p.id}>
                    <td>
                      <div style={{ fontWeight: 600, color: 'var(--ink)' }}>{p.studentName}</div>
                      <div style={{ fontSize: '0.76rem', color: 'var(--subtle)' }}>
                        {p.studentNumber || '—'}
                        {p.departmentName ? ` · ${p.departmentName}` : ''}
                      </div>
                    </td>
                    <td style={{ fontWeight: 600, color: 'var(--ink)' }}>{p.companyName}</td>
                    <td>{p.mentorName || 'Unassigned'}</td>
                    <td>{p.supervisorName || 'Unassigned'}</td>
                    <td className="tabular" style={{ whiteSpace: 'nowrap' }}>
                      <div>
                        {p.startDate} → {p.endDate}
                      </div>
                      <div style={{ fontSize: '0.74rem', color: 'var(--subtle)' }}>
                        {p.durationWeeks} wks · {p.creditHours} credits
                      </div>
                    </td>
                    <td className="tabular" style={{ whiteSpace: 'nowrap' }}>
                      <div style={{ fontWeight: 600 }}>{absences} / 5 abs</div>
                      {p.attendanceFlag && <StatusBadge status={p.attendanceFlag} />}
                    </td>
                    <td>
                      <StatusBadge status={p.status} />
                    </td>
                    {isDepartment && (
                      <td style={{ textAlign: 'right' }}>
                        <button
                          type="button"
                          className="btn btn-sm btn-danger"
                          onClick={() => void handleDelete(p.id)}
                        >
                          <Trash2 size={13} />
                          <span>Remove</span>
                        </button>
                      </td>
                    )}
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
}
