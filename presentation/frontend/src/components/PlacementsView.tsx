import { useEffect, useState, type FormEvent } from 'react';
import { Trash2, RefreshCw, Plus } from 'lucide-react';
import { api } from '../api';
import type { Company, Placement, Student } from '../types';

export function PlacementsView() {
  const [rows, setRows] = useState<Placement[]>([]);
  const [students, setStudents] = useState<Student[]>([]);
  const [companies, setCompanies] = useState<Company[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [studentId, setStudentId] = useState('');
  const [companyId, setCompanyId] = useState('');
  const [assignmentDate, setAssignmentDate] = useState(
    new Date().toISOString().slice(0, 10)
  );

  async function load() {
    setLoading(true);
    setError(null);
    try {
      const [placements, stus, comps] = await Promise.all([
        api.listPlacements(),
        api.listStudents().catch(() => []),
        api.listCompanies().catch(() => []),
      ]);
      setRows(placements);
      setStudents(stus);
      setCompanies(comps);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load placements.');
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
      await api.createPlacement({
        studentId: Number(studentId),
        companyId: Number(companyId),
        assignmentDate,
      });
      setStudentId('');
      setCompanyId('');
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to assign placement.');
    }
  }

  async function handleDelete(id: number) {
    setError(null);
    try {
      await api.deletePlacement(id);
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to delete placement.');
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
          <div className="page-eyebrow">Assignments</div>
          <h1 className="page-title">Internship Placements</h1>
          <p className="page-desc">
            Assign students to partner companies and manage active placements.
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
                <th>Student</th>
                <th>Company</th>
                <th>Assignment Date</th>
                <th style={{ textAlign: 'right' }}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {rows.length === 0 ? (
                <tr>
                  <td colSpan={5} style={{ textAlign: 'center', padding: '2rem', color: 'var(--subtle)' }}>
                    {loading ? 'Loading placements...' : 'No placements assigned yet.'}
                  </td>
                </tr>
              ) : (
                rows.map((p) => (
                  <tr key={p.id}>
                    <td className="tabular">#{p.id}</td>
                    <td>{studentLabel(p.studentId)}</td>
                    <td>{companyName(p.companyId)}</td>
                    <td className="tabular">{p.assignmentDate}</td>
                    <td style={{ textAlign: 'right' }}>
                      <button
                        type="button"
                        className="btn btn-sm btn-danger"
                        onClick={() => handleDelete(p.id)}
                        title="Delete placement"
                      >
                        <Trash2 size={14} />
                        <span>Remove</span>
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      <div className="card">
        <h2 className="section-title">Assign New Placement</h2>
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
            <label className="field-label">Assignment Date</label>
            <input
              type="date"
              className="input"
              value={assignmentDate}
              onChange={(e) => setAssignmentDate(e.target.value)}
              required
            />
          </div>
          <button type="submit" className="btn btn-primary">
            <Plus size={15} />
            <span>Assign Placement</span>
          </button>
        </form>
      </div>
    </div>
  );
}

