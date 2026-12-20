import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Building2, Plus, Shield } from 'lucide-react';
import { api } from '../api';
import type {
  ActivityLog,
  AuthenticatedUser,
  Company,
  CompanySupervisor,
  Department,
  Mentor,
  Student,
} from '../types';
import { StatusBadge } from './StatusBadge';

interface DirectoryViewProps {
  currentUser: AuthenticatedUser;
}

type DirectoryTab =
  | 'students'
  | 'companies'
  | 'mentors'
  | 'supervisors'
  | 'departments'
  | 'audit';

function normalizeRole(role?: string) {
  const r = (role || '').toUpperCase();
  return r === 'ADMIN' ? 'DEPARTMENT' : r;
}

export function DirectoryView({ currentUser }: DirectoryViewProps) {
  const role = normalizeRole(currentUser.role);
  const isDepartment = role === 'DEPARTMENT';

  const [tab, setTab] = useState<DirectoryTab>('students');
  const [students, setStudents] = useState<Student[]>([]);
  const [companies, setCompanies] = useState<Company[]>([]);
  const [mentors, setMentors] = useState<Mentor[]>([]);
  const [supervisors, setSupervisors] = useState<CompanySupervisor[]>([]);
  const [departments, setDepartments] = useState<Department[]>([]);
  const [auditLogs, setAuditLogs] = useState<ActivityLog[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  // Add partner company form (DEPARTMENT only)
  const [compName, setCompName] = useState('');
  const [compIndustry, setCompIndustry] = useState('Software Development');
  const [compAddress, setCompAddress] = useState('');
  const [compContact, setCompContact] = useState('');
  const [compSlots, setCompSlots] = useState(3);
  const [compDesc, setCompDesc] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [stu, comp, men, sup, dept, logs] = await Promise.all([
        api.listStudents(),
        api.listCompanies(),
        api.listMentors(),
        api.listSupervisors(),
        api.listDepartments(),
        isDepartment ? api.listActivityLogs() : Promise.resolve([]),
      ]);
      setStudents(stu);
      setCompanies(comp);
      setMentors(men);
      setSupervisors(sup);
      setDepartments(dept);
      setAuditLogs(logs);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load directory data.');
    } finally {
      setLoading(false);
    }
  }, [isDepartment]);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  async function handleAddCompany(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setNotice(null);
    setSubmitting(true);
    try {
      const created = await api.createCompany({
        name: compName.trim(),
        industry: compIndustry.trim() || 'Technology',
        address: compAddress.trim(),
        contact: compContact.trim(),
        totalSlots: compSlots,
        description: compDesc.trim() || 'Industrial attachment opportunity.',
      });
      setNotice(`Registered partner company ${created.name} with ${created.totalSlots} open slots.`);
      setCompName('');
      setCompAddress('');
      setCompContact('');
      setCompSlots(3);
      setCompDesc('');
      await loadData();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to add partner company.');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
      <div className="page-header" style={{ marginBottom: 0 }}>
        <div>
          <div className="page-eyebrow">Stakeholders, Host Companies & Audit Trail</div>
          <h1 className="page-title">Directory</h1>
          <p className="page-desc">
            Browse students, approved partner companies, academic mentors, company supervisors,
            departments{isDepartment ? ', and system activity logs.' : '.'}
          </p>
        </div>
        <div className="tabs" style={{ flexWrap: 'wrap' }}>
          <button
            type="button"
            className={`tab-btn ${tab === 'students' ? 'active' : ''}`}
            onClick={() => setTab('students')}
          >
            Students ({students.length})
          </button>
          <button
            type="button"
            className={`tab-btn ${tab === 'companies' ? 'active' : ''}`}
            onClick={() => setTab('companies')}
          >
            Companies ({companies.length})
          </button>
          <button
            type="button"
            className={`tab-btn ${tab === 'mentors' ? 'active' : ''}`}
            onClick={() => setTab('mentors')}
          >
            Mentors ({mentors.length})
          </button>
          <button
            type="button"
            className={`tab-btn ${tab === 'supervisors' ? 'active' : ''}`}
            onClick={() => setTab('supervisors')}
          >
            Supervisors ({supervisors.length})
          </button>
          <button
            type="button"
            className={`tab-btn ${tab === 'departments' ? 'active' : ''}`}
            onClick={() => setTab('departments')}
          >
            Departments ({departments.length})
          </button>
          {isDepartment && (
            <button
              type="button"
              className={`tab-btn ${tab === 'audit' ? 'active' : ''}`}
              onClick={() => setTab('audit')}
            >
              Audit Log ({auditLogs.length})
            </button>
          )}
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

      {tab === 'students' && (
        <section className="card" style={{ padding: 0 }}>
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Student</th>
                  <th>Department</th>
                  <th>Host Company</th>
                  <th>Academic Mentor</th>
                  <th>Attendance</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {!loading && students.length === 0 && (
                  <tr>
                    <td colSpan={6} style={{ color: 'var(--subtle)', textAlign: 'center', padding: '2rem' }}>
                      No student records found.
                    </td>
                  </tr>
                )}
                {students.map((s) => (
                  <tr key={s.id}>
                    <td>
                      <div style={{ fontWeight: 600, color: 'var(--ink)' }}>{s.name}</div>
                      <div style={{ fontSize: '0.75rem', color: 'var(--subtle)' }}>
                        {s.studentNumber} · {s.email || '—'}
                      </div>
                    </td>
                    <td>{s.departmentName || '—'}</td>
                    <td style={{ fontWeight: 500 }}>{s.companyName || 'Unplaced'}</td>
                    <td>{s.mentorName || 'Unassigned'}</td>
                    <td className="tabular">
                      <div style={{ fontWeight: 600 }}>{s.absences ?? 0} / 5 abs</div>
                      {s.attendanceFlag && <StatusBadge status={s.attendanceFlag} />}
                    </td>
                    <td>
                      <StatusBadge status={s.academicStatus || 'ACTIVE'} />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      )}

      {tab === 'companies' && (
        <>
          {isDepartment && (
            <section className="card">
              <div className="card-head">
                <h2 className="section-title">Register Partner Company</h2>
                <span className="status-label is-accent">
                  <Building2 size={14} />
                  Available to students immediately
                </span>
              </div>
              <form onSubmit={handleAddCompany} className="form-grid">
                <div className="field">
                  <label className="field-label" htmlFor="comp-name">
                    Company Name
                  </label>
                  <input
                    id="comp-name"
                    type="text"
                    className="input"
                    placeholder="e.g. Abyssinia Cloud Works"
                    value={compName}
                    onChange={(e) => setCompName(e.target.value)}
                    required
                  />
                </div>
                <div className="field">
                  <label className="field-label" htmlFor="comp-industry">
                    Industry
                  </label>
                  <input
                    id="comp-industry"
                    type="text"
                    className="input"
                    value={compIndustry}
                    onChange={(e) => setCompIndustry(e.target.value)}
                  />
                </div>
                <div className="field">
                  <label className="field-label" htmlFor="comp-address">
                    Address
                  </label>
                  <input
                    id="comp-address"
                    type="text"
                    className="input"
                    placeholder="City / Sub-city"
                    value={compAddress}
                    onChange={(e) => setCompAddress(e.target.value)}
                    required
                  />
                </div>
                <div className="field">
                  <label className="field-label" htmlFor="comp-contact">
                    Contact Email
                  </label>
                  <input
                    id="comp-contact"
                    type="email"
                    className="input"
                    placeholder="hr@company.et"
                    value={compContact}
                    onChange={(e) => setCompContact(e.target.value)}
                    required
                  />
                </div>
                <div className="field">
                  <label className="field-label" htmlFor="comp-slots">
                    Total Intern Slots
                  </label>
                  <input
                    id="comp-slots"
                    type="number"
                    min={1}
                    max={50}
                    className="input tabular"
                    value={compSlots}
                    onChange={(e) => setCompSlots(Number(e.target.value))}
                    required
                  />
                </div>
                <div className="field" style={{ gridColumn: '1 / -1' }}>
                  <label className="field-label" htmlFor="comp-desc">
                    Placement Description
                  </label>
                  <input
                    id="comp-desc"
                    type="text"
                    className="input"
                    placeholder="Brief overview of engineering roles and technologies..."
                    value={compDesc}
                    onChange={(e) => setCompDesc(e.target.value)}
                  />
                </div>
                <div>
                  <button type="submit" className="btn btn-primary" disabled={submitting}>
                    <Plus size={15} />
                    <span>{submitting ? 'Registering...' : 'Add Partner Company'}</span>
                  </button>
                </div>
              </form>
            </section>
          )}

          <section className="card" style={{ padding: 0 }}>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Company</th>
                    <th>Industry</th>
                    <th>Address</th>
                    <th>Contact</th>
                    <th>Slots</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {companies.map((c) => (
                    <tr key={c.id}>
                      <td>
                        <div style={{ fontWeight: 600, color: 'var(--ink)' }}>{c.name}</div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--subtle)', maxWidth: '280px' }}>
                          {c.description || '—'}
                        </div>
                      </td>
                      <td>{c.industry || 'Technology'}</td>
                      <td>{c.address}</td>
                      <td>{c.contact}</td>
                      <td className="tabular" style={{ whiteSpace: 'nowrap' }}>
                        <strong>{c.availableSlots ?? 0}</strong> open / {c.totalSlots ?? 0} total
                      </td>
                      <td>
                        <StatusBadge status={c.status || 'APPROVED'} />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </section>
        </>
      )}

      {tab === 'mentors' && (
        <section className="card" style={{ padding: 0 }}>
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Email</th>
                  <th>Department</th>
                  <th>Assigned Students</th>
                </tr>
              </thead>
              <tbody>
                {mentors.map((m) => (
                  <tr key={m.id}>
                    <td style={{ fontWeight: 600, color: 'var(--ink)' }}>{m.name}</td>
                    <td>{m.email || '—'}</td>
                    <td>{m.departmentName || '—'}</td>
                    <td className="tabular" style={{ fontWeight: 600 }}>
                      {m.assignedStudents ?? 0}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      )}

      {tab === 'supervisors' && (
        <section className="card" style={{ padding: 0 }}>
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Email</th>
                  <th>Company</th>
                  <th>Assigned Interns</th>
                </tr>
              </thead>
              <tbody>
                {supervisors.map((sup) => (
                  <tr key={sup.id}>
                    <td style={{ fontWeight: 600, color: 'var(--ink)' }}>{sup.name}</td>
                    <td>{sup.email || '—'}</td>
                    <td>{sup.companyName || '—'}</td>
                    <td className="tabular" style={{ fontWeight: 600 }}>
                      {sup.assignedInterns ?? 0}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      )}

      {tab === 'departments' && (
        <section className="card" style={{ padding: 0 }}>
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Code</th>
                  <th>Department Name</th>
                </tr>
              </thead>
              <tbody>
                {departments.map((d) => (
                  <tr key={d.id}>
                    <td className="tabular" style={{ fontWeight: 700, color: 'var(--accent-ink)' }}>
                      {d.code || `D-${d.id}`}
                    </td>
                    <td style={{ fontWeight: 600, color: 'var(--ink)' }}>{d.name}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      )}

      {tab === 'audit' && isDepartment && (
        <section className="card" style={{ padding: 0 }}>
          <div className="card-head" style={{ padding: '1.25rem 1.25rem 0' }}>
            <h2 className="section-title" style={{ display: 'flex', alignItems: 'center', gap: '0.45rem' }}>
              <Shield size={16} />
              <span>System Activity & Audit Log</span>
            </h2>
          </div>
          <div className="table-wrap" style={{ marginTop: '0.75rem' }}>
            <table className="data-table">
              <thead>
                <tr>
                  <th>Timestamp</th>
                  <th>Actor</th>
                  <th>Action</th>
                  <th>Summary</th>
                </tr>
              </thead>
              <tbody>
                {auditLogs.map((log) => (
                  <tr key={log.id}>
                    <td className="tabular" style={{ whiteSpace: 'nowrap', fontSize: '0.8rem' }}>
                      {log.timestamp.replace('T', ' ')}
                    </td>
                    <td style={{ whiteSpace: 'nowrap' }}>
                      <div style={{ fontWeight: 600, color: 'var(--ink)' }}>{log.actorName}</div>
                      <div style={{ fontSize: '0.74rem', color: 'var(--subtle)' }}>
                        {log.actorRole}
                      </div>
                    </td>
                    <td style={{ fontSize: '0.78rem', fontWeight: 600, color: 'var(--accent-ink)' }}>
                      {log.action.replace(/_/g, ' ')}
                    </td>
                    <td style={{ color: 'var(--muted)' }}>{log.summary}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      )}
    </div>
  );
}
