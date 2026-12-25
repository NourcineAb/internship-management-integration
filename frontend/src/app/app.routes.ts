import type { Routes } from '@angular/router';
import { inject } from '@angular/core';
import {
  authGuard,
  homeRedirectGuard,
  passwordChangeGuard,
  roleGuard,
  ssrLoginGuard,
} from './core/guards/auth.guards';
import { ssrUrl } from './core/config/public-urls';
import { I18nService } from './core/i18n/i18n.service';
import { localizedTitleFor } from './core/i18n/route-titles';

/**
 * Helper pour les titres de route localisés.
 * Utilise `inject()` pour récupérer le service I18nService.
 * @param defaultTitle Titre par défaut (FR) si pas de traduction
 */
export function localizedTitle(defaultTitle: string): string {
  const i18n = inject(I18nService);
  return localizedTitleFor(defaultTitle, i18n.currentLang());
}

export const routes: Routes = [
  {
    path: 'login',
    canActivate: [ssrLoginGuard],
    children: [],
  },
  {
    path: 'change-password',
    canActivate: [() => {
      window.location.assign(ssrUrl('/app/account/password'));
      return false;
    }],
    children: [],
  },
  {
    path: 'forbidden',
    title: () => localizedTitle('Accès refusé · Internship Management'),
    loadComponent: () => import('./features/auth/forbidden/forbidden').then((m) => m.Forbidden),
  },
  {
    path: '',
    pathMatch: 'full',
    canActivate: [homeRedirectGuard],
    children: [],
  },
  {
    path: '',
    loadComponent: () => import('./layouts/shell/shell').then((m) => m.Shell),
    canActivate: [authGuard, passwordChangeGuard],
    children: [
      {
        path: 'admin',
        canActivate: [() => {
          window.location.assign(ssrUrl('/app/admin'));
          return false;
        }],
        children: [],
      },
      {
        path: 'teacher',
        canActivate: [roleGuard(['SUPERVISOR_TEACHER'])],
        children: [
          {
            path: '',
            title: () => localizedTitle('Tableau de bord · Enseignant'),
            loadComponent: () =>
              import('./features/teacher/dashboard/teacher-dashboard').then((m) => m.TeacherDashboard),
          },
          {
            path: 'students',
            title: () => localizedTitle('Mes étudiants · Enseignant'),
            loadComponent: () =>
              import('./features/teacher/students/teacher-students').then((m) => m.TeacherStudents),
          },
          {
            path: 'internships',
            title: () => localizedTitle('Stages suivis · Enseignant'),
            loadComponent: () =>
              import('./features/teacher/internships/teacher-internships').then(
                (m) => m.TeacherInternships,
              ),
          },
          {
            path: 'internships/:id',
            title: () => localizedTitle('Suivi du stage · Enseignant'),
            loadComponent: () =>
              import('./features/teacher/internships/teacher-internship-detail').then(
                (m) => m.TeacherInternshipDetail,
              ),
          },
        ],
      },
      {
        path: 'student',
        canActivate: [roleGuard(['STUDENT'])],
        children: [
          {
            path: '',
            title: () => localizedTitle('Tableau de bord · Étudiant'),
            loadComponent: () =>
              import('./features/student/dashboard/student-dashboard').then((m) => m.StudentDashboard),
          },
          {
            path: 'internships',
            title: () => localizedTitle('Mes stages · Étudiant'),
            loadComponent: () =>
              import('./features/student/internships/student-internships').then(
                (m) => m.StudentInternships,
              ),
          },
          {
            path: 'internships/new',
            title: () => localizedTitle('Déclarer un stage · Étudiant'),
            canActivate: [roleGuard(['STUDENT'])],
            loadComponent: () =>
              import('./features/student/internships/student-internship-form').then(
                (m) => m.StudentInternshipForm,
              ),
          },
          {
            path: 'internships/:id/edit',
            title: () => localizedTitle('Modifier mon stage · Étudiant'),
            canActivate: [roleGuard(['STUDENT'])],
            loadComponent: () =>
              import('./features/student/internships/student-internship-form').then(
                (m) => m.StudentInternshipForm,
              ),
          },
          {
            path: 'internships/:id',
            title: () => localizedTitle('Mon stage · Étudiant'),
            loadComponent: () =>
              import('./features/student/internships/student-internship-detail').then(
                (m) => m.StudentInternshipDetail,
              ),
          },
        ],
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
