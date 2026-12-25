import type { UiLang } from '../ui/lang';
import { MSGS } from './messages';

/** Maps the default French route title used in app.routes.ts to its MSGS.routes key. */
const PAGE_TITLE_KEYS: Record<string, string> = {
  'Connexion · Internship Management': 'login',
  'Changement de mot de passe · Internship Management': 'changePassword',
  'Accès refusé · Internship Management': 'forbidden',
  'Tableau de bord · Administration': 'adminDashboard',
  'Étudiants · Administration': 'adminStudents',
  'Nouvel étudiant · Administration': 'adminStudents',
  'Modifier un étudiant · Administration': 'adminStudents',
  'Enseignants · Administration': 'adminTeachers',
  'Nouvel enseignant · Administration': 'adminTeachers',
  'Modifier un enseignant · Administration': 'adminTeachers',
  'Entreprises · Administration': 'adminCompanies',
  'Nouvelle entreprise · Administration': 'adminCompanies',
  'Modifier une entreprise · Administration': 'adminCompanies',
  'Spécialités · Administration': 'adminSpecialties',
  'Nouvelle spécialité · Administration': 'adminSpecialties',
  'Modifier une spécialité · Administration': 'adminSpecialties',
  'Affectations · Administration': 'adminAssignments',
  'Stages · Administration': 'adminInternships',
  'Détail du stage · Administration': 'adminInternshipDetail',
  'Demandes de spécialité · Administration': 'adminSpecialtyRequests',
  'Tableau de bord · Enseignant': 'teacherDashboard',
  'Tableau de bord · Étudiant': 'studentDashboard',
  'Mes stages · Étudiant': 'studentInternships',
  'Mes étudiants · Enseignant': 'teacherStudents',
  'Stages suivis · Enseignant': 'teacherInternships',
  'Suivi du stage · Enseignant': 'teacherInternshipDetail',
  'Demande de spécialité · Étudiant': 'studentSpecialtyRequest',
  'Déclarer un stage · Étudiant': 'studentInternshipNew',
  'Modifier mon stage · Étudiant': 'studentInternshipEdit',
  'Mon stage · Étudiant': 'studentInternshipDetail',
};

export function localizedTitleFor(defaultTitle: string, lang: UiLang): string {
  const key = PAGE_TITLE_KEYS[defaultTitle];
  if (key && MSGS[lang]?.routes?.[key]) {
    return MSGS[lang].routes[key];
  }
  return defaultTitle;
}

/** Returns the MSGS.routes key for a CSR route URL, so the title can update on language change. */
export function routeTitleKey(url: string): string | null {
  const path = (url.split('?')[0] ?? '').replace(/\/+$/, '') || '/';
  if (path === '/forbidden') return 'forbidden';
  if (path === '/teacher') return 'teacherDashboard';
  if (path === '/teacher/students') return 'teacherStudents';
  if (path === '/teacher/internships') return 'teacherInternships';
  if (/^\/teacher\/internships\/[^/]+$/.test(path)) return 'teacherInternshipDetail';
  if (path === '/student') return 'studentDashboard';
  if (path === '/student/internships') return 'studentInternships';
  if (path === '/student/internships/new') return 'studentInternshipNew';
  if (/^\/student\/internships\/[^/]+\/edit$/.test(path)) return 'studentInternshipEdit';
  if (/^\/student\/internships\/[^/]+$/.test(path)) return 'studentInternshipDetail';
  return null;
}
