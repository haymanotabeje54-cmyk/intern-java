import { useEffect, useState, type FormEvent } from 'react';
import {
  ArrowRight,
  CheckCircle2,
  Database,
  ShieldCheck,
  Sun,
  Moon,
  GraduationCap,
  BookOpen,
  Building2,
  LayoutGrid,
} from 'lucide-react';
import { api, setStoredToken } from '../api';
import type { AuthenticationSession, DemoAccount, HealthStatus } from '../types';

interface LoginPageProps {
  health: HealthStatus | null;
  theme: 'light' | 'dark';
  onToggleTheme: () => void;
  onLoginSuccess: (session: AuthenticationSession) => void;
}

const ROLE_ICON: Record<string, typeof LayoutGrid> = {
  ADMIN: LayoutGrid,
  STUDENT: GraduationCap,
  MENTOR: BookOpen,
  SUPERVISOR: Building2,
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
    <div className="app-shell">
      <header className="topbar">
        <div className="topbar-inner">
          <div className="brand">
            <span className="brand-mark">IC</span>
            <div>
              <div className="brand-title">InternConnect</div>
              <div className="brand-sub">Student Internship Management System</div>
            </div>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '0.625rem' }}>
            {health && (
              <span className={`badge ${health.databaseConnected ? 'badge-success' : 'badge-accent'}`}>
                <Database size={12} style={{ marginRight: '0.3rem' }} />
                {health.databaseConnected ? 'MySQL Connected' : 'In-Memory Demo Mode'}
              </span>
            )}
            <button
              type="button"
              className="btn btn-sm"
              onClick={onToggleTheme}
              aria-label="Toggle color theme"
            >
              {theme === 'light' ? <Moon size={15} /> : <Sun size={15} />}
              <span>{theme === 'light' ? 'Dark' : 'Light'}</span>
            </button>
          </div>
        </div>
      </header>

      <main
        style={{
          flex: 1,
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
          justifyContent: 'center',
          padding: '2.5rem 1.25rem 3.5rem',
          gap: '2.5rem',
        }}
      >
        <div
          style={{
            width: '100%',
            maxWidth: '64rem',
            display: 'grid',
            gridTemplateColumns: 'repeat(auto-fit, minmax(300px, 1fr))',
            gap: '2.5rem',
            alignItems: 'center',
          }}
        >
          {/* Editorial Intro */}
          <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
            <div className="page-eyebrow">Internship Portal</div>
            <h1
              className="font-display"
              style={{
                fontSize: 'clamp(2rem, 3.6vw, 2.75rem)',
                fontWeight: 600,
                lineHeight: 1.12,
                color: 'var(--ink)',
              }}
            >
              Manage placements, work plans, attendance, and evaluations in one place.
            </h1>
            <p style={{ color: 'var(--subtle)', fontSize: '1rem', maxWidth: '34rem' }}>
              A unified workspace for coordinators, students, academic mentors, and company
              supervisors to track every milestone from application to final evaluation.
            </p>

            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.6rem', marginTop: '0.25rem' }}>
              {[
                'Streamlined application review & company placements',
                'Weekly work plan submissions with mentor feedback',
                'Daily attendance tracking, evaluations & final results',
              ].map((item) => (
                <div
                  key={item}
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    gap: '0.55rem',
                    fontSize: '0.875rem',
                    color: 'var(--muted)',
                  }}
                >
                  <CheckCircle2 size={16} color="var(--accent-ink)" />
                  <span>{item}</span>
                </div>
              ))}
            </div>
          </div>

          {/* Sign-In Card */}
          <div className="card" style={{ padding: '2rem' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.35rem' }}>
              <ShieldCheck size={17} color="var(--accent-ink)" />
              <span className="page-eyebrow" style={{ marginBottom: 0 }}>
                Sign In
              </span>
            </div>
            <h2 className="font-display" style={{ fontSize: '1.5rem', fontWeight: 600 }}>
              Welcome back
            </h2>
            <p style={{ fontSize: '0.875rem', color: 'var(--subtle)', marginTop: '0.25rem', marginBottom: '1.5rem' }}>
              Enter your credentials or choose a default dashboard account below.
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
                  placeholder="name@example.com"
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
                style={{ width: '100%', height: '2.625rem', marginTop: '0.25rem' }}
                disabled={submitting}
              >
                <span>{submitting && !activeDemoRole ? 'Signing in...' : 'Continue to Dashboard'}</span>
                <ArrowRight size={16} />
              </button>
            </form>
          </div>
        </div>

        {/* Default Accounts per Dashboard */}
        {demoAccounts.length > 0 && (
          <section style={{ width: '100%', maxWidth: '64rem' }}>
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
              <div>
                <div className="page-eyebrow">Quick Access</div>
                <h2 className="font-display" style={{ fontSize: '1.25rem', fontWeight: 600 }}>
                  Default Accounts by Dashboard
                </h2>
              </div>
              <span style={{ fontSize: '0.8125rem', color: 'var(--subtle)' }}>
                Default password: <code className="tabular">{demoAccounts[0]?.defaultPassword}</code>
              </span>
            </div>

            <div
              style={{
                display: 'grid',
                gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))',
                gap: '1rem',
              }}
            >
              {demoAccounts.map((acc) => {
                const Icon = ROLE_ICON[acc.role] || LayoutGrid;
                const isLoadingThis = submitting && activeDemoRole === acc.role;
                return (
                  <div
                    key={acc.role}
                    className="card card-interactive"
                    style={{
                      display: 'flex',
                      flexDirection: 'column',
                      justifyContent: 'space-between',
                      gap: '1rem',
                    }}
                  >
                    <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
                      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                        <span className="badge badge-accent">{acc.role}</span>
                        <Icon size={17} color="var(--accent-ink)" />
                      </div>
                      <div>
                        <h3 className="font-display" style={{ fontSize: '1rem', fontWeight: 600 }}>
                          {acc.dashboardTitle}
                        </h3>
                        <p style={{ fontSize: '0.8125rem', color: 'var(--subtle)', marginTop: '0.25rem' }}>
                          {acc.description}
                        </p>
                      </div>
                      <div
                        style={{
                          padding: '0.5rem 0.65rem',
                          borderRadius: 'var(--radius-sm)',
                          background: 'var(--surface-subtle)',
                          border: '1px solid var(--hairline)',
                          fontSize: '0.78rem',
                          color: 'var(--muted)',
                        }}
                      >
                        <div style={{ fontWeight: 600 }}>{acc.name}</div>
                        <div className="tabular" style={{ color: 'var(--subtle)' }}>{acc.email}</div>
                      </div>
                    </div>

                    <button
                      type="button"
                      className="btn btn-primary"
                      style={{ width: '100%' }}
                      disabled={submitting}
                      onClick={() => handleContinueWithDemo(acc)}
                    >
                      <span>{isLoadingThis ? 'Signing in...' : `Continue as ${acc.role.charAt(0) + acc.role.slice(1).toLowerCase()}`}</span>
                      <ArrowRight size={15} />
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
