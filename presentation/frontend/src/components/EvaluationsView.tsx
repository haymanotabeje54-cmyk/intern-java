import { useEffect, useState, type FormEvent } from 'react';
import { Trash2, RefreshCw, Plus } from 'lucide-react';
import { api } from '../api';
import type { CompanyEvaluation, Result } from '../types';

export function EvaluationsView() {
  const [tab, setTab] = useState<'evaluations' | 'results'>('evaluations');
  const [evaluations, setEvaluations] = useState<CompanyEvaluation[]>([]);
  const [results, setResults] = useState<Result[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // Evaluation form
  const [evalStudentId, setEvalStudentId] = useState('');
  const [evalSupervisorId, setEvalSupervisorId] = useState('');
  const [evalDate, setEvalDate] = useState(new Date().toISOString().slice(0, 10));
  const [evalScores, setEvalScores] = useState('');
  const [evalFeedback, setEvalFeedback] = useState('');

  // Result form
  const [resStudentId, setResStudentId] = useState('');
  const [resDetails, setResDetails] = useState('');
  const [resDate, setResDate] = useState(new Date().toISOString().slice(0, 10));

  async function load() {
    setLoading(true);
    setError(null);
    try {
      const [evals, res] = await Promise.all([
        api.listEvaluations(),
        api.listResults(),
      ]);
      setEvaluations(evals);
      setResults(res);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load evaluations & results.');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function handleSaveEvaluation(e: FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      await api.createEvaluation({
        studentId: Number(evalStudentId),
        supervisorId: Number(evalSupervisorId),
        evaluationDate: evalDate,
        scores: evalScores.trim(),
        feedback: evalFeedback.trim(),
      });
      setEvalStudentId('');
      setEvalSupervisorId('');
      setEvalScores('');
      setEvalFeedback('');
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to save evaluation.');
    }
  }

  async function handleDeleteEvaluation(id: number) {
    setError(null);
    try {
      await api.deleteEvaluation(id);
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to delete evaluation.');
    }
  }

  async function handleSaveResult(e: FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      await api.createResult({
        studentId: Number(resStudentId),
        resultDetails: resDetails.trim(),
        submissionDate: resDate,
      });
      setResStudentId('');
      setResDetails('');
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to save final result.');
    }
  }

  async function handleDeleteResult(id: number) {
    setError(null);
    try {
      await api.deleteResult(id);
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to delete result.');
    }
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
      <div className="page-header" style={{ marginBottom: 0 }}>
        <div>
          <div className="page-eyebrow">Assessment</div>
          <h1 className="page-title">Evaluations & Results</h1>
          <p className="page-desc">
            Manage company supervisor evaluations and final internship results.
          </p>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
          <div className="tabs">
            <button
              type="button"
              className={`tab-btn ${tab === 'evaluations' ? 'active' : ''}`}
              onClick={() => setTab('evaluations')}
            >
              Company Evaluations ({evaluations.length})
            </button>
            <button
              type="button"
              className={`tab-btn ${tab === 'results' ? 'active' : ''}`}
              onClick={() => setTab('results')}
            >
              Final Results ({results.length})
            </button>
          </div>
          <button type="button" className="btn" onClick={load} disabled={loading}>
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

      {tab === 'evaluations' ? (
        <>
          <div className="card" style={{ padding: 0 }}>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Student ID</th>
                    <th>Supervisor ID</th>
                    <th>Date</th>
                    <th>Scores</th>
                    <th>Feedback</th>
                    <th style={{ textAlign: 'right' }}>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {evaluations.length === 0 ? (
                    <tr>
                      <td colSpan={7} style={{ textAlign: 'center', padding: '2rem', color: 'var(--subtle)' }}>
                        {loading ? 'Loading evaluations...' : 'No company evaluations recorded.'}
                      </td>
                    </tr>
                  ) : (
                    evaluations.map((ev) => (
                      <tr key={ev.id}>
                        <td className="tabular">#{ev.id}</td>
                        <td className="tabular">{ev.studentId}</td>
                        <td className="tabular">{ev.supervisorId}</td>
                        <td className="tabular">{ev.evaluationDate}</td>
                        <td>{ev.scores}</td>
                        <td>{ev.feedback}</td>
                        <td style={{ textAlign: 'right' }}>
                          <button
                            type="button"
                            className="btn btn-sm btn-danger"
                            onClick={() => handleDeleteEvaluation(ev.id)}
                          >
                            <Trash2 size={14} />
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
            <h2 className="section-title">New Company Evaluation</h2>
            <form onSubmit={handleSaveEvaluation} className="form-grid">
              <div className="field">
                <label className="field-label">Student ID</label>
                <input
                  type="number"
                  className="input"
                  placeholder="e.g. 1"
                  value={evalStudentId}
                  onChange={(e) => setEvalStudentId(e.target.value)}
                  required
                />
              </div>
              <div className="field">
                <label className="field-label">Supervisor ID</label>
                <input
                  type="number"
                  className="input"
                  placeholder="e.g. 1"
                  value={evalSupervisorId}
                  onChange={(e) => setEvalSupervisorId(e.target.value)}
                  required
                />
              </div>
              <div className="field">
                <label className="field-label">Evaluation Date</label>
                <input
                  type="date"
                  className="input"
                  value={evalDate}
                  onChange={(e) => setEvalDate(e.target.value)}
                  required
                />
              </div>
              <div className="field">
                <label className="field-label">Scores</label>
                <input
                  type="text"
                  className="input"
                  placeholder="Technical: 90, Teamwork: 95"
                  value={evalScores}
                  onChange={(e) => setEvalScores(e.target.value)}
                  required
                />
              </div>
              <div className="field">
                <label className="field-label">Feedback</label>
                <input
                  type="text"
                  className="input"
                  placeholder="Overall supervisor feedback..."
                  value={evalFeedback}
                  onChange={(e) => setEvalFeedback(e.target.value)}
                  required
                />
              </div>
              <button type="submit" className="btn btn-primary">
                <Plus size={15} />
                <span>Save Evaluation</span>
              </button>
            </form>
          </div>
        </>
      ) : (
        <>
          <div className="card" style={{ padding: 0 }}>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Student ID</th>
                    <th>Result Details</th>
                    <th>Submission Date</th>
                    <th style={{ textAlign: 'right' }}>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {results.length === 0 ? (
                    <tr>
                      <td colSpan={5} style={{ textAlign: 'center', padding: '2rem', color: 'var(--subtle)' }}>
                        {loading ? 'Loading results...' : 'No final results recorded.'}
                      </td>
                    </tr>
                  ) : (
                    results.map((r) => (
                      <tr key={r.id}>
                        <td className="tabular">#{r.id}</td>
                        <td className="tabular">{r.studentId}</td>
                        <td>{r.resultDetails}</td>
                        <td className="tabular">{r.submissionDate}</td>
                        <td style={{ textAlign: 'right' }}>
                          <button
                            type="button"
                            className="btn btn-sm btn-danger"
                            onClick={() => handleDeleteResult(r.id)}
                          >
                            <Trash2 size={14} />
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
            <h2 className="section-title">Record Final Result</h2>
            <form onSubmit={handleSaveResult} className="form-grid">
              <div className="field">
                <label className="field-label">Student ID</label>
                <input
                  type="number"
                  className="input"
                  placeholder="e.g. 1"
                  value={resStudentId}
                  onChange={(e) => setResStudentId(e.target.value)}
                  required
                />
              </div>
              <div className="field">
                <label className="field-label">Result Details</label>
                <input
                  type="text"
                  className="input"
                  placeholder="e.g. Grade: A (Pass)"
                  value={resDetails}
                  onChange={(e) => setResDetails(e.target.value)}
                  required
                />
              </div>
              <div className="field">
                <label className="field-label">Submission Date</label>
                <input
                  type="date"
                  className="input"
                  value={resDate}
                  onChange={(e) => setResDate(e.target.value)}
                  required
                />
              </div>
              <button type="submit" className="btn btn-primary">
                <Plus size={15} />
                <span>Save Result</span>
              </button>
            </form>
          </div>
        </>
      )}
    </div>
  );
}

