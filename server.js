import crypto from 'node:crypto';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import bcrypt from 'bcryptjs';
import express from 'express';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const PORT = Number.parseInt(process.env.PORT || '3000', 10);
const HOST = '0.0.0.0';
const DEFAULT_PASSWORD = process.env.DEFAULT_DEMO_PASSWORD || 'Demo@1234';
const SESSION_TTL_MS = 24 * 60 * 60 * 1000;
const STATIC_ROOT = path.join(__dirname, 'presentation', 'frontend', 'dist');

// SRS Program Constants (FR-51, Business Rule 8 & 10)
const PROGRAM_DURATION_WEEKS = 16;
const PROGRAM_CREDIT_HOURS = 30;
const MAX_ABSENCES_FAIL_LIMIT = 5;
const ABSENCE_WARNING_THRESHOLD = 3;

const DEFAULT_ACCOUNTS = [
  {
    role: 'DEPARTMENT',
    dashboardTitle: 'Department Portal',
    description:
      'Manage applications, assign students to companies (16 wks / 30 cr), monitor absences, receive results, and audit logs.',
    name: 'Dr. Selamawit Tesfaye',
    email: 'department@internconnect.edu',
  },
  {
    role: 'STUDENT',
    dashboardTitle: 'Student Portal',
    description:
      'Browse open opportunities, apply, submit weekly work plans, track attendance & absences, and view evaluations and stipends.',
    name: 'Abebe Kebede',
    email: 'student@internconnect.edu',
  },
  {
    role: 'MENTOR',
    dashboardTitle: 'Academic Mentor Portal',
    description:
      'Review assigned students’ weekly work plans, accept or request revisions with feedback, and monitor progress.',
    name: 'Prof. Dawit Mekonnen',
    email: 'mentor@internconnect.edu',
  },
  {
    role: 'SUPERVISOR',
    dashboardTitle: 'Company Supervisor Portal',
    description:
      'Monitor placed interns, record daily attendance (5-absence rule enforced), and submit scored evaluations.',
    name: 'Sara Hailu',
    email: 'supervisor@internconnect.edu',
  },
  {
    role: 'FINANCE',
    dashboardTitle: 'Finance Portal',
    description:
      'Process student stipend payments, enforce unique references, verify transactions, and notify students.',
    name: 'Bereket Wolde',
    email: 'finance@internconnect.edu',
  },
];

class ApiError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

class InMemoryStore {
  constructor() {
    this.sequences = new Map();
    this.users = [];
    this.departments = [];
    this.companies = [];
    this.students = [];
    this.mentors = [];
    this.supervisors = [];
    this.applications = [];
    this.placements = [];
    this.workPlans = [];
    this.feedback = [];
    this.attendance = [];
    this.evaluations = [];
    this.results = [];
    this.payments = [];
    this.notifications = [];
    this.activityLogs = [];
    this.sessions = new Map();
  }

  nextId(key) {
    const next = (this.sequences.get(key) || 0) + 1;
    this.sequences.set(key, next);
    return next;
  }
}

function todayDateString(offsetDays = 0) {
  const date = new Date();
  date.setUTCDate(date.getUTCDate() + offsetDays);
  return date.toISOString().slice(0, 10);
}

function addDays(dateStr, days) {
  const d = new Date(`${dateStr}T00:00:00Z`);
  if (Number.isNaN(d.getTime())) return todayDateString(days);
  d.setUTCDate(d.getUTCDate() + days);
  return d.toISOString().slice(0, 10);
}

function nowDateTimeString() {
  return new Date().toISOString().slice(0, 19);
}

function asString(value) {
  if (value === undefined || value === null) return null;
  const s = String(value).trim();
  return s.length > 0 ? s : null;
}

function asNumberId(value, fieldName = 'id') {
  if (value === undefined || value === null || value === '') return null;
  const n = Number(value);
  if (!Number.isFinite(n) || !Number.isInteger(n) || n <= 0) {
    throw new ApiError(400, `Please select a valid ${fieldName}.`);
  }
  return n;
}

function asInteger(value, fieldName = 'value') {
  if (value === undefined || value === null || value === '') return null;
  const n = Number.parseInt(String(value), 10);
  if (!Number.isFinite(n)) {
    throw new ApiError(400, `Invalid integer value for ${fieldName}.`);
  }
  return n;
}

function asBoundedScore(value, max, label) {
  const n = Number(value);
  if (!Number.isFinite(n) || n < 0 || n > max) {
    throw new ApiError(400, `${label} must be between 0 and ${max}.`);
  }
  return Math.round(n * 10) / 10;
}

function asAmount(value) {
  if (value === undefined || value === null || value === '') return null;
  const n = Number(value);
  if (!Number.isFinite(n) || n <= 0) {
    throw new ApiError(400, 'Payment amount must be greater than zero.');
  }
  return Math.round(n * 100) / 100;
}

function parseRouteId(raw) {
  if (!/^\d+$/.test(raw)) {
    throw new ApiError(400, `Invalid numeric ID: ${raw}`);
  }
  return Number.parseInt(raw, 10);
}

function isValidEmail(email) {
  return (
    typeof email === 'string' &&
    email.trim().length > 0 &&
    /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim())
  );
}

function letterGradeFromScore(total) {
  if (total >= 90) return 'A+';
  if (total >= 85) return 'A';
  if (total >= 80) return 'A-';
  if (total >= 75) return 'B+';
  if (total >= 70) return 'B';
  if (total >= 65) return 'B-';
  if (total >= 60) return 'C+';
  if (total >= 50) return 'C';
  return 'F';
}

function normalizeRole(role) {
  const r = (role || '').toUpperCase();
  if (r === 'ADMIN') return 'DEPARTMENT';
  return r;
}

const db = new InMemoryStore();

// Helper lookups & enrichment
function userById(id) {
  return db.users.find((u) => u.id === id) || null;
}
function deptById(id) {
  return db.departments.find((d) => d.id === id) || null;
}
function companyById(id) {
  return db.companies.find((c) => c.id === id) || null;
}
function studentById(id) {
  return db.students.find((s) => s.id === id) || null;
}
function studentByUserId(userId) {
  return db.students.find((s) => s.userId === userId) || null;
}
function mentorById(id) {
  return db.mentors.find((m) => m.id === id) || null;
}
function mentorByUserId(userId) {
  return db.mentors.find((m) => m.userId === userId) || null;
}
function supervisorById(id) {
  return db.supervisors.find((s) => s.id === id) || null;
}
function supervisorByUserId(userId) {
  return db.supervisors.find((s) => s.userId === userId) || null;
}
function activePlacementForStudent(studentId) {
  return (
    db.placements
      .filter((p) => p.studentId === studentId && p.status !== 'TERMINATED')
      .sort((a, b) => b.id - a.id)[0] || null
  );
}

function studentAttendanceStats(studentId) {
  const records = db.attendance.filter((a) => a.studentId === studentId);
  const present = records.filter((a) => a.status === 'PRESENT').length;
  const absent = records.filter((a) => a.status === 'ABSENT').length;
  const late = records.filter((a) => a.status === 'LATE').length;
  const excused = records.filter((a) => a.status === 'EXCUSED').length;
  const total = records.length;
  const attendanceRate = total > 0 ? Math.round(((present + late) / total) * 100) : 100;
  const failedByAbsence = absent >= MAX_ABSENCES_FAIL_LIMIT;
  const warningByAbsence = !failedByAbsence && absent >= ABSENCE_WARNING_THRESHOLD;
  return {
    total,
    present,
    absent,
    late,
    excused,
    attendanceRate,
    failedByAbsence,
    warningByAbsence,
    statusFlag: failedByAbsence
      ? 'FAILED_ABSENCE_RULE'
      : warningByAbsence
        ? 'AT_RISK'
        : 'GOOD_STANDING',
  };
}

function companyOccupancy(companyId) {
  return db.placements.filter((p) => p.companyId === companyId && p.status === 'ACTIVE').length;
}

function safeUser(user) {
  const student = studentByUserId(user.id);
  const mentor = mentorByUserId(user.id);
  const supervisor = supervisorByUserId(user.id);
  return {
    id: user.id,
    name: user.name,
    email: user.email,
    role: user.role,
    studentId: student?.id ?? null,
    mentorId: mentor?.id ?? null,
    supervisorId: supervisor?.id ?? null,
    companyId: supervisor?.companyId ?? null,
  };
}

function formatSession(session) {
  return {
    sessionId: session.sessionId,
    createdAt: session.createdAt,
    expiresAt: session.expiresAt,
    user: safeUser(session.user),
  };
}

function pushNotification(userId, message, category = 'GENERAL') {
  if (!userId || !message) return null;
  const notif = {
    id: db.nextId('notifications'),
    userId,
    message,
    category,
    date: nowDateTimeString(),
    status: 'UNREAD',
  };
  db.notifications.push(notif);
  return notif;
}

function notifyRole(role, message, category = 'GENERAL') {
  const targetRole = normalizeRole(role);
  for (const u of db.users) {
    if (normalizeRole(u.role) === targetRole) {
      pushNotification(u.id, message, category);
    }
  }
}

function logActivity(actorUser, action, entityType, entityId, summary) {
  const entry = {
    id: db.nextId('activityLogs'),
    actorUserId: actorUser?.id ?? null,
    actorName: actorUser?.name ?? 'System',
    actorRole: actorUser?.role ?? 'SYSTEM',
    action,
    entityType,
    entityId: entityId ?? null,
    summary,
    timestamp: nowDateTimeString(),
  };
  db.activityLogs.push(entry);
  return entry;
}

// Enriched DTO builders
function enrichCompany(c) {
  const occupiedSlots = companyOccupancy(c.id);
  const totalSlots = c.totalSlots ?? 4;
  return {
    ...c,
    totalSlots,
    occupiedSlots,
    availableSlots: Math.max(0, totalSlots - occupiedSlots),
  };
}

function enrichStudent(s) {
  const user = userById(s.userId);
  const dept = deptById(s.departmentId);
  const placement = activePlacementForStudent(s.id);
  const company = placement ? companyById(placement.companyId) : null;
  const mentor = placement?.mentorId ? mentorById(placement.mentorId) : s.mentorId ? mentorById(s.mentorId) : null;
  const mentorUser = mentor ? userById(mentor.userId) : null;
  const attStats = studentAttendanceStats(s.id);
  return {
    ...s,
    name: user?.name ?? s.studentNumber,
    email: user?.email ?? null,
    departmentName: dept?.name ?? 'Unassigned',
    placementId: placement?.id ?? null,
    companyId: company?.id ?? null,
    companyName: company?.name ?? null,
    mentorId: mentor?.id ?? null,
    mentorName: mentorUser?.name ?? null,
    absences: attStats.absent,
    attendanceRate: attStats.attendanceRate,
    attendanceFlag: attStats.statusFlag,
    academicStatus: attStats.failedByAbsence ? 'FAILED_ABSENCE' : s.academicStatus,
  };
}

function enrichMentor(m) {
  const user = userById(m.userId);
  const dept = deptById(m.departmentId);
  const assignedCount = db.placements.filter((p) => p.mentorId === m.id && p.status === 'ACTIVE').length;
  return {
    ...m,
    name: user?.name ?? `Mentor #${m.id}`,
    email: user?.email ?? null,
    departmentName: dept?.name ?? 'General',
    assignedStudents: assignedCount,
  };
}

function enrichSupervisor(sup) {
  const user = userById(sup.userId);
  const company = companyById(sup.companyId);
  const internCount = db.placements.filter((p) => p.supervisorId === sup.id && p.status === 'ACTIVE').length;
  return {
    ...sup,
    name: user?.name ?? `Supervisor #${sup.id}`,
    email: user?.email ?? null,
    companyName: company?.name ?? 'Unassigned',
    assignedInterns: internCount,
  };
}

function enrichApplication(a) {
  const student = studentById(a.studentId);
  const stuUser = student ? userById(student.userId) : null;
  const dept = student ? deptById(student.departmentId) : null;
  const company = companyById(a.companyId);
  return {
    ...a,
    studentName: stuUser?.name ?? student?.studentNumber ?? `Student #${a.studentId}`,
    studentNumber: student?.studentNumber ?? null,
    departmentName: dept?.name ?? null,
    companyName: company?.name ?? `Company #${a.companyId}`,
    companyIndustry: company?.industry ?? null,
  };
}

function enrichPlacement(p) {
  const student = studentById(p.studentId);
  const stuUser = student ? userById(student.userId) : null;
  const dept = student ? deptById(student.departmentId) : null;
  const company = companyById(p.companyId);
  const mentor = p.mentorId ? mentorById(p.mentorId) : null;
  const mentorUser = mentor ? userById(mentor.userId) : null;
  const supervisor = p.supervisorId ? supervisorById(p.supervisorId) : null;
  const supUser = supervisor ? userById(supervisor.userId) : null;
  const attStats = studentAttendanceStats(p.studentId);
  return {
    ...p,
    studentName: stuUser?.name ?? student?.studentNumber ?? `Student #${p.studentId}`,
    studentNumber: student?.studentNumber ?? null,
    departmentName: dept?.name ?? null,
    companyName: company?.name ?? `Company #${p.companyId}`,
    mentorName: mentorUser?.name ?? 'Unassigned',
    supervisorName: supUser?.name ?? 'Unassigned',
    absences: attStats.absent,
    attendanceRate: attStats.attendanceRate,
    attendanceFlag: attStats.statusFlag,
  };
}

function enrichWorkPlan(wp) {
  const student = studentById(wp.studentId);
  const stuUser = student ? userById(student.userId) : null;
  const mentor = wp.mentorId ? mentorById(wp.mentorId) : null;
  const mentorUser = mentor ? userById(mentor.userId) : null;
  const feedbackCount = db.feedback.filter((f) => f.planId === wp.id).length;
  return {
    ...wp,
    studentName: stuUser?.name ?? student?.studentNumber ?? `Student #${wp.studentId}`,
    studentNumber: student?.studentNumber ?? null,
    mentorName: mentorUser?.name ?? 'Unassigned',
    feedbackCount,
  };
}

function enrichFeedback(f) {
  const mentor = f.mentorId ? mentorById(f.mentorId) : null;
  const mentorUser = mentor ? userById(mentor.userId) : null;
  return {
    ...f,
    mentorName: mentorUser?.name ?? `Mentor #${f.mentorId}`,
  };
}

function enrichAttendance(a) {
  const student = studentById(a.studentId);
  const stuUser = student ? userById(student.userId) : null;
  const supervisor = a.supervisorId ? supervisorById(a.supervisorId) : null;
  const supUser = supervisor ? userById(supervisor.userId) : null;
  const company = a.companyId ? companyById(a.companyId) : supervisor ? companyById(supervisor.companyId) : null;
  const attStats = studentAttendanceStats(a.studentId);
  return {
    ...a,
    studentName: stuUser?.name ?? student?.studentNumber ?? `Student #${a.studentId}`,
    studentNumber: student?.studentNumber ?? null,
    supervisorName: supUser?.name ?? 'Supervisor',
    companyName: company?.name ?? 'Assigned Company',
    studentAbsences: attStats.absent,
    studentAttendanceFlag: attStats.statusFlag,
  };
}

function enrichEvaluation(ev) {
  const student = studentById(ev.studentId);
  const stuUser = student ? userById(student.userId) : null;
  const supervisor = ev.supervisorId ? supervisorById(ev.supervisorId) : null;
  const supUser = supervisor ? userById(supervisor.userId) : null;
  const company = supervisor ? companyById(supervisor.companyId) : null;
  const attStats = studentAttendanceStats(ev.studentId);
  return {
    ...ev,
    studentName: stuUser?.name ?? student?.studentNumber ?? `Student #${ev.studentId}`,
    studentNumber: student?.studentNumber ?? null,
    supervisorName: supUser?.name ?? 'Supervisor',
    companyName: company?.name ?? 'Host Company',
    studentAbsences: attStats.absent,
  };
}

function enrichResult(r) {
  const student = studentById(r.studentId);
  const stuUser = student ? userById(student.userId) : null;
  const dept = student ? deptById(student.departmentId) : null;
  const placement = activePlacementForStudent(r.studentId);
  const company = placement ? companyById(placement.companyId) : null;
  const attStats = studentAttendanceStats(r.studentId);
  return {
    ...r,
    studentName: stuUser?.name ?? student?.studentNumber ?? `Student #${r.studentId}`,
    studentNumber: student?.studentNumber ?? null,
    departmentName: dept?.name ?? null,
    companyName: company?.name ?? null,
    absences: attStats.absent,
    attendanceFlag: attStats.statusFlag,
  };
}

function enrichPayment(p) {
  const student = studentById(p.studentId);
  const stuUser = student ? userById(student.userId) : null;
  const placement = activePlacementForStudent(p.studentId);
  const company = placement ? companyById(placement.companyId) : null;
  const verifiedByUser = p.verifiedByUserId ? userById(p.verifiedByUserId) : null;
  const attStats = studentAttendanceStats(p.studentId);
  return {
    ...p,
    studentName: stuUser?.name ?? student?.studentNumber ?? `Student #${p.studentId}`,
    studentNumber: student?.studentNumber ?? null,
    companyName: company?.name ?? null,
    verifiedByName: verifiedByUser?.name ?? null,
    studentAbsences: attStats.absent,
    studentAttendanceFlag: attStats.statusFlag,
  };
}

function enrichNotification(n) {
  const recipient = userById(n.userId);
  return {
    ...n,
    recipientName: recipient?.name ?? 'User',
    recipientRole: recipient?.role ?? null,
  };
}

function enforceAbsencePolicy(studentId, actorUser) {
  const stats = studentAttendanceStats(studentId);
  const student = studentById(studentId);
  if (!student) return stats;
  const stuUser = userById(student.userId);
  const stuName = stuUser?.name ?? student.studentNumber;
  const placement = activePlacementForStudent(studentId);

  if (stats.failedByAbsence) {
    student.academicStatus = 'FAILED_ABSENCE';

    // Automatically ensure a failing result record reflects the SRS 5-absence rule (FR-50, Business Rule 10)
    const existingFail = db.results.find(
      (r) => r.studentId === studentId && r.ruleApplied === 'FIVE_ABSENCE_FAIL_RULE',
    );
    if (!existingFail) {
      const failResult = {
        id: db.nextId('results'),
        studentId,
        grade: 'F',
        score: 0,
        creditHours: PROGRAM_CREDIT_HOURS,
        ruleApplied: 'FIVE_ABSENCE_FAIL_RULE',
        resultDetails: `Automatic Grade F — Reached ${stats.absent} recorded unexcused absences (SRS 5-absence policy).`,
        submissionDate: todayDateString(0),
        submittedByUserId: actorUser?.id ?? null,
      };
      db.results.push(failResult);

      if (stuUser) {
        pushNotification(
          stuUser.id,
          `CRITICAL: You have reached ${stats.absent} recorded absences. Under the 5-absence policy, your internship status is flagged for automatic Grade F pending department review.`,
          'ATTENDANCE_ALERT',
        );
      }
      notifyRole(
        'DEPARTMENT',
        `Attendance Rule Triggered: ${stuName} (${student.studentNumber}) reached ${stats.absent} absences and has been flagged with automatic Grade F.`,
        'ATTENDANCE_ALERT',
      );
      if (placement?.mentorId) {
        const mentor = mentorById(placement.mentorId);
        if (mentor) {
          pushNotification(
            mentor.userId,
            `Alert: Assigned student ${stuName} reached ${stats.absent} absences and triggered the 5-absence failing rule.`,
            'ATTENDANCE_ALERT',
          );
        }
      }
      logActivity(
        actorUser,
        'ABSENCE_RULE_TRIGGERED',
        'Student',
        studentId,
        `Applied 5-absence failing rule (Grade F) to ${stuName} (${stats.absent} absences).`,
      );
    }
  } else if (stats.warningByAbsence && stats.absent === 4) {
    if (stuUser) {
      pushNotification(
        stuUser.id,
        `Warning: You have ${stats.absent} recorded absences. One more absence will trigger the automatic Grade F policy.`,
        'ATTENDANCE_WARNING',
      );
    }
    notifyRole(
      'DEPARTMENT',
      `Attendance Warning: ${stuName} (${student.studentNumber}) now has 4 recorded absences (1 away from failing rule).`,
      'ATTENDANCE_WARNING',
    );
  }
  return stats;
}

// ============================================================
// Seed Rich, Realistic SRS Dataset
// ============================================================
function seedDatabase() {
  const defaultHash = bcrypt.hashSync(DEFAULT_PASSWORD, 10);

  // Departments
  const deptSE = { id: db.nextId('departments'), name: 'Software Engineering', code: 'SE' };
  const deptCS = { id: db.nextId('departments'), name: 'Computer Science', code: 'CS' };
  const deptIS = { id: db.nextId('departments'), name: 'Information Systems', code: 'IS' };
  db.departments.push(deptSE, deptCS, deptIS);

  // Core 5 Actor Users
  const deptUser = {
    id: db.nextId('users'),
    name: 'Dr. Selamawit Tesfaye',
    email: 'department@internconnect.edu',
    passwordHash: defaultHash,
    role: 'DEPARTMENT',
  };
  const student1User = {
    id: db.nextId('users'),
    name: 'Abebe Kebede',
    email: 'student@internconnect.edu',
    passwordHash: defaultHash,
    role: 'STUDENT',
  };
  const mentor1User = {
    id: db.nextId('users'),
    name: 'Prof. Dawit Mekonnen',
    email: 'mentor@internconnect.edu',
    passwordHash: defaultHash,
    role: 'MENTOR',
  };
  const sup1User = {
    id: db.nextId('users'),
    name: 'Sara Hailu',
    email: 'supervisor@internconnect.edu',
    passwordHash: defaultHash,
    role: 'SUPERVISOR',
  };
  const financeUser = {
    id: db.nextId('users'),
    name: 'Bereket Wolde',
    email: 'finance@internconnect.edu',
    passwordHash: defaultHash,
    role: 'FINANCE',
  };

  // Additional realistic people
  const student2User = {
    id: db.nextId('users'),
    name: 'Tigist Alemu',
    email: 'tigist.alemu@internconnect.edu',
    passwordHash: defaultHash,
    role: 'STUDENT',
  };
  const student3User = {
    id: db.nextId('users'),
    name: 'Yonatan Bekele',
    email: 'yonatan.bekele@internconnect.edu',
    passwordHash: defaultHash,
    role: 'STUDENT',
  };
  const student4User = {
    id: db.nextId('users'),
    name: 'Meron Tadesse',
    email: 'meron.tadesse@internconnect.edu',
    passwordHash: defaultHash,
    role: 'STUDENT',
  };
  const mentor2User = {
    id: db.nextId('users'),
    name: 'Dr. Hana Girma',
    email: 'hana.girma@internconnect.edu',
    passwordHash: defaultHash,
    role: 'MENTOR',
  };
  const sup2User = {
    id: db.nextId('users'),
    name: 'Yared Assefa',
    email: 'yared.assefa@ethiocloud.et',
    passwordHash: defaultHash,
    role: 'SUPERVISOR',
  };

  db.users.push(
    deptUser,
    student1User,
    mentor1User,
    sup1User,
    financeUser,
    student2User,
    student3User,
    student4User,
    mentor2User,
    sup2User,
  );

  // Partner Companies with open internship opportunities
  const addisTech = {
    id: db.nextId('companies'),
    name: 'Addis Tech Solutions',
    industry: 'Software Development',
    address: 'Bole Sub-City, Addis Ababa',
    contact: 'hr@addistech.et',
    totalSlots: 4,
    description: 'Full-stack web and API engineering attachment focusing on cloud services and agile delivery.',
    status: 'APPROVED',
  };
  const ethioCloud = {
    id: db.nextId('companies'),
    name: 'EthioCloud Systems',
    industry: 'Cloud & DevOps',
    address: 'Kazanchis, Addis Ababa',
    contact: 'internships@ethiocloud.et',
    totalSlots: 3,
    description: 'Kubernetes infrastructure, CI/CD automation, and site reliability engineering placement.',
    status: 'APPROVED',
  };
  const nileFin = {
    id: db.nextId('companies'),
    name: 'NilePay Digital Finance',
    industry: 'FinTech',
    address: 'Sarbet, Addis Ababa',
    contact: 'talent@nilepay.et',
    totalSlots: 3,
    description: 'Payment gateway integrations, mobile banking QA, and transaction security monitoring.',
    status: 'APPROVED',
  };
  const highlandData = {
    id: db.nextId('companies'),
    name: 'Highland Data Labs',
    industry: 'Data & Analytics',
    address: 'Piassa, Addis Ababa',
    contact: 'careers@highlanddata.et',
    totalSlots: 2,
    description: 'Business intelligence dashboards, ETL pipelines, and SQL reporting automation.',
    status: 'APPROVED',
  };
  db.companies.push(addisTech, ethioCloud, nileFin, highlandData);

  // Mentors
  const mentor1 = { id: db.nextId('mentors'), userId: mentor1User.id, departmentId: deptSE.id };
  const mentor2 = { id: db.nextId('mentors'), userId: mentor2User.id, departmentId: deptCS.id };
  db.mentors.push(mentor1, mentor2);

  // Supervisors
  const sup1 = { id: db.nextId('supervisors'), userId: sup1User.id, companyId: addisTech.id };
  const sup2 = { id: db.nextId('supervisors'), userId: sup2User.id, companyId: ethioCloud.id };
  db.supervisors.push(sup1, sup2);

  // Students
  const stu1 = {
    id: db.nextId('students'),
    userId: student1User.id,
    studentNumber: 'DBU/2026/0142',
    departmentId: deptSE.id,
    mentorId: mentor1.id,
    phoneNumber: '+251911223344',
    academicStatus: 'ACTIVE',
  };
  const stu2 = {
    id: db.nextId('students'),
    userId: student2User.id,
    studentNumber: 'DBU/2026/0189',
    departmentId: deptSE.id,
    mentorId: mentor1.id,
    phoneNumber: '+251912334455',
    academicStatus: 'ACTIVE',
  };
  const stu3 = {
    id: db.nextId('students'),
    userId: student3User.id,
    studentNumber: 'DBU/2026/0214',
    departmentId: deptCS.id,
    mentorId: mentor2.id,
    phoneNumber: '+251913445566',
    academicStatus: 'ACTIVE',
  };
  const stu4 = {
    id: db.nextId('students'),
    userId: student4User.id,
    studentNumber: 'DBU/2026/0251',
    departmentId: deptIS.id,
    mentorId: mentor2.id,
    phoneNumber: '+251914556677',
    academicStatus: 'PENDING_PLACEMENT',
  };
  db.students.push(stu1, stu2, stu3, stu4);

  // Placements (16 weeks / 30 credit hours)
  const startBase = todayDateString(-28);
  const endBase = addDays(startBase, PROGRAM_DURATION_WEEKS * 7);
  db.placements.push(
    {
      id: db.nextId('placements'),
      studentId: stu1.id,
      companyId: addisTech.id,
      mentorId: mentor1.id,
      supervisorId: sup1.id,
      assignmentDate: startBase,
      startDate: startBase,
      endDate: endBase,
      durationWeeks: PROGRAM_DURATION_WEEKS,
      creditHours: PROGRAM_CREDIT_HOURS,
      status: 'ACTIVE',
    },
    {
      id: db.nextId('placements'),
      studentId: stu2.id,
      companyId: addisTech.id,
      mentorId: mentor1.id,
      supervisorId: sup1.id,
      assignmentDate: startBase,
      startDate: startBase,
      endDate: endBase,
      durationWeeks: PROGRAM_DURATION_WEEKS,
      creditHours: PROGRAM_CREDIT_HOURS,
      status: 'ACTIVE',
    },
    {
      id: db.nextId('placements'),
      studentId: stu3.id,
      companyId: ethioCloud.id,
      mentorId: mentor2.id,
      supervisorId: sup2.id,
      assignmentDate: startBase,
      startDate: startBase,
      endDate: endBase,
      durationWeeks: PROGRAM_DURATION_WEEKS,
      creditHours: PROGRAM_CREDIT_HOURS,
      status: 'ACTIVE',
    },
  );

  // Applications
  db.applications.push(
    {
      id: db.nextId('applications'),
      studentId: stu1.id,
      companyId: addisTech.id,
      status: 'APPROVED',
      applicationDate: todayDateString(-35),
      motivation: 'Eager to apply REST API design and TypeScript skills in a production team.',
      reviewedByUserId: deptUser.id,
    },
    {
      id: db.nextId('applications'),
      studentId: stu2.id,
      companyId: addisTech.id,
      status: 'APPROVED',
      applicationDate: todayDateString(-34),
      motivation: 'Interested in frontend engineering and automated QA workflows.',
      reviewedByUserId: deptUser.id,
    },
    {
      id: db.nextId('applications'),
      studentId: stu3.id,
      companyId: ethioCloud.id,
      status: 'APPROVED',
      applicationDate: todayDateString(-33),
      motivation: 'Passionate about Linux administration and containerized deployments.',
      reviewedByUserId: deptUser.id,
    },
    {
      id: db.nextId('applications'),
      studentId: stu4.id,
      companyId: nileFin.id,
      status: 'PENDING',
      applicationDate: todayDateString(-3),
      motivation: 'Focused on database design, financial transaction integrity, and reporting.',
      reviewedByUserId: null,
    },
    {
      id: db.nextId('applications'),
      studentId: stu4.id,
      companyId: highlandData.id,
      status: 'PENDING',
      applicationDate: todayDateString(-1),
      motivation: 'Interested in BI dashboards and data pipeline engineering.',
      reviewedByUserId: null,
    },
  );

  // Work Plans (Weekly 1..16)
  const wp1 = {
    id: db.nextId('workPlans'),
    studentId: stu1.id,
    mentorId: mentor1.id,
    week: 1,
    title: 'Environment Setup & Architecture Onboarding',
    file: 'week-1-onboarding-report.pdf',
    summary: 'Completed local dev environment setup, reviewed repository conventions, and shadowed sprint planning.',
    submittedDate: todayDateString(-21),
    status: 'APPROVED',
  };
  const wp2 = {
    id: db.nextId('workPlans'),
    studentId: stu1.id,
    mentorId: mentor1.id,
    week: 2,
    title: 'REST API Endpoints & Validation Layer',
    file: 'week-2-api-integration.pdf',
    summary: 'Implemented input validation, unit tests, and authentication middleware for customer endpoints.',
    submittedDate: todayDateString(-14),
    status: 'APPROVED',
  };
  const wp3 = {
    id: db.nextId('workPlans'),
    studentId: stu1.id,
    mentorId: mentor1.id,
    week: 3,
    title: 'Frontend Integration & Role Testing',
    file: 'week-3-ui-integration.pdf',
    summary: 'Connected React dashboard views to live APIs and prepared test matrix across user roles.',
    submittedDate: todayDateString(-2),
    status: 'SUBMITTED',
  };
  const wp4 = {
    id: db.nextId('workPlans'),
    studentId: stu2.id,
    mentorId: mentor1.id,
    week: 2,
    title: 'Design System & Accessibility Audit',
    file: 'week-2-accessibility.pdf',
    summary: 'Audited forms for keyboard navigation and contrast ratios.',
    submittedDate: todayDateString(-5),
    status: 'REJECTED',
  };
  db.workPlans.push(wp1, wp2, wp3, wp4);

  // Mentor Feedback
  db.feedback.push(
    {
      id: db.nextId('feedback'),
      planId: wp1.id,
      mentorId: mentor1.id,
      comments: 'Clear deliverables and realistic onboarding milestones.',
      createdAt: todayDateString(-20),
    },
    {
      id: db.nextId('feedback'),
      planId: wp2.id,
      mentorId: mentor1.id,
      comments: 'Solid API validation coverage. Document error codes in Week 3.',
      createdAt: todayDateString(-12),
    },
    {
      id: db.nextId('feedback'),
      planId: wp4.id,
      mentorId: mentor1.id,
      comments: 'Please include specific WCAG checklist items and before/after screenshots before resubmitting.',
      createdAt: todayDateString(-4),
    },
  );

  // Attendance Records
  // stu1: healthy attendance (3 present, 1 late)
  db.attendance.push(
    { id: db.nextId('attendance'), studentId: stu1.id, supervisorId: sup1.id, companyId: addisTech.id, date: todayDateString(-5), status: 'PRESENT', note: 'On time' },
    { id: db.nextId('attendance'), studentId: stu1.id, supervisorId: sup1.id, companyId: addisTech.id, date: todayDateString(-4), status: 'PRESENT', note: 'On time' },
    { id: db.nextId('attendance'), studentId: stu1.id, supervisorId: sup1.id, companyId: addisTech.id, date: todayDateString(-3), status: 'LATE', note: 'Arrived 20 min late' },
    { id: db.nextId('attendance'), studentId: stu1.id, supervisorId: sup1.id, companyId: addisTech.id, date: todayDateString(-1), status: 'PRESENT', note: 'Active in sprint demo' },
  );
  // stu2: 4 absences (AT_RISK warning demo!)
  db.attendance.push(
    { id: db.nextId('attendance'), studentId: stu2.id, supervisorId: sup1.id, companyId: addisTech.id, date: todayDateString(-10), status: 'ABSENT', note: 'Unexcused absence' },
    { id: db.nextId('attendance'), studentId: stu2.id, supervisorId: sup1.id, companyId: addisTech.id, date: todayDateString(-8), status: 'ABSENT', note: 'No prior notice' },
    { id: db.nextId('attendance'), studentId: stu2.id, supervisorId: sup1.id, companyId: addisTech.id, date: todayDateString(-6), status: 'ABSENT', note: 'Missed shift' },
    { id: db.nextId('attendance'), studentId: stu2.id, supervisorId: sup1.id, companyId: addisTech.id, date: todayDateString(-2), status: 'ABSENT', note: 'Missed review meeting' },
    { id: db.nextId('attendance'), studentId: stu2.id, supervisorId: sup1.id, companyId: addisTech.id, date: todayDateString(-1), status: 'EXCUSED', note: 'Medical appointment' },
  );
  // stu3: 5 absences (triggers automatic Grade F policy!)
  db.attendance.push(
    { id: db.nextId('attendance'), studentId: stu3.id, supervisorId: sup2.id, companyId: ethioCloud.id, date: todayDateString(-14), status: 'ABSENT', note: 'Unexcused' },
    { id: db.nextId('attendance'), studentId: stu3.id, supervisorId: sup2.id, companyId: ethioCloud.id, date: todayDateString(-11), status: 'ABSENT', note: 'Unexcused' },
    { id: db.nextId('attendance'), studentId: stu3.id, supervisorId: sup2.id, companyId: ethioCloud.id, date: todayDateString(-9), status: 'ABSENT', note: 'Unexcused' },
    { id: db.nextId('attendance'), studentId: stu3.id, supervisorId: sup2.id, companyId: ethioCloud.id, date: todayDateString(-5), status: 'ABSENT', note: 'Unexcused' },
    { id: db.nextId('attendance'), studentId: stu3.id, supervisorId: sup2.id, companyId: ethioCloud.id, date: todayDateString(-1), status: 'ABSENT', note: '5th unexcused absence' },
  );

  // Structured Company Evaluation (UC-07, FR-44..48)
  db.evaluations.push({
    id: db.nextId('evaluations'),
    studentId: stu1.id,
    supervisorId: sup1.id,
    evaluationDate: todayDateString(-3),
    criteria: {
      practicalSkills: 23, // /25
      workQuality: 22,     // /25
      communication: 19,   // /20
      conduct: 14,         // /15
      punctuality: 13,     // /15
    },
    totalScore: 91,
    grade: 'A+',
    scores: 'Skills 23/25 · Quality 22/25 · Comm 19/20 · Conduct 14/15 · Punctuality 13/15',
    strengths: 'Fast learner, writes clean maintainable code, collaborates proactively during standups.',
    improvements: 'Continue refining automated test coverage before submitting pull requests.',
    feedback: 'Strong initiative and reliable technical execution throughout the first month.',
    status: 'SUBMITTED',
  });

  // Results
  db.results.push({
    id: db.nextId('results'),
    studentId: stu1.id,
    grade: 'A',
    score: 91,
    creditHours: PROGRAM_CREDIT_HOURS,
    ruleApplied: 'INTERIM_EVALUATION',
    resultDetails: 'Interim Review: Excellent (91/100) — 30 credit hours in progress.',
    submissionDate: todayDateString(-2),
    submittedByUserId: deptUser.id,
  });

  // Payments (FR-33..39)
  db.payments.push(
    {
      id: db.nextId('payments'),
      studentId: stu1.id,
      amount: 3500.0,
      period: 'Month 1 Stipend',
      method: 'Bank Transfer',
      date: todayDateString(-7),
      status: 'PAID',
      reference: 'PAY-2026-001',
      verifiedByUserId: financeUser.id,
      notes: 'Disbursed to CBE account after Week 1-4 verification.',
    },
    {
      id: db.nextId('payments'),
      studentId: stu2.id,
      amount: 3500.0,
      period: 'Month 1 Stipend',
      method: 'Bank Transfer',
      date: todayDateString(-2),
      status: 'VERIFIED',
      reference: 'PAY-2026-002',
      verifiedByUserId: financeUser.id,
      notes: 'Verified; pending payout confirmation.',
    },
    {
      id: db.nextId('payments'),
      studentId: stu1.id,
      amount: 3500.0,
      period: 'Month 2 Stipend',
      method: 'Telebirr',
      date: todayDateString(0),
      status: 'PENDING',
      reference: 'PAY-2026-003',
      verifiedByUserId: null,
      notes: 'Awaiting finance verification.',
    },
  );

  // Trigger the real 5-absence failing rule on stu3 & initial welcome notifications
  enforceAbsencePolicy(stu3.id, sup2User);

  pushNotification(student1User.id, 'Your Week 2 work plan was approved by Prof. Dawit Mekonnen.', 'WORK_PLAN');
  pushNotification(student1User.id, 'Payment PAY-2026-001 (3,500.00 ETB) has been marked PAID.', 'PAYMENT');
  pushNotification(mentor1User.id, 'Abebe Kebede submitted Week 3 Work Plan for your review.', 'WORK_PLAN');
  pushNotification(sup1User.id, 'Warning: Tigist Alemu has reached 4 unexcused absences.', 'ATTENDANCE_WARNING');
  pushNotification(financeUser.id, '1 stipend transaction (PAY-2026-003) awaits verification.', 'PAYMENT');
  pushNotification(deptUser.id, '2 pending applications from Meron Tadesse are ready for review.', 'APPLICATION');

  // Seed Audit Logs
  logActivity(deptUser, 'PLACEMENT_ASSIGNED', 'Placement', 1, 'Assigned Abebe Kebede to Addis Tech Solutions (16 wks / 30 cr).');
  logActivity(mentor1User, 'WORK_PLAN_APPROVED', 'WorkPlan', wp2.id, 'Approved Week 2 Work Plan for Abebe Kebede.');
  logActivity(mentor1User, 'WORK_PLAN_REJECTED', 'WorkPlan', wp4.id, 'Requested revisions on Week 2 Work Plan for Tigist Alemu.');
  logActivity(sup1User, 'EVALUATION_SUBMITTED', 'Evaluation', 1, 'Submitted scored evaluation (91/100, A+) for Abebe Kebede.');
  logActivity(financeUser, 'PAYMENT_PAID', 'Payment', 1, 'Disbursed PAY-2026-001 (3,500.00 ETB) to Abebe Kebede.');
}

seedDatabase();

// Auth helpers
function requireSession(req) {
  const authHeader = req.get('Authorization') || '';
  if (!authHeader.startsWith('Bearer ')) {
    throw new ApiError(401, 'Authentication required.');
  }
  const token = authHeader.slice('Bearer '.length).trim();
  if (!token) {
    throw new ApiError(401, 'Authentication required.');
  }
  const session = db.sessions.get(token);
  if (!session) {
    throw new ApiError(401, 'Session is invalid or expired.');
  }
  if (Date.parse(session.expiresAt) <= Date.now()) {
    db.sessions.delete(token);
    throw new ApiError(401, 'Session is invalid or expired.');
  }
  const latestUser = db.users.find((u) => u.id === session.user.id);
  if (!latestUser) {
    db.sessions.delete(token);
    throw new ApiError(401, 'Session is invalid or expired.');
  }
  session.user = latestUser;
  return session;
}

function requireRoles(user, ...allowedRoles) {
  const userRole = normalizeRole(user.role);
  const allowed = allowedRoles.map(normalizeRole);
  if (!allowed.includes(userRole)) {
    throw new ApiError(403, `Access denied. Required role: ${allowed.join(' or ')}.`);
  }
}

const app = express();
app.use(express.json());

app.use((req, res, next) => {
  res.setHeader('Access-Control-Allow-Origin', '*');
  res.setHeader('Access-Control-Allow-Methods', 'GET, POST, PUT, PATCH, DELETE, OPTIONS');
  res.setHeader('Access-Control-Allow-Headers', 'Content-Type, Authorization');
  if (req.method === 'OPTIONS') return res.status(204).end();
  next();
});

// Public Endpoints
app.get('/api/health', (_req, res) => {
  res.json({
    status: 'ok',
    databaseConnected: false,
    mode: 'in-memory',
    program: {
      durationWeeks: PROGRAM_DURATION_WEEKS,
      creditHours: PROGRAM_CREDIT_HOURS,
      maxAbsencesLimit: MAX_ABSENCES_FAIL_LIMIT,
    },
  });
});

app.get('/api/auth/demo-accounts', (_req, res) => {
  res.json(
    DEFAULT_ACCOUNTS.map((spec) => ({
      ...spec,
      defaultPassword: DEFAULT_PASSWORD,
    })),
  );
});

app.post('/api/auth/login', (req, res) => {
  const email = asString(req.body?.email);
  const password = typeof req.body?.password === 'string' ? req.body.password : null;
  if (!email || !password) {
    throw new ApiError(400, 'Email and password are required.');
  }

  const user = db.users.find((u) => u.email.toLowerCase() === email.toLowerCase());
  if (!user || !bcrypt.compareSync(password, user.passwordHash)) {
    throw new ApiError(401, 'Invalid email or password.');
  }

  const sessionId = crypto.randomBytes(24).toString('base64url');
  const created = new Date();
  const expires = new Date(created.getTime() + SESSION_TTL_MS);
  const session = {
    sessionId,
    createdAt: created.toISOString(),
    expiresAt: expires.toISOString(),
    user,
  };
  db.sessions.set(sessionId, session);
  logActivity(user, 'USER_LOGIN', 'User', user.id, `${user.name} signed in as ${user.role}.`);
  res.json(formatSession(session));
});

// Authenticated API Router
const apiRouter = express.Router();
apiRouter.use((req, _res, next) => {
  try {
    req.session = requireSession(req);
    next();
  } catch (err) {
    next(err);
  }
});

apiRouter.post('/auth/logout', (req, res) => {
  const invalidated = db.sessions.delete(req.session.sessionId);
  res.json({ loggedOut: invalidated });
});

apiRouter.get('/auth/me', (req, res) => {
  res.json(formatSession(req.session));
});

apiRouter.put('/account/profile', (req, res) => {
  const name = req.body?.name === undefined ? null : asString(req.body.name);
  const email = req.body?.email === undefined ? null : asString(req.body.email);

  if (name === null && email === null) {
    throw new ApiError(400, 'At least one account field must be provided.');
  }
  if (email !== null && !isValidEmail(email)) {
    throw new ApiError(400, 'Please enter a valid email address.');
  }

  const user = req.session.user;
  if (
    email !== null &&
    email.toLowerCase() !== user.email.toLowerCase() &&
    db.users.some((u) => u.id !== user.id && u.email.toLowerCase() === email.toLowerCase())
  ) {
    throw new ApiError(400, 'That email address is already in use.');
  }

  if (name !== null) user.name = name;
  if (email !== null) user.email = email;
  logActivity(user, 'PROFILE_UPDATED', 'User', user.id, `${user.name} updated account profile.`);
  res.json(safeUser(user));
});

apiRouter.post('/account/password', (req, res) => {
  const currentPassword =
    typeof req.body?.currentPassword === 'string' ? req.body.currentPassword : null;
  const newPassword = typeof req.body?.newPassword === 'string' ? req.body.newPassword : null;
  if (!currentPassword || !newPassword) {
    throw new ApiError(400, 'Current password and new password are required.');
  }
  if (newPassword.length < 6) {
    throw new ApiError(400, 'New password must be at least 6 characters long.');
  }

  const user = req.session.user;
  if (!bcrypt.compareSync(currentPassword, user.passwordHash)) {
    throw new ApiError(401, 'Current password is incorrect.');
  }

  user.passwordHash = bcrypt.hashSync(newPassword, 10);
  for (const [token, s] of db.sessions.entries()) {
    if (s.user.id === user.id) db.sessions.delete(token);
  }
  logActivity(user, 'PASSWORD_CHANGED', 'User', user.id, `${user.name} changed password.`);
  res.json({ changed: true });
});

// Scoped Dashboard Metrics
apiRouter.get('/dashboard', (req, res) => {
  const user = req.session.user;
  const role = normalizeRole(user.role);

  const visibleApps = scopedApplications(user);
  const visiblePlacements = scopedPlacements(user);
  const visiblePlans = scopedWorkPlans(user);
  const visibleAttendance = scopedAttendance(user);
  const visibleEvaluations = scopedEvaluations(user);
  const visibleResults = scopedResults(user);
  const visiblePayments = scopedPayments(user);
  const userNotifications = db.notifications.filter((n) => n.userId === user.id);

  const flaggedStudents = scopedStudents(user).filter(
    (s) => studentAttendanceStats(s.id).failedByAbsence,
  ).length;
  const atRiskStudents = scopedStudents(user).filter(
    (s) => studentAttendanceStats(s.id).warningByAbsence,
  ).length;

  const totalPaidAmount = visiblePayments
    .filter((p) => p.status === 'PAID')
    .reduce((sum, p) => sum + Number(p.amount || 0), 0);

  res.json({
    role,
    programDurationWeeks: PROGRAM_DURATION_WEEKS,
    programCreditHours: PROGRAM_CREDIT_HOURS,
    maxAbsencesLimit: MAX_ABSENCES_FAIL_LIMIT,
    applicationsTotal: visibleApps.length,
    applicationsPending: visibleApps.filter((a) => a.status === 'PENDING').length,
    applicationsApproved: visibleApps.filter((a) => a.status === 'APPROVED').length,
    placementsTotal: visiblePlacements.length,
    companiesTotal: db.companies.length,
    studentsTotal: scopedStudents(user).length,
    flaggedStudents,
    atRiskStudents,
    workPlansTotal: visiblePlans.length,
    workPlansApproved: visiblePlans.filter((w) => w.status === 'APPROVED').length,
    workPlansPending: visiblePlans.filter((w) => w.status === 'SUBMITTED').length,
    workPlansRejected: visiblePlans.filter((w) => w.status === 'REJECTED').length,
    attendanceTotal: visibleAttendance.length,
    attendancePresent: visibleAttendance.filter((a) => a.status === 'PRESENT').length,
    attendanceAbsent: visibleAttendance.filter((a) => a.status === 'ABSENT').length,
    evaluationsTotal: visibleEvaluations.length,
    resultsTotal: visibleResults.length,
    paymentsTotal: visiblePayments.length,
    paymentsPending: visiblePayments.filter((p) => p.status === 'PENDING').length,
    paymentsPaidAmount: Math.round(totalPaidAmount * 100) / 100,
    notificationsTotal: userNotifications.length,
    notificationsUnread: userNotifications.filter((n) => n.status === 'UNREAD').length,
  });
});

// ============================================================
// Role-based Data Scoping Helpers (FR-03, Business Rules 5 & 13)
// ============================================================
function scopedStudents(user) {
  const role = normalizeRole(user.role);
  if (role === 'STUDENT') {
    const self = studentByUserId(user.id);
    return self ? [self] : [];
  }
  if (role === 'MENTOR') {
    const mentor = mentorByUserId(user.id);
    if (!mentor) return [];
    const placedIds = new Set(db.placements.filter((p) => p.mentorId === mentor.id).map((p) => p.studentId));
    return db.students.filter((s) => s.mentorId === mentor.id || placedIds.has(s.id));
  }
  if (role === 'SUPERVISOR') {
    const sup = supervisorByUserId(user.id);
    if (!sup) return [];
    const ids = new Set(
      db.placements.filter((p) => p.supervisorId === sup.id || p.companyId === sup.companyId).map((p) => p.studentId),
    );
    return db.students.filter((s) => ids.has(s.id));
  }
  return db.students;
}

function scopedApplications(user) {
  const role = normalizeRole(user.role);
  if (role === 'STUDENT') {
    const self = studentByUserId(user.id);
    return self ? db.applications.filter((a) => a.studentId === self.id) : [];
  }
  if (role === 'DEPARTMENT') return db.applications;
  return [];
}

function scopedPlacements(user) {
  const role = normalizeRole(user.role);
  if (role === 'STUDENT') {
    const self = studentByUserId(user.id);
    return self ? db.placements.filter((p) => p.studentId === self.id) : [];
  }
  if (role === 'MENTOR') {
    const mentor = mentorByUserId(user.id);
    return mentor ? db.placements.filter((p) => p.mentorId === mentor.id) : [];
  }
  if (role === 'SUPERVISOR') {
    const sup = supervisorByUserId(user.id);
    return sup ? db.placements.filter((p) => p.supervisorId === sup.id || p.companyId === sup.companyId) : [];
  }
  return db.placements;
}

function scopedWorkPlans(user) {
  const role = normalizeRole(user.role);
  if (role === 'STUDENT') {
    const self = studentByUserId(user.id);
    return self ? db.workPlans.filter((w) => w.studentId === self.id) : [];
  }
  if (role === 'MENTOR') {
    const mentor = mentorByUserId(user.id);
    return mentor ? db.workPlans.filter((w) => w.mentorId === mentor.id) : [];
  }
  if (role === 'DEPARTMENT') return db.workPlans;
  return [];
}

function scopedAttendance(user) {
  const role = normalizeRole(user.role);
  if (role === 'STUDENT') {
    const self = studentByUserId(user.id);
    return self ? db.attendance.filter((a) => a.studentId === self.id) : [];
  }
  if (role === 'SUPERVISOR') {
    const sup = supervisorByUserId(user.id);
    return sup ? db.attendance.filter((a) => a.supervisorId === sup.id || a.companyId === sup.companyId) : [];
  }
  if (role === 'MENTOR') {
    const ids = new Set(scopedStudents(user).map((s) => s.id));
    return db.attendance.filter((a) => ids.has(a.studentId));
  }
  return db.attendance;
}

function scopedEvaluations(user) {
  const role = normalizeRole(user.role);
  if (role === 'STUDENT') {
    const self = studentByUserId(user.id);
    return self ? db.evaluations.filter((e) => e.studentId === self.id) : [];
  }
  if (role === 'SUPERVISOR') {
    const sup = supervisorByUserId(user.id);
    return sup ? db.evaluations.filter((e) => e.supervisorId === sup.id) : [];
  }
  if (role === 'MENTOR') {
    const ids = new Set(scopedStudents(user).map((s) => s.id));
    return db.evaluations.filter((e) => ids.has(e.studentId));
  }
  return db.evaluations;
}

function scopedResults(user) {
  const role = normalizeRole(user.role);
  if (role === 'STUDENT') {
    const self = studentByUserId(user.id);
    return self ? db.results.filter((r) => r.studentId === self.id) : [];
  }
  if (role === 'MENTOR' || role === 'SUPERVISOR') {
    const ids = new Set(scopedStudents(user).map((s) => s.id));
    return db.results.filter((r) => ids.has(r.studentId));
  }
  return db.results;
}

function scopedPayments(user) {
  const role = normalizeRole(user.role);
  if (role === 'STUDENT') {
    const self = studentByUserId(user.id);
    return self ? db.payments.filter((p) => p.studentId === self.id) : [];
  }
  if (role === 'FINANCE' || role === 'DEPARTMENT') return db.payments;
  return [];
}

// ============================================================
// Applications (UC-01, FR-06..10, FR-40)
// ============================================================
apiRouter.get('/applications', (req, res) => {
  const status = asString(req.query.status);
  let list = scopedApplications(req.session.user);
  if (status && status.toUpperCase() !== 'ALL') {
    list = list.filter((a) => a.status.toUpperCase() === status.toUpperCase());
  }
  res.json(list.slice().sort((a, b) => b.id - a.id).map(enrichApplication));
});

apiRouter.post('/applications', (req, res) => {
  const user = req.session.user;
  const role = normalizeRole(user.role);
  requireRoles(user, 'STUDENT', 'DEPARTMENT');

  const companyId = asNumberId(req.body?.companyId, 'company');
  const company = companyById(companyId);
  if (!company) throw new ApiError(404, 'Selected company not found.');

  let student;
  if (role === 'STUDENT') {
    student = studentByUserId(user.id);
    if (!student) throw new ApiError(400, 'No student profile linked to your account.');
  } else {
    const studentId = asNumberId(req.body?.studentId, 'student');
    student = studentById(studentId);
    if (!student) throw new ApiError(404, 'Selected student not found.');
  }

  // Prevent duplicate active application to the same company
  const duplicate = db.applications.find(
    (a) =>
      a.studentId === student.id &&
      a.companyId === companyId &&
      ['PENDING', 'APPROVED'].includes(a.status),
  );
  if (duplicate) {
    throw new ApiError(409, `An active application already exists for ${company.name}.`);
  }

  const created = {
    id: db.nextId('applications'),
    studentId: student.id,
    companyId,
    status: 'PENDING', // Always enforced server-side (Business Rule 2)
    applicationDate: todayDateString(0),
    motivation: asString(req.body?.motivation) || 'Applying for industrial attachment placement.',
    reviewedByUserId: null,
  };
  db.applications.push(created);

  const stuUser = userById(student.userId);
  notifyRole(
    'DEPARTMENT',
    `New application submitted by ${stuUser?.name ?? student.studentNumber} for ${company.name}.`,
    'APPLICATION',
  );
  logActivity(user, 'APPLICATION_CREATED', 'Application', created.id, `${stuUser?.name ?? student.studentNumber} applied to ${company.name}.`);
  res.status(201).json(enrichApplication(created));
});

function updateApplicationStatus(req, res) {
  const user = req.session.user;
  requireRoles(user, 'DEPARTMENT');

  const id = parseRouteId(req.params.id);
  const existing = db.applications.find((a) => a.id === id);
  if (!existing) throw new ApiError(404, `Application not found: ${id}`);

  const nextStatus = (asString(req.body?.status) || '').toUpperCase();
  if (!['PENDING', 'APPROVED', 'REJECTED'].includes(nextStatus)) {
    throw new ApiError(400, 'Invalid application status.');
  }

  existing.status = nextStatus;
  existing.reviewedByUserId = user.id;

  const student = studentById(existing.studentId);
  const company = companyById(existing.companyId);
  if (student?.userId) {
    pushNotification(
      student.userId,
      `Your application to ${company?.name ?? 'partner company'} has been ${nextStatus.toLowerCase()}.`,
      'APPLICATION',
    );
  }
  logActivity(
    user,
    `APPLICATION_${nextStatus}`,
    'Application',
    existing.id,
    `Marked application #${existing.id} (${company?.name ?? 'Company'}) as ${nextStatus}.`,
  );
  res.json(enrichApplication(existing));
}
apiRouter.put('/applications/:id', updateApplicationStatus);
apiRouter.patch('/applications/:id', updateApplicationStatus);

apiRouter.delete('/applications/:id', (req, res) => {
  const user = req.session.user;
  const id = parseRouteId(req.params.id);
  const idx = db.applications.findIndex((a) => a.id === id);
  if (idx === -1) throw new ApiError(404, 'Application not found.');
  const appRec = db.applications[idx];
  const role = normalizeRole(user.role);
  if (role === 'STUDENT') {
    const self = studentByUserId(user.id);
    if (!self || appRec.studentId !== self.id || appRec.status !== 'PENDING') {
      throw new ApiError(403, 'Students can only withdraw their own pending applications.');
    }
  } else {
    requireRoles(user, 'DEPARTMENT');
  }
  db.applications.splice(idx, 1);
  logActivity(user, 'APPLICATION_DELETED', 'Application', id, `Removed application #${id}.`);
  res.json({ deleted: true });
});

// ============================================================
// Placements (UC-02, FR-17..19, FR-42, FR-51)
// ============================================================
apiRouter.get('/placements', (req, res) => {
  res.json(scopedPlacements(req.session.user).slice().sort((a, b) => b.id - a.id).map(enrichPlacement));
});

apiRouter.post('/placements', (req, res) => {
  const user = req.session.user;
  requireRoles(user, 'DEPARTMENT'); // Business Rule 3: Only department assigns students

  const studentId = asNumberId(req.body?.studentId, 'student');
  const companyId = asNumberId(req.body?.companyId, 'company');
  const student = studentById(studentId);
  const company = companyById(companyId);
  if (!student) throw new ApiError(404, 'Selected student not found.');
  if (!company) throw new ApiError(404, 'Selected company not found.');

  if (activePlacementForStudent(studentId)) {
    throw new ApiError(409, 'This student already has an active placement.');
  }

  const occupied = companyOccupancy(companyId);
  if (occupied >= (company.totalSlots ?? 4)) {
    throw new ApiError(409, `${company.name} has no remaining placement slots.`);
  }

  const mentorId =
    asNumberId(req.body?.mentorId, 'mentor') ||
    student.mentorId ||
    db.mentors[0]?.id ||
    null;

  const companySup = db.supervisors.find((s) => s.companyId === companyId) || null;
  const supervisorId =
    asNumberId(req.body?.supervisorId, 'supervisor') ||
    companySup?.id ||
    null;

  const startDate = asString(req.body?.startDate) || asString(req.body?.assignmentDate) || todayDateString(0);
  const endDate = addDays(startDate, PROGRAM_DURATION_WEEKS * 7);

  const created = {
    id: db.nextId('placements'),
    studentId,
    companyId,
    mentorId,
    supervisorId,
    assignmentDate: todayDateString(0),
    startDate,
    endDate,
    durationWeeks: PROGRAM_DURATION_WEEKS,
    creditHours: PROGRAM_CREDIT_HOURS,
    status: 'ACTIVE',
  };
  db.placements.push(created);

  student.mentorId = mentorId;
  student.academicStatus = 'ACTIVE';

  // Auto-approve matching pending application for convenience
  const matchingApp = db.applications.find(
    (a) => a.studentId === studentId && a.companyId === companyId && a.status === 'PENDING',
  );
  if (matchingApp) {
    matchingApp.status = 'APPROVED';
    matchingApp.reviewedByUserId = user.id;
  }

  const stuUser = userById(student.userId);
  if (stuUser) {
    pushNotification(
      stuUser.id,
      `You have been assigned to ${company.name} (${PROGRAM_DURATION_WEEKS} weeks · ${PROGRAM_CREDIT_HOURS} credit hours).`,
      'PLACEMENT',
    );
  }
  if (mentorId) {
    const mentor = mentorById(mentorId);
    if (mentor) {
      pushNotification(
        mentor.userId,
        `New mentee assigned: ${stuUser?.name ?? student.studentNumber} at ${company.name}.`,
        'PLACEMENT',
      );
    }
  }
  if (supervisorId) {
    const sup = supervisorById(supervisorId);
    if (sup) {
      pushNotification(
        sup.userId,
        `New intern assigned to your company: ${stuUser?.name ?? student.studentNumber}.`,
        'PLACEMENT',
      );
    }
  }

  logActivity(
    user,
    'PLACEMENT_ASSIGNED',
    'Placement',
    created.id,
    `Assigned ${stuUser?.name ?? student.studentNumber} to ${company.name} (${PROGRAM_DURATION_WEEKS} wks / ${PROGRAM_CREDIT_HOURS} cr).`,
  );
  res.status(201).json(enrichPlacement(created));
});

apiRouter.delete('/placements/:id', (req, res) => {
  requireRoles(req.session.user, 'DEPARTMENT');
  const id = parseRouteId(req.params.id);
  const idx = db.placements.findIndex((p) => p.id === id);
  if (idx !== -1) db.placements.splice(idx, 1);
  logActivity(req.session.user, 'PLACEMENT_REMOVED', 'Placement', id, `Removed placement #${id}.`);
  res.json({ deleted: true });
});

// ============================================================
// Work Plans & Mentor Feedback (UC-03, UC-04, FR-26..32, FR-41)
// ============================================================
apiRouter.get('/work-plans', (req, res) => {
  res.json(scopedWorkPlans(req.session.user).slice().sort((a, b) => b.id - a.id).map(enrichWorkPlan));
});

apiRouter.post('/work-plans', (req, res) => {
  const user = req.session.user;
  const role = normalizeRole(user.role);
  requireRoles(user, 'STUDENT', 'DEPARTMENT');

  let student;
  if (role === 'STUDENT') {
    student = studentByUserId(user.id);
    if (!student) throw new ApiError(400, 'No student profile linked to your account.');
  } else {
    student = studentById(asNumberId(req.body?.studentId, 'student'));
    if (!student) throw new ApiError(404, 'Selected student not found.');
  }

  const placement = activePlacementForStudent(student.id);
  const mentorId = placement?.mentorId || student.mentorId || db.mentors[0]?.id || null;
  const week = asInteger(req.body?.week, 'week');
  if (!week || week < 1 || week > PROGRAM_DURATION_WEEKS) {
    throw new ApiError(400, `Week must be between 1 and ${PROGRAM_DURATION_WEEKS}.`);
  }

  const title = asString(req.body?.title) || `Week ${week} Work Plan`;
  const file = asString(req.body?.file) || `week-${week}-plan.pdf`;
  const summary = asString(req.body?.summary) || 'Weekly internship objectives and deliverables.';

  const created = {
    id: db.nextId('workPlans'),
    studentId: student.id,
    mentorId,
    week,
    title,
    file,
    summary,
    submittedDate: todayDateString(0),
    status: 'SUBMITTED', // Always submitted for mentor review
  };
  db.workPlans.push(created);

  const stuUser = userById(student.userId);
  if (mentorId) {
    const mentor = mentorById(mentorId);
    if (mentor) {
      pushNotification(
        mentor.userId,
        `${stuUser?.name ?? student.studentNumber} submitted Week ${week} Work Plan for review.`,
        'WORK_PLAN',
      );
    }
  }
  logActivity(user, 'WORK_PLAN_SUBMITTED', 'WorkPlan', created.id, `${stuUser?.name ?? student.studentNumber} submitted Week ${week} Work Plan.`);
  res.status(201).json(enrichWorkPlan(created));
});

function updateWorkPlan(req, res) {
  const user = req.session.user;
  const role = normalizeRole(user.role);
  const id = parseRouteId(req.params.id);
  const existing = db.workPlans.find((w) => w.id === id);
  if (!existing) throw new ApiError(404, `Work plan not found: ${id}`);

  const student = studentById(existing.studentId);
  const stuUser = student ? userById(student.userId) : null;

  // Student revising & resubmitting a rejected plan
  if (role === 'STUDENT') {
    const self = studentByUserId(user.id);
    if (!self || existing.studentId !== self.id) {
      throw new ApiError(403, 'You can only update your own work plans.');
    }
    if (existing.status === 'APPROVED') {
      throw new ApiError(400, 'Approved work plans cannot be modified.');
    }
    if (req.body?.title) existing.title = asString(req.body.title);
    if (req.body?.file) existing.file = asString(req.body.file);
    if (req.body?.summary) existing.summary = asString(req.body.summary);
    existing.status = 'SUBMITTED';
    existing.submittedDate = todayDateString(0);
    if (existing.mentorId) {
      const mentor = mentorById(existing.mentorId);
      if (mentor) {
        pushNotification(mentor.userId, `${user.name} revised and resubmitted Week ${existing.week} Work Plan.`, 'WORK_PLAN');
      }
    }
    logActivity(user, 'WORK_PLAN_RESUBMITTED', 'WorkPlan', existing.id, `${user.name} resubmitted Week ${existing.week} Work Plan.`);
    return res.json(enrichWorkPlan(existing));
  }

  // Mentor or Department reviewing a work plan
  requireRoles(user, 'MENTOR', 'DEPARTMENT');
  if (role === 'MENTOR') {
    const mentor = mentorByUserId(user.id);
    if (!mentor || existing.mentorId !== mentor.id) {
      throw new ApiError(403, 'You can only review work plans assigned to you.');
    }
  }

  const nextStatus = (asString(req.body?.status) || '').toUpperCase();
  if (!['APPROVED', 'REJECTED', 'REVISION_REQUIRED', 'SUBMITTED'].includes(nextStatus)) {
    throw new ApiError(400, 'Invalid work plan status.');
  }
  const normalizedStatus = nextStatus === 'REVISION_REQUIRED' ? 'REJECTED' : nextStatus;
  const comment = asString(req.body?.comment);

  if (normalizedStatus === 'REJECTED' && !comment) {
    throw new ApiError(400, 'Please provide feedback comments when rejecting or requesting revisions.');
  }

  existing.status = normalizedStatus;
  if (comment) {
    const mentor = mentorByUserId(user.id);
    db.feedback.push({
      id: db.nextId('feedback'),
      planId: existing.id,
      mentorId: mentor?.id ?? existing.mentorId,
      comments: comment,
      createdAt: todayDateString(0),
    });
  }

  if (stuUser) {
    pushNotification(
      stuUser.id,
      `Your Week ${existing.week} Work Plan was ${normalizedStatus === 'APPROVED' ? 'accepted' : 'rejected with revision feedback'} by ${user.name}.`,
      'WORK_PLAN',
    );
  }
  logActivity(
    user,
    `WORK_PLAN_${normalizedStatus}`,
    'WorkPlan',
    existing.id,
    `${user.name} marked Week ${existing.week} (${stuUser?.name ?? 'Student'}) as ${normalizedStatus}.`,
  );
  res.json(enrichWorkPlan(existing));
}
apiRouter.put('/work-plans/:id', updateWorkPlan);
apiRouter.patch('/work-plans/:id', updateWorkPlan);

apiRouter.delete('/work-plans/:id', (req, res) => {
  requireRoles(req.session.user, 'DEPARTMENT');
  const id = parseRouteId(req.params.id);
  const idx = db.workPlans.findIndex((w) => w.id === id);
  if (idx !== -1) db.workPlans.splice(idx, 1);
  res.json({ deleted: true });
});

// Feedback
apiRouter.get('/feedback', (req, res) => {
  const planIdRaw = asString(req.query.planId);
  if (planIdRaw) {
    const planId = parseRouteId(planIdRaw);
    const plan = scopedWorkPlans(req.session.user).find((w) => w.id === planId);
    if (!plan) return res.json([]);
    return res.json(db.feedback.filter((f) => f.planId === planId).map(enrichFeedback));
  }
  const allowedIds = new Set(scopedWorkPlans(req.session.user).map((w) => w.id));
  res.json(db.feedback.filter((f) => allowedIds.has(f.planId)).map(enrichFeedback));
});

apiRouter.post('/feedback', (req, res) => {
  const user = req.session.user;
  requireRoles(user, 'MENTOR', 'DEPARTMENT');
  const planId = asNumberId(req.body?.planId, 'work plan');
  const plan = db.workPlans.find((w) => w.id === planId);
  if (!plan) throw new ApiError(404, 'Work plan not found.');
  const comments = asString(req.body?.comments);
  if (!comments) throw new ApiError(400, 'Feedback comment cannot be empty.');

  const mentor = mentorByUserId(user.id);
  const created = {
    id: db.nextId('feedback'),
    planId,
    mentorId: mentor?.id ?? plan.mentorId,
    comments,
    createdAt: todayDateString(0),
  };
  db.feedback.push(created);

  const student = studentById(plan.studentId);
  if (student?.userId) {
    pushNotification(student.userId, `${user.name} left feedback on your Week ${plan.week} Work Plan.`, 'WORK_PLAN');
  }
  res.status(201).json(enrichFeedback(created));
});

apiRouter.delete('/feedback/:id', (req, res) => {
  requireRoles(req.session.user, 'MENTOR', 'DEPARTMENT');
  const id = parseRouteId(req.params.id);
  const idx = db.feedback.findIndex((f) => f.id === id);
  if (idx !== -1) db.feedback.splice(idx, 1);
  res.json({ deleted: true });
});

// ============================================================
// Attendance & Automatic 5-Absence Rule (UC-05, FR-20..25, FR-49..50)
// ============================================================
apiRouter.get('/attendance', (req, res) => {
  const status = asString(req.query.status);
  let list = scopedAttendance(req.session.user);
  if (status && status.toUpperCase() !== 'ALL') {
    list = list.filter((a) => a.status.toUpperCase() === status.toUpperCase());
  }
  res.json(list.slice().sort((a, b) => (b.date || '').localeCompare(a.date || '') || b.id - a.id).map(enrichAttendance));
});

apiRouter.post('/attendance', (req, res) => {
  const user = req.session.user;
  requireRoles(user, 'SUPERVISOR', 'DEPARTMENT');

  const studentId = asNumberId(req.body?.studentId, 'student');
  const student = studentById(studentId);
  if (!student) throw new ApiError(404, 'Selected student not found.');

  const placement = activePlacementForStudent(studentId);
  if (!placement) {
    throw new ApiError(400, 'This student does not have an active company placement yet.');
  }

  const sup = supervisorByUserId(user.id);
  if (normalizeRole(user.role) === 'SUPERVISOR') {
    if (!sup || (placement.supervisorId !== sup.id && placement.companyId !== sup.companyId)) {
      throw new ApiError(403, 'You can only record attendance for interns placed at your company.');
    }
  }

  const date = asString(req.body?.date) || todayDateString(0);
  const status = (asString(req.body?.status) || 'PRESENT').toUpperCase();
  if (!['PRESENT', 'ABSENT', 'LATE', 'EXCUSED'].includes(status)) {
    throw new ApiError(400, 'Invalid attendance status.');
  }

  // Prevent duplicate attendance for same student + date
  const duplicate = db.attendance.find((a) => a.studentId === studentId && a.date === date);
  if (duplicate) {
    throw new ApiError(409, `Attendance has already been recorded for this student on ${date}.`);
  }

  const created = {
    id: db.nextId('attendance'),
    studentId,
    supervisorId: sup?.id ?? placement.supervisorId,
    companyId: placement.companyId,
    date,
    status,
    note: asString(req.body?.note) || '',
  };
  db.attendance.push(created);

  enforceAbsencePolicy(studentId, user);
  const stuUser = userById(student.userId);
  logActivity(
    user,
    'ATTENDANCE_RECORDED',
    'Attendance',
    created.id,
    `Marked ${stuUser?.name ?? student.studentNumber} as ${status} on ${date}.`,
  );
  res.status(201).json(enrichAttendance(created));
});

function updateAttendance(req, res) {
  const user = req.session.user;
  requireRoles(user, 'SUPERVISOR', 'DEPARTMENT');
  const id = parseRouteId(req.params.id);
  const existing = db.attendance.find((a) => a.id === id);
  if (!existing) throw new ApiError(404, `Attendance record not found: ${id}`);

  if (Object.hasOwn(req.body || {}, 'status')) {
    const nextStatus = (asString(req.body.status) || '').toUpperCase();
    if (!['PRESENT', 'ABSENT', 'LATE', 'EXCUSED'].includes(nextStatus)) {
      throw new ApiError(400, 'Invalid attendance status.');
    }
    existing.status = nextStatus;
  }
  if (Object.hasOwn(req.body || {}, 'note')) {
    existing.note = asString(req.body.note) || '';
  }

  enforceAbsencePolicy(existing.studentId, user);
  res.json(enrichAttendance(existing));
}
apiRouter.put('/attendance/:id', updateAttendance);
apiRouter.patch('/attendance/:id', updateAttendance);

apiRouter.delete('/attendance/:id', (req, res) => {
  requireRoles(req.session.user, 'SUPERVISOR', 'DEPARTMENT');
  const id = parseRouteId(req.params.id);
  const idx = db.attendance.findIndex((a) => a.id === id);
  if (idx !== -1) db.attendance.splice(idx, 1);
  res.json({ deleted: true });
});

// ============================================================
// Structured Company Evaluations (UC-07, FR-44..48)
// ============================================================
apiRouter.get('/evaluations', (req, res) => {
  res.json(scopedEvaluations(req.session.user).slice().sort((a, b) => b.id - a.id).map(enrichEvaluation));
});

apiRouter.post('/evaluations', (req, res) => {
  const user = req.session.user;
  requireRoles(user, 'SUPERVISOR', 'DEPARTMENT');

  const studentId = asNumberId(req.body?.studentId, 'student');
  const student = studentById(studentId);
  if (!student) throw new ApiError(404, 'Selected student not found.');

  const placement = activePlacementForStudent(studentId);
  const sup = supervisorByUserId(user.id);
  if (normalizeRole(user.role) === 'SUPERVISOR') {
    if (!placement || !sup || (placement.supervisorId !== sup.id && placement.companyId !== sup.companyId)) {
      throw new ApiError(403, 'You can only evaluate interns assigned to your company.');
    }
  }

  const c = req.body?.criteria || {};
  const practicalSkills = asBoundedScore(c.practicalSkills ?? 20, 25, 'Practical skills');
  const workQuality = asBoundedScore(c.workQuality ?? 20, 25, 'Quality of work');
  const communication = asBoundedScore(c.communication ?? 16, 20, 'Communication & teamwork');
  const conduct = asBoundedScore(c.conduct ?? 12, 15, 'Professional conduct');
  const punctuality = asBoundedScore(c.punctuality ?? 12, 15, 'Punctuality & attendance');

  const totalScore = Math.round((practicalSkills + workQuality + communication + conduct + punctuality) * 10) / 10;
  const attStats = studentAttendanceStats(studentId);
  const finalGrade = attStats.failedByAbsence ? 'F' : letterGradeFromScore(totalScore);

  const strengths = asString(req.body?.strengths) || 'Consistent contribution during placement.';
  const improvements = asString(req.body?.improvements) || 'Continue expanding independent problem solving.';
  const feedback = asString(req.body?.feedback) || `${strengths} ${improvements}`;

  const created = {
    id: db.nextId('evaluations'),
    studentId,
    supervisorId: sup?.id ?? placement?.supervisorId ?? null,
    evaluationDate: todayDateString(0),
    criteria: { practicalSkills, workQuality, communication, conduct, punctuality },
    totalScore,
    grade: finalGrade,
    scores: `Skills ${practicalSkills}/25 · Quality ${workQuality}/25 · Comm ${communication}/20 · Conduct ${conduct}/15 · Punctuality ${punctuality}/15`,
    strengths,
    improvements,
    feedback,
    status: 'SUBMITTED',
  };
  db.evaluations.push(created);

  const stuUser = userById(student.userId);
  if (stuUser) {
    pushNotification(
      stuUser.id,
      `Company evaluation submitted by ${user.name} (${totalScore}/100 · Grade ${finalGrade}).`,
      'EVALUATION',
    );
  }
  notifyRole(
    'DEPARTMENT',
    `New company evaluation received for ${stuUser?.name ?? student.studentNumber}: ${totalScore}/100 (${finalGrade}).`,
    'EVALUATION',
  );
  logActivity(
    user,
    'EVALUATION_SUBMITTED',
    'Evaluation',
    created.id,
    `Submitted company evaluation for ${stuUser?.name ?? student.studentNumber} (${totalScore}/100, ${finalGrade}).`,
  );
  res.status(201).json(enrichEvaluation(created));
});

apiRouter.delete('/evaluations/:id', (req, res) => {
  requireRoles(req.session.user, 'DEPARTMENT', 'SUPERVISOR');
  const id = parseRouteId(req.params.id);
  const idx = db.evaluations.findIndex((e) => e.id === id);
  if (idx !== -1) db.evaluations.splice(idx, 1);
  res.json({ deleted: true });
});

// ============================================================
// Final Academic Results (FR-16, FR-50)
// ============================================================
apiRouter.get('/results', (req, res) => {
  res.json(scopedResults(req.session.user).slice().sort((a, b) => b.id - a.id).map(enrichResult));
});

apiRouter.post('/results', (req, res) => {
  const user = req.session.user;
  requireRoles(user, 'DEPARTMENT');

  const studentId = asNumberId(req.body?.studentId, 'student');
  const student = studentById(studentId);
  if (!student) throw new ApiError(404, 'Selected student not found.');

  const attStats = studentAttendanceStats(studentId);
  const rawScore = Number(req.body?.score ?? 0);
  const score = Number.isFinite(rawScore) ? Math.max(0, Math.min(100, rawScore)) : 0;

  const forcedFail = attStats.failedByAbsence;
  const grade = forcedFail ? 'F' : asString(req.body?.grade) || letterGradeFromScore(score);
  const details =
    asString(req.body?.resultDetails) ||
    (forcedFail
      ? `Automatic Grade F — ${attStats.absent} recorded absences exceed limit.`
      : `Final Assessment: ${grade} (${score}/100) · ${PROGRAM_CREDIT_HOURS} credit hours.`);

  const created = {
    id: db.nextId('results'),
    studentId,
    grade,
    score: forcedFail ? 0 : score,
    creditHours: PROGRAM_CREDIT_HOURS,
    ruleApplied: forcedFail ? 'FIVE_ABSENCE_FAIL_RULE' : 'STANDARD_ASSESSMENT',
    resultDetails: details,
    submissionDate: todayDateString(0),
    submittedByUserId: user.id,
  };
  db.results.push(created);

  const stuUser = userById(student.userId);
  if (stuUser) {
    pushNotification(stuUser.id, `Final internship result posted: Grade ${grade}.`, 'RESULT');
  }
  logActivity(user, 'RESULT_RECORDED', 'Result', created.id, `Recorded final result (${grade}) for ${stuUser?.name ?? student.studentNumber}.`);
  res.status(201).json(enrichResult(created));
});

apiRouter.delete('/results/:id', (req, res) => {
  requireRoles(req.session.user, 'DEPARTMENT');
  const id = parseRouteId(req.params.id);
  const idx = db.results.findIndex((r) => r.id === id);
  if (idx !== -1) db.results.splice(idx, 1);
  res.json({ deleted: true });
});

// ============================================================
// Finance & Payments (UC-06, FR-33..39, FR-43)
// ============================================================
apiRouter.get('/payments', (req, res) => {
  res.json(scopedPayments(req.session.user).slice().sort((a, b) => b.id - a.id).map(enrichPayment));
});

apiRouter.post('/payments', (req, res) => {
  const user = req.session.user;
  requireRoles(user, 'FINANCE'); // Business Rule 11: Only finance processes payments

  const studentId = asNumberId(req.body?.studentId, 'student');
  const student = studentById(studentId);
  if (!student) throw new ApiError(404, 'Selected student not found.');

  const amount = asAmount(req.body?.amount);
  const reference = asString(req.body?.reference);
  if (!reference) throw new ApiError(400, 'Unique transaction reference is required.');

  // FR-39: Prevent duplicate transaction reference
  if (db.payments.some((p) => p.reference.toLowerCase() === reference.toLowerCase())) {
    throw new ApiError(409, `Duplicate transaction reference: ${reference} already exists.`);
  }

  const created = {
    id: db.nextId('payments'),
    studentId,
    amount,
    period: asString(req.body?.period) || 'Monthly Stipend',
    method: asString(req.body?.method) || 'Bank Transfer',
    date: todayDateString(0),
    status: 'PENDING',
    reference: reference.toUpperCase(),
    verifiedByUserId: null,
    notes: asString(req.body?.notes) || '',
  };
  db.payments.push(created);

  const stuUser = userById(student.userId);
  if (stuUser) {
    pushNotification(
      stuUser.id,
      `Payment ${created.reference} (${amount.toFixed(2)} ETB) has been initiated and is pending verification.`,
      'PAYMENT',
    );
  }
  logActivity(
    user,
    'PAYMENT_INITIATED',
    'Payment',
    created.id,
    `Initiated ${created.reference} (${amount.toFixed(2)} ETB) for ${stuUser?.name ?? student.studentNumber}.`,
  );
  res.status(201).json(enrichPayment(created));
});

function updatePaymentStatus(req, res) {
  const user = req.session.user;
  requireRoles(user, 'FINANCE');

  const id = parseRouteId(req.params.id);
  const existing = db.payments.find((p) => p.id === id);
  if (!existing) throw new ApiError(404, `Payment not found: ${id}`);

  const nextStatus = (asString(req.body?.status) || '').toUpperCase();
  if (!['PENDING', 'VERIFIED', 'PAID', 'FAILED'].includes(nextStatus)) {
    throw new ApiError(400, 'Invalid payment status.');
  }

  existing.status = nextStatus;
  if (nextStatus === 'VERIFIED' || nextStatus === 'PAID') {
    existing.verifiedByUserId = user.id;
  }

  const student = studentById(existing.studentId);
  const stuUser = student ? userById(student.userId) : null;
  if (stuUser) {
    pushNotification(
      stuUser.id,
      `Payment ${existing.reference} status updated to ${nextStatus}.`,
      'PAYMENT',
    );
  }
  logActivity(
    user,
    `PAYMENT_${nextStatus}`,
    'Payment',
    existing.id,
    `Updated ${existing.reference} to ${nextStatus} for ${stuUser?.name ?? 'Student'}.`,
  );
  res.json(enrichPayment(existing));
}
apiRouter.put('/payments/:id', updatePaymentStatus);
apiRouter.patch('/payments/:id', updatePaymentStatus);

apiRouter.delete('/payments/:id', (req, res) => {
  requireRoles(req.session.user, 'FINANCE');
  const id = parseRouteId(req.params.id);
  const idx = db.payments.findIndex((p) => p.id === id);
  if (idx !== -1) db.payments.splice(idx, 1);
  res.json({ deleted: true });
});

// ============================================================
// Notifications (FR-40..43)
// ============================================================
apiRouter.get('/notifications', (req, res) => {
  const scope = asString(req.query.scope);
  const role = normalizeRole(req.session.user.role);
  const list =
    scope && scope.toLowerCase() === 'all' && role === 'DEPARTMENT'
      ? db.notifications
      : db.notifications.filter((n) => n.userId === req.session.user.id);
  res.json(list.slice().sort((a, b) => b.id - a.id).map(enrichNotification));
});

apiRouter.post('/notifications', (req, res) => {
  const user = req.session.user;
  requireRoles(user, 'DEPARTMENT', 'MENTOR', 'SUPERVISOR', 'FINANCE');
  const recipientId = asNumberId(req.body?.userId, 'recipient') ?? user.id;
  const message = asString(req.body?.message);
  if (!message) throw new ApiError(400, 'Notification message is required.');
  const created = pushNotification(recipientId, message, 'ANNOUNCEMENT');
  res.status(201).json(enrichNotification(created));
});

function updateNotification(req, res) {
  const id = parseRouteId(req.params.id);
  const existing = db.notifications.find((n) => n.id === id);
  if (!existing) throw new ApiError(404, `Notification not found: ${id}`);
  if (existing.userId !== req.session.user.id && normalizeRole(req.session.user.role) !== 'DEPARTMENT') {
    throw new ApiError(403, 'You can only update your own notifications.');
  }
  const nextStatus = (asString(req.body?.status) || '').toUpperCase();
  if (['READ', 'UNREAD'].includes(nextStatus)) {
    existing.status = nextStatus;
  }
  res.json(enrichNotification(existing));
}
apiRouter.put('/notifications/:id', updateNotification);
apiRouter.patch('/notifications/:id', updateNotification);

apiRouter.post('/notifications/mark-all-read', (req, res) => {
  let updated = 0;
  for (const n of db.notifications) {
    if (n.userId === req.session.user.id && n.status === 'UNREAD') {
      n.status = 'READ';
      updated += 1;
    }
  }
  res.json({ updated });
});

apiRouter.delete('/notifications/:id', (req, res) => {
  const id = parseRouteId(req.params.id);
  const idx = db.notifications.findIndex((n) => n.id === id);
  if (idx !== -1) {
    const existing = db.notifications[idx];
    if (existing.userId !== req.session.user.id && normalizeRole(req.session.user.role) !== 'DEPARTMENT') {
      throw new ApiError(403, 'You can only delete your own notifications.');
    }
    db.notifications.splice(idx, 1);
  }
  res.json({ deleted: true });
});

// ============================================================
// Directory, Audit Logs & Management Endpoints
// ============================================================
apiRouter.get('/students', (req, res) => res.json(scopedStudents(req.session.user).map(enrichStudent)));
apiRouter.get('/companies', (_req, res) => res.json(db.companies.map(enrichCompany)));
apiRouter.get('/mentors', (_req, res) => res.json(db.mentors.map(enrichMentor)));
apiRouter.get('/supervisors', (_req, res) => res.json(db.supervisors.map(enrichSupervisor)));
apiRouter.get('/departments', (_req, res) => res.json(db.departments));
apiRouter.get('/users', (req, res) => {
  res.json(db.users.map((u) => ({ id: u.id, name: u.name, email: u.email, role: u.role })));
});
apiRouter.get('/activity-logs', (req, res) => {
  requireRoles(req.session.user, 'DEPARTMENT');
  res.json(db.activityLogs.slice().sort((a, b) => b.id - a.id).slice(0, 60));
});

// Department can register a new partner company
apiRouter.post('/companies', (req, res) => {
  requireRoles(req.session.user, 'DEPARTMENT');
  const name = asString(req.body?.name);
  const address = asString(req.body?.address);
  const contact = asString(req.body?.contact);
  if (!name || !address || !contact) {
    throw new ApiError(400, 'Company name, address, and contact email are required.');
  }
  const created = {
    id: db.nextId('companies'),
    name,
    industry: asString(req.body?.industry) || 'Technology',
    address,
    contact,
    totalSlots: Math.max(1, asInteger(req.body?.totalSlots, 'slots') || 3),
    description: asString(req.body?.description) || 'Industrial attachment opportunity.',
    status: 'APPROVED',
  };
  db.companies.push(created);
  logActivity(req.session.user, 'COMPANY_ADDED', 'Company', created.id, `Registered partner company ${created.name}.`);
  res.status(201).json(enrichCompany(created));
});

// Unknown /api route
apiRouter.use((req, res) => {
  res.status(404).json({ error: `Endpoint not found: ${req.method} /api${req.path}` });
});

app.use('/api', apiRouter);

// Serve built React frontend + SPA fallback
if (fs.existsSync(STATIC_ROOT)) {
  app.use(express.static(STATIC_ROOT));
  app.use((req, res, next) => {
    if (req.method !== 'GET' || req.path.startsWith('/api')) return next();
    const indexPath = path.join(STATIC_ROOT, 'index.html');
    if (fs.existsSync(indexPath)) return res.sendFile(indexPath);
    next();
  });
}

app.use((err, _req, res, _next) => {
  const status = err instanceof ApiError ? err.status : err?.status || 500;
  const message = err?.message || 'Internal server error.';
  res.status(status).json({ error: message });
});

app.listen(PORT, HOST, () => {
  console.log(`InternConnect SRS server listening on http://${HOST}:${PORT}`);
});
