import { useEffect, useState } from 'react';
import { RefreshCw } from 'lucide-react';
import { api } from '../api';
import type {
  Company,
  CompanySupervisor,
  Department,
  Mentor,
  Student,
} from '../types';
import { StatusBadge } from './StatusBadge';

type DirectoryTab = 'students' | 'companies' | 'mentors' | 'supervisors' | 'departments';

export function DirectoryView() {
  const [tab, setTab] = useState<DirectoryTab>('students');
  const [students, setStudents] = useState<Student[]>([]);
  const [companies, setCompanies] = useState<Company[]>([]);
  const [mentors, setMentors] = useState<Mentor[]>([]);
  const [supervisors, setSupervisors] = useState<CompanySupervisor[]>([]);
  const [departments, setDepartments] = useState<Department[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  async function load() {
    setLoading(true);
    setError(null);
    try {
      const [s, c, m, sup, d] = await Promise.all([
        api.listStudents(),
        api.listCompanies(),
        api.listMentors(),
        api.listSupervisors(),
        api.listDepartments(),
      ]);
      setStudents(s);
      setCompanies(c);
      setMentors(m);
      setSupervisors(sup);
      setDepartments(d);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load directory.');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
      <div className="page-header" style={{ marginBottom: 0 }}>
        <div>
          <div className="page-eyebrow">Directory</div>
          <h1 className="page-title">People & Partners</h1>
          <p className="page-desc">
            Browse registered students, partner companies, mentors, supervisors, and departments.
          </p>
        </div>
        <button type="button" className="btn" onClick={load} disabled={loading}>
          <RefreshCw size={15} />
          <span>Refresh</span>
        </button>
      </div>

      <div className="tabs" style={{ alignSelf: 'flex-start', flexWrap: 'wrap' }}>
        <button type="button" className={`tab-btn ${tab === 'students' ? 'active' : ''}`} onClick={() => setTab('students')}>
          Students ({students.length})
        </button>
        <button type="button" className={`tab-btn ${tab === 'companies' ? 'active' : ''}`} onClick={() => setTab('companies')}>
          Companies ({companies.length})
        </button>
        <button type="button" className={`tab-btn ${tab === 'mentors' ? 'active' : ''}`} onClick={() => setTab('mentors')}>
          Mentors ({mentors.length})
        </button>
        <button type="button" className={`tab-btn ${tab === 'supervisors' ? 'active' : ''}`} onClick={() => setTab('supervisors')}>
          Supervisors ({supervisors.length})
        </button>
        <button type="button" className={`tab-btn ${tab === 'departments' ? 'active' : ''}`} onClick={() => setTab('departments')}>
          Departments ({departments.length})
        </button>
      </div>

      {error && (
        <div className="alert alert-error">
          <span>{error}</span>
        </div>
      )}

      <div className="card" style={{ padding: 0 }}>
        <div className="table-wrap">
          {tab === 'students' && (
            <table className="data-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Student Number</th>
                  <th>User ID</th>
                  <th>Department ID</th>
                  <th>Phone</th>
                  <th>Academic Status</th>
                </tr>
              </thead>
              <tbody>
                {students.length === 0 ? (
                  <tr>
                    <td colSpan={6} style={{ textAlign: 'center', padding: '2rem', color: 'var(--subtle)' }}>
                      {loading ? 'Loading...' : 'No students found.'}
                    </td>
                  </tr>
                ) : (
                  students.map((s) => (
                    <tr key={s.id}>
                      <td className="tabular">#{s.id}</td>
                      <td className="tabular">{s.studentNumber}</td>
                      <td className="tabular">{s.userId ?? '—'}</td>
                      <td className="tabular">{s.departmentId ?? '—'}</td>
                      <td className="tabular">{s.phoneNumber ?? '—'}</td>
                      <td>{s.academicStatus ? <StatusBadge status={s.academicStatus} /> : '—'}</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          )}

          {tab === 'companies' && (
            <table className="data-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Company Name</th>
                  <th>Address</th>
                  <th>Contact</th>
                </tr>
              </thead>
              <tbody>
                {companies.length === 0 ? (
                  <tr>
                    <td colSpan={4} style={{ textAlign: 'center', padding: '2rem', color: 'var(--subtle)' }}>
                      {loading ? 'Loading...' : 'No partner companies found.'}
                    </td>
                  </tr>
                ) : (
                  companies.map((c) => (
                    <tr key={c.id}>
                      <td className="tabular">#{c.id}</td>
                      <td style={{ fontWeight: 500 }}>{c.name}</td>
                      <td>{c.address}</td>
                      <td>{c.contact}</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          )}

          {tab === 'mentors' && (
            <table className="data-table">
              <thead>
                <tr>
                  <th>Mentor ID</th>
                  <th>User ID</th>
                </tr>
              </thead>
              <tbody>
                {mentors.length === 0 ? (
                  <tr>
                    <td colSpan={2} style={{ textAlign: 'center', padding: '2rem', color: 'var(--subtle)' }}>
                      {loading ? 'Loading...' : 'No mentors found.'}
                    </td>
                  </tr>
                ) : (
                  mentors.map((m) => (
                    <tr key={m.id}>
                      <td className="tabular">#{m.id}</td>
                      <td className="tabular">{m.userId ?? '—'}</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          )}

          {tab === 'supervisors' && (
            <table className="data-table">
              <thead>
                <tr>
                  <th>Supervisor ID</th>
                  <th>User ID</th>
                  <th>Company ID</th>
                </tr>
              </thead>
              <tbody>
                {supervisors.length === 0 ? (
                  <tr>
                    <td colSpan={3} style={{ textAlign: 'center', padding: '2rem', color: 'var(--subtle)' }}>
                      {loading ? 'Loading...' : 'No company supervisors found.'}
                    </td>
                  </tr>
                ) : (
                  supervisors.map((s) => (
                    <tr key={s.id}>
                      <td className="tabular">#{s.id}</td>
                      <td className="tabular">{s.userId ?? '—'}</td>
                      <td className="tabular">{s.companyId ?? '—'}</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          )}

          {tab === 'departments' && (
            <table className="data-table">
              <thead>
                <tr>
                  <th>Department ID</th>
                  <th>Name</th>
                </tr>
              </thead>
              <tbody>
                {departments.length === 0 ? (
                  <tr>
                    <td colSpan={2} style={{ textAlign: 'center', padding: '2rem', color: 'var(--subtle)' }}>
                      {loading ? 'Loading...' : 'No departments found.'}
                    </td>
                  </tr>
                ) : (
                  departments.map((d) => (
                    <tr key={d.id}>
                      <td className="tabular">#{d.id}</td>
                      <td style={{ fontWeight: 500 }}>{d.name}</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          )}
        </div>
      </div>
    </div>
  );
}

