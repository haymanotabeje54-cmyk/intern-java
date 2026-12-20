export type UserRole = 'DEPARTMENT' | 'STUDENT' | 'MENTOR' | 'SUPERVISOR' | 'FINANCE';

export interface AuthenticatedUser {
  id: number;
  name: string;
  email: string;
  role: UserRole | string;
  studentId?: number | null;
  mentorId?: number | null;
  supervisorId?: number | null;
  companyId?: number | null;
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
  program?: {
    durationWeeks: number;
    creditHours: number;
    maxAbsencesLimit: number;
  };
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
  role: string;
  programDurationWeeks: number;
  programCreditHours: number;
  maxAbsencesLimit: number;
  applicationsTotal: number;
  applicationsPending: number;
  applicationsApproved: number;
  placementsTotal: number;
  companiesTotal: number;
  studentsTotal: number;
  flaggedStudents: number;
  atRiskStudents: number;
  workPlansTotal: number;
  workPlansApproved: number;
  workPlansPending: number;
  workPlansRejected: number;
  attendanceTotal: number;
  attendancePresent: number;
  attendanceAbsent: number;
  evaluationsTotal: number;
  resultsTotal: number;
  paymentsTotal: number;
  paymentsPending: number;
  paymentsPaidAmount: number;
  notificationsTotal: number;
  notificationsUnread: number;
}

export interface Application {
  id: number;
  studentId: number;
  studentName?: string;
  studentNumber?: string | null;
  departmentName?: string | null;
  companyId: number;
  companyName?: string;
  companyIndustry?: string | null;
  status: string;
  applicationDate: string;
  motivation?: string;
}

export interface Placement {
  id: number;
  studentId: number;
  studentName?: string;
  studentNumber?: string | null;
  departmentName?: string | null;
  companyId: number;
  companyName?: string;
  mentorId?: number | null;
  mentorName?: string;
  supervisorId?: number | null;
  supervisorName?: string;
  assignmentDate: string;
  startDate: string;
  endDate: string;
  durationWeeks: number;
  creditHours: number;
  status: string;
  absences?: number;
  attendanceRate?: number;
  attendanceFlag?: string;
}

export interface WorkPlan {
  id: number;
  studentId: number;
  studentName?: string;
  studentNumber?: string | null;
  mentorId: number | null;
  mentorName?: string;
  week: number;
  title?: string;
  file: string;
  summary?: string;
  submittedDate?: string;
  status: string;
  feedbackCount?: number;
}

export interface Feedback {
  id: number;
  planId: number;
  mentorId: number;
  mentorName?: string;
  comments: string;
  createdAt?: string;
}

export interface Attendance {
  id: number;
  studentId: number;
  studentName?: string;
  studentNumber?: string | null;
  supervisorId: number | null;
  supervisorName?: string;
  companyId?: number | null;
  companyName?: string;
  date: string;
  status: string;
  note?: string;
  studentAbsences?: number;
  studentAttendanceFlag?: string;
}

export interface EvaluationCriteria {
  practicalSkills: number;
  workQuality: number;
  communication: number;
  conduct: number;
  punctuality: number;
}

export interface CompanyEvaluation {
  id: number;
  studentId: number;
  studentName?: string;
  studentNumber?: string | null;
  supervisorId: number | null;
  supervisorName?: string;
  companyName?: string;
  evaluationDate: string;
  criteria?: EvaluationCriteria;
  totalScore?: number;
  grade?: string;
  scores: string;
  strengths?: string;
  improvements?: string;
  feedback: string;
  status?: string;
  studentAbsences?: number;
}

export interface Result {
  id: number;
  studentId: number;
  studentName?: string;
  studentNumber?: string | null;
  departmentName?: string | null;
  companyName?: string | null;
  grade?: string;
  score?: number;
  creditHours?: number;
  ruleApplied?: string;
  resultDetails: string;
  submissionDate: string;
  absences?: number;
  attendanceFlag?: string;
}

export interface Notification {
  id: number;
  userId: number;
  recipientName?: string;
  recipientRole?: string | null;
  category?: string;
  message: string;
  date: string;
  status: string;
}

export interface Payment {
  id: number;
  studentId: number;
  studentName?: string;
  studentNumber?: string | null;
  companyName?: string | null;
  amount: number;
  period?: string;
  method?: string;
  date: string;
  status: string;
  reference: string;
  verifiedByName?: string | null;
  notes?: string;
  studentAbsences?: number;
  studentAttendanceFlag?: string;
}

export interface Student {
  id: number;
  userId: number | null;
  name?: string;
  email?: string | null;
  studentNumber: string;
  departmentId: number | null;
  departmentName?: string;
  mentorId?: number | null;
  mentorName?: string | null;
  placementId?: number | null;
  companyId?: number | null;
  companyName?: string | null;
  phoneNumber: string | null;
  academicStatus: string | null;
  absences?: number;
  attendanceRate?: number;
  attendanceFlag?: string;
}

export interface Company {
  id: number;
  name: string;
  industry?: string;
  address: string;
  contact: string;
  totalSlots?: number;
  occupiedSlots?: number;
  availableSlots?: number;
  description?: string;
  status?: string;
}

export interface Mentor {
  id: number;
  userId: number | null;
  name?: string;
  email?: string | null;
  departmentName?: string;
  assignedStudents?: number;
}

export interface CompanySupervisor {
  id: number;
  userId: number | null;
  name?: string;
  email?: string | null;
  companyId: number | null;
  companyName?: string;
  assignedInterns?: number;
}

export interface Department {
  id: number;
  name: string;
  code?: string;
}

export interface SimpleUser {
  id: number;
  name: string;
  email: string;
  role: string;
}

export interface ActivityLog {
  id: number;
  actorName: string;
  actorRole: string;
  action: string;
  entityType: string;
  entityId: number | null;
  summary: string;
  timestamp: string;
}
