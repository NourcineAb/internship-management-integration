import type { UiLang } from '../../core/ui/lang';
import type {
  AcademicTitle,
  DeliverableType,
  InternshipLocation,
  InternshipStatus,
  InternshipType,
  MeetingMode,
  MeetingStatus,
  ObservationType,
  ProgressStage,
  ProgressStatus,
  Role,
} from './api.models';

export type Tone = 'neutral' | 'info' | 'success' | 'warning' | 'danger';

export interface LabelMaps {
  role: Record<Role, string>;
  academicTitle: Record<AcademicTitle, string>;
  internshipStatus: Record<InternshipStatus, string>;
  internshipType: Record<InternshipType, string>;
  internshipLocation: Record<InternshipLocation, string>;
  progressStage: Record<ProgressStage, string>;
  progressStatus: Record<ProgressStatus, string>;
  deliverableType: Record<DeliverableType, string>;
  meetingMode: Record<MeetingMode, string>;
  meetingStatus: Record<MeetingStatus, string>;
  observationType: Record<ObservationType, string>;
  button: {
    save: string;
    cancel: string;
  };
}

/**
 * Maps de labels locaux, indexés par langue (`UiLang`).
 * Chaque clé de langue contient la map complète de libellés dans cette langue.
 */
export const LABELS: Record<UiLang, LabelMaps> = {
  fr: {
    role: {
      PEDAGOGICAL_ADMIN: 'Administrateur pédagogique',
      SUPERVISOR_TEACHER: 'Enseignant encadrant',
      STUDENT: 'Étudiant stagiaire',
      INDUSTRIAL_SUPERVISOR: 'Tuteur industriel',
    },
    academicTitle: {
      PROFESSOR: 'Professeur',
      ASSOCIATE_PROFESSOR: 'Professeur associé',
      LECTURER: 'Maître de conférences',
      INSTRUCTOR: "Chargé d'enseignement",
    },
    internshipStatus: {
      DRAFT: 'Brouillon',
      SUBMITTED: 'Soumis',
      VALIDATED: 'Validé',
      IN_PROGRESS: 'En cours',
      COMPLETED: 'Terminé',
      CANCELLED: 'Annulé',
    },
    internshipType: {
      INITIAL: 'Stage initial',
      PERFECTIONNEMENT: 'Perfectionnement',
      PFA: 'PFA',
      PFE: 'PFE',
    },
    internshipLocation: {
      COMPANY: 'Entreprise',
      UNIVERSITY: 'Université',
    },
    progressStage: {
      INITIAL: 'Initial',
      MIDTERM: 'Mi-parcours',
      FINAL: 'Final',
    },
    progressStatus: {
      PENDING: 'En attente',
      SUBMITTED: 'Soumis',
      VALIDATED: 'Validé',
      REJECTED: 'Rejeté',
    },
    deliverableType: {
      CONTRACT: 'Contrat',
      REPORT: 'Rapport',
      TIMESHEET: 'Feuille de présence',
      EVALUATION_FORM: "Fiche d'évaluation",
      OTHER: 'Autre',
    },
    meetingMode: {
      IN_PERSON: 'Présentiel',
      VIDEO: 'Visioconférence',
      PHONE: 'Téléphone',
    },
    meetingStatus: {
      PLANNED: 'Planifiée',
      COMPLETED: 'Terminée',
      CANCELLED: 'Annulée',
    },
    observationType: {
      OBSERVATION: 'Observation',
      RECOMMENDATION: 'Recommandation',
      FEEDBACK: 'Retour',
    },
    button: {
      save: 'Enregistrer',
      cancel: 'Annuler',
    },
  },
  en: {
    role: {
      PEDAGOGICAL_ADMIN: 'Pedagogical Administrator',
      SUPERVISOR_TEACHER: 'Supervising Teacher',
      STUDENT: 'Intern',
      INDUSTRIAL_SUPERVISOR: 'Industrial Supervisor',
    },
    academicTitle: {
      PROFESSOR: 'Professor',
      ASSOCIATE_PROFESSOR: 'Associate Professor',
      LECTURER: 'Lecturer',
      INSTRUCTOR: 'Teaching Assistant',
    },
    internshipStatus: {
      DRAFT: 'Draft',
      SUBMITTED: 'Submitted',
      VALIDATED: 'Validated',
      IN_PROGRESS: 'In Progress',
      COMPLETED: 'Completed',
      CANCELLED: 'Cancelled',
    },
    internshipType: {
      INITIAL: 'Initial Internship',
      PERFECTIONNEMENT: 'Perfectionment',
      PFA: 'PFA',
      PFE: 'PFE',
    },
    internshipLocation: {
      COMPANY: 'Company',
      UNIVERSITY: 'University',
    },
    progressStage: {
      INITIAL: 'Initial',
      MIDTERM: 'Mid-term',
      FINAL: 'Final',
    },
    progressStatus: {
      PENDING: 'Pending',
      SUBMITTED: 'Submitted',
      VALIDATED: 'Validated',
      REJECTED: 'Rejected',
    },
    deliverableType: {
      CONTRACT: 'Contract',
      REPORT: 'Report',
      TIMESHEET: 'Timesheet',
      EVALUATION_FORM: 'Evaluation Form',
      OTHER: 'Other',
    },
    meetingMode: {
      IN_PERSON: 'In-Person',
      VIDEO: 'Video',
      PHONE: 'Phone',
    },
    meetingStatus: {
      PLANNED: 'Planned',
      COMPLETED: 'Completed',
      CANCELLED: 'Cancelled',
    },
    observationType: {
      OBSERVATION: 'Observation',
      RECOMMENDATION: 'Recommendation',
      FEEDBACK: 'Feedback',
    },
    button: {
      save: 'Save',
      cancel: 'Cancel',
    },
  },
  ar: {
    role: {
      PEDAGOGICAL_ADMIN: 'المدير الأكاديمي',
      SUPERVISOR_TEACHER: 'المشرف الأكاديمي',
      STUDENT: 'الطالب',
      INDUSTRIAL_SUPERVISOR: 'المشرف الصناعي',
    },
    academicTitle: {
      PROFESSOR: 'أستاذ',
      ASSOCIATE_PROFESSOR: 'أستاذ مساعد',
      LECTURER: 'أستاذ محاضر',
      INSTRUCTOR: 'أستاذ متعاون',
    },
    internshipStatus: {
      DRAFT: 'مسودة',
      SUBMITTED: 'مُقدَّم',
      VALIDATED: 'مُصادَق عليه',
      IN_PROGRESS: 'قيد التنفيذ',
      COMPLETED: 'مكتمل',
      CANCELLED: 'ملغى',
    },
    internshipType: {
      INITIAL: 'تدريب أولي',
      PERFECTIONNEMENT: 'تدريب تحسيني',
      PFA: 'PFA',
      PFE: 'PFE',
    },
    internshipLocation: {
      COMPANY: 'شركة',
      UNIVERSITY: 'جامعة',
    },
    progressStage: {
      INITIAL: 'مبدئي',
      MIDTERM: 'منتصف',
      FINAL: 'نهائي',
    },
    progressStatus: {
      PENDING: 'قيد الانتظار',
      SUBMITTED: 'مُقدَّم',
      VALIDATED: 'مُصادَق عليه',
      REJECTED: 'مرفوض',
    },
    deliverableType: {
      CONTRACT: 'عقد',
      REPORT: 'تقرير',
      TIMESHEET: 'سجل الحضور',
      EVALUATION_FORM: 'استمارة التقييم',
      OTHER: 'أخرى',
    },
    meetingMode: {
      IN_PERSON: 'حضوري',
      VIDEO: 'عن بُعد',
      PHONE: 'هاتفي',
    },
    meetingStatus: {
      PLANNED: 'مُخطَّط لها',
      COMPLETED: 'مُكتملة',
      CANCELLED: 'ملغاة',
    },
    observationType: {
      OBSERVATION: 'ملاحظة',
      RECOMMENDATION: 'توصية',
      FEEDBACK: 'تغذية راجعة',
    },
    button: {
      save: 'حفظ',
      cancel: 'إلغاء',
    },
  },
};

// Export individual maps for backward compatibility
export const ROLE_LABELS = LABELS.fr.role;
export const INTERNSHIP_STATUS_LABELS = LABELS.fr.internshipStatus;
export const INTERNSHIP_STATUS_TONES: Record<InternshipStatus, Tone> = {
  DRAFT: 'neutral',
  SUBMITTED: 'warning',
  VALIDATED: 'info',
  IN_PROGRESS: 'info',
  COMPLETED: 'success',
  CANCELLED: 'danger',
};
export const INTERNSHIP_TYPE_LABELS = LABELS.fr.internshipType;
export const INTERNSHIP_LOCATION_LABELS = LABELS.fr.internshipLocation;
export const PROGRESS_STAGE_LABELS = LABELS.fr.progressStage;
export const PROGRESS_STATUS_LABELS = LABELS.fr.progressStatus;
export const PROGRESS_STATUS_TONES: Record<ProgressStatus, Tone> = {
  PENDING: 'neutral',
  SUBMITTED: 'warning',
  VALIDATED: 'success',
  REJECTED: 'danger',
};
export const DELIVERABLE_TYPE_LABELS = LABELS.fr.deliverableType;
export const MEETING_MODE_LABELS = LABELS.fr.meetingMode;
export const MEETING_STATUS_LABELS = LABELS.fr.meetingStatus;
export const MEETING_STATUS_TONES: Record<MeetingStatus, Tone> = {
  PLANNED: 'info',
  COMPLETED: 'success',
  CANCELLED: 'danger',
};
export const OBSERVATION_TYPE_LABELS = LABELS.fr.observationType;
export const OBSERVATION_TYPE_TONES: Record<ObservationType, Tone> = {
  OBSERVATION: 'info',
  RECOMMENDATION: 'warning',
  FEEDBACK: 'neutral',
};
export const ACADEMIC_TITLE_LABELS = {
  PROFESSOR: 'Professeur',
  ASSOCIATE_PROFESSOR: 'Professeur associé',
  LECTURER: 'Maître de conférences',
  INSTRUCTOR: "Chargé d'enseignement",
};

/**
 * Retourne le libellé traduit à partir d'une map locale (Record<T, string>).
 * @param map Map locale-keyed
 * @param value Valeur à traduire
 */
export function labelOf<T extends string>(
  map: Record<T, string>,
  value: T | null | undefined,
): string {
  return value ? (map[value] ?? value) : '—';
}

export function fullName(
  person: { firstName: string | null; lastName: string | null } | null | undefined,
): string {
  if (!person) {
    return '—';
  }
  return [person.firstName, person.lastName].filter(Boolean).join(' ') || '—';
}

export function initials(firstName: string | null, lastName: string | null): string {
  return `${firstName?.[0] ?? ''}${lastName?.[0] ?? ''}`.toUpperCase() || '?';
}

/**
 * Formate une date selon la locale fournie (par défaut fr-FR).
 * Doit être appelé avec la locale active du I18nService.
 * @param value Valeur de date (ISO string ou null)
 * @param locale Locale (fr-FR, en-US, ar-MA). Par défaut: fr-FR.
 */
export function formatDate(
  value: string | null | undefined,
  locale: string = 'fr-FR',
): string {
  if (!value) {
    return '—';
  }
  const date = new Date(value);
  return Number.isNaN(date.getTime())
    ? value
    : new Intl.DateTimeFormat(locale, { dateStyle: 'medium' }).format(date);
}

/**
 * Formate une date et une heure selon la locale fournie (par défaut fr-FR).
 * Doit être appelé avec la locale active du I18nService.
 * @param value Valeur de date (ISO string ou null)
 * @param locale Locale (fr-FR, en-US, ar-MA). Par défaut: fr-FR.
 */
export function formatDateTime(
  value: string | null | undefined,
  locale: string = 'fr-FR',
): string {
  if (!value) {
    return '—';
  }
  const date = new Date(value);
  return Number.isNaN(date.getTime())
    ? value
    : new Intl.DateTimeFormat(locale, { dateStyle: 'medium', timeStyle: 'short' }).format(date);
}