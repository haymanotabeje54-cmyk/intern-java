import { useEffect, useState } from 'react';
import {
  FileText,
  Building2,
  ClipboardCheck,
  CalendarCheck,
  Award,
  Bell,
  CreditCard,
  RefreshCw,
} from 'lucide-react';
import { api } from '../api';
import type { DashboardStats } from '../types';

interface DashboardOverviewProps {
  role: string;
  allowedSections: string[];
  onNavigate: (section: string) => void;
}

const ROLE_META: Record<string, { eyebrow: string; title: string; desc: string }> = {
  ADMIN: {
    eyebrow: 'Coordinator Overview',
    title: 'Coordinator Dashboard',
    desc: 'Live metrics across applications, placements, work plans, attendance, evaluations, and payments.',
  },
  STUDENT: {
    eyebrow: 'Student Workspace',
    title: 'Student Dashboard',
    desc: 'Track your internship applications, assigned placement, weekly work plans, attendance, and results.',
  },
  MENTOR: {
    eyebrow: 'Academic Mentor Workspace',
    title: 'Mentor Dashboard',
    desc: 'Review weekly student work plans, provide mentor feedback, and track final internship outcomes.',
  },
  SUPERVISOR: {
    eyebrow: 'Company Supervisor Workspace',
    title: 'Supervisor Dashboard',
    desc: 'Monitor placed interns, record daily attendance, and submit company evaluations.',
  },
};

export function DashboardOverview({
  role,
  allowedSections,
  onNavigate,
}: DashboardOverviewProps) {
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  async function load() {
    setLoading(true);
    setError(null);
    try {
      const data = await api.dashboard();
      setStats(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to load dashboard metrics.');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  const meta = ROLE_META[role.toUpperCase()] ?? ROLE_META.ADMIN;

  const allCards = [
    {
      section: 'applications',
      title: 'Internship Applications',
      value: stats?.applicationsTotal ?? 0,
      detail: `${stats?.applicationsPending ?? 0} pending review · ${stats?.applicationsApproved ?? 0} approved`,
      icon: FileText,
    },
    {
      section: 'placements',
      title: 'Active Placements',
      value: stats?.placementsTotal ?? 0,
      detail: `Across ${stats?.companiesTotal ?? 0} partner companies`,
      icon: Building2,
    },
    {
      section: 'work-plans',
      title: 'Work Plans',
      value: stats?.workPlansTotal ?? 0,
      detail: `${stats?.workPlansApproved ?? 0} approved by mentors`,
      icon: ClipboardCheck,
    },
    {
      section: 'attendance',
      title: 'Attendance Records',
      value: stats?.attendanceTotal ?? 0,
      detail: `${stats?.attendancePresent ?? 0} marked present`,
      icon: CalendarCheck,
    },
    {
      section: 'evaluations',
      title: 'Company Evaluations',
      value: stats?.evaluationsTotal ?? 0,
      detail: `${stats?.resultsTotal ?? 0} final results recorded`,
      icon: Award,
    },
    {
      section: 'payments',
      title: 'Payments',
      value: stats?.paymentsTotal ?? 0,
      detail: `For ${stats?.studentsTotal ?? 0} registered students`,
      icon: CreditCard,
    },
    {
      section: 'notifications',
      title: 'Notifications',
      value: stats?.notificationsTotal ?? 0,
      detail: `${stats?.notificationsUnread ?? 0} unread for your account`,
      icon: Bell,
    },
  ];

  const visibleCards = allCards.filter((c) => allowedSections.includes(c.section));

  return (
    <div>
      <div className="page-header">
        <div>
          <div className="page-eyebrow">{meta.eyebrow}</div>
          <h1 className="page-title">{meta.title}</h1>
          <p className="page-desc">{meta.desc}</p>
        </div>
        <button type="button" className="btn" onClick={load} disabled={loading}>
          <RefreshCw size={15} />
          <span>{loading ? 'Refreshing...' : 'Refresh'}</span>
        </button>
      </div>

      {error && (
        <div className="alert alert-error" style={{ marginBottom: '1.25rem' }}>
          <span>{error}</span>
        </div>
      )}

      <div className="metrics-grid">
        {visibleCards.map((card) => {
          const Icon = card.icon;
          return (
            <button
              key={card.section}
              type="button"
              onClick={() => onNavigate(card.section)}
              className="card card-interactive"
              style={{
                textAlign: 'left',
                display: 'flex',
                flexDirection: 'column',
                justifyContent: 'space-between',
              }}
            >
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                <span style={{ fontSize: '0.8125rem', fontWeight: 500, color: 'var(--subtle)' }}>
                  {card.title}
                </span>
                <Icon size={17} color="var(--accent-ink)" />
              </div>
              <div className="metric-value tabular">{loading && !stats ? '—' : card.value}</div>
              <div className="metric-detail">{card.detail}</div>
            </button>
          );
        })}
      </div>
    </div>
  );
}
