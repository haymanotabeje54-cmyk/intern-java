import { useEffect, useState, type FormEvent } from 'react';
import { Check, RotateCcw, Trash2, RefreshCw, Plus, MessageSquare } from 'lucide-react';
import { api } from '../api';
import type { Feedback, WorkPlan } from '../types';
import { StatusBadge } from './StatusBadge';

export function WorkPlansView() {
  const [plans, setPlans] = useState<WorkPlan[]>([]);
  const [selectedPlan, setSelectedPlan] = useState<WorkPlan | null>(null);
  const [feedbackList, setFeedbackList] = useState<Feedback[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [studentId, setStudentId] = useState('');
  const [mentorId, setMentorId] = useState('');
  const [week, setWeek] = useState('');
  const [file, setFile] = useState('');
  const [status, setStatus] = useState('SUBMITTED');
  const [comment, setComment] = useState('');

  async function loadPlans() {
    setLoading(true);
    setError(null);
    try {
      const data = await api.listWorkPlans();
      setPlans(data);
      if (selectedPlan) {
        const refreshed = data.find((p) => p.id === selectedPlan.id) ?? null;
        setSelectedPlan(refreshed);
        if (refreshed) {
          const fb = await api.listFeedback(refreshed.id);
          setFeedbackList(fb);
        } else {
          setFeedbackList([]);
        }
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load work plans.');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadPlans();
  }, []);

  async function handleSelectPlan(plan: WorkPlan) {
    setSelectedPlan(plan);
    setError(null);
    try {
      const fb = await api.listFeedback(plan.id);
      setFeedbackList(fb);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load feedback.');
    }
  }

  async function handleCreatePlan(e: FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      await api.createWorkPlan({
        studentId: Number(studentId),
        mentorId: Number(mentorId),
        week: Number(week),
        file: file.trim(),
        status,
      });
      setStudentId('');
      setMentorId('');
      setWeek('');
      setFile('');
      await loadPlans();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to create work plan.');
    }
  }

  async function handleStatusChange(id: number, nextStatus: string) {
    setError(null);
    try {
      await api.updateWorkPlanStatus(id, nextStatus);
      await loadPlans();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to update work plan.');
    }
  }

  async function handleDeletePlan(id: number) {
    setError(null);
    try {
      await api.deleteWorkPlan(id);
      if (selectedPlan?.id === id) {
        setSelectedPlan(null);
        setFeedbackList([]);
      }
      await loadPlans();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to delete work plan.');
    }
  }

  async function handleAddFeedback(e: FormEvent) {
    e.preventDefault();
    if (!selectedPlan || !comment.trim()) return;
    setError(null);
    try {
      await api.createFeedback({
        planId: selectedPlan.id,
        mentorId: selectedPlan.mentorId,
        comments: comment.trim(),
      });
      setComment('');
      const fb = await api.listFeedback(selectedPlan.id);
      setFeedbackList(fb);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to add feedback.');
    }
  }

  async function handleDeleteFeedback(id: number) {
    if (!selectedPlan) return;
    setError(null);
    try {
      await api.deleteFeedback(id);
      const fb = await api.listFeedback(selectedPlan.id);
      setFeedbackList(fb);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to delete feedback.');
    }
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
      <div className="page-header" style={{ marginBottom: 0 }}>
        <div>
          <div className="page-eyebrow">Progress</div>
          <h1 className="page-title">Work Plans & Feedback</h1>
          <p className="page-desc">
            Track weekly student work plans, approve submissions, and record mentor feedback.
          </p>
        </div>
        <button type="button" className="btn" onClick={loadPlans} disabled={loading}>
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
                <th>Student ID</th>
                <th>Mentor ID</th>
                <th>Week</th>
                <th>File Path</th>
                <th>Status</th>
                <th style={{ textAlign: 'right' }}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {plans.length === 0 ? (
                <tr>
                  <td colSpan={7} style={{ textAlign: 'center', padding: '2rem', color: 'var(--subtle)' }}>
                    {loading ? 'Loading work plans...' : 'No work plans submitted yet.'}
                  </td>
                </tr>
              ) : (
                plans.map((wp) => (
                  <tr
                    key={wp.id}
                    className={selectedPlan?.id === wp.id ? 'selected' : ''}
                    onClick={() => handleSelectPlan(wp)}
                    style={{ cursor: 'pointer' }}
                  >
                    <td className="tabular">#{wp.id}</td>
                    <td className="tabular">{wp.studentId}</td>
                    <td className="tabular">{wp.mentorId}</td>
                    <td className="tabular">Week {wp.week}</td>
                    <td>{wp.file}</td>
                    <td>
                      <StatusBadge status={wp.status} />
                    </td>
                    <td style={{ textAlign: 'right' }} onClick={(e) => e.stopPropagation()}>
                      <div style={{ display: 'inline-flex', gap: '0.4rem' }}>
                        <button
                          type="button"
                          className="btn btn-sm"
                          onClick={() => handleStatusChange(wp.id, 'APPROVED')}
                        >
                          <Check size={14} />
                          <span>Approve</span>
                        </button>
                        <button
                          type="button"
                          className="btn btn-sm"
                          onClick={() => handleStatusChange(wp.id, 'REVISION_REQUIRED')}
                        >
                          <RotateCcw size={14} />
                          <span>Revision</span>
                        </button>
                        <button
                          type="button"
                          className="btn btn-sm btn-danger"
                          onClick={() => handleDeletePlan(wp.id)}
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

      {/* Mentor Feedback Panel */}
      <div className="card">
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.875rem' }}>
          <MessageSquare size={17} color="var(--accent-ink)" />
          <h2 className="section-title" style={{ marginBottom: 0 }}>
            {selectedPlan
              ? `Mentor Feedback — Work Plan #${selectedPlan.id} (Week ${selectedPlan.week})`
              : 'Mentor Feedback (click any work plan row above)'}
          </h2>
        </div>

        {selectedPlan ? (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
            {feedbackList.length === 0 ? (
              <p style={{ fontSize: '0.875rem', color: 'var(--subtle)' }}>
                No feedback recorded for this work plan yet.
              </p>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
                {feedbackList.map((fb) => (
                  <div
                    key={fb.id}
                    style={{
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'space-between',
                      gap: '1rem',
                      padding: '0.75rem 0.875rem',
                      borderRadius: 'var(--radius-sm)',
                      border: '1px solid var(--hairline)',
                      background: 'var(--surface-subtle)',
                    }}
                  >
                    <div>
                      <div style={{ fontSize: '0.75rem', color: 'var(--subtle)' }}>
                        Mentor #{fb.mentorId} · Feedback #{fb.id}
                      </div>
                      <div style={{ fontSize: '0.875rem', marginTop: '0.15rem' }}>{fb.comments}</div>
                    </div>
                    <button
                      type="button"
                      className="btn btn-sm btn-danger"
                      onClick={() => handleDeleteFeedback(fb.id)}
                    >
                      <Trash2 size={14} />
                    </button>
                  </div>
                ))}
              </div>
            )}

            <form
              onSubmit={handleAddFeedback}
              style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap' }}
            >
              <input
                type="text"
                className="input"
                style={{ flex: '1 1 260px' }}
                placeholder="Write mentor feedback comment..."
                value={comment}
                onChange={(e) => setComment(e.target.value)}
                required
              />
              <button type="submit" className="btn btn-primary">
                <Plus size={15} />
                <span>Add Feedback</span>
              </button>
            </form>
          </div>
        ) : (
          <p style={{ fontSize: '0.875rem', color: 'var(--subtle)' }}>
            Select a row from the table above to view or add mentor feedback.
          </p>
        )}
      </div>

      {/* Create Work Plan */}
      <div className="card">
        <h2 className="section-title">New Work Plan</h2>
        <form onSubmit={handleCreatePlan} className="form-grid">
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
            <label className="field-label">Mentor ID</label>
            <input
              type="number"
              className="input"
              placeholder="e.g. 1"
              value={mentorId}
              onChange={(e) => setMentorId(e.target.value)}
              required
            />
          </div>
          <div className="field">
            <label className="field-label">Week</label>
            <input
              type="number"
              className="input"
              placeholder="e.g. 1"
              value={week}
              onChange={(e) => setWeek(e.target.value)}
              required
            />
          </div>
          <div className="field">
            <label className="field-label">File Path</label>
            <input
              type="text"
              className="input"
              placeholder="/plans/week1.pdf"
              value={file}
              onChange={(e) => setFile(e.target.value)}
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
              <option value="SUBMITTED">SUBMITTED</option>
              <option value="APPROVED">APPROVED</option>
              <option value="REVISION_REQUIRED">REVISION_REQUIRED</option>
            </select>
          </div>
          <button type="submit" className="btn btn-primary">
            <Plus size={15} />
            <span>Submit Work Plan</span>
          </button>
        </form>
      </div>
    </div>
  );
}

