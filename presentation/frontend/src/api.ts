import type {
  ActivityLog,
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
  EvaluationCriteria,
  Feedback,
  HealthStatus,
  Mentor,
  Notification,
  Payment,
  Placement,
  Result,
  SimpleUser,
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
  logout: () => request<{ loggedOut: boolean }>('/api/auth/logout', { method: 'POST' }),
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
        : '/api/applications',
    ),
  createApplication: (payload: { companyId: number; studentId?: number; motivation?: string }) =>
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
  createPlacement: (payload: {
    studentId: number;
    companyId: number;
    mentorId?: number | null;
    supervisorId?: number | null;
    startDate?: string;
  }) =>
    request<Placement>('/api/placements', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  deletePlacement: (id: number) =>
    request<{ deleted: boolean }>(`/api/placements/${id}`, { method: 'DELETE' }),

  // Work Plans & Feedback
  listWorkPlans: () => request<WorkPlan[]>('/api/work-plans'),
  createWorkPlan: (payload: {
    week: number;
    title: string;
    file: string;
    summary: string;
    studentId?: number;
  }) =>
    request<WorkPlan>('/api/work-plans', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  reviewWorkPlan: (id: number, status: string, comment?: string) =>
    request<WorkPlan>(`/api/work-plans/${id}`, {
      method: 'PUT',
      body: JSON.stringify({ status, comment }),
    }),
  resubmitWorkPlan: (id: number, payload: { title?: string; file?: string; summary?: string }) =>
    request<WorkPlan>(`/api/work-plans/${id}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    }),
  deleteWorkPlan: (id: number) =>
    request<{ deleted: boolean }>(`/api/work-plans/${id}`, { method: 'DELETE' }),

  listFeedback: (planId?: number) =>
    request<Feedback[]>(planId !== undefined ? `/api/feedback?planId=${planId}` : '/api/feedback'),
  createFeedback: (payload: { planId: number; comments: string }) =>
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
        : '/api/attendance',
    ),
  createAttendance: (payload: { studentId: number; date: string; status: string; note?: string }) =>
    request<Attendance>('/api/attendance', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  updateAttendanceStatus: (id: number, status: string, note?: string) =>
    request<Attendance>(`/api/attendance/${id}`, {
      method: 'PUT',
      body: JSON.stringify({ status, note }),
    }),
  deleteAttendance: (id: number) =>
    request<{ deleted: boolean }>(`/api/attendance/${id}`, { method: 'DELETE' }),

  // Structured Company Evaluations & Results
  listEvaluations: () => request<CompanyEvaluation[]>('/api/evaluations'),
  createEvaluation: (payload: {
    studentId: number;
    criteria: EvaluationCriteria;
    strengths: string;
    improvements: string;
    feedback?: string;
  }) =>
    request<CompanyEvaluation>('/api/evaluations', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  deleteEvaluation: (id: number) =>
    request<{ deleted: boolean }>(`/api/evaluations/${id}`, { method: 'DELETE' }),

  listResults: () => request<Result[]>('/api/results'),
  createResult: (payload: { studentId: number; score: number; grade?: string; resultDetails?: string }) =>
    request<Result>('/api/results', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  deleteResult: (id: number) =>
    request<{ deleted: boolean }>(`/api/results/${id}`, { method: 'DELETE' }),

  // Notifications
  listNotifications: (scope: 'mine' | 'all') =>
    request<Notification[]>(`/api/notifications?scope=${scope}`),
  createNotification: (payload: { userId: number; message: string }) =>
    request<Notification>('/api/notifications', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  updateNotificationStatus: (id: number, status: string) =>
    request<Notification>(`/api/notifications/${id}`, {
      method: 'PUT',
      body: JSON.stringify({ status }),
    }),
  markAllNotificationsRead: () =>
    request<{ updated: number }>('/api/notifications/mark-all-read', { method: 'POST' }),
  deleteNotification: (id: number) =>
    request<{ deleted: boolean }>(`/api/notifications/${id}`, { method: 'DELETE' }),

  // Finance & Payments
  listPayments: () => request<Payment[]>('/api/payments'),
  createPayment: (payload: {
    studentId: number;
    amount: number;
    period: string;
    method: string;
    reference: string;
    notes?: string;
  }) =>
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

  // Directory & Audit Logs
  listStudents: () => request<Student[]>('/api/students'),
  listCompanies: () => request<Company[]>('/api/companies'),
  createCompany: (payload: {
    name: string;
    industry: string;
    address: string;
    contact: string;
    totalSlots: number;
    description: string;
  }) =>
    request<Company>('/api/companies', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  listMentors: () => request<Mentor[]>('/api/mentors'),
  listSupervisors: () => request<CompanySupervisor[]>('/api/supervisors'),
  listDepartments: () => request<Department[]>('/api/departments'),
  listUsers: () => request<SimpleUser[]>('/api/users'),
  listActivityLogs: () => request<ActivityLog[]>('/api/activity-logs'),
};
