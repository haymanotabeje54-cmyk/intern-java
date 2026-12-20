import { useEffect, useState, type FormEvent } from 'react';
import { Check, X, Trash2, RefreshCw, Plus } from 'lucide-react';
import { api } from '../api';
import type { Application, Company, Student } from '../types';
import { StatusBadge } from './StatusBadge';

export function ApplicationsView() {
  const [rows, setRows] = useState<Application[]>([]);
  const [students, setStudents] = useState<Student[]>([]);
  const [companies, setCompanies] = useState<Company[]>([]);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [studentId, setStudentId] = useState('');
  const [companyId, setCompanyId] = useState('');
  const [status, setStatus] = useState('PENDING');
  const [applicationDate, setApplicationDate] = useState(
    new Date().toISOString().slice(0, 10)
  );

  async function load(filter = statusFilter) {
    setLoading(true);
    setError(null);
    try {
      const [apps, stus, comps] = await Promise.all([
        api.listApplications(filter),
        api.listStudents().catch(() => []),
        api.listCompanies().catch(() => []),
      ]);
      setRows(apps);
      setStudents(stus);
      setCompanies(comps);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load applications.');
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
      await api.createApplication({
        studentId: Number(studentId),
        companyId: Number(companyId),
        status,
        applicationDate,
      });
      setStudentId('');
      setCompanyId('');
      await load(statusFilter);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to create application.');
    }
  }

  async function handleStatusChange(id: number, nextStatus: string) {
    setError(null);
    try {
      await api.updateApplicationStatus(id, nextStatus);
      await load(statusFilter);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to update status.');
    }
  }

  async function handleDelete(id: number) {
    setError(null);
    try {
      await api.deleteApplication(id);
      await load(statusFilter);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to delete application.');
    }
  }

  const companyName = (id: number) =>
    companies.find((c) => c.id === id)?.name || `Company #${id}`;
  const studentLabel = (id: number) =>
    students.find((s) => s.id === id)?.studentNumber || `Student #${id}`;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
      <div className="page-header" style={{ marginBottom: 0 }}>
        <div>
          <div className="page-eyebrow">Workflow</div>
          <h1 className="page-title">Internship Applications</h1>
          <p className="page-desc">
            Review student applications, update approval statuses, or submit a new application.
          </p>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.625rem' }}>
          <select
            className="select"
            style={{ width: 'auto', minWidth: '140px' }}
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
            aria-label="Filter by status"
          >
            <option value="ALL">All Statuses</option>
            <option value="PENDING">Pending</option>
            <option value="APPROVED">Approved</option>
            <option value="REJECTED">Rejected</option>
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
                <th>Student</th>
                <th>Company</th>
                <th>Application Date</th>
                <th>Status</th>
                <th style={{ textAlign: 'right' }}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {rows.length === 0 ? (
                <tr>
                  <td colSpan={6} style={{ textAlign: 'center', padding: '2rem', color: 'var(--subtle)' }}>
                    {loading ? 'Loading applications...' : 'No applications found.'}
                  </td>
                </tr>
              ) : (
                rows.map((app) => (
                  <tr key={app.id}>
                    <td className="tabular">#{app.id}</td>
                    <td>{studentLabel(app.studentId)}</td>
                    <td>{companyName(app.companyId)}</td>
                    <td className="tabular">{app.applicationDate}</td>
                    <td>
                      <StatusBadge status={app.status} />
                    </td>
                    <td style={{ textAlign: 'right' }}>
                      <div style={{ display: 'inline-flex', gap: '0.4rem' }}>
                        <button
                          type="button"
                          className="btn btn-sm"
                          onClick={() => handleStatusChange(app.id, 'APPROVED')}
                          title="Approve"
                        >
                          <Check size={14} />
                          <span>Approve</span>
                        </button>
                        <button
                          type="button"
                          className="btn btn-sm"
                          onClick={() => handleStatusChange(app.id, 'REJECTED')}
                          title="Reject"
                        >
                          <X size={14} />
                          <span>Reject</span>
                        </button>
                        <button
                          type="button"
                          className="btn btn-sm btn-danger"
                          onClick={() => handleDelete(app.id)}
                          title="Delete"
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
        <h2 className="section-title">New Application</h2>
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
            <label className="field-label">Company ID</label>
            <input
              type="number"
              className="input"
              placeholder="e.g. 1"
              value={companyId}
              onChange={(e) => setCompanyId(e.target.value)}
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
              <option value="APPROVED">APPROVED</option>
              <option value="REJECTED">REJECTED</option>
            </select>
          </div>
          <div className="field">
            <label className="field-label">Application Date</label>
            <input
              type="date"
              className="input"
              value={applicationDate}
              onChange={(e) => setApplicationDate(e.target.value)}
              required
            />
          </div>
          <button type="submit" className="btn btn-primary">
            <Plus size={15} />
            <span>Submit Application</span>
          </button>
        </form>
      </div>
    </div>
  );
}

