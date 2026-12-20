import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react';
import { Award, CheckCircle2, ClipboardCheck, Trash2, AlertTriangle } from 'lucide-react';
import { api } from '../api';
import type {
  AuthenticatedUser,
  CompanyEvaluation,
  EvaluationCriteria,
  Result,
  Student,
} from '../types';
import { StatusBadge } from './StatusBadge';

interface EvaluationsViewProps {
  currentUser: AuthenticatedUser;
  onDataChanged: () => void;
}

function normalizeRole(role?: string) {
  const r = (role || '').toUpperCase();
  return r === 'ADMIN' ? 'DEPARTMENT' : r;
}

function gradeFromScore(total: number): string {
  if (total >= 90) return 'A+';
  if (total >= 85) return 'A';
  if (total >= 80) return 'A-';
  if (total >= 75) return 'B+';
  if (total >= 70) return 'B';
  if (total >= 65) return 'B-';
  if (total >= 60) return 'C+';
  if (total >= 50) return 'C';
  return 'F';
}

const CRITERIA_FIELDS: { key: keyof EvaluationCriteria; label: string; max: number }[] = [
  { key: 'practicalSkills', label: 'Practical Skills', max: 25 },
  { key: 'workQuality', label: 'Work Quality', max: 25 },
  { key: 'communication', label: 'Communication & Teamwork', max: 20 },
  { key: 'conduct', label: 'Professional Conduct', max: 15 },
  { key: 'punctuality', label: 'Punctuality & Attendance', max: 15 },
];

export function EvaluationsView({ currentUser, onDataChanged }: EvaluationsViewProps) {
  const role = normalizeRole(currentUser.role);
  const canEvaluate = role === 'SUPERVISOR' || role === 'DEPARTMENT';
  const isDepartment = role === 'DEPARTMENT';

  const [tab, setTab] = useState<'evaluations' | 'results'>('evaluations');
  const [evaluations, setEvaluations] = useState<CompanyEvaluation[]>([]);
  const [results, setResults] = useState<Result[]>([]);
  const [students, setStudents] = useState<Student[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  // Structured 5-criteria evaluation form
  const [evalStudentId, setEvalStudentId] = useState('');
  const [criteria, setCriteria] = useState<EvaluationCriteria>({
    practicalSkills: 22,
    workQuality: 21,
    communication: 17,
    conduct: 13,
    punctuality: 13,
  });
  const [strengths, setStrengths] = useState('');
  const [improvements, setImprovements] = useState('');
  const [submitting, setSubmitting] = useState(false);

  // Final result form (DEPARTMENT only)
  const [resultStudentId, setResultStudentId] = useState('');
  const [resultScore, setResultScore] = useState(85);
  const [resultDetails, setResultDetails] = useState('');

  const loadData = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [evalData, resData, stuData] = await Promise.all([
        api.listEvaluations(),
        api.listResults(),
        canEvaluate ? api.listStudents() : Promise.resolve([]),
      ]);
      setEvaluations(evalData);
      setResults(resData);
      setStudents(stuData);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load evaluations.');
    } finally {
      setLoading(false);
    }
  }, [canEvaluate]);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  const placedStudents = useMemo(
    () => students.filter((s) => Boolean(s.placementId)),
    [students],
  );

  useEffect(() => {
    if (canEvaluate && placedStudents.length > 0 && !evalStudentId) {
      setEvalStudentId(String(placedStudents[0].id));
    }
    if (isDepartment && students.length > 0 && !resultStudentId) {
      setResultStudentId(String(students[0].id));
    }
  }, [canEvaluate, isDepartment, placedStudents, students, evalStudentId, resultStudentId]);

  const selectedEvalStudent = useMemo(
    () => placedStudents.find((s) => String(s.id) === evalStudentId) || null,
    [placedStudents, evalStudentId],
  );
  const selectedResultStudent = useMemo(
    () => students.find((s) => String(s.id) === resultStudentId) || null,
    [students, resultStudentId],
  );

  const liveTotal =
    criteria.practicalSkills +
    criteria.workQuality +
    criteria.communication +
    criteria.conduct +
    criteria.punctuality;
  const evalForcedFail = (selectedEvalStudent?.absences ?? 0) >= 5;
  const liveGrade = evalForcedFail ? 'F' : gradeFromScore(liveTotal);

  const resultForcedFail = (selectedResultStudent?.absences ?? 0) >= 5;
  const liveResultGrade = resultForcedFail ? 'F' : gradeFromScore(resultScore);

  async function handleSubmitEvaluation(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setNotice(null);
    if (!evalStudentId) {
      setError('Please select an intern to evaluate.');
      return;
    }
    setSubmitting(true);
    try {
      const created = await api.createEvaluation({
        studentId: Number(evalStudentId),
        criteria,
        strengths: strengths.trim() || 'Demonstrated steady technical progress during attachment.',
        improvements: improvements.trim() || 'Continue strengthening independent code review habits.',
      });
      setNotice(
        `Submitted structured evaluation for ${created.studentName}: ${created.totalScore}/100 (Grade ${created.grade}). Student and department notified.`,
      );
      setStrengths('');
      setImprovements('');
      await loadData();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to submit evaluation.');
    } finally {
      setSubmitting(false);
    }
  }

  async function handleSubmitResult(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setNotice(null);
    if (!resultStudentId) {
      setError('Please select a student.');
      return;
    }
    setSubmitting(true);
    try {
      const created = await api.createResult({
        studentId: Number(resultStudentId),
        score: resultForcedFail ? 0 : resultScore,
        grade: liveResultGrade,
        resultDetails: resultDetails.trim() || undefined,
      });
      setNotice(`Recorded final result for ${created.studentName}: Grade ${created.grade}.`);
      setResultDetails('');
      await loadData();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to record final result.');
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDeleteEvaluation(id: number) {
    try {
      await api.deleteEvaluation(id);
      setNotice('Evaluation removed.');
      await loadData();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to delete evaluation.');
    }
  }

  async function handleDeleteResult(id: number) {
    try {
      await api.deleteResult(id);
      setNotice('Final result removed.');
      await loadData();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to delete result.');
    }
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
      <div className="page-header" style={{ marginBottom: 0 }}>
        <div>
          <div className="page-eyebrow">Performance & Grading · 100-Point Rubric</div>
          <h1 className="page-title">Evaluations & Final Results</h1>
          <p className="page-desc">
            Structured 5-criteria company evaluations (100 points total) and final 30-credit academic
            internship results.
          </p>
        </div>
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

      {tab === 'evaluations' && (
        <>
          {canEvaluate && (
            <section className="card">
              <div className="card-head">
                <h2 className="section-title">Submit Structured Company Evaluation</h2>
                <span
                  className={`status-label tabular ${
                    evalForcedFail ? 'is-danger' : 'is-accent'
                  }`}
                >
                  <ClipboardCheck size={15} />
                  Live Score: {liveTotal} / 100 · Grade {liveGrade}
                </span>
              </div>

              {evalForcedFail && (
                <div className="alert alert-error" style={{ marginBottom: '1rem' }}>
                  <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.45rem' }}>
                    <AlertTriangle size={15} />
                    <span>
                      {selectedEvalStudent?.name} has {selectedEvalStudent?.absences} unexcused
                      absences. Automatic Grade <strong>F</strong> will be applied per the 5-absence
                      policy.
                    </span>
                  </span>
                </div>
              )}

              <form onSubmit={handleSubmitEvaluation} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
                <div className="field" style={{ maxWidth: '24rem' }}>
                  <label className="field-label" htmlFor="eval-student">
                    Placed Intern
                  </label>
                  <select
                    id="eval-student"
                    className="select"
                    value={evalStudentId}
                    onChange={(e) => setEvalStudentId(e.target.value)}
                    required
                  >
                    <option value="">Select intern...</option>
                    {placedStudents.map((s) => (
                      <option key={s.id} value={s.id}>
                        {s.name} ({s.studentNumber}) — {s.companyName} ({s.absences ?? 0}/5 abs)
                      </option>
                    ))}
                  </select>
                </div>

                <div
                  style={{
                    display: 'grid',
                    gridTemplateColumns: 'repeat(auto-fit, minmax(210px, 1fr))',
                    gap: '0.9rem',
                  }}
                >
                  {CRITERIA_FIELDS.map(({ key, label, max }) => (
                    <div
                      key={key}
                      style={{
                        padding: '0.85rem',
                        borderRadius: 'var(--radius-sm)',
                        background: 'var(--surface-subtle)',
                        border: '1px solid var(--hairline)',
                        display: 'flex',
                        flexDirection: 'column',
                        gap: '0.45rem',
                      }}
                    >
                      <div
                        style={{
                          display: 'flex',
                          justifyContent: 'space-between',
                          alignItems: 'center',
                          fontSize: '0.8rem',
                        }}
                      >
                        <span style={{ fontWeight: 600, color: 'var(--ink-soft)' }}>{label}</span>
                        <span className="tabular" style={{ color: 'var(--accent-ink)', fontWeight: 700 }}>
                          {criteria[key]} / {max}
                        </span>
                      </div>
                      <input
                        type="range"
                        min={0}
                        max={max}
                        step={1}
                        value={criteria[key]}
                        onChange={(e) =>
                          setCriteria((prev) => ({ ...prev, [key]: Number(e.target.value) }))
                        }
                        style={{ accentColor: 'var(--accent)' }}
                      />
                    </div>
                  ))}
                </div>

                <div className="form-grid" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(240px, 1fr))' }}>
                  <div className="field">
                    <label className="field-label" htmlFor="eval-strengths">
                      Key Strengths
                    </label>
                    <textarea
                      id="eval-strengths"
                      className="input"
                      style={{ height: '4.5rem', padding: '0.6rem 0.85rem', resize: 'vertical' }}
                      placeholder="Technical mastery, teamwork, reliability..."
                      value={strengths}
                      onChange={(e) => setStrengths(e.target.value)}
                      required
                    />
                  </div>
                  <div className="field">
                    <label className="field-label" htmlFor="eval-improvements">
                      Areas for Improvement
                    </label>
                    <textarea
                      id="eval-improvements"
                      className="input"
                      style={{ height: '4.5rem', padding: '0.6rem 0.85rem', resize: 'vertical' }}
                      placeholder="Testing rigor, documentation, time estimation..."
                      value={improvements}
                      onChange={(e) => setImprovements(e.target.value)}
                      required
                    />
                  </div>
                </div>

                <div>
                  <button
                    type="submit"
                    className="btn btn-primary"
                    disabled={submitting || placedStudents.length === 0}
                  >
                    <CheckCircle2 size={15} />
                    <span>{submitting ? 'Submitting...' : 'Submit Evaluation to Department'}</span>
                  </button>
                </div>
              </form>
            </section>
          )}

          <section className="card" style={{ padding: 0 }}>
            <div className="card-head" style={{ padding: '1.25rem 1.25rem 0' }}>
              <h2 className="section-title">Submitted Evaluations ({evaluations.length})</h2>
            </div>
            <div className="table-wrap" style={{ marginTop: '0.75rem' }}>
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Student</th>
                    <th>Company / Supervisor</th>
                    <th>Breakdown</th>
                    <th>Total / Grade</th>
                    <th>Feedback</th>
                    <th>Date</th>
                    {canEvaluate && <th style={{ textAlign: 'right' }}>Action</th>}
                  </tr>
                </thead>
                <tbody>
                  {!loading && evaluations.length === 0 && (
                    <tr>
                      <td
                        colSpan={canEvaluate ? 7 : 6}
                        style={{ color: 'var(--subtle)', textAlign: 'center', padding: '2rem' }}
                      >
                        No company evaluations recorded yet.
                      </td>
                    </tr>
                  )}
                  {evaluations.map((ev) => (
                    <tr key={ev.id}>
                      <td>
                        <div style={{ fontWeight: 600, color: 'var(--ink)' }}>{ev.studentName}</div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--subtle)' }}>
                          {ev.studentNumber || '—'}
                        </div>
                      </td>
                      <td>
                        <div style={{ fontWeight: 600 }}>{ev.companyName}</div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--subtle)' }}>
                          {ev.supervisorName}
                        </div>
                      </td>
                      <td style={{ fontSize: '0.78rem', color: 'var(--muted)', maxWidth: '240px' }}>
                        {ev.scores}
                      </td>
                      <td className="tabular" style={{ whiteSpace: 'nowrap' }}>
                        <div style={{ fontWeight: 700, color: 'var(--ink)' }}>
                          {ev.totalScore ?? '—'} / 100
                        </div>
                        <span
                          className={`status-label ${
                            ev.grade === 'F' ? 'is-danger' : 'is-success'
                          }`}
                        >
                          Grade {ev.grade || '—'}
                        </span>
                      </td>
                      <td style={{ fontSize: '0.8rem', color: 'var(--muted)', maxWidth: '260px' }}>
                        <div>
                          <strong>Strengths:</strong> {ev.strengths || ev.feedback}
                        </div>
                        {ev.improvements && (
                          <div style={{ marginTop: '0.2rem' }}>
                            <strong>Improve:</strong> {ev.improvements}
                          </div>
                        )}
                      </td>
                      <td className="tabular" style={{ whiteSpace: 'nowrap' }}>
                        {ev.evaluationDate}
                      </td>
                      {canEvaluate && (
                        <td style={{ textAlign: 'right' }}>
                          <button
                            type="button"
                            className="btn btn-sm btn-danger"
                            onClick={() => void handleDeleteEvaluation(ev.id)}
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
        </>
      )}

      {tab === 'results' && (
        <>
          {isDepartment && (
            <section className="card">
              <div className="card-head">
                <h2 className="section-title">Post Final Academic Result</h2>
                <span
                  className={`status-label tabular ${
                    resultForcedFail ? 'is-danger' : 'is-accent'
                  }`}
                >
                  <Award size={15} />
                  Grade {liveResultGrade} · 30 Credits
                </span>
              </div>
              {resultForcedFail && (
                <div className="alert alert-error" style={{ marginBottom: '1rem' }}>
                  <span>
                    5-Absence Rule applies to <strong>{selectedResultStudent?.name}</strong> (
                    {selectedResultStudent?.absences} absences). Final grade is locked to{' '}
                    <strong>F</strong>.
                  </span>
                </div>
              )}
              <form onSubmit={handleSubmitResult} className="form-grid">
                <div className="field">
                  <label className="field-label" htmlFor="res-student">
                    Student
                  </label>
                  <select
                    id="res-student"
                    className="select"
                    value={resultStudentId}
                    onChange={(e) => setResultStudentId(e.target.value)}
                    required
                  >
                    {students.map((s) => (
                      <option key={s.id} value={s.id}>
                        {s.name} ({s.studentNumber}) · {s.absences ?? 0}/5 abs
                      </option>
                    ))}
                  </select>
                </div>
                <div className="field">
                  <label className="field-label" htmlFor="res-score">
                    Score (0–100)
                  </label>
                  <input
                    id="res-score"
                    type="number"
                    min={0}
                    max={100}
                    className="input tabular"
                    value={resultForcedFail ? 0 : resultScore}
                    disabled={resultForcedFail}
                    onChange={(e) => setResultScore(Number(e.target.value))}
                    required
                  />
                </div>
                <div className="field">
                  <label className="field-label" htmlFor="res-details">
                    Summary / Remarks
                  </label>
                  <input
                    id="res-details"
                    type="text"
                    className="input"
                    placeholder="Optional assessment notes"
                    value={resultDetails}
                    onChange={(e) => setResultDetails(e.target.value)}
                  />
                </div>
                <button type="submit" className="btn btn-primary" disabled={submitting}>
                  <Award size={15} />
                  <span>{submitting ? 'Posting...' : 'Record Final Result'}</span>
                </button>
              </form>
            </section>
          )}

          <section className="card" style={{ padding: 0 }}>
            <div className="card-head" style={{ padding: '1.25rem 1.25rem 0' }}>
              <h2 className="section-title">Final Academic Results ({results.length})</h2>
            </div>
            <div className="table-wrap" style={{ marginTop: '0.75rem' }}>
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Student</th>
                    <th>Department / Host</th>
                    <th>Score / Grade</th>
                    <th>Policy Applied</th>
                    <th>Details</th>
                    <th>Date</th>
                    {isDepartment && <th style={{ textAlign: 'right' }}>Action</th>}
                  </tr>
                </thead>
                <tbody>
                  {!loading && results.length === 0 && (
                    <tr>
                      <td
                        colSpan={isDepartment ? 7 : 6}
                        style={{ color: 'var(--subtle)', textAlign: 'center', padding: '2rem' }}
                      >
                        No final results published yet.
                      </td>
                    </tr>
                  )}
                  {results.map((r) => (
                    <tr key={r.id}>
                      <td>
                        <div style={{ fontWeight: 600, color: 'var(--ink)' }}>{r.studentName}</div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--subtle)' }}>
                          {r.studentNumber || '—'}
                        </div>
                      </td>
                      <td>
                        <div>{r.departmentName || '—'}</div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--subtle)' }}>
                          {r.companyName || 'Unplaced'}
                        </div>
                      </td>
                      <td className="tabular" style={{ whiteSpace: 'nowrap' }}>
                        <div style={{ fontWeight: 700, color: 'var(--ink)' }}>
                          Grade {r.grade || '—'}
                        </div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--subtle)' }}>
                          {r.score ?? '—'}/100 · {r.creditHours ?? 30} cr
                        </div>
                      </td>
                      <td>
                        <StatusBadge
                          status={
                            r.ruleApplied === 'FIVE_ABSENCE_FAIL_RULE'
                              ? 'FAILED_ABSENCE_RULE'
                              : 'ACTIVE'
                          }
                        />
                      </td>
                      <td style={{ fontSize: '0.82rem', color: 'var(--muted)', maxWidth: '280px' }}>
                        {r.resultDetails}
                      </td>
                      <td className="tabular" style={{ whiteSpace: 'nowrap' }}>
                        {r.submissionDate}
                      </td>
                      {isDepartment && (
                        <td style={{ textAlign: 'right' }}>
                          <button
                            type="button"
                            className="btn btn-sm btn-danger"
                            onClick={() => void handleDeleteResult(r.id)}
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
        </>
      )}
    </div>
  );
}
