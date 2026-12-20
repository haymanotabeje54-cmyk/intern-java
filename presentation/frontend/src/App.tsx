import { useEffect, useState } from 'react';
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
  UserCog,
  LogOut,
  Sun,
  Moon,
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

const NAV_ITEMS = [
  { id: 'dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { id: 'applications', label: 'Applications', icon: FileText },
  { id: 'placements', label: 'Placements', icon: Building2 },
  { id: 'work-plans', label: 'Work Plans', icon: ClipboardCheck },
  { id: 'attendance', label: 'Attendance', icon: CalendarCheck },
  { id: 'evaluations', label: 'Evaluations', icon: Award },
  { id: 'payments', label: 'Payments', icon: CreditCard },
  { id: 'notifications', label: 'Notifications', icon: Bell },
  { id: 'directory', label: 'Directory', icon: Users },
  { id: 'account', label: 'Account', icon: UserCog },
];

const ROLE_SECTIONS: Record<string, string[]> = {
  ADMIN: [
    'dashboard',
    'applications',
    'placements',
    'work-plans',
    'attendance',
    'evaluations',
    'payments',
    'notifications',
    'directory',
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
    'notifications',
    'account',
  ],
  MENTOR: [
    'dashboard',
    'work-plans',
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
};

export function App() {
  const [theme, setTheme] = useState<'light' | 'dark'>('light');
  const [health, setHealth] = useState<HealthStatus | null>(null);
  const [session, setSession] = useState<AuthenticationSession | null>(null);
  const [checkingSession, setCheckingSession] = useState(true);
  const [activeSection, setActiveSection] = useState('dashboard');

  useEffect(() => {
    document.documentElement.setAttribute('data-theme', theme);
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

  function toggleTheme() {
    setTheme((prev) => (prev === 'light' ? 'dark' : 'light'));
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
  }

  function handleProfileUpdated(updatedUser: AuthenticatedUser) {
    setSession((prev) => (prev ? { ...prev, user: updatedUser } : null));
  }

  function handlePasswordChanged() {
    setStoredToken(null);
    setSession(null);
    setActiveSection('dashboard');
  }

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

  if (!session) {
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

  const user = session.user;
  const roleKey = (user.role || 'ADMIN').toUpperCase();
  const allowedSections = ROLE_SECTIONS[roleKey] ?? ROLE_SECTIONS.ADMIN;
  const visibleNavItems = NAV_ITEMS.filter((item) => allowedSections.includes(item.id));
  const currentSection = allowedSections.includes(activeSection) ? activeSection : 'dashboard';

  return (
    <div className="app-shell">
      <header className="topbar">
        <div className="topbar-inner">
          <div className="brand">
            <span className="brand-mark">IC</span>
            <div>
              <div className="brand-title">InternConnect</div>
              <div className="brand-sub">
                Welcome, {user.name || user.email}
              </div>
            </div>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '0.625rem' }}>
            <span className="badge badge-accent">{roleKey}</span>
            <button
              type="button"
              className="btn btn-sm"
              onClick={toggleTheme}
              aria-label="Toggle color theme"
            >
              {theme === 'light' ? <Moon size={15} /> : <Sun size={15} />}
              <span>{theme === 'light' ? 'Dark' : 'Light'}</span>
            </button>
            <button
              type="button"
              className="btn btn-sm btn-danger"
              onClick={handleLogout}
            >
              <LogOut size={15} />
              <span>Switch Account</span>
            </button>
          </div>
        </div>
      </header>

      <div className="workspace-grid">
        <aside className="sidebar" aria-label="Main navigation">
          <div className="sidebar-label">Navigation</div>
          {visibleNavItems.map((item) => {
            const Icon = item.icon;
            const isActive = currentSection === item.id;
            return (
              <button
                key={item.id}
                type="button"
                className={`nav-item ${isActive ? 'active' : ''}`}
                onClick={() => setActiveSection(item.id)}
              >
                <span className="nav-item-left">
                  <Icon size={16} strokeWidth={1.75} />
                  <span>{item.label}</span>
                </span>
              </button>
            );
          })}
        </aside>

        <main style={{ minWidth: 0 }}>
          {currentSection === 'dashboard' && (
            <DashboardOverview
              role={roleKey}
              allowedSections={allowedSections}
              onNavigate={setActiveSection}
            />
          )}
          {currentSection === 'applications' && <ApplicationsView />}
          {currentSection === 'placements' && <PlacementsView />}
          {currentSection === 'work-plans' && <WorkPlansView />}
          {currentSection === 'attendance' && <AttendanceView />}
          {currentSection === 'evaluations' && <EvaluationsView />}
          {currentSection === 'payments' && <PaymentsView />}
          {currentSection === 'notifications' && (
            <NotificationsView currentUser={user} />
          )}
          {currentSection === 'directory' && <DirectoryView />}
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
  );
}
