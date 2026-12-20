export interface AuthenticatedUser {
  id: number | null;
  name: string;
  email: string;
  role: string;
}

export interface AuthenticationSession {
  sessionId: string;
  createdAt: string;
  expiresAt: string;
  user: AuthenticatedUser;
}

export interface HealthStatus {
  status: string;
  databaseConnected: boolean;
  mode?: 'mysql' | 'in-memory';
  message?: string;
}

export interface DemoAccount {
  role: string;
  dashboardTitle: string;
  description: string;
  name: string;
  email: string;
  defaultPassword: string;
}

export interface DashboardStats {
  applicationsTotal: number;
  applicationsPending: number;
  applicationsApproved: number;
  placementsTotal: number;
  companiesTotal: number;
  studentsTotal: number;
  workPlansTotal: number;
  workPlansApproved: number;
  attendanceTotal: number;
  attendancePresent: number;
  evaluationsTotal: number;
  resultsTotal: number;
  paymentsTotal: number;
  notificationsTotal: number;
  notificationsUnread: number;
}

export interface Application {
  id: number;
  studentId: number;
  companyId: number;
  status: string;
  applicationDate: string;
}

export interface Placement {
  id: number;
  studentId: number;
  companyId: number;
  assignmentDate: string;
}

export interface WorkPlan {
  id: number;
  studentId: number;
  mentorId: number;
  week: number;
  file: string;
  status: string;
}

export interface Feedback {
  id: number;
  planId: number;
  mentorId: number;
  comments: string;
}

export interface Attendance {
  id: number;
  studentId: number;
  supervisorId: number;
  date: string;
  status: string;
}

export interface CompanyEvaluation {
  id: number;
  studentId: number;
  supervisorId: number;
  evaluationDate: string;
  scores: string;
  feedback: string;
}

export interface Result {
  id: number;
  studentId: number;
  resultDetails: string;
  submissionDate: string;
}

export interface Notification {
  id: number;
  userId: number;
  message: string;
  date: string;
  status: string;
}

export interface Payment {
  id: number;
  studentId: number;
  amount: number;
  date: string;
  status: string;
  reference: string;
}

export interface Student {
  id: number;
  userId: number | null;
  studentNumber: string;
  departmentId: number | null;
  phoneNumber: string | null;
  academicStatus: string | null;
}

export interface Company {
  id: number;
  name: string;
  address: string;
  contact: string;
}

export interface Mentor {
  id: number;
  userId: number | null;
}

export interface CompanySupervisor {
  id: number;
  userId: number | null;
  companyId: number | null;
}

export interface Department {
  id: number;
  name: string;
}

