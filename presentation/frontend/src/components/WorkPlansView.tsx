import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Check, FileText, MessageSquare, RotateCcw, Send, X } from 'lucide-react';
import { api } from '../api';
import type { AuthenticatedUser, Feedback, Student, WorkPlan } from '../types';
import { StatusBadge } from './StatusBadge';

interface WorkPlansViewProps {
  currentUser: AuthenticatedUser;
  onDataChanged: () => void;
}

function normalizeRole(role?: string) {
  const r = (role || '').toUpperCase();
  return r === 'ADMIN' ? 'DEPARTMENT' : r;
}

const WEEK_OPTIONS = Array.from({ length: 16 }, (_, i) => i + 1);

export function WorkPlansView({ currentUser, onDataChanged }: WorkPlansViewProps) {
  const role = normalizeRole(currentUser.role);
  const isStudent = role === 'STUDENT';
  const isReviewer = role === 'MENTOR' || role === 'DEPARTMENT';
  const isDepartment = role === 'DEPARTMENT';

  const [plans, setPlans] = useState<WorkPlan[]>([]);
  const [students, setStudents] = useState<Student[]>([]);
  const [selectedPlanId, setSelectedPlanId] = useState<number | null>(null);
  const [feedbackList, setFeedbackList] = useState<Feedback[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  // Submit form state (no raw Student/Mentor/Status IDs)
  const [week, setWeek] = useState(4);
  const [title, setTitle] = useState('');
  const [file, setFile] = useState('');
  const [summary, setSummary] = useState('');
  const [deptStudentId, setDeptStudentId] = useState('');
  const [submitting, setSubmitting] = useState(false);

  // Mentor review comment state
  const [reviewComment, setReviewComment] = useState('');

  // Student revision/resubmit state
  const [revTitle, setRevTitle] = useState('');
  const [revFile, setRevFile] = useState('');
  const [revSummary, setRevSummary] = useState('');

  const loadPlans = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [planData, stuData] = await Promise.all([
        api.listWorkPlans(),
        isDepartment ? api.listStudents() : Promise.resolve([]),
      ]);
      setPlans(planData);
      setStudents(stuData);
      if (isDepartment && !deptStudentId && stuData.length > 0) {
        setDeptStudentId(String(stuData[0].id));
      }
      if (planData.length > 0) {
        setSelectedPlanId((prev) =>
          prev && planData.some((p) => p.id === prev) ? prev : planData[0].id,
        );
      } else {
        setSelectedPlanId(null);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load work plans.');
    } finally {
      setLoading(false);
    }
  }, [isDepartment, deptStudentId]);

  useEffect(() => {
    void loadPlans();
  }, [loadPlans]);

  const selectedPlan = plans.find((p) => p.id === selectedPlanId) || null;

  useEffect(() => {
    if (!selectedPlan) {
      setFeedbackList([]);
      return;
    }
    setRevTitle(selectedPlan.title || `Week ${selectedPlan.week} Work Plan`);
    setRevFile(selectedPlan.file || '');
    setRevSummary(selectedPlan.summary || '');
    setReviewComment('');

    api
      .listFeedback(selectedPlan.id)
      .then(setFeedbackList)
      .catch(() => setFeedbackList([]));
  }, [selectedPlan]);

  async function handleSubmitPlan(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setNotice(null);
    setSubmitting(true);
    try {
      const created = await api.createWorkPlan({
        week,
        title: title.trim() || `Week ${week} Work Plan`,
        file: file.trim() || `week-${week}-deliverable.pdf`,
        summary: summary.trim() || 'Weekly internship objectives and deliverables.',
        studentId: isDepartment && deptStudentId ? Number(deptStudentId) : undefined,
      });
      setNotice(`Week ${created.week} work plan submitted for mentor review.`);
      setTitle('');
      setFile('');
      setSummary('');
      setSelectedPlanId(created.id);
      await loadPlans();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to submit work plan.');
    } finally {
      setSubmitting(false);
    }
  }

  async function handleReview(status: 'APPROVED' | 'REJECTED') {
    if (!selectedPlan) return;
    setError(null);
    setNotice(null);
    if (status === 'REJECTED' && !reviewComment.trim()) {
      setError('Please enter feedback comments explaining what revisions are required before rejecting.');
      return;
    }
    setSubmitting(true);
    try {
      await api.reviewWorkPlan(selectedPlan.id, status, reviewComment.trim() || undefined);
      setNotice(
        status === 'APPROVED'
          ? `Week ${selectedPlan.week} work plan accepted. Student notified.`
          : `Revision requested on Week ${selectedPlan.week}. Feedback sent to student.`,
      );
      setReviewComment('');
      await loadPlans();
      onDataChanged();
      const fb = await api.listFeedback(selectedPlan.id);
      setFeedbackList(fb);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to save review decision.');
    } finally {
      setSubmitting(false);
    }
  }

  async function handleResubmit(e: FormEvent) {
    e.preventDefault();
    if (!selectedPlan) return;
    setError(null);
    setNotice(null);
    setSubmitting(true);
    try {
      await api.resubmitWorkPlan(selectedPlan.id, {
        title: revTitle.trim(),
        file: revFile.trim(),
        summary: revSummary.trim(),
      });
      setNotice(`Week ${selectedPlan.week} revised and resubmitted to your mentor.`);
      await loadPlans();
      onDataChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to resubmit work plan.');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
      <div className="page-header" style={{ marginBottom: 0 }}>
        <div>
          <div className="page-eyebrow">16-Week Attachment Deliverables</div>
          <h1 className="page-title">Work Plans & Feedback</h1>
          <p className="page-desc">
            {isStudent
              ? 'Submit weekly work plans for your assigned academic mentor and revise any plan that requires updates.'
              : 'Inspect submitted weekly deliverables, approve completed plans, or reject with required revision feedback.'}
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

      {(isStudent || isDepartment) && (
        <section className="card">
          <h2 className="section-title">Submit Weekly Work Plan</h2>
          <form onSubmit={handleSubmitPlan} className="form-grid">
            {isDepartment && (
              <div className="field">
                <label className="field-label" htmlFor="wp-student">
                  Student
                </label>
                <select
                  id="wp-student"
                  className="select"
                  value={deptStudentId}
                  onChange={(e) => setDeptStudentId(e.target.value)}
                  required
                >
                  {students.map((s) => (
                    <option key={s.id} value={s.id}>
                      {s.name} ({s.studentNumber})
                    </option>
                  ))}
                </select>
              </div>
            )}
            <div className="field">
              <label className="field-label" htmlFor="wp-week">
                Attachment Week
              </label>
              <select
                id="wp-week"
                className="select"
                value={week}
                onChange={(e) => setWeek(Number(e.target.value))}
              >
                {WEEK_OPTIONS.map((w) => (
                  <option key={w} value={w}>
                    Week {w} of 16
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label className="field-label" htmlFor="wp-title">
                Deliverable Title
              </label>
              <input
                id="wp-title"
                type="text"
                className="input"
                placeholder="e.g. Database Schema & API Tests"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                required
              />
            </div>
            <div className="field">
              <label className="field-label" htmlFor="wp-file">
                File Name / Document Reference
              </label>
              <input
                id="wp-file"
                type="text"
                className="input"
                placeholder="e.g. week-4-report.pdf"
                value={file}
                onChange={(e) => setFile(e.target.value)}
                required
              />
            </div>
            <div className="field" style={{ gridColumn: '1 / -1' }}>
              <label className="field-label" htmlFor="wp-summary">
                Summary of Activities & Deliverables
              </label>
              <textarea
                id="wp-summary"
                className="input"
                style={{ height: '4.75rem', padding: '0.65rem 0.875rem', resize: 'vertical' }}
                placeholder="Outline completed tasks, technical milestones, and blockers..."
                value={summary}
                onChange={(e) => setSummary(e.target.value)}
                required
              />
            </div>
            <div>
              <button type="submit" className="btn btn-primary" disabled={submitting}>
                <Send size={15} />
                <span>{submitting ? 'Submitting...' : 'Submit for Mentor Review'}</span>
              </button>
            </div>
          </form>
        </section>
      )}

      <div
        style={{
          display: 'grid',
          gridTemplateColumns: 'minmax(0, 1.45fr) minmax(0, 1fr)',
          gap: '1rem',
          alignItems: 'start',
        }}
      >
        <section className="card" style={{ padding: 0 }}>
          <div className="card-head" style={{ padding: '1.25rem 1.25rem 0' }}>
            <h2 className="section-title">Work Plans ({plans.length})</h2>
          </div>
          <div className="table-wrap" style={{ marginTop: '0.75rem' }}>
            <table className="data-table">
              <thead>
                <tr>
                  <th>Week</th>
                  <th>Title & File</th>
                  <th>Student</th>
                  <th>Status</th>
                  <th>Notes</th>
                </tr>
              </thead>
              <tbody>
                {!loading && plans.length === 0 && (
                  <tr>
                    <td colSpan={5} style={{ color: 'var(--subtle)', textAlign: 'center', padding: '2rem' }}>
                      No work plans submitted yet.
                    </td>
                  </tr>
                )}
                {plans.map((wp) => (
                  <tr
                    key={wp.id}
                    className={wp.id === selectedPlanId ? 'selected' : ''}
                    style={{ cursor: 'pointer' }}
                    onClick={() => setSelectedPlanId(wp.id)}
                  >
                    <td className="tabular" style={{ fontWeight: 600, whiteSpace: 'nowrap' }}>
                      Week {wp.week}
                    </td>
                    <td>
                      <div style={{ fontWeight: 600, color: 'var(--ink)' }}>
                        {wp.title || `Week ${wp.week} Plan`}
                      </div>
                      <div style={{ fontSize: '0.75rem', color: 'var(--subtle)' }}>
                        {wp.file} · {wp.submittedDate || '—'}
                      </div>
                    </td>
                    <td>
                      <div>{wp.studentName}</div>
                      <div style={{ fontSize: '0.74rem', color: 'var(--subtle)' }}>
                        Mentor: {wp.mentorName || 'Unassigned'}
                      </div>
                    </td>
                    <td>
                      <StatusBadge status={wp.status} />
                    </td>
                    <td className="tabular" style={{ color: 'var(--subtle)' }}>
                      {wp.feedbackCount ?? 0}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>

        <section className="card" style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          {!selectedPlan ? (
            <p className="page-desc">Select a work plan row to inspect its summary and feedback.</p>
          ) : (
            <>
              <div className="card-head" style={{ marginBottom: 0 }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', minWidth: 0 }}>
                  <div className="milestone-icon">
                    <FileText size={16} />
                  </div>
                  <div style={{ minWidth: 0 }}>
                    <div className="milestone-title">
                      Week {selectedPlan.week}: {selectedPlan.title}
                    </div>
                    <div className="milestone-sub">
                      {selectedPlan.studentName} · {selectedPlan.file}
                    </div>
                  </div>
                </div>
                <StatusBadge status={selectedPlan.status} />
              </div>

              <div
                style={{
                  padding: '0.85rem',
                  borderRadius: 'var(--radius-sm)',
                  background: 'var(--surface-subtle)',
                  border: '1px solid var(--hairline)',
                  fontSize: '0.84rem',
                  color: 'var(--muted)',
                  lineHeight: 1.5,
                }}
              >
                {selectedPlan.summary || 'No summary provided.'}
              </div>

              <div>
                <h3
                  style={{
                    fontSize: '0.84rem',
                    fontWeight: 600,
                    color: 'var(--ink)',
                    display: 'flex',
                    alignItems: 'center',
                    gap: '0.4rem',
                    marginBottom: '0.6rem',
                  }}
                >
                  <MessageSquare size={14} />
                  <span>Feedback History ({feedbackList.length})</span>
                </h3>
                {feedbackList.length === 0 ? (
                  <p style={{ fontSize: '0.8rem', color: 'var(--subtle)' }}>
                    No mentor feedback comments yet.
                  </p>
                ) : (
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '0.55rem' }}>
                    {feedbackList.map((fb) => (
                      <div
                        key={fb.id}
                        style={{
                          padding: '0.7rem 0.85rem',
                          borderRadius: 'var(--radius-sm)',
                          background: 'var(--surface-subtle)',
                          border: '1px solid var(--hairline)',
                        }}
                      >
                        <div
                          style={{
                            display: 'flex',
                            justifyContent: 'space-between',
                            fontSize: '0.74rem',
                            color: 'var(--subtle)',
                            marginBottom: '0.25rem',
                          }}
                        >
                          <strong style={{ color: 'var(--ink-soft)' }}>
                            {fb.mentorName || 'Academic Mentor'}
                          </strong>
                          <span className="tabular">{fb.createdAt || '—'}</span>
                        </div>
                        <p style={{ fontSize: '0.82rem', color: 'var(--muted)' }}>{fb.comments}</p>
                      </div>
                    ))}
                  </div>
                )}
              </div>

              {isReviewer && (
                <div
                  style={{
                    borderTop: '1px solid var(--hairline)',
                    paddingTop: '0.9rem',
                    display: 'flex',
                    flexDirection: 'column',
                    gap: '0.65rem',
                  }}
                >
                  <div className="field">
                    <label className="field-label" htmlFor="review-comment">
                      Mentor Feedback (required when rejecting)
                    </label>
                    <textarea
                      id="review-comment"
                      className="input"
                      style={{ height: '4.5rem', padding: '0.6rem 0.85rem', resize: 'vertical' }}
                      placeholder="Add constructive feedback or requested revisions..."
                      value={reviewComment}
                      onChange={(e) => setReviewComment(e.target.value)}
                    />
                  </div>
                  <div style={{ display: 'flex', gap: '0.6rem', flexWrap: 'wrap' }}>
                    <button
                      type="button"
                      className="btn btn-primary btn-sm"
                      disabled={submitting}
                      onClick={() => void handleReview('APPROVED')}
                    >
                      <Check size={14} />
                      <span>Accept Work Plan</span>
                    </button>
                    <button
                      type="button"
                      className="btn btn-danger btn-sm"
                      disabled={submitting}
                      onClick={() => void handleReview('REJECTED')}
                    >
                      <X size={14} />
                      <span>Reject with Comment</span>
                    </button>
                  </div>
                </div>
              )}

              {isStudent && selectedPlan.status === 'REJECTED' && (
                <form
                  onSubmit={handleResubmit}
                  style={{
                    borderTop: '1px solid var(--hairline)',
                    paddingTop: '0.9rem',
                    display: 'flex',
                    flexDirection: 'column',
                    gap: '0.65rem',
                  }}
                >
                  <div style={{ fontSize: '0.84rem', fontWeight: 600, color: 'var(--danger)' }}>
                    Revision Required — Update & Resubmit
                  </div>
                  <div className="field">
                    <label className="field-label">Updated Title</label>
                    <input
                      type="text"
                      className="input"
                      value={revTitle}
                      onChange={(e) => setRevTitle(e.target.value)}
                      required
                    />
                  </div>
                  <div className="field">
                    <label className="field-label">Updated File Name</label>
                    <input
                      type="text"
                      className="input"
                      value={revFile}
                      onChange={(e) => setRevFile(e.target.value)}
                      required
                    />
                  </div>
                  <div className="field">
                    <label className="field-label">Updated Summary</label>
                    <textarea
                      className="input"
                      style={{ height: '4.5rem', padding: '0.6rem 0.85rem', resize: 'vertical' }}
                      value={revSummary}
                      onChange={(e) => setRevSummary(e.target.value)}
                      required
                    />
                  </div>
                  <button type="submit" className="btn btn-primary btn-sm" disabled={submitting}>
                    <RotateCcw size={14} />
                    <span>{submitting ? 'Resubmitting...' : 'Resubmit Work Plan'}</span>
                  </button>
                </form>
              )}
            </>
          )}
        </section>
      </div>
    </div>
  );
}
