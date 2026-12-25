/**
 * Contrats TypeScript des DTO REST réellement exposés par le backend Spring.
 * Aucun champ n'est inventé : chaque interface recopie un DTO de
 * src/main/java/com/iit/internship/dto.
 */

export type Role =
  | 'PEDAGOGICAL_ADMIN'
  | 'SUPERVISOR_TEACHER'
  | 'STUDENT'
  | 'INDUSTRIAL_SUPERVISOR';

export interface CurrentUser {
  userId: number;
  email: string;
  firstName: string;
  lastName: string;
  role: Role;
  mustChangePassword: boolean;
}

export interface CsrfToken {
  token: string;
  headerName: string;
}

export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  fieldErrors: Record<string, string>;
}

/* ---------- Stages ---------- */

export type InternshipStatus =
  | 'DRAFT'
  | 'SUBMITTED'
  | 'VALIDATED'
  | 'IN_PROGRESS'
  | 'COMPLETED'
  | 'CANCELLED';

export type InternshipType = 'INITIAL' | 'PERFECTIONNEMENT' | 'PFA' | 'PFE';
export type InternshipLocation = 'COMPANY' | 'UNIVERSITY';

export interface Internship {
  id: number;
  title: string;
  description: string | null;
  startDate: string;
  endDate: string;
  status: InternshipStatus;
  type: InternshipType;
  location: InternshipLocation;
  studentId: number;
  specialtyId: number | null;
  specialtyCode: string | null;
  specialtyName: string | null;
  specialtyAcademicYear: number | null;
  companyId: number | null;
  companyName: string | null;
  companyRegistrationNumber: string | null;
  supervisionId: number | null;
  teacherId: number | null;
  teacherFirstName: string | null;
  teacherLastName: string | null;
  teacherEmail: string | null;
  industrialSupervisorId: number | null;
  industrialSupervisorName: string | null;
  industrialSupervisorEmail: string | null;
  createdAt: string;
  updatedAt: string;
}

/** One hit returned by the global topbar search. */
export interface GlobalSearchInternshipHit {
  id: number;
  title: string;
  studentName: string | null;
  companyName: string | null;
  status: InternshipStatus;
  type: InternshipType;
  location: InternshipLocation;
}

export interface GlobalSearchStudentHit {
  id: number;
  firstName: string | null;
  lastName: string | null;
  email: string | null;
  studentNumber: string | null;
}

export interface GlobalSearchCompanyHit {
  id: number;
  name: string;
  city: string | null;
  country: string | null;
  contactName: string | null;
}

export interface InternshipStats {
  total: number;
  byStatus: Record<string, number>;
  byType: Record<string, number>;
}

export type InternshipStatusChangeType =
  | 'CREATE'
  | 'SUBMIT'
  | 'REJECT'
  | 'VALIDATE'
  | 'START'
  | 'COMPLETE'
  | 'CANCEL';

export interface InternshipStatusHistory {
  id: number;
  internshipId: number;
  fromStatus: InternshipStatus | null;
  toStatus: InternshipStatus;
  eventType: InternshipStatusChangeType;
  reason: string | null;
  actorId: number | null;
  occurredAt: string;
}

export interface InternshipUpdatePayload {
  title: string;
  description?: string | null;
  startDate: string;
  endDate: string;
}

/** Corps exact de POST /api/internships (InternshipCreateRequest). */
export interface InternshipCreatePayload {
  title: string;
  description?: string | null;
  startDate: string;
  endDate: string;
  type: InternshipType;
  location: InternshipLocation;
  companyId?: number | null;
  supervisionId?: number | null;
  industrialSupervisorId?: number | null;
}

export interface ReasonPayload {
  reason: string;
}

/* ---------- Comptes ---------- */

export type AcademicTitle = 'PROFESSOR' | 'ASSOCIATE_PROFESSOR' | 'LECTURER' | 'INSTRUCTOR';

export interface Student {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  enabled: boolean;
  studentNumber: string;
  program: string | null;
  yearOfStudy: number | null;
  phone: string | null;
}

export interface Teacher {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  enabled: boolean;
  title: AcademicTitle | null;
  department: string | null;
  office: string | null;
  phone: string | null;
}

export interface StudentCreation {
  profile: Student;
  temporaryPassword: string;
}

export interface StudentPasswordReset {
  profile: Student;
  temporaryPassword: string;
}

export interface TeacherCreation {
  profile: Teacher;
  temporaryPassword: string;
}

export interface StudentCreatePayload {
  email: string;
  firstName: string;
  lastName: string;
  studentNumber: string;
  program?: string | null;
  yearOfStudy?: number | null;
  phone?: string | null;
}

export interface StudentUpdatePayload {
  studentNumber: string;
  program?: string | null;
  yearOfStudy?: number | null;
  phone?: string | null;
}

export interface TeacherCreatePayload {
  email: string;
  firstName: string;
  lastName: string;
  title?: AcademicTitle | null;
  department?: string | null;
  office?: string | null;
  phone?: string | null;
}

export interface TeacherUpdatePayload {
  title?: AcademicTitle | null;
  department?: string | null;
  office?: string | null;
  phone?: string | null;
}

/* ---------- Entreprises ---------- */

export interface Company {
  id: number;
  name: string;
  registrationNumber: string;
  country: string;
  addressLine1: string | null;
  addressLine2: string | null;
  postalCode: string | null;
  city: string | null;
  contactFirstName: string | null;
  contactLastName: string | null;
  contactEmail: string | null;
  contactPhone: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface CompanyPayload {
  name: string;
  registrationNumber: string;
  country: string;
  addressLine1?: string | null;
  addressLine2?: string | null;
  postalCode?: string | null;
  city?: string | null;
  contactFirstName?: string | null;
  contactLastName?: string | null;
  contactEmail?: string | null;
  contactPhone?: string | null;
}

/* ---------- Spécialités ---------- */

export interface Specialty {
  id: number;
  code: string;
  name: string;
  description: string | null;
  active: boolean;
}

export interface SpecialtyPayload {
  code: string;
  name: string;
  description: string | null;
  active: boolean;
}

/* ---------- Affectations ---------- */

/** Miroir de SpecialtyAssignmentResponse (historique des spécialités). */
export interface SpecialtyAssignment {
  id: number;
  studentId: number;
  specialtyId: number;
  specialtyCode: string | null;
  specialtyName: string | null;
  academicYear: number | null;
  startDate: string;
  endDate: string | null;
  createdAt: string;
}

export interface SupervisionAssignment {
  id: number;
  studentId: number;
  teacherId: number;
  academicYear: number;
  assignedAt: string;
}

export interface SupervisionAssignmentCreatePayload {
  studentId: number;
  teacherId: number;
  academicYear: number;
}

export interface SupervisionAssignmentOption {
  id: number;
  teacherId: number | null;
  teacherFirstName: string | null;
  teacherLastName: string | null;
  academicYear: number;
}

export interface IndustrialSupervisorOption {
  id: number;
  name: string;
  email: string | null;
  position: string | null;
  companyId: number;
}

export interface AssignedStudent {
  id: number;
  studentNumber: string;
  firstName: string;
  lastName: string;
  program: string | null;
  yearOfStudy: number | null;
  academicYear: number;
  assignedAt: string;
}

/* ---------- Progression ---------- */

export type ProgressStage = 'INITIAL' | 'MIDTERM' | 'FINAL';
export type ProgressStatus = 'PENDING' | 'SUBMITTED' | 'VALIDATED' | 'REJECTED';
export type DeliverableType = 'CONTRACT' | 'REPORT' | 'TIMESHEET' | 'EVALUATION_FORM' | 'OTHER';

export interface Deliverable {
  id: number;
  type: DeliverableType;
  title: string;
  url: string;
  progressSubmissionId: number;
  submittedAt: string;
}

export interface ProgressSubmission {
  id: number;
  internshipId: number;
  stage: ProgressStage;
  attemptNumber: number;
  status: ProgressStatus;
  summary: string | null;
  progressPercentage: number | null;
  reportedAt: string | null;
  submittedAt: string;
  submittedById: number;
  decidedById: number | null;
  decidedAt: string | null;
  validatorComment: string | null;
  rejectionReason: string | null;
  deliverables: Deliverable[];
}

export interface DeliverableCreatePayload {
  type: DeliverableType;
  title: string;
  url: string;
}

export interface ProgressCreatePayload {
  stage: ProgressStage;
  summary?: string | null;
  progressPercentage?: number | null;
  reportedAt?: string | null;
  deliverables?: DeliverableCreatePayload[];
}

export interface ProgressValidationPayload {
  validatorComment?: string | null;
}

export interface ProgressRejectionPayload {
  rejectionReason: string;
  validatorComment?: string | null;
}

/* ---------- Réunions ---------- */

export type MeetingMode = 'IN_PERSON' | 'VIDEO' | 'PHONE';
export type MeetingStatus = 'PLANNED' | 'COMPLETED' | 'CANCELLED';

export interface Meeting {
  id: number;
  internshipId: number;
  organizerId: number;
  organizerFirstName: string;
  organizerLastName: string;
  organizerEmail: string;
  scheduledAt: string;
  durationMinutes: number;
  mode: MeetingMode;
  locationOrLink: string | null;
  agenda: string | null;
  status: MeetingStatus;
  createdAt: string;
  updatedAt: string;
}

export interface MeetingPayload {
  scheduledAt: string;
  durationMinutes: number;
  mode: MeetingMode;
  locationOrLink?: string | null;
  agenda?: string | null;
}

/* ---------- Observations ---------- */

export type ObservationType = 'OBSERVATION' | 'RECOMMENDATION' | 'FEEDBACK';

export interface Observation {
  id: number;
  internshipId: number;
  meetingId: number | null;
  authorId: number;
  authorFirstName: string;
  authorLastName: string;
  type: ObservationType;
  content: string;
  createdAt: string;
}

export interface ObservationPayload {
  type: ObservationType;
  content: string;
}

/* ---------- Divers ---------- */

export interface PasswordChangePayload {
  currentPassword: string;
  newPassword: string;
}

export interface LoginPayload {
  email: string;
  password: string;
}
