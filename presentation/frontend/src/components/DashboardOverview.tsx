import { useCallback, useEffect, useMemo, useState } from 'react';
import {
  ArrowUpRight,
  Plus,
  Download,
  RefreshCw,
  FileText,
  Building2,
  ClipboardCheck,
  Award,
  CreditCard,
  Bell,
  Clock,
  AlertTriangle,
} from 'lucide-react';
import { api } from '../api';
import { WavePatternSvg } from '../App';
import { StatusBadge } from './StatusBadge';
import type {
  Application,
  Attendance,
  CompanyEvaluation,
  DashboardStats,
  Notification,
  Payment,
  Placement,
  Result,
  WorkPlan,
} from '../types';

interface DashboardOverviewProps {
  role: string;
  userName: string;
  allowedSections: string[];
  onNavigate: (section: string) => void;
  onDataChanged?: () => void;
}

const ROLE_META: Record<string, { title: string; desc: string; ctaLabel: string; ctaSection: string }> = {
  DEPARTMENT: {
    title: 'Department Dashboard',
    desc: 'Oversee placements, 16-week progress (30 credit hours), 5-absence alerts, and final results.',
    ctaLabel: 'Assign Placement',
    ctaSection: 'placements',
  },
  STUDENT: {
    title: 'Student Dashboard',
    desc: 'Track applications, your 16-week placement, weekly work plans, attendance, and stipends.',
    ctaLabel: 'Submit Work Plan',
    ctaSection: 'work-plans',
  },
  MENTOR: {
    title: 'Mentor Dashboard',
    desc: 'Review assigned students’ weekly work plans, leave feedback, and monitor progress.',
    ctaLabel: 'Review Work Plans',
    ctaSection: 'work-plans',
  },
  SUPERVISOR: {
    title: 'Supervisor Dashboard',
    desc: 'Log daily intern attendance, enforce the 5-absence policy, and submit scored evaluations.',
    ctaLabel: 'Record Attendance',
    ctaSection: 'attendance',
  },
  FINANCE: {
    title: 'Finance Dashboard',
    desc: 'Process student stipends, enforce unique references, and verify payout transactions.',
    ctaLabel: 'Process Payment',
    ctaSection: 'payments',
  },
};

function getDaysUntilFriday(): { days: number; label: string; nextDate: string } {
  const now = new Date();
  const day = now.getDay();
  const days = day <= 5 ? 5 - day : 6;
  const target = new Date();
  target.setDate(target.getDate() + days);
  return {
    days,
    label: days === 0 ? 'Due today' : days === 1 ? '1 day left' : `${days} days left`,
    nextDate: target.toLocaleDateString(undefined, { weekday: 'short', month: 'short', day: 'numeric' }),
  };
}

function initialsFrom(text: string): string {
  const parts = text.trim().split(/[\s/]+/).filter((p) => p && !p.endsWith('.'));
  if (parts.length >= 2) return (parts[0][0] + parts[1][0]).toUpperCase();
  return text.slice(0, 2).toUpperCase();
}

export function DashboardOverview({
  role,
  allowedSections,
  onNavigate,
  onDataChanged,
}: DashboardOverviewProps) {
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [applications, setApplications] = useState<Application[]>([]);
  const [placements, setPlacements] = useState<Placement[]>([]);
  const [workPlans, setWorkPlans] = useState<WorkPlan[]>([]);
  const [attendance, setAttendance] = useState<Attendance[]>([]);
  const [evaluations, setEvaluations] = useState<CompanyEvaluation[]>([]);
  const [results, setResults] = useState<Result[]>([]);
  const [payments, setPayments] = useState<Payment[]>([]);
  const [notifications, setNotifications] = useState<Notification[]>([]);

  const [hoveredBar, setHoveredBar] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [
        dashData,
        appsData,
        placeData,
        planData,
        attData,
        evalData,
        resData,
        payData,
        notifData,
      ] = await Promise.all([
        api.dashboard(),
        api.listApplications().catch(() => []),
        api.listPlacements().catch(() => []),
        api.listWorkPlans().catch(() => []),
        api.listAttendance().catch(() => []),
        api.listEvaluations().catch(() => []),
        api.listResults().catch(() => []),
        api.listPayments().catch(() => []),
        api.listNotifications('mine').catch(() => []),
      ]);

      setStats(dashData);
      setApplications(appsData);
      setPlacements(placeData);
      setWorkPlans(planData);
      setAttendance(attData);
      setEvaluations(evalData);
      setResults(resData);
      setPayments(payData);
      setNotifications(notifData);
      onDataChanged?.();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load dashboard metrics.');
    } finally {
      setLoading(false);
    }
  }, [onDataChanged]);

  useEffect(() => {
    load();
  }, [load]);

  const roleKey = role.toUpperCase() === 'ADMIN' ? 'DEPARTMENT' : role.toUpperCase();
  const meta = ROLE_META[roleKey] ?? ROLE_META.DEPARTMENT;
  const programWeeks = stats?.programDurationWeeks ?? 16;
  const creditHours = stats?.programCreditHours ?? 30;
  const maxAbsences = stats?.maxAbsencesLimit ?? 5;

  // Role-tailored 4 KPI cards (1st card = Hero Deep Blue Gradient)
  const kpiCards = useMemo(() => {
    const s = stats;
    if (roleKey === 'FINANCE') {
      return [
        {
          section: 'payments',
          label: 'Total Disbursed',
          value: `${Number(s?.paymentsPaidAmount ?? 0).toLocaleString()}`,
          mark: 'ETB',
          detail: 'Completed stipend payouts',
        },
        {
          section: 'payments',
          label: 'Total Transactions',
          value: s?.paymentsTotal ?? 0,
          mark: `${s?.paymentsPending ?? 0}`,
          detail: 'Pending verification',
        },
        {
          section: 'directory',
          label: 'Students',
          value: s?.studentsTotal ?? 0,
          mark: `${s?.placementsTotal ?? 0}`,
          detail: 'Active placements',
        },
        {
          section: 'notifications',
          label: 'Unread Alerts',
          value: s?.notificationsUnread ?? 0,
          mark: `${s?.notificationsTotal ?? 0}`,
          detail: 'Total inbox notices',
        },
      ];
    }

    if (roleKey === 'SUPERVISOR') {
      return [
        {
          section: 'placements',
          label: 'Assigned Interns',
          value: s?.placementsTotal ?? 0,
          mark: `${creditHours} cr`,
          detail: `${programWeeks}-week attachment`,
        },
        {
          section: 'attendance',
          label: 'Attendance Logged',
          value: s?.attendanceTotal ?? 0,
          mark: `${s?.attendancePresent ?? 0}✓`,
          detail: `${s?.attendanceAbsent ?? 0} absences recorded`,
        },
        {
          section: 'attendance',
          label: 'Attendance Alerts',
          value: (s?.flaggedStudents ?? 0) + (s?.atRiskStudents ?? 0),
          mark: `${maxAbsences}-rule`,
          detail: `${s?.flaggedStudents ?? 0} flagged Grade F`,
        },
        {
          section: 'evaluations',
          label: 'Evaluations Sent',
          value: s?.evaluationsTotal ?? 0,
          mark: `${s?.resultsTotal ?? 0}`,
          detail: 'Results recorded',
        },
      ];
    }

    if (roleKey === 'MENTOR') {
      return [
        {
          section: 'work-plans',
          label: 'Assigned Work Plans',
          value: s?.workPlansTotal ?? 0,
          mark: `${s?.workPlansPending ?? 0}`,
          detail: 'Awaiting your review',
        },
        {
          section: 'work-plans',
          label: 'Approved Plans',
          value: s?.workPlansApproved ?? 0,
          mark: `${s?.workPlansRejected ?? 0}`,
          detail: 'Sent back for revision',
        },
        {
          section: 'placements',
          label: 'Assigned Students',
          value: s?.studentsTotal ?? 0,
          mark: `${s?.atRiskStudents ?? 0}`,
          detail: 'At-risk (3–4 absences)',
        },
        {
          section: 'evaluations',
          label: 'Company Evaluations',
          value: s?.evaluationsTotal ?? 0,
          mark: `${s?.resultsTotal ?? 0}`,
          detail: 'Results recorded',
        },
      ];
    }

    if (roleKey === 'STUDENT') {
      const myAbsences = s?.attendanceAbsent ?? 0;
      return [
        {
          section: 'work-plans',
          label: 'My Work Plans',
          value: s?.workPlansTotal ?? 0,
          mark: `${s?.workPlansApproved ?? 0}✓`,
          detail: `${programWeeks}-week cycle (${creditHours} cr)`,
        },
        {
          section: 'attendance',
          label: 'Absences Used',
          value: `${myAbsences}/${maxAbsences}`,
          mark: myAbsences >= maxAbsences ? 'F-Rule' : myAbsences >= 3 ? 'Warn' : 'Safe',
          detail: `${s?.attendancePresent ?? 0} days present`,
        },
        {
          section: 'applications',
          label: 'Applications',
          value: s?.applicationsTotal ?? 0,
          mark: `${s?.applicationsApproved ?? 0}✓`,
          detail: `${s?.applicationsPending ?? 0} pending review`,
        },
        {
          section: 'payments',
          label: 'Stipends Paid',
          value: `${Number(s?.paymentsPaidAmount ?? 0).toLocaleString()}`,
          mark: 'ETB',
          detail: `${s?.paymentsPending ?? 0} pending`,
        },
      ];
    }

    // DEPARTMENT default
    return [
      {
        section: 'placements',
        label: 'Active Placements',
        value: s?.placementsTotal ?? 0,
        mark: `${s?.companiesTotal ?? 0}`,
        detail: `Across partner companies (${creditHours} cr)`,
      },
      {
        section: 'applications',
        label: 'Applications',
        value: s?.applicationsTotal ?? 0,
        mark: `${s?.applicationsPending ?? 0}`,
        detail: 'Pending department review',
      },
      {
        section: 'attendance',
        label: 'Flagged Absences',
        value: s?.flaggedStudents ?? 0,
        mark: `${maxAbsences}-rule`,
        detail: `${s?.atRiskStudents ?? 0} warning (3–4 absences)`,
      },
      {
        section: 'work-plans',
        label: 'Work Plans',
        value: s?.workPlansTotal ?? 0,
        mark: `${s?.workPlansApproved ?? 0}✓`,
        detail: `${s?.workPlansPending ?? 0} awaiting review`,
      },
    ];
  }, [stats, roleKey, programWeeks, creditHours, maxAbsences]);

  // 7-bar Workflow Analytics chart
  const analyticsBars = useMemo(() => {
    const s = stats;
    const paidCount = payments.filter((p) => (p.status || '').toUpperCase() === 'PAID').length;
    const raw = [
      { key: 'apps', label: 'Apps', value: s?.applicationsTotal ?? 0, tone: 'hatch' as const, section: 'applications' },
      { key: 'placed', label: 'Placed', value: s?.placementsTotal ?? 0, tone: 'mid' as const, section: 'placements' },
      { key: 'plans', label: 'Plans', value: s?.workPlansApproved ?? 0, tone: 'sky' as const, section: 'work-plans' },
      { key: 'present', label: 'Present', value: s?.attendancePresent ?? 0, tone: 'deep' as const, section: 'attendance' },
      { key: 'absent', label: 'Absent', value: s?.attendanceAbsent ?? 0, tone: 'hatch' as const, section: 'attendance' },
      { key: 'evals', label: 'Evals', value: (s?.evaluationsTotal ?? 0) + (s?.resultsTotal ?? 0), tone: 'mid' as const, section: 'evaluations' },
      { key: 'paid', label: 'Paid', value: paidCount, tone: 'hatch' as const, section: allowedSections.includes('payments') ? 'payments' : 'notifications' },
    ];
    const maxVal = Math.max(1, ...raw.map((r) => r.value));
    return raw.map((r) => ({
      ...r,
      heightPct: r.value === 0 ? 18 : Math.max(26, Math.round((r.value / maxVal) * 100)),
    }));
  }, [stats, payments, allowedSections]);

  // Highest-priority real reminder
  const reminder = useMemo(() => {
    if ((stats?.flaggedStudents ?? 0) > 0 && allowedSections.includes('attendance')) {
      return {
        title: `${stats?.flaggedStudents} Student(s) Hit 5-Absence Limit`,
        time: 'Automatic Grade F rule applied',
        meta: 'Review recorded absences and contact the assigned company supervisor immediately.',
        cta: 'Inspect Attendance',
        section: 'attendance',
      };
    }
    const pendingApp = applications.find((a) => a.status === 'PENDING');
    if (pendingApp && roleKey === 'DEPARTMENT') {
      return {
        title: `Review ${pendingApp.studentName || 'Student'}’s Application`,
        time: `Submitted ${pendingApp.applicationDate}`,
        meta: `Applied to ${pendingApp.companyName}. Approve or assign placement.`,
        cta: 'Open Applications',
        section: 'applications',
      };
    }
    const submittedPlan = workPlans.find((w) => w.status === 'SUBMITTED');
    if (submittedPlan && (roleKey === 'MENTOR' || roleKey === 'DEPARTMENT')) {
      return {
        title: `Week ${submittedPlan.week} Plan Awaiting Review`,
        time: `Submitted ${submittedPlan.submittedDate || 'recently'}`,
        meta: `${submittedPlan.studentName || 'Student'}: ${submittedPlan.title || submittedPlan.file}`,
        cta: 'Review Plan',
        section: 'work-plans',
      };
    }
    const rejectedPlan = workPlans.find((w) => w.status === 'REJECTED');
    if (rejectedPlan && roleKey === 'STUDENT') {
      return {
        title: `Revise Week ${rejectedPlan.week} Work Plan`,
        time: 'Feedback posted by your mentor',
        meta: 'Address your mentor’s revision notes and resubmit your weekly plan.',
        cta: 'Open Work Plans',
        section: 'work-plans',
      };
    }
    const pendingPay = payments.find((p) => p.status === 'PENDING');
    if (pendingPay && roleKey === 'FINANCE') {
      return {
        title: `Verify ${pendingPay.reference}`,
        time: `${Number(pendingPay.amount).toLocaleString()} ETB · ${pendingPay.period || 'Stipend'}`,
        meta: `For ${pendingPay.studentName || 'Student'}. Verify before payout confirmation.`,
        cta: 'Verify Payment',
        section: 'payments',
      };
    }
    const unread = notifications.find((n) => n.status === 'UNREAD');
    if (unread) {
      return {
        title: 'Unread Portal Notice',
        time: unread.date ? unread.date.replace('T', ' ').slice(0, 16) : 'Recent',
        meta: unread.message,
        cta: 'View Inbox',
        section: 'notifications',
      };
    }
    const deadline = getDaysUntilFriday();
    return {
      title: 'All Milestones On Track',
      time: `Weekly check-in: ${deadline.nextDate}`,
      meta: `${programWeeks}-week attachment carrying ${creditHours} credit hours is progressing smoothly.`,
      cta: allowedSections.includes('work-plans') ? 'Open Work Plans' : 'View Directory',
      section: allowedSections.includes('work-plans') ? 'work-plans' : 'directory',
    };
  }, [stats, applications, workPlans, payments, notifications, roleKey, allowedSections, programWeeks, creditHours]);

  // Recent Milestones (right column, row 2)
  const milestones = useMemo(() => {
    const items: { id: string; title: string; sub: string; icon: typeof FileText; tone: string; section: string }[] = [];
    for (const wp of workPlans.slice(0, 2)) {
      items.push({
        id: `wp-${wp.id}`,
        title: `Week ${wp.week}: ${wp.title || 'Work Plan'}`,
        sub: `${wp.studentName || 'Student'} · ${wp.status}`,
        icon: ClipboardCheck,
        tone: '',
        section: 'work-plans',
      });
    }
    for (const p of placements.slice(0, 1)) {
      items.push({
        id: `pl-${p.id}`,
        title: p.companyName || 'Placement',
        sub: `${p.studentName || 'Student'} · ${p.durationWeeks} wks`,
        icon: Building2,
        tone: 'tone-mid',
        section: 'placements',
      });
    }
    for (const r of results.slice(0, 1)) {
      items.push({
        id: `res-${r.id}`,
        title: `Result: Grade ${r.grade || '—'}`,
        sub: `${r.studentName || 'Student'} · ${r.submissionDate}`,
        icon: Award,
        tone: 'tone-sky',
        section: 'evaluations',
      });
    }
    for (const pay of payments.slice(0, 1)) {
      items.push({
        id: `pay-${pay.id}`,
        title: `${pay.reference} (${pay.status})`,
        sub: `${pay.studentName || 'Student'} · ${Number(pay.amount).toLocaleString()} ETB`,
        icon: CreditCard,
        tone: 'tone-indigo',
        section: 'payments',
      });
    }
    return items.slice(0, 5);
  }, [workPlans, placements, results, payments]);

  // Recent Activity (left wide, row 3)
  const activityRows = useMemo(() => {
    const list: { id: string; name: string; action: string; target: string; status: string; tone: string }[] = [];
    for (const app of applications.slice(0, 2)) {
      list.push({
        id: `act-app-${app.id}`,
        name: app.studentName || 'Student',
        action: 'Applied to',
        target: app.companyName || 'Company',
        status: app.status,
        tone: 'tone-1',
      });
    }
    for (const ev of evaluations.slice(0, 1)) {
      list.push({
        id: `act-ev-${ev.id}`,
        name: ev.studentName || 'Student',
        action: 'Evaluated by',
        target: `${ev.supervisorName || 'Supervisor'} (${ev.totalScore ?? '—'}/100)`,
        status: 'COMPLETED',
        tone: 'tone-2',
      });
    }
    for (const att of attendance.slice(0, 2)) {
      list.push({
        id: `act-att-${att.id}`,
        name: att.studentName || 'Student',
        action: 'Attendance on',
        target: `${att.date} (${att.studentAbsences ?? 0}/${maxAbsences} abs)`,
        status: att.status,
        tone: 'tone-3',
      });
    }
    return list.slice(0, 4);
  }, [applications, evaluations, attendance, maxAbsences]);

  // Arc Progress Gauge
  const progress = useMemo(() => {
    const completed =
      (stats?.applicationsApproved ?? 0) +
      (stats?.workPlansApproved ?? 0) +
      (stats?.attendancePresent ?? 0) +
      (stats?.evaluationsTotal ?? 0) +
      (stats?.resultsTotal ?? 0);
    const inProgress = (stats?.placementsTotal ?? 0) + (stats?.workPlansPending ?? 0);
    const pending =
      (stats?.applicationsPending ?? 0) +
      (stats?.workPlansRejected ?? 0) +
      (stats?.paymentsPending ?? 0);
    const total = Math.max(1, completed + inProgress + pending);
    const doneRatio = completed / total;
    const progRatio = inProgress / total;
    return { pct: Math.round(doneRatio * 100), doneRatio, progRatio };
  }, [stats]);

  // 16-week countdown card (FR-51)
  const countdown = useMemo(() => {
    const latestWeek = workPlans.reduce((max, w) => (w.week > max ? w.week : max), 1);
    const deadline = getDaysUntilFriday();
    const termPct = Math.min(100, Math.round((latestWeek / programWeeks) * 100));
    return { week: latestWeek, termPct, ...deadline };
  }, [workPlans, programWeeks]);

  function handleExportCsv() {
    if (!stats) return;
    const rows = [
      ['Metric', 'Value'],
      ['Role', roleKey],
      ['Program Duration (Weeks)', programWeeks],
      ['Credit Hours', creditHours],
      ['Applications Total', stats.applicationsTotal],
      ['Applications Pending', stats.applicationsPending],
      ['Placements Total', stats.placementsTotal],
      ['Students Flagged (5-Absence Rule)', stats.flaggedStudents],
      ['Work Plans Total', stats.workPlansTotal],
      ['Work Plans Approved', stats.workPlansApproved],
      ['Attendance Present', stats.attendancePresent],
      ['Attendance Absent', stats.attendanceAbsent],
      ['Evaluations Submitted', stats.evaluationsTotal],
      ['Final Results', stats.resultsTotal],
      ['Total Disbursed (ETB)', stats.paymentsPaidAmount],
    ];
    const csv = rows.map((r) => r.join(',')).join('\n');
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `internconnect-${roleKey.toLowerCase()}-summary-${new Date().toISOString().slice(0, 10)}.csv`;
    a.click();
    URL.revokeObjectURL(url);
  }

  const arcLen = Math.PI * 84;
  const doneDash = Math.max(0, arcLen * progress.doneRatio);
  const progDash = Math.max(0, arcLen * progress.progRatio);

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">{meta.title}</h1>
          <p className="page-desc">{meta.desc}</p>
        </div>

        <div className="header-actions">
          <button
            type="button"
            className="btn btn-primary"
            onClick={() => onNavigate(meta.ctaSection)}
          >
            <Plus size={16} />
            <span>{meta.ctaLabel}</span>
          </button>

          <button type="button" className="btn" onClick={handleExportCsv} disabled={!stats}>
            <Download size={15} />
            <span>Export Summary</span>
          </button>

          <button
            type="button"
            className="icon-circle-btn"
            onClick={load}
            disabled={loading}
            aria-label="Refresh dashboard"
          >
            <RefreshCw size={15} />
          </button>
        </div>
      </div>

      {/* Flagged Absence Alert Banner when applicable */}
      {(stats?.flaggedStudents ?? 0) > 0 && allowedSections.includes('attendance') && (
        <div className="alert alert-error" style={{ marginBottom: '1rem' }}>
          <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.5rem' }}>
            <AlertTriangle size={16} />
            <strong>5-Absence Policy Alert:</strong> {stats?.flaggedStudents} student(s) reached {maxAbsences}+ recorded unexcused absences and are flagged for Grade F.
          </span>
          <button type="button" className="btn btn-sm" onClick={() => onNavigate('attendance')}>
            Review
          </button>
        </div>
      )}

      {error && (
        <div className="alert alert-error" style={{ marginBottom: '1rem' }}>
          <span>{error}</span>
          <button type="button" className="btn btn-sm" onClick={load}>
            Retry
          </button>
        </div>
      )}

      {/* Row 1: 4-Column KPI Strip */}
      <section className="kpi-grid" aria-label="Key internship metrics">
        {kpiCards.map((card, index) => (
          <button
            key={`${card.section}-${index}`}
            type="button"
            className={`kpi-card ${index === 0 ? 'is-hero' : ''}`}
            onClick={() => onNavigate(card.section)}
          >
            <div className="kpi-head">
              <span className="kpi-label">{card.label}</span>
              <span className="kpi-arrow" aria-hidden="true">
                <ArrowUpRight size={15} />
              </span>
            </div>
            <div className="kpi-value">{loading && !stats ? '—' : card.value}</div>
            <div className="kpi-foot">
              <span className="kpi-foot-mark">{card.mark}</span>
              <span>{card.detail}</span>
            </div>
          </button>
        ))}
      </section>

      {/* Row 2 */}
      <section className="bento-row">
        <div className="card bento-span-wide" style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
          <div className="card-head" style={{ marginBottom: '0.25rem' }}>
            <h2 className="section-title">Workflow Analytics</h2>
            <span style={{ fontSize: '0.78rem', color: 'var(--subtle)' }}>
              {programWeeks} weeks · {creditHours} credit hours
            </span>
          </div>

          <svg width="0" height="0" style={{ position: 'absolute' }} aria-hidden="true">
            <defs>
              <pattern id="icBarHatch" width="8" height="8" patternUnits="userSpaceOnUse" patternTransform="rotate(42)">
                <line x1="0" y1="0" x2="0" y2="8" stroke="var(--hatch-stroke)" strokeWidth="3.2" />
              </pattern>
            </defs>
          </svg>

          <div className="pill-chart-wrap" role="img" aria-label="Workflow analytics bar chart">
            <div className="pill-chart-grid">
              {analyticsBars.map((bar) => {
                const isHovered = hoveredBar === bar.key;
                const fillStyle =
                  bar.tone === 'deep'
                    ? 'linear-gradient(180deg, #0b3b8c 0%, #08275c 100%)'
                    : bar.tone === 'mid'
                      ? 'linear-gradient(180deg, #1d5fd6 0%, #104cb0 100%)'
                      : bar.tone === 'sky'
                        ? 'linear-gradient(180deg, #60a5fa 0%, #2f73ea 100%)'
                        : undefined;
                return (
                  <div key={bar.key} className="pill-bar-col">
                    <div className="pill-bar-track">
                      <button
                        type="button"
                        className="pill-bar"
                        onClick={() => allowedSections.includes(bar.section) && onNavigate(bar.section)}
                        onMouseEnter={() => setHoveredBar(bar.key)}
                        onMouseLeave={() => setHoveredBar(null)}
                        onFocus={() => setHoveredBar(bar.key)}
                        onBlur={() => setHoveredBar(null)}
                        aria-label={`${bar.label}: ${bar.value}`}
                        style={{
                          height: `${bar.heightPct}%`,
                          background: fillStyle ?? 'transparent',
                          border: bar.tone === 'hatch' ? '1px solid var(--hairline-strong)' : 'none',
                        }}
                      >
                        {bar.tone === 'hatch' && (
                          <svg width="100%" height="100%" style={{ display: 'block' }} aria-hidden="true">
                            <rect width="100%" height="100%" fill="url(#icBarHatch)" />
                          </svg>
                        )}
                      </button>
                      {(isHovered || bar.key === 'plans') && (
                        <span className="pill-bar-tip" style={{ bottom: `calc(${bar.heightPct}% + 0.35rem)` }}>
                          {bar.value}
                        </span>
                      )}
                    </div>
                    <span className="pill-bar-label">{bar.label}</span>
                  </div>
                );
              })}
            </div>
          </div>
        </div>

        <div className="card" style={{ display: 'flex', flexDirection: 'column' }}>
          <div className="card-head">
            <h2 className="section-title">Reminders</h2>
            <Bell size={16} color="var(--subtle)" aria-hidden="true" />
          </div>

          <div className="reminder-body">
            <div>
              <div className="reminder-title">{reminder.title}</div>
              <div className="reminder-time tabular">{reminder.time}</div>
              <p className="reminder-meta">{reminder.meta}</p>
            </div>

            <button
              type="button"
              className="btn btn-primary"
              style={{ width: '100%' }}
              onClick={() => onNavigate(reminder.section)}
            >
              <Clock size={15} />
              <span>{reminder.cta}</span>
            </button>
          </div>
        </div>

        <div className="card" style={{ display: 'flex', flexDirection: 'column' }}>
          <div className="card-head">
            <h2 className="section-title">Milestones</h2>
            <button
              type="button"
              className="btn btn-sm"
              onClick={() => onNavigate(allowedSections.includes('work-plans') ? 'work-plans' : 'payments')}
            >
              <Plus size={13} />
              <span>New</span>
            </button>
          </div>

          <div className="milestone-list">
            {milestones.length === 0 ? (
              <div style={{ fontSize: '0.84rem', color: 'var(--subtle)', padding: '0.75rem 0' }}>
                No milestones recorded yet.
              </div>
            ) : (
              milestones.map((m) => {
                const Icon = m.icon;
                return (
                  <button
                    key={m.id}
                    type="button"
                    className="milestone-item"
                    onClick={() => allowedSections.includes(m.section) && onNavigate(m.section)}
                  >
                    <span className={`milestone-icon ${m.tone}`} aria-hidden="true">
                      <Icon size={16} />
                    </span>
                    <span className="milestone-text">
                      <div className="milestone-title">{m.title}</div>
                      <div className="milestone-sub tabular">{m.sub}</div>
                    </span>
                  </button>
                );
              })
            )}
          </div>
        </div>
      </section>

      {/* Row 3 */}
      <section className="bento-row">
        <div className="card bento-span-wide" style={{ display: 'flex', flexDirection: 'column' }}>
          <div className="card-head">
            <h2 className="section-title">Recent Activity</h2>
            <button
              type="button"
              className="btn btn-sm"
              onClick={() => onNavigate('directory')}
            >
              <span>View Directory</span>
              <ArrowUpRight size={13} />
            </button>
          </div>

          <div className="activity-list">
            {activityRows.length === 0 ? (
              <div style={{ fontSize: '0.85rem', color: 'var(--subtle)', padding: '1rem 0' }}>
                Recent activity for your role will appear here.
              </div>
            ) : (
              activityRows.map((row) => (
                <div key={row.id} className="activity-row">
                  <div className="activity-left">
                    <span className={`avatar-circle sm ${row.tone}`} aria-hidden="true">
                      {initialsFrom(row.name)}
                    </span>
                    <div style={{ minWidth: 0 }}>
                      <div className="activity-title">{row.name}</div>
                      <div className="activity-sub">
                        {row.action} <strong>{row.target}</strong>
                      </div>
                    </div>
                  </div>
                  <StatusBadge status={row.status} />
                </div>
              ))
            )}
          </div>
        </div>

        <div className="card" style={{ display: 'flex', flexDirection: 'column' }}>
          <div className="card-head" style={{ marginBottom: '0.35rem' }}>
            <h2 className="section-title">Overall Progress</h2>
          </div>

          <div className="gauge-wrap">
            <div className="gauge-svg-box">
              <svg viewBox="0 0 220 124" width="100%" height="100%" aria-label={`Overall progress ${progress.pct}%`}>
                <defs>
                  <pattern id="icGaugeHatch" width="7" height="7" patternUnits="userSpaceOnUse" patternTransform="rotate(42)">
                    <line x1="0" y1="0" x2="0" y2="7" stroke="var(--hatch-stroke)" strokeWidth="2.8" />
                  </pattern>
                </defs>
                <path d="M 26 110 A 84 84 0 0 1 194 110" fill="none" stroke="url(#icGaugeHatch)" strokeWidth="22" strokeLinecap="round" />
                {progDash > 0 && (
                  <path
                    d="M 26 110 A 84 84 0 0 1 194 110"
                    fill="none"
                    stroke="#2f73ea"
                    strokeWidth="22"
                    strokeLinecap="round"
                    strokeDasharray={`${Math.min(arcLen, doneDash + progDash)} ${arcLen}`}
                  />
                )}
                {doneDash > 0 && (
                  <path
                    d="M 26 110 A 84 84 0 0 1 194 110"
                    fill="none"
                    stroke="#0b3b8c"
                    strokeWidth="22"
                    strokeLinecap="round"
                    strokeDasharray={`${Math.min(arcLen, doneDash)} ${arcLen}`}
                  />
                )}
              </svg>

              <div className="gauge-center">
                <span className="gauge-pct">{loading && !stats ? '—' : `${progress.pct}%`}</span>
                <span className="gauge-sub">Completed</span>
              </div>
            </div>

            <div className="gauge-legend">
              <span className="legend-item">
                <span className="legend-swatch done" aria-hidden="true" />
                Completed
              </span>
              <span className="legend-item">
                <span className="legend-swatch progress" aria-hidden="true" />
                In Progress
              </span>
              <span className="legend-item">
                <span className="legend-swatch pending" aria-hidden="true" />
                Pending
              </span>
            </div>
          </div>
        </div>

        {/* 16-Week Internship Program Countdown Card */}
        <div className="countdown-card">
          <WavePatternSvg />
          <div style={{ position: 'relative', zIndex: 1 }}>
            <div className="countdown-title">Attachment Cycle · {creditHours} Credit Hours</div>
            <div className="countdown-figure" style={{ marginTop: '0.45rem' }}>
              Week {countdown.week}
            </div>
            <div className="countdown-sub tabular">
              {countdown.label} · Next report {countdown.nextDate}
            </div>
          </div>

          <div style={{ position: 'relative', zIndex: 1, display: 'flex', flexDirection: 'column', gap: '0.7rem' }}>
            <div className="countdown-progress" aria-label={`16-week term progress ${countdown.termPct}%`}>
              <div className="countdown-progress-fill" style={{ width: `${countdown.termPct}%` }} />
            </div>

            <div className="countdown-actions">
              <span className="countdown-pill-stat">
                {countdown.week} / {programWeeks} wks
              </span>
              <button
                type="button"
                className="countdown-action-btn"
                onClick={() => onNavigate(allowedSections.includes('work-plans') ? 'work-plans' : 'payments')}
              >
                <span>{allowedSections.includes('work-plans') ? 'Work Plans' : 'Payments'}</span>
                <ArrowUpRight size={14} />
              </button>
            </div>
          </div>
        </div>
      </section>
    </div>
  );
}
