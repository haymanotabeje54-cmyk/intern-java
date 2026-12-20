import { useEffect, useState, type FormEvent } from 'react';
import {
  ArrowRight,
  CheckCircle2,
  ShieldCheck,
  Sun,
  Moon,
  GraduationCap,
  BookOpen,
  Building2,
  LayoutGrid,
  Wallet,
} from 'lucide-react';
import { api, setStoredToken } from '../api';
import { WavePatternSvg } from '../App';
import type { AuthenticationSession, DemoAccount, HealthStatus } from '../types';

interface LoginPageProps {
  health: HealthStatus | null;
  theme: 'light' | 'dark';
  onToggleTheme: () => void;
  onLoginSuccess: (session: AuthenticationSession) => void;
}

const ROLE_ICON: Record<string, typeof LayoutGrid> = {
  DEPARTMENT: LayoutGrid,
  ADMIN: LayoutGrid,
  STUDENT: GraduationCap,
  MENTOR: BookOpen,
  SUPERVISOR: Building2,
  FINANCE: Wallet,
};

export function LoginPage({
  health,
  theme,
  onToggleTheme,
  onLoginSuccess,
}: LoginPageProps) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [activeDemoRole, setActiveDemoRole] = useState<string | null>(null);
  const [demoAccounts, setDemoAccounts] = useState<DemoAccount[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api.demoAccounts().then(setDemoAccounts).catch(() => null);
  }, []);

  async function signIn(targetEmail: string, targetPassword: string, demoRole?: string) {
    setError(null);
    setSubmitting(true);
    setActiveDemoRole(demoRole ?? null);
    try {
      const session = await api.login(targetEmail.trim(), targetPassword);
      setStoredToken(session.sessionId);
      onLoginSuccess(session);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to sign in.');
    } finally {
      setSubmitting(false);
      setActiveDemoRole(null);
    }
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!email.trim() || !password) {
      setError('Enter your email and password.');
      return;
    }
    await signIn(email, password);
  }

  function handleContinueWithDemo(account: DemoAccount) {
    setEmail(account.email);
    setPassword(account.defaultPassword);
    signIn(account.email, account.defaultPassword, account.role);
  }

  return (
    <div className="login-shell">
      <header className="login-topbar">
        <div className="brand-lockup" style={{ padding: 0 }}>
          <span className="brand-icon" aria-hidden="true">
            <GraduationCap size={19} strokeWidth={2.2} />
          </span>
          <span className="brand-wordmark">InternConnect</span>
        </div>

        <div style={{ display: 'flex', alignItems: 'center', gap: '0.625rem' }}>
          <span style={{ fontSize: '0.8rem', color: 'var(--subtle)' }}>
            {health?.program
              ? `${health.program.durationWeeks} weeks · ${health.program.creditHours} credit hours`
              : 'Industrial Attachment System'}
          </span>
          <button
            type="button"
            className="icon-circle-btn"
            onClick={onToggleTheme}
            aria-label="Toggle color theme"
            title={theme === 'light' ? 'Switch to dark mode' : 'Switch to light mode'}
          >
            {theme === 'light' ? <Moon size={16} /> : <Sun size={16} />}
          </button>
        </div>
      </header>

      <main className="login-main">
        <div className="login-split">
          <div className="login-hero-panel">
            <WavePatternSvg />
            <div style={{ position: 'relative', zIndex: 1, display: 'flex', flexDirection: 'column', gap: '1.15rem' }}>
              <span style={{ fontSize: '0.78rem', fontWeight: 600, color: 'rgba(191, 219, 254, 0.92)' }}>
                Student Industrial Attachment & Work Placement System
              </span>
              <h1 className="login-hero-title">
                Manage placements, weekly plans, attendance, evaluations, and stipends in one platform.
              </h1>
              <p className="login-hero-copy">
                Built around the 16-week, 30-credit-hour attachment workflow connecting students,
                departments, academic mentors, company supervisors, and finance officers.
              </p>
            </div>

            <div className="login-feature-list" style={{ position: 'relative', zIndex: 1 }}>
              {[
                'Role-based portals for all 5 SRS actors with real access control',
                'Automatic 5-absence failing rule alerts & scored 100-pt company evaluations',
                'Verified stipend payments with unique reference enforcement & audit logs',
              ].map((item) => (
                <div key={item} className="login-feature-item">
                  <CheckCircle2 size={17} color="#93c5fd" />
                  <span>{item}</span>
                </div>
              ))}
            </div>
          </div>

          <div className="login-form-card">
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.45rem', color: 'var(--accent-ink)', marginBottom: '0.4rem' }}>
              <ShieldCheck size={17} />
              <span style={{ fontSize: '0.78rem', fontWeight: 600 }}>Sign In</span>
            </div>

            <h2 className="font-display" style={{ fontSize: '1.65rem', fontWeight: 600, color: 'var(--ink)' }}>
              Welcome back
            </h2>
            <p style={{ fontSize: '0.875rem', color: 'var(--subtle)', marginTop: '0.25rem', marginBottom: '1.5rem' }}>
              Enter your credentials or open one of the 5 role portals below.
            </p>

            <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
              <div className="field">
                <label className="field-label" htmlFor="login-email">
                  Email address
                </label>
                <input
                  id="login-email"
                  type="email"
                  className="input"
                  placeholder="name@internconnect.edu"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  autoComplete="email"
                  required
                />
              </div>

              <div className="field">
                <label className="field-label" htmlFor="login-password">
                  Password
                </label>
                <input
                  id="login-password"
                  type="password"
                  className="input"
                  placeholder="Enter your password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  autoComplete="current-password"
                  required
                />
              </div>

              {error && (
                <div className="alert alert-error">
                  <span>{error}</span>
                </div>
              )}

              <button
                type="submit"
                className="btn btn-primary"
                style={{ width: '100%', height: '2.75rem', marginTop: '0.25rem' }}
                disabled={submitting}
              >
                <span>{submitting && !activeDemoRole ? 'Signing in...' : 'Continue to Portal'}</span>
                <ArrowRight size={16} />
              </button>
            </form>
          </div>
        </div>

        {/* 5 Role Quick Access Cards */}
        {demoAccounts.length > 0 && (
          <section>
            <div
              style={{
                display: 'flex',
                alignItems: 'baseline',
                justifyContent: 'space-between',
                flexWrap: 'wrap',
                gap: '0.5rem',
                marginBottom: '0.875rem',
              }}
            >
              <h2 className="font-display" style={{ fontSize: '1.15rem', fontWeight: 600, color: 'var(--ink)' }}>
                Quick Access — 5 System Actor Portals
              </h2>
              <span style={{ fontSize: '0.8rem', color: 'var(--subtle)' }}>
                Default password: <code className="tabular">{demoAccounts[0]?.defaultPassword}</code>
              </span>
            </div>

            <div
              style={{
                display: 'grid',
                gridTemplateColumns: 'repeat(auto-fit, minmax(210px, 1fr))',
                gap: '0.9rem',
              }}
            >
              {demoAccounts.map((acc) => {
                const Icon = ROLE_ICON[acc.role] || LayoutGrid;
                const isLoadingThis = submitting && activeDemoRole === acc.role;
                const roleLabel = acc.role.charAt(0) + acc.role.slice(1).toLowerCase();
                return (
                  <div key={acc.role} className="demo-card">
                    <div style={{ display: 'flex', flexDirection: 'column', gap: '0.55rem' }}>
                      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                        <span className="milestone-icon" aria-hidden="true">
                          <Icon size={16} />
                        </span>
                        <span style={{ fontSize: '0.73rem', fontWeight: 600, color: 'var(--accent-ink)' }}>
                          {roleLabel}
                        </span>
                      </div>

                      <div>
                        <h3 className="font-display" style={{ fontSize: '0.96rem', fontWeight: 600, color: 'var(--ink)' }}>
                          {acc.dashboardTitle}
                        </h3>
                        <p style={{ fontSize: '0.77rem', color: 'var(--subtle)', marginTop: '0.22rem' }}>
                          {acc.description}
                        </p>
                      </div>

                      <div style={{ fontSize: '0.75rem', color: 'var(--muted)' }}>
                        <div style={{ fontWeight: 600 }}>{acc.name}</div>
                        <div className="tabular" style={{ color: 'var(--subtle)', overflow: 'hidden', textOverflow: 'ellipsis' }}>
                          {acc.email}
                        </div>
                      </div>
                    </div>

                    <button
                      type="button"
                      className="btn btn-primary"
                      style={{ width: '100%', height: '2.3rem', fontSize: '0.8rem' }}
                      disabled={submitting}
                      onClick={() => handleContinueWithDemo(acc)}
                    >
                      <span>{isLoadingThis ? 'Signing in...' : `Open ${roleLabel}`}</span>
                      <ArrowRight size={14} />
                    </button>
                  </div>
                );
              })}
            </div>
          </section>
        )}
      </main>
    </div>
  );
}
