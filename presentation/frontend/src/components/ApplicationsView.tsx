import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react';
import {
  Building2,
  Check,
  MapPin,
  Mail,
  Plus,
  Search,
  Send,
  Trash2,
  X,
} from 'lucide-react';
import { api } from '../api';
import type { Application, AuthenticatedUser, Company, Student } from '../types';
import { StatusBadge } from './StatusBadge';

interface ApplicationsViewProps {
  currentUser: AuthenticatedUser;
  onDataChanged: () => void;
}

const STATUS_FILTERS = ['ALL', 'PENDING', 'APPROVED', 'REJECTED'];

function normalizeRole(role?: string) {
  const r = (role || '').toUpperCase();
  return r === 'ADMIN' ? 'DEPARTMENT' : r;
}

export function ApplicationsView({ currentUser, onDataChanged }: ApplicationsViewProps) {
  const role = normalizeRole(currentUser.role);
  const isStudent = role === 'STUDENT';
  const isDepartment = role === 'DEPARTMENT';

  const [applications, setApplications] = useState<Application[]>([]);
  const [companies, setCompanies] = useState<Company[]>([]);
  const [students, setStudents] = useState<Student[]>([]);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [opportunityQuery, setOpportunityQuery] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  // Student Apply modal state
  const [applyingCompany, setApplyingCompany] = useState<Company | null>(null);
  const [motivation, setMotivation] = useState('');
  const [submitting, setSubmitting] = useState(false);

  // Department direct record form state (dropdowns only — zero raw ID inputs)
  const [selectedStudentId, setSelectedStudentId] = useState('');
  const [selectedCompanyId, setSelectedCompanyId] = useState('');
  const [deptMotivation, setDeptMotivation] = useState('');

  const loadData = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [appsData, compsData, studsData] = await Promise.all([
        api.listApplications(statusFilter),
        api.listCompanies(),
        isDepartment ? api.listStudents() : Promise.resolve([]),
      ]);
      setApplications(appsData);
      setCompanies(compsData);
      setStudents(studsData);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load applications.');
    } finally {
      setLoading(false);
    }
  }, [statusFilter, isDepartment]);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  // Keep department default dropdown values valid
  useEffect(() => {
    if (isDepartment && !selectedStudentId && students.length > 0) {
      const unplaced = students.find((s) => !s.placementId) || students[0];
      setSelectedStudentId(String(unplaced.id));
    }
  }, [isDepartment, students, selectedStudentId]);

  useEffect(() => {
    if (isDepartment && !selectedCompanyId && companies.length > 0) {
      const open = companies.find((c) => (c.availableSlots ?? 0) > 0) || companies[0];
      setSelectedCompanyId(String(open.id));
    }
  }, [isDepartment, companies, selectedCompanyId]);

  const activeCompanyIdsForStudent = useMemo(() => {
    const ids = new Set<number>();
    if (!isStudent) return ids;
    for (const app of applications) {
      if (['PENDING', 'APPROVED'].includes(app.status.toUpperCase())) {
        ids.add(app.companyId);
      }
    }
    return ids;
  }, [applications, isStudent]);

  const filteredCompanies = useMemo(() => {
    const q = opportunityQuery.trim().toLowerCase();
    if (!q) return companies;
    return companies.filter(
      (c) =>
        c.name.toLowerCase().includes(q) ||
        (c.industry || '').toLowerCase().includes(q) ||
        (c.address || '').toLowerCase().includes(q),
    );
  }, [companies, opportunityQuery]);

  async function handleStudentApply(e: FormEvent) {
    e.preventDefault();
    if (!applyingCompany) return;
    setError(null);
    setNotice(null);
    setSubmitting(true);
    try {
      await api.createApplication({
        companyId: applyingCompany.id,
        motivation:
          motivation.trim() ||
          `Applying for the ${applyingCompany.industry || 'industrial attachment'} opportunity at ${applyingCompany.name}.`,
      });
      setNotice(`Application submitted to ${applyingCompany.name}. Status is set to Pending review.`);
      setApplyingCompany(null);
      setMotivation('');
      await loadData();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to submit application.');
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDepartmentCreate(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setNotice(null);
    if (!selectedStudentId || !selectedCompanyId) {
      setError('Please select both a student and a partner company.');
      return;
    }
    setSubmitting(true);
    try {
      const created = await api.createApplication({
        studentId: Number(selectedStudentId),
        companyId: Number(selectedCompanyId),
        motivation: deptMotivation.trim() || 'Submitted via Department Coordinator portal.',
      });
      setNotice(`Application recorded for ${created.studentName} at ${created.companyName}.`);
      setDeptMotivation('');
      await loadData();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to create application.');
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDecision(id: number, status: 'APPROVED' | 'REJECTED') {
    setError(null);
    setNotice(null);
    try {
      const updated = await api.updateApplicationStatus(id, status);
      setNotice(
        `Application for ${updated.studentName} (${updated.companyName}) marked ${status.toLowerCase()}. Student notified.`,
      );
      await loadData();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to update application status.');
    }
  }

  async function handleDelete(id: number) {
    setError(null);
    setNotice(null);
    try {
      await api.deleteApplication(id);
      setNotice(isStudent ? 'Application withdrawn.' : 'Application removed.');
      await loadData();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to remove application.');
    }
  }

  if (!isStudent && !isDepartment) {
    return (
      <div className="card">
        <h2 className="section-title">Applications</h2>
        <p className="page-desc">
          Student internship applications are managed by students and the department coordinator.
        </p>
      </div>
    );
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
      <div className="page-header" style={{ marginBottom: 0 }}>
        <div>
          <div className="page-eyebrow">
            {isStudent ? 'Industrial Attachment Opportunities' : 'Department Review Queue'}
          </div>
          <h1 className="page-title">
            {isStudent ? 'Browse & Apply for Placements' : 'Applications'}
          </h1>
          <p className="page-desc">
            {isStudent
              ? 'Select an approved partner company below to apply. Your student account and submission date are linked automatically.'
              : 'Review incoming student attachment applications, approve or reject candidates, and record nominations.'}
          </p>
        </div>
        <div className="tabs">
          {STATUS_FILTERS.map((s) => (
            <button
              key={s}
              type="button"
              className={`tab-btn ${statusFilter === s ? 'active' : ''}`}
              onClick={() => setStatusFilter(s)}
            >
              {s === 'ALL' ? 'All' : s[0] + s.slice(1).toLowerCase()}
            </button>
          ))}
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

      {isStudent && (
        <section className="card">
          <div className="card-head" style={{ flexWrap: 'wrap' }}>
            <div>
              <h2 className="section-title">Available Partner Companies</h2>
              <p className="page-desc" style={{ marginTop: '0.15rem' }}>
                Showing approved host organizations for the 16-week · 30-credit attachment program.
              </p>
            </div>
            <div className="search-wrap" style={{ maxWidth: '18rem' }}>
              <Search size={15} className="search-icon" />
              <input
                type="search"
                className="search-input"
                style={{ paddingRight: '0.9rem' }}
                placeholder="Filter by name or industry..."
                value={opportunityQuery}
                onChange={(e) => setOpportunityQuery(e.target.value)}
              />
            </div>
          </div>

          <div
            style={{
              display: 'grid',
              gridTemplateColumns: 'repeat(auto-fill, minmax(260px, 1fr))',
              gap: '0.9rem',
            }}
          >
            {filteredCompanies.map((company) => {
              const available = company.availableSlots ?? 0;
              const total = company.totalSlots ?? 0;
              const alreadyApplied = activeCompanyIdsForStudent.has(company.id);
              const isFull = available <= 0;

              return (
                <div
                  key={company.id}
                  className="card card-interactive"
                  style={{
                    padding: '1.1rem',
                    display: 'flex',
                    flexDirection: 'column',
                    justifyContent: 'space-between',
                    gap: '0.85rem',
                    background: 'var(--surface-subtle)',
                  }}
                >
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
                    <div
                      style={{
                        display: 'flex',
                        alignItems: 'flex-start',
                        justifyContent: 'space-between',
                        gap: '0.5rem',
                      }}
                    >
                      <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', minWidth: 0 }}>
                        <div className="milestone-icon">
                          <Building2 size={16} />
                        </div>
                        <div style={{ minWidth: 0 }}>
                          <div className="milestone-title">{company.name}</div>
                          <div className="milestone-sub">{company.industry || 'Technology'}</div>
                        </div>
                      </div>
                      <span
                        className={`status-label tabular ${
                          isFull ? 'is-danger' : 'is-success'
                        }`}
                      >
                        {available}/{total} open
                      </span>
                    </div>

                    <p style={{ fontSize: '0.8125rem', color: 'var(--muted)', lineHeight: 1.45 }}>
                      {company.description || 'Industrial attachment placement opportunity.'}
                    </p>

                    <div
                      style={{
                        display: 'flex',
                        flexDirection: 'column',
                        gap: '0.25rem',
                        fontSize: '0.78rem',
                        color: 'var(--subtle)',
                      }}
                    >
                      <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem' }}>
                        <MapPin size={13} />
                        {company.address}
                      </span>
                      <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem' }}>
                        <Mail size={13} />
                        {company.contact}
                      </span>
                    </div>
                  </div>

                  <button
                    type="button"
                    className={`btn btn-sm ${alreadyApplied ? '' : 'btn-primary'}`}
                    style={{ width: '100%' }}
                    disabled={alreadyApplied || isFull}
                    onClick={() => {
                      setApplyingCompany(company);
                      setMotivation('');
                    }}
                  >
                    {alreadyApplied ? (
                      <>
                        <Check size={14} />
                        <span>Already Applied</span>
                      </>
                    ) : isFull ? (
                      <span>No Open Slots</span>
                    ) : (
                      <>
                        <Send size={14} />
                        <span>Apply to {company.name.split(' ')[0]}</span>
                      </>
                    )}
                  </button>
                </div>
              );
            })}
          </div>
          {filteredCompanies.length === 0 && (
            <p className="page-desc" style={{ marginTop: '0.75rem' }}>
              No partner companies match your search filter.
            </p>
          )}
        </section>
      )}

      {isDepartment && (
        <section className="card">
          <h2 className="section-title">Record Application for Student</h2>
          <form onSubmit={handleDepartmentCreate} className="form-grid">
            <div className="field">
              <label className="field-label" htmlFor="dept-app-student">
                Student
              </label>
              <select
                id="dept-app-student"
                className="select"
                value={selectedStudentId}
                onChange={(e) => setSelectedStudentId(e.target.value)}
                required
              >
                <option value="">Select student...</option>
                {students.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.name} ({s.studentNumber}){s.companyName ? ` · Placed` : ' · Unplaced'}
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label className="field-label" htmlFor="dept-app-company">
                Partner Company
              </label>
              <select
                id="dept-app-company"
                className="select"
                value={selectedCompanyId}
                onChange={(e) => setSelectedCompanyId(e.target.value)}
                required
              >
                <option value="">Select company...</option>
                {companies.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.name} ({c.availableSlots ?? 0}/{c.totalSlots ?? 0} open)
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label className="field-label" htmlFor="dept-app-motivation">
                Motivation / Coordinator Note
              </label>
              <input
                id="dept-app-motivation"
                type="text"
                className="input"
                placeholder="Interest area or placement note"
                value={deptMotivation}
                onChange={(e) => setDeptMotivation(e.target.value)}
              />
            </div>
            <button type="submit" className="btn btn-primary" disabled={submitting}>
              <Plus size={15} />
              <span>Submit Application</span>
            </button>
          </form>
        </section>
      )}

      <section className="card" style={{ padding: 0 }}>
        <div className="card-head" style={{ padding: '1.25rem 1.25rem 0' }}>
          <h2 className="section-title">
            {isStudent ? 'My Submitted Applications' : 'All Applications'} ({applications.length})
          </h2>
        </div>
        <div className="table-wrap" style={{ marginTop: '0.75rem' }}>
          <table className="data-table">
            <thead>
              <tr>
                <th>Student</th>
                <th>Partner Company</th>
                <th>Motivation</th>
                <th>Submitted</th>
                <th>Status</th>
                <th style={{ textAlign: 'right' }}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {!loading && applications.length === 0 && (
                <tr>
                  <td colSpan={6} style={{ color: 'var(--subtle)', textAlign: 'center', padding: '2rem' }}>
                    No applications found for the selected filter.
                  </td>
                </tr>
              )}
              {applications.map((app) => (
                <tr key={app.id}>
                  <td>
                    <div style={{ fontWeight: 600, color: 'var(--ink)' }}>{app.studentName}</div>
                    <div style={{ fontSize: '0.76rem', color: 'var(--subtle)' }}>
                      {app.studentNumber || '—'}
                      {app.departmentName ? ` · ${app.departmentName}` : ''}
                    </div>
                  </td>
                  <td>
                    <div style={{ fontWeight: 600, color: 'var(--ink)' }}>{app.companyName}</div>
                    <div style={{ fontSize: '0.76rem', color: 'var(--subtle)' }}>
                      {app.companyIndustry || 'Partner Host'}
                    </div>
                  </td>
                  <td style={{ maxWidth: '280px', color: 'var(--muted)', fontSize: '0.82rem' }}>
                    {app.motivation || '—'}
                  </td>
                  <td className="tabular" style={{ whiteSpace: 'nowrap' }}>
                    {app.applicationDate}
                  </td>
                  <td>
                    <StatusBadge status={app.status} />
                  </td>
                  <td style={{ textAlign: 'right', whiteSpace: 'nowrap' }}>
                    <div style={{ display: 'inline-flex', gap: '0.4rem' }}>
                      {isDepartment && app.status !== 'APPROVED' && (
                        <button
                          type="button"
                          className="btn btn-sm btn-primary"
                          onClick={() => void handleDecision(app.id, 'APPROVED')}
                        >
                          <Check size={13} />
                          <span>Approve</span>
                        </button>
                      )}
                      {isDepartment && app.status !== 'REJECTED' && (
                        <button
                          type="button"
                          className="btn btn-sm btn-danger"
                          onClick={() => void handleDecision(app.id, 'REJECTED')}
                        >
                          <X size={13} />
                          <span>Reject</span>
                        </button>
                      )}
                      {((isStudent && app.status === 'PENDING') || isDepartment) && (
                        <button
                          type="button"
                          className="btn btn-sm"
                          title={isStudent ? 'Withdraw application' : 'Delete application'}
                          onClick={() => void handleDelete(app.id)}
                        >
                          <Trash2 size={13} />
                          <span>{isStudent ? 'Withdraw' : 'Delete'}</span>
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>

      {applyingCompany && (
        <div
          className="modal-backdrop"
          role="dialog"
          aria-modal="true"
          aria-label={`Apply to ${applyingCompany.name}`}
          onClick={() => setApplyingCompany(null)}
        >
          <div className="modal-panel" onClick={(e) => e.stopPropagation()}>
            <div className="modal-hero">
              <div style={{ position: 'relative', zIndex: 1 }}>
                <div style={{ fontSize: '0.78rem', opacity: 0.85, marginBottom: '0.25rem' }}>
                  Student Application · Pending Department Review
                </div>
                <h2 style={{ fontSize: '1.35rem', color: '#ffffff' }}>{applyingCompany.name}</h2>
                <p style={{ fontSize: '0.84rem', color: 'rgba(219, 234, 254, 0.9)', marginTop: '0.25rem' }}>
                  {applyingCompany.industry} · {applyingCompany.address}
                </p>
              </div>
            </div>
            <form onSubmit={handleStudentApply}>
              <div className="modal-body">
                <div className="alert">
                  <span>
                    Applying as <strong>{currentUser.name}</strong>. Status is automatically set to{' '}
                    <strong>Pending</strong> and today&apos;s date is recorded.
                  </span>
                </div>
                <div className="field">
                  <label className="field-label" htmlFor="student-apply-motivation">
                    Statement of Interest / Motivation
                  </label>
                  <textarea
                    id="student-apply-motivation"
                    className="input"
                    style={{ height: '6rem', padding: '0.7rem 0.875rem', resize: 'vertical' }}
                    placeholder="Briefly describe your technical skills and what you hope to learn during the 16-week attachment..."
                    value={motivation}
                    onChange={(e) => setMotivation(e.target.value)}
                    required
                  />
                </div>
              </div>
              <div className="modal-foot">
                <button
                  type="button"
                  className="btn"
                  onClick={() => setApplyingCompany(null)}
                >
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary" disabled={submitting}>
                  <Send size={14} />
                  <span>{submitting ? 'Submitting...' : 'Submit Application'}</span>
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
