import type {
  Application,
  Attendance,
  AuthenticatedUser,
  AuthenticationSession,
  Company,
  CompanyEvaluation,
  CompanySupervisor,
  DashboardStats,
  DemoAccount,
  Department,
  Feedback,
  HealthStatus,
  Mentor,
  Notification,
  Payment,
  Placement,
  Result,
  Student,
  WorkPlan,
} from './types';

const TOKEN_STORAGE_KEY = 'internconnect_session_id';

export function getStoredToken(): string | null {
  return localStorage.getItem(TOKEN_STORAGE_KEY);
}

export function setStoredToken(token: string | null): void {
  if (token) {
    localStorage.setItem(TOKEN_STORAGE_KEY, token);
  } else {
    localStorage.removeItem(TOKEN_STORAGE_KEY);
  }
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = getStoredToken();
  const headers = new Headers(options.headers);
  if (!headers.has('Content-Type') && options.body) {
    headers.set('Content-Type', 'application/json');
  }
  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  const response = await fetch(path, {
    ...options,
    headers,
  });

  const text = await response.text();
  const data = text ? JSON.parse(text) : null;

  if (!response.ok) {
    const message = data?.error || `Request failed (${response.status})`;
    throw new Error(message);
  }
  return data as T;
}

export const api = {
  health: () => request<HealthStatus>('/api/health'),

  demoAccounts: () => request<DemoAccount[]>('/api/auth/demo-accounts'),

  login: (email: string, password: string) =>
    request<AuthenticationSession>('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    }),

  logout: () =>
    request<{ loggedOut: boolean }>('/api/auth/logout', { method: 'POST' }),

  me: () => request<AuthenticationSession>('/api/auth/me'),

  updateProfile: (name: string, email: string) =>
    request<AuthenticatedUser>('/api/account/profile', {
      method: 'PUT',
      body: JSON.stringify({ name, email }),
    }),

  changePassword: (currentPassword: string, newPassword: string) =>
    request<{ changed: boolean }>('/api/account/password', {
      method: 'POST',
      body: JSON.stringify({ currentPassword, newPassword }),
    }),

  dashboard: () => request<DashboardStats>('/api/dashboard'),

  // Applications
  listApplications: (status?: string) =>
    request<Application[]>(
      status && status !== 'ALL'
        ? `/api/applications?status=${encodeURIComponent(status)}`
        : '/api/applications'
    ),
  createApplication: (payload: Omit<Application, 'id'>) =>
    request<Application>('/api/applications', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  updateApplicationStatus: (id: number, status: string) =>
    request<Application>(`/api/applications/${id}`, {
      method: 'PUT',
      body: JSON.stringify({ status }),
    }),
  deleteApplication: (id: number) =>
    request<{ deleted: boolean }>(`/api/applications/${id}`, { method: 'DELETE' }),

  // Placements
  listPlacements: () => request<Placement[]>('/api/placements'),
  createPlacement: (payload: Omit<Placement, 'id'>) =>
    request<Placement>('/api/placements', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  deletePlacement: (id: number) =>
    request<{ deleted: boolean }>(`/api/placements/${id}`, { method: 'DELETE' }),

  // Work Plans & Feedback
  listWorkPlans: () => request<WorkPlan[]>('/api/work-plans'),
  createWorkPlan: (payload: Omit<WorkPlan, 'id'>) =>
    request<WorkPlan>('/api/work-plans', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  updateWorkPlanStatus: (id: number, status: string) =>
    request<WorkPlan>(`/api/work-plans/${id}`, {
      method: 'PUT',
      body: JSON.stringify({ status }),
    }),
  deleteWorkPlan: (id: number) =>
    request<{ deleted: boolean }>(`/api/work-plans/${id}`, { method: 'DELETE' }),

  listFeedback: (planId?: number) =>
    request<Feedback[]>(
      planId !== undefined ? `/api/feedback?planId=${planId}` : '/api/feedback'
    ),
  createFeedback: (payload: Omit<Feedback, 'id'>) =>
    request<Feedback>('/api/feedback', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  deleteFeedback: (id: number) =>
    request<{ deleted: boolean }>(`/api/feedback/${id}`, { method: 'DELETE' }),

  // Attendance
  listAttendance: (status?: string) =>
    request<Attendance[]>(
      status && status !== 'ALL'
        ? `/api/attendance?status=${encodeURIComponent(status)}`
        : '/api/attendance'
    ),
  createAttendance: (payload: Omit<Attendance, 'id'>) =>
    request<Attendance>('/api/attendance', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  updateAttendanceStatus: (id: number, status: string) =>
    request<Attendance>(`/api/attendance/${id}`, {
      method: 'PUT',
      body: JSON.stringify({ status }),
    }),
  deleteAttendance: (id: number) =>
    request<{ deleted: boolean }>(`/api/attendance/${id}`, { method: 'DELETE' }),

  // Evaluations & Results
  listEvaluations: () => request<CompanyEvaluation[]>('/api/evaluations'),
  createEvaluation: (payload: Omit<CompanyEvaluation, 'id'>) =>
    request<CompanyEvaluation>('/api/evaluations', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  deleteEvaluation: (id: number) =>
    request<{ deleted: boolean }>(`/api/evaluations/${id}`, { method: 'DELETE' }),

  listResults: () => request<Result[]>('/api/results'),
  createResult: (payload: Omit<Result, 'id'>) =>
    request<Result>('/api/results', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  deleteResult: (id: number) =>
    request<{ deleted: boolean }>(`/api/results/${id}`, { method: 'DELETE' }),

  // Notifications
  listNotifications: (scope: 'mine' | 'all') =>
    request<Notification[]>(`/api/notifications?scope=${scope}`),
  createNotification: (payload: { userId: number | null; message: string; status: string }) =>
    request<Notification>('/api/notifications', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  updateNotificationStatus: (id: number, status: string) =>
    request<Notification>(`/api/notifications/${id}`, {
      method: 'PUT',
      body: JSON.stringify({ status }),
    }),
  deleteNotification: (id: number) =>
    request<{ deleted: boolean }>(`/api/notifications/${id}`, { method: 'DELETE' }),

  // Payments
  listPayments: () => request<Payment[]>('/api/payments'),
  createPayment: (payload: Omit<Payment, 'id'>) =>
    request<Payment>('/api/payments', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  updatePaymentStatus: (id: number, status: string) =>
    request<Payment>(`/api/payments/${id}`, {
      method: 'PUT',
      body: JSON.stringify({ status }),
    }),
  deletePayment: (id: number) =>
    request<{ deleted: boolean }>(`/api/payments/${id}`, { method: 'DELETE' }),

  // Directory
  listStudents: () => request<Student[]>('/api/students'),
  listCompanies: () => request<Company[]>('/api/companies'),
  listMentors: () => request<Mentor[]>('/api/mentors'),
  listSupervisors: () => request<CompanySupervisor[]>('/api/supervisors'),
  listDepartments: () => request<Department[]>('/api/departments'),
};

