import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import {
  LayoutDashboard,
  FileText,
  Building2,
  ClipboardCheck,
  CalendarCheck,
  Award,
  CreditCard,
  Bell,
  Users,
  Settings,
  LogOut,
  Sun,
  Moon,
  Search,
  HelpCircle,
  Menu,
  X,
  ArrowUpRight,
  GraduationCap,
} from 'lucide-react';
import { api, getStoredToken, setStoredToken } from './api';
import type { AuthenticatedUser, AuthenticationSession, HealthStatus } from './types';
import { LoginPage } from './components/LoginPage';
import { DashboardOverview } from './components/DashboardOverview';
import { ApplicationsView } from './components/ApplicationsView';
import { PlacementsView } from './components/PlacementsView';
import { WorkPlansView } from './components/WorkPlansView';
import { AttendanceView } from './components/AttendanceView';
import { EvaluationsView } from './components/EvaluationsView';
import { PaymentsView } from './components/PaymentsView';
import { NotificationsView } from './components/NotificationsView';
import { DirectoryView } from './components/DirectoryView';
import { AccountView } from './components/AccountView';

interface NavEntry {
  id: string;
  label: string;
  keywords: string;
  icon: typeof LayoutDashboard;
  group: 'menu' | 'general';
}

const NAV_ITEMS: NavEntry[] = [
  { id: 'dashboard', label: 'Dashboard', keywords: 'overview metrics home charts summary 16 weeks', icon: LayoutDashboard, group: 'menu' },
  { id: 'applications', label: 'Applications', keywords: 'apply companies opportunities pending approve reject', icon: FileText, group: 'menu' },
  { id: 'placements', label: 'Placements', keywords: 'assign company host interns 16 weeks 30 credits', icon: Building2, group: 'menu' },
  { id: 'work-plans', label: 'Work Plans', keywords: 'weekly plans feedback submissions mentor revise', icon: ClipboardCheck, group: 'menu' },
  { id: 'attendance', label: 'Attendance', keywords: 'daily log present absent late excused 5 absence rule', icon: CalendarCheck, group: 'menu' },
  { id: 'evaluations', label: 'Evaluations', keywords: 'company evaluation criteria scores results grades', icon: Award, group: 'menu' },
  { id: 'payments', label: 'Payments', keywords: 'stipend finance verify paid reference duplicate', icon: CreditCard, group: 'menu' },
  { id: 'directory', label: 'Directory', keywords: 'students companies mentors supervisors departments audit log', icon: Users, group: 'menu' },
  { id: 'notifications', label: 'Notifications', keywords: 'alerts messages inbox unread warnings', icon: Bell, group: 'general' },
  { id: 'account', label: 'Account', keywords: 'profile password settings name email', icon: Settings, group: 'general' },
];

const ROLE_SECTIONS: Record<string, string[]> = {
  DEPARTMENT: [
    'dashboard',
    'applications',
    'placements',
    'work-plans',
    'attendance',
    'evaluations',
    'payments',
    'directory',
    'notifications',
    'account',
  ],
  ADMIN: [
    'dashboard',
    'applications',
    'placements',
    'work-plans',
    'attendance',
    'evaluations',
    'payments',
    'directory',
    'notifications',
    'account',
  ],
  STUDENT: [
    'dashboard',
    'applications',
    'placements',
    'work-plans',
    'attendance',
    'evaluations',
    'payments',
    'directory',
    'notifications',
    'account',
  ],
  MENTOR: [
    'dashboard',
    'placements',
    'work-plans',
    'attendance',
    'evaluations',
    'directory',
    'notifications',
    'account',
  ],
  SUPERVISOR: [
    'dashboard',
    'placements',
    'attendance',
    'evaluations',
    'directory',
    'notifications',
    'account',
  ],
  FINANCE: [
    'dashboard',
    'payments',
    'directory',
    'notifications',
    'account',
  ],
};

const ROLE_GUIDE: Record<string, { title: string; subtitle: string; steps: { title: string; desc: string }[] }> = {
  DEPARTMENT: {
    title: 'Department Coordinator Guide',
    subtitle: 'Oversee placements, 16-week progress (30 credit hours), absences, and final results.',
    steps: [
      { title: 'Review applications & assign placements', desc: 'Approve student requests and assign host companies, academic mentors, and company supervisors.' },
      { title: 'Enforce the 5-absence failing policy', desc: 'Monitor flagged interns automatically highlighted when unexcused absences reach 5.' },
      { title: 'Receive evaluations & record results', desc: 'Review supervisor-submitted scores (100-pt rubric) and finalize 30-credit-hour grades.' },
    ],
  },
  STUDENT: {
    title: 'Student Attachment Guide',
    subtitle: 'Follow the 16-week, 30-credit-hour industrial attachment workflow.',
    steps: [
      { title: 'Apply to approved companies', desc: 'Browse open partner companies and submit applications with your motivation note.' },
      { title: 'Submit weekly work plans', desc: 'Submit plans for Weeks 1–16 to your assigned mentor and revise if feedback requests changes.' },
      { title: 'Protect your attendance standing', desc: 'Five unexcused absences trigger the institutional Grade F rule — check attendance regularly.' },
    ],
  },
  MENTOR: {
    title: 'Academic Mentor Guide',
    subtitle: 'Provide structured weekly guidance for your assigned students.',
    steps: [
      { title: 'Review submitted weekly plans', desc: 'Inspect deliverables submitted by assigned students in Work Plans.' },
      { title: 'Accept or reject with feedback', desc: 'Feedback comments are mandatory when rejecting so students know exactly what to revise.' },
      { title: 'Monitor attendance & evaluations', desc: 'Track early warning flags (3–4 absences) and company supervisor evaluation scores.' },
    ],
  },
  SUPERVISOR: {
    title: 'Company Supervisor Guide',
    subtitle: 'Supervise interns placed at your organization under the MOA.',
    steps: [
      { title: 'Record daily attendance', desc: 'Log Present, Absent, Late, or Excused for each intern assigned to your company.' },
      { title: 'Apply 5-absence policy tracking', desc: 'The system warns at 3–4 absences and automatically flags Grade F at 5 unexcused absences.' },
      { title: 'Submit scored company evaluations', desc: 'Complete the 5-criteria 100-point rubric with written strengths and improvement areas.' },
    ],
  },
  FINANCE: {
    title: 'Finance Department Guide',
    subtitle: 'Manage student stipend processing with verified, duplicate-free records.',
    steps: [
      { title: 'Initiate stipend transactions', desc: 'Select a student, enter amount and period, and assign a unique payment reference.' },
      { title: 'Verify before marking paid', desc: 'Progress payments cleanly from Pending → Verified → Paid so records remain auditable.' },
      { title: 'Automatic student notifications', desc: 'Students are notified instantly whenever their stipend status changes.' },
    ],
  },
};

function getInitials(name?: string, email?: string): string {
  const source = (name || email || 'U').trim();
  const parts = source.split(/\s+/).filter((p) => p.length > 0 && !p.endsWith('.'));
  if (parts.length >= 2) {
    return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
  }
  return source.slice(0, 2).toUpperCase();
}

export function WavePatternSvg() {
  return (
    <svg className="wave-card-svg" viewBox="0 0 320 220" preserveAspectRatio="none" aria-hidden="true">
      <defs>
        <linearGradient id="icWaveGrad1" x1="0%" y1="0%" x2="100%" y2="100%">
          <stop offset="0%" stopColor="#60a5fa" stopOpacity="0.45" />
          <stop offset="100%" stopColor="#1d5fd6" stopOpacity="0.06" />
        </linearGradient>
        <linearGradient id="icWaveGrad2" x1="100%" y1="0%" x2="0%" y2="100%">
          <stop offset="0%" stopColor="#93c5fd" stopOpacity="0.32" />
          <stop offset="100%" stopColor="#0b3b8c" stopOpacity="0.04" />
        </linearGradient>
      </defs>
      <path d="M-20 170 C 60 110, 140 210, 240 130 C 290 92, 320 105, 350 70" fill="none" stroke="url(#icWaveGrad1)" strokeWidth="2.2" />
      <path d="M-20 185 C 70 120, 150 225, 250 140 C 300 100, 325 115, 355 82" fill="none" stroke="url(#icWaveGrad2)" strokeWidth="1.6" />
      <path d="M-10 155 C 50 95, 130 190, 230 115 C 280 78, 315 92, 345 55" fill="none" stroke="url(#icWaveGrad2)" strokeWidth="1.4" />
      <path d="M-30 200 C 80 135, 170 235, 270 150 C 310 115, 335 125, 360 95" fill="none" stroke="url(#icWaveGrad1)" strokeWidth="1.8" />
      <path d="M0 110 C 85 50, 180 145, 270 65 C 305 32, 330 40, 360 18" fill="none" stroke="url(#icWaveGrad2)" strokeWidth="1.2" />
      <circle cx="275" cy="48" r="76" fill="rgba(96,165,250,0.08)" />
    </svg>
  );
}

export function App() {
  const [theme, setTheme] = useState<'light' | 'dark'>(() => {
    const saved = localStorage.getItem('internconnect_theme');
    return saved === 'dark' ? 'dark' : 'light';
  });
  const [health, setHealth] = useState<HealthStatus | null>(null);
  const [session, setSession] = useState<AuthenticationSession | null>(null);
  const [checkingSession, setCheckingSession] = useState(true);
  const [activeSection, setActiveSection] = useState('dashboard');
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [guideOpen, setGuideOpen] = useState(false);

  const [unreadCount, setUnreadCount] = useState(0);
  const [actionBadgeCount, setActionBadgeCount] = useState(0);

  const [searchQuery, setSearchQuery] = useState('');
  const [searchFocused, setSearchFocused] = useState(false);
  const searchInputRef = useRef<HTMLInputElement>(null);

  useEffect(() => {
    document.documentElement.setAttribute('data-theme', theme);
    localStorage.setItem('internconnect_theme', theme);
  }, [theme]);

  useEffect(() => {
    api.health().then(setHealth).catch(() => null);

    const token = getStoredToken();
    if (!token) {
      setCheckingSession(false);
      return;
    }

    api
      .me()
      .then((s) => setSession(s))
      .catch(() => setStoredToken(null))
      .finally(() => setCheckingSession(false));
  }, []);

  const refreshCounts = useCallback(async () => {
    if (!getStoredToken()) return;
    try {
      const stats = await api.dashboard();
      setUnreadCount(stats.notificationsUnread ?? 0);
      const r = (stats.role || '').toUpperCase();
      if (r === 'DEPARTMENT' || r === 'ADMIN') {
        setActionBadgeCount(stats.applicationsPending ?? 0);
      } else if (r === 'MENTOR') {
        setActionBadgeCount(stats.workPlansPending ?? 0);
      } else if (r === 'FINANCE') {
        setActionBadgeCount(stats.paymentsPending ?? 0);
      } else {
        setActionBadgeCount(0);
      }
    } catch {
      // Non-blocking badge refresh
    }
  }, []);

  useEffect(() => {
    if (session) {
      refreshCounts();
    }
  }, [session, activeSection, refreshCounts]);

  useEffect(() => {
    function handleKeyDown(e: KeyboardEvent) {
      if ((e.metaKey || e.ctrlKey) && e.key.toLowerCase() === 'f') {
        if (session && searchInputRef.current) {
          e.preventDefault();
          searchInputRef.current.focus();
        }
      } else if (e.key === 'Escape') {
        setGuideOpen(false);
        setSidebarOpen(false);
        setSearchFocused(false);
      }
    }
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [session]);

  function toggleTheme() {
    setTheme((prev) => (prev === 'light' ? 'dark' : 'light'));
  }

  function navigateTo(section: string) {
    setActiveSection(section);
    setSidebarOpen(false);
    setSearchFocused(false);
    setSearchQuery('');
  }

  async function handleLogout() {
    try {
      await api.logout();
    } catch {
      // Clear local session regardless
    }
    setStoredToken(null);
    setSession(null);
    setActiveSection('dashboard');
    setUnreadCount(0);
    setActionBadgeCount(0);
    setSidebarOpen(false);
  }

  function handleProfileUpdated(updatedUser: AuthenticatedUser) {
    setSession((prev) => (prev ? { ...prev, user: updatedUser } : null));
  }

  function handlePasswordChanged() {
    setStoredToken(null);
    setSession(null);
    setActiveSection('dashboard');
  }

  const user = session?.user;
  const rawRole = (user?.role || 'DEPARTMENT').toUpperCase();
  const roleKey = rawRole === 'ADMIN' ? 'DEPARTMENT' : rawRole;
  const allowedSections = ROLE_SECTIONS[roleKey] ?? ROLE_SECTIONS.DEPARTMENT;

  const visibleMenuItems = useMemo(
    () => NAV_ITEMS.filter((item) => item.group === 'menu' && allowedSections.includes(item.id)),
    [allowedSections],
  );
  const visibleGeneralItems = useMemo(
    () => NAV_ITEMS.filter((item) => item.group === 'general' && allowedSections.includes(item.id)),
    [allowedSections],
  );

  const searchMatches = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    if (!q) return [];
    return NAV_ITEMS.filter(
      (item) =>
        allowedSections.includes(item.id) &&
        (item.label.toLowerCase().includes(q) || item.keywords.toLowerCase().includes(q)),
    );
  }, [searchQuery, allowedSections]);

  if (checkingSession) {
    return (
      <div
        className="app-shell"
        style={{ alignItems: 'center', justifyContent: 'center', color: 'var(--subtle)' }}
      >
        Loading workspace...
      </div>
    );
  }

  if (!session || !user) {
    return (
      <LoginPage
        health={health}
        theme={theme}
        onToggleTheme={toggleTheme}
        onLoginSuccess={(newSession) => {
          setSession(newSession);
          setActiveSection('dashboard');
        }}
      />
    );
  }

  const currentSection = allowedSections.includes(activeSection) ? activeSection : 'dashboard';
  const guide = ROLE_GUIDE[roleKey] ?? ROLE_GUIDE.DEPARTMENT;
  const userInitials = getInitials(user.name, user.email);

  const badgeSection =
    roleKey === 'DEPARTMENT'
      ? 'applications'
      : roleKey === 'MENTOR'
        ? 'work-plans'
        : roleKey === 'FINANCE'
          ? 'payments'
          : '';

  return (
    <div className="app-shell">
      <div
        className={`sidebar-backdrop ${sidebarOpen ? 'open' : ''}`}
        onClick={() => setSidebarOpen(false)}
        aria-hidden="true"
      />

      <div className="shell-frame">
        {/* Left Navigation Sidebar */}
        <aside className={`sidebar-panel ${sidebarOpen ? 'open' : ''}`} aria-label="Main navigation">
          <div className="sidebar-top">
            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: '0.5rem' }}>
              <button
                type="button"
                className="brand-lockup"
                style={{ background: 'transparent', border: 0, padding: '0 0.35rem', cursor: 'pointer' }}
                onClick={() => navigateTo('dashboard')}
              >
                <span className="brand-icon" aria-hidden="true">
                  <GraduationCap size={19} strokeWidth={2.2} />
                </span>
                <span className="brand-wordmark">InternConnect</span>
              </button>

              {sidebarOpen && (
                <button
                  type="button"
                  className="icon-circle-btn"
                  style={{ width: '2rem', height: '2rem' }}
                  onClick={() => setSidebarOpen(false)}
                  aria-label="Close navigation menu"
                >
                  <X size={16} />
                </button>
              )}
            </div>

            <nav className="sidebar-group" aria-label="Workspace menu">
              <div className="sidebar-group-label">Menu</div>
              {visibleMenuItems.map((item) => {
                const Icon = item.icon;
                const isActive = currentSection === item.id;
                const count = item.id === badgeSection && actionBadgeCount > 0 ? actionBadgeCount : 0;
                return (
                  <button
                    key={item.id}
                    type="button"
                    className={`nav-item ${isActive ? 'active' : ''}`}
                    onClick={() => navigateTo(item.id)}
                  >
                    <span className="nav-item-left">
                      <Icon size={18} strokeWidth={isActive ? 2.1 : 1.75} />
                      <span>{item.label}</span>
                    </span>
                    {count > 0 && <span className="nav-count">{count}</span>}
                  </button>
                );
              })}
            </nav>

            <nav className="sidebar-group" aria-label="General menu">
              <div className="sidebar-group-label">General</div>
              {visibleGeneralItems.map((item) => {
                const Icon = item.icon;
                const isActive = currentSection === item.id;
                const count = item.id === 'notifications' && unreadCount > 0 ? unreadCount : 0;
                return (
                  <button
                    key={item.id}
                    type="button"
                    className={`nav-item ${isActive ? 'active' : ''}`}
                    onClick={() => navigateTo(item.id)}
                  >
                    <span className="nav-item-left">
                      <Icon size={18} strokeWidth={isActive ? 2.1 : 1.75} />
                      <span>{item.label}</span>
                    </span>
                    {count > 0 && <span className="nav-count">{count}</span>}
                  </button>
                );
              })}

              <button type="button" className="nav-item" onClick={handleLogout}>
                <span className="nav-item-left">
                  <LogOut size={18} strokeWidth={1.75} />
                  <span>Sign Out</span>
                </span>
              </button>
            </nav>
          </div>

          {/* Dark Blue Wave Card: Internship Guide & Support */}
          <div className="wave-card">
            <WavePatternSvg />
            <div className="wave-card-content">
              <span className="wave-card-icon" aria-hidden="true">
                <HelpCircle size={15} />
              </span>
              <div>
                <div className="wave-card-title">MOA & Support Guide</div>
                <p className="wave-card-desc">
                  16 weeks · 30 credit hours · 5-absence rule & {roleKey.toLowerCase()} help.
                </p>
              </div>
              <button
                type="button"
                className="wave-card-btn"
                onClick={() => {
                  setSidebarOpen(false);
                  setGuideOpen(true);
                }}
              >
                <span>Open Guide</span>
                <ArrowUpRight size={14} />
              </button>
            </div>
          </div>
        </aside>

        {/* Right Main Column */}
        <div className="main-column">
          <header className="utility-bar">
            <div className="utility-left">
              <button
                type="button"
                className="mobile-menu-btn"
                onClick={() => setSidebarOpen(true)}
                aria-label="Open navigation menu"
              >
                <Menu size={18} />
              </button>

              <div className="search-wrap">
                <Search size={16} className="search-icon" />
                <input
                  ref={searchInputRef}
                  type="text"
                  className="search-input"
                  placeholder="Search views or workflows..."
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                  onFocus={() => setSearchFocused(true)}
                  onBlur={() => setTimeout(() => setSearchFocused(false), 160)}
                  onKeyDown={(e) => {
                    if (e.key === 'Enter' && searchMatches.length > 0) {
                      navigateTo(searchMatches[0].id);
                    }
                  }}
                  aria-label="Search workspace sections"
                />
                <span className="search-kbd" aria-hidden="true">⌘F</span>

                {searchFocused && searchQuery.trim().length > 0 && (
                  <div className="search-popover" role="listbox" aria-label="Search results">
                    {searchMatches.length === 0 ? (
                      <div style={{ padding: '0.6rem 0.75rem', fontSize: '0.82rem', color: 'var(--subtle)' }}>
                        No matching sections found.
                      </div>
                    ) : (
                      searchMatches.map((match) => (
                        <button
                          key={match.id}
                          type="button"
                          className="search-result-btn"
                          onMouseDown={(e) => {
                            e.preventDefault();
                            navigateTo(match.id);
                          }}
                        >
                          <span style={{ fontWeight: 500 }}>{match.label}</span>
                          <span className="search-result-meta">Open view</span>
                        </button>
                      ))
                    )}
                  </div>
                )}
              </div>
            </div>

            <div className="utility-right">
              <button
                type="button"
                className="icon-circle-btn"
                onClick={() => navigateTo('notifications')}
                aria-label="Open notifications"
                title="Notifications"
              >
                <Bell size={17} />
                {unreadCount > 0 && <span className="icon-btn-count">{unreadCount}</span>}
              </button>

              <button
                type="button"
                className="icon-circle-btn"
                onClick={toggleTheme}
                aria-label="Toggle color theme"
                title={theme === 'light' ? 'Switch to dark mode' : 'Switch to light mode'}
              >
                {theme === 'light' ? <Moon size={17} /> : <Sun size={17} />}
              </button>

              <button
                type="button"
                className="profile-chip"
                onClick={() => navigateTo('account')}
                aria-label="Open account settings"
              >
                <span className="avatar-circle" aria-hidden="true">
                  {userInitials}
                </span>
                <span className="profile-meta">
                  <span className="profile-name">{user.name || user.email}</span>
                  <span className="profile-email">
                    {roleKey.charAt(0) + roleKey.slice(1).toLowerCase()} · {user.email}
                  </span>
                </span>
              </button>
            </div>
          </header>

          <main className="workspace-canvas">
            {currentSection === 'dashboard' && (
              <DashboardOverview
                role={roleKey}
                userName={user.name || user.email}
                allowedSections={allowedSections}
                onNavigate={navigateTo}
                onDataChanged={refreshCounts}
              />
            )}
            {currentSection === 'applications' && (
              <ApplicationsView currentUser={user} onDataChanged={refreshCounts} />
            )}
            {currentSection === 'placements' && (
              <PlacementsView currentUser={user} onDataChanged={refreshCounts} />
            )}
            {currentSection === 'work-plans' && (
              <WorkPlansView currentUser={user} onDataChanged={refreshCounts} />
            )}
            {currentSection === 'attendance' && (
              <AttendanceView currentUser={user} onDataChanged={refreshCounts} />
            )}
            {currentSection === 'evaluations' && (
              <EvaluationsView currentUser={user} onDataChanged={refreshCounts} />
            )}
            {currentSection === 'payments' && (
              <PaymentsView currentUser={user} onDataChanged={refreshCounts} />
            )}
            {currentSection === 'notifications' && (
              <NotificationsView currentUser={user} onDataChanged={refreshCounts} />
            )}
            {currentSection === 'directory' && (
              <DirectoryView currentUser={user} />
            )}
            {currentSection === 'account' && (
              <AccountView
                user={user}
                onProfileUpdated={handleProfileUpdated}
                onPasswordChanged={handlePasswordChanged}
              />
            )}
          </main>
        </div>
      </div>

      {/* MOA & Internship Support Modal */}
      {guideOpen && (
        <div
          className="modal-backdrop"
          role="dialog"
          aria-modal="true"
          aria-labelledby="guide-modal-title"
          onClick={() => setGuideOpen(false)}
        >
          <div className="modal-panel" onClick={(e) => e.stopPropagation()}>
            <div className="modal-hero">
              <WavePatternSvg />
              <div style={{ position: 'relative', zIndex: 1, display: 'flex', alignItems: 'flex-start', justifyContent: 'space-between', gap: '1rem' }}>
                <div>
                  <div style={{ fontSize: '0.75rem', fontWeight: 600, color: 'rgba(219, 234, 254, 0.9)', marginBottom: '0.25rem' }}>
                    MOA Summary · {roleKey.charAt(0) + roleKey.slice(1).toLowerCase()}
                  </div>
                  <h2 id="guide-modal-title" className="font-display" style={{ fontSize: '1.35rem', fontWeight: 600, color: '#ffffff' }}>
                    {guide.title}
                  </h2>
                  <p style={{ fontSize: '0.85rem', color: 'rgba(219, 234, 254, 0.86)', marginTop: '0.3rem' }}>
                    {guide.subtitle}
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() => setGuideOpen(false)}
                  aria-label="Close guide"
                  style={{
                    width: '2rem',
                    height: '2rem',
                    borderRadius: '9999px',
                    border: '1px solid rgba(255,255,255,0.22)',
                    background: 'rgba(255,255,255,0.12)',
                    color: '#ffffff',
                    display: 'inline-flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    flexShrink: 0,
                  }}
                >
                  <X size={16} />
                </button>
              </div>
            </div>

            <div className="modal-body">
              {guide.steps.map((step, index) => (
                <div key={step.title} className="guide-step">
                  <span className="guide-step-num">{index + 1}</span>
                  <div>
                    <div style={{ fontSize: '0.9rem', fontWeight: 600, color: 'var(--ink)' }}>
                      {step.title}
                    </div>
                    <p style={{ fontSize: '0.82rem', color: 'var(--subtle)', marginTop: '0.2rem' }}>
                      {step.desc}
                    </p>
                  </div>
                </div>
              ))}

              <div
                style={{
                  padding: '0.8rem 0.95rem',
                  borderRadius: 'var(--radius-sm)',
                  background: 'var(--blue-50)',
                  border: '1px solid var(--blue-200)',
                  fontSize: '0.82rem',
                  color: 'var(--ink-soft)',
                }}
              >
                <strong style={{ color: 'var(--accent-ink)' }}>Policy Standard:</strong>{' '}
                16 weeks (~4 months) · 30 credit hours · 5 unexcused absences trigger automatic Grade F.
                Office contact: department@internconnect.edu
              </div>
            </div>

            <div className="modal-foot">
              <button type="button" className="btn" onClick={() => setGuideOpen(false)}>
                Close
              </button>
              <button
                type="button"
                className="btn btn-primary"
                onClick={() => {
                  setGuideOpen(false);
                  navigateTo(allowedSections.includes('work-plans') ? 'work-plans' : 'payments');
                }}
              >
                <span>{allowedSections.includes('work-plans') ? 'Open Work Plans' : 'Open Payments'}</span>
                <ArrowUpRight size={15} />
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
