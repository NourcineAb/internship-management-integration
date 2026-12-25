import type { UiLang } from '../ui/lang';
import { API_ERROR_AR, API_ERROR_EN, API_ERROR_FR, type ApiErrorMsgs } from '../../shared/models/api-error';

/**
 * Message catalog structured by UI area
 */
export interface NavMsgs {
  role: Record<string, string>;
  items: Record<string, string>;
  disabled: string;
  space: string;
  navAriaLabel: string;
}

export interface ToastMsgs {
  close: string;
  logout: string;
  internshipCreated: string;
  internshipUpdated: string;
  passwordCopied: string;
  passwordCopyFailed: string;
}

export interface PageMsgs {
  adminDashboard: {
    title: string;
    subtitle: string;
    allInternships: string;
    totalInternships: string;
    allPromotionsHint: string;
    byStatusHint: string;
    internshipsByType: string;
    noInternships: string;
    quickAccess: string;
    manageStudents: string;
    manageTeachers: string;
    manageCompanies: string;
    assignTeacher: string;
    recentInternships: string;
    viewAll: string;
    recentEmptyTitle: string;
    recentEmptyText: string;
    noSpecialty: string;
    studentFallback: string;
  };
  teacherDashboard: {
    title: string;
    subtitle: string;
    assignedStudents: string;
    assignedStudentsHint: string;
    trackedInternships: string;
    trackedInternshipsHint: string;
    toReview: string;
    toReviewHint: string;
    recentInternships: string;
    allInternships: string;
    emptyInternshipsTitle: string;
    emptyInternshipsText: string;
    colInternship: string;
    colCompany: string;
    colStatus: string;
    studentFallback: string;
    track: string;
    viewAll: string;
    noAssignments: string;
  };
  studentDashboard: {
    title: string;
    subtitle: string;
    declareInternship: string;
    myInternships: string;
    myInternshipsHint: string;
    inProgress: string;
    inProgressHint: string;
    toFollow: string;
    toFollowHint: string;
    myInternship: string;
    allInternships: string;
    company: string;
    period: string;
    supervisor: string;
    openTracking: string;
    emptyTitle: string;
    emptyText: string;
  };
  adminInternshipList: {
    title: string;
    subtitle: string;
    globalSearch: string;
    searchPlaceholder: string;
    navAriaLabel: string;
    allPromotionsHint: string;
    countLabel: string;
    noInternships: string;
    recentEmptyText: string;
    noSpecialty: string;
    noMatch: string;
    table: {
      title: string;
      student: string;
      company: string;
      period: string;
      status: string;
      action: string;
      view: string;
    };
  };
  adminInternshipDetail: {
    subtitle: string;
    backToList: string;
    infosTitle: string;
    kv: {
      student: string;
      company: string;
      supervisor: string;
      type: string;
      location: string;
      period: string;
      description: string;
    };
    actionsTitle: string;
    btn: {
      validate: string;
      reject: string;
      start: string;
      complete: string;
      cancel: string;
    };
    noTransitions: string;
    reasonLabel: string;
    confirm: string;
    cancel: string;
    historyTitle: string;
    noHistory: string;
    notFound: string;
    updatedToast: string;
  };
  studentInternshipList: {
    title: string;
    subtitle: string;
    addButton: string;
    allPromotionsHint: string;
    countLabel: string;
    noInternships: string;
    recentEmptyText: string;
    noSpecialty: string;
    searchPlaceholder: string;
    searchAriaLabel: string;
    filterAriaLabel: string;
    noMatch: string;
    table: {
      internship: string;
      company: string;
      supervisor: string;
      period: string;
      status: string;
      view: string;
      edit: string;
    };
  };
  studentInternshipDetail: {
    subtitle: string;
    editDraft: string;
    submitting: string;
    submit: string;
    backToList: string;
    infosTitle: string;
    kv: {
      company: string;
      supervisor: string;
      period: string;
      typeLocation: string;
      specialty: string;
      description: string;
    };
    progressTitle: string;
    declareProgress: string;
    newDeclaration: string;
    stage: string;
    percentage: string;
    reportedAt: string;
    summary: string;
    deliverablesTitle: string;
    addLink: string;
    type: string;
    title: string;
    url: string;
    removeLinkAria: string;
    submitDeclaration: string;
    cancel: string;
    noProgress: string;
    attempt: string;
    noSummary: string;
    declaredOn: string;
    observationsTitle: string;
    noObservations: string;
    notFound: string;
    submittedToast: string;
    progressSubmittedToast: string;
    deliverableInvalid: string;
  };
  teacherInternshipList: {
    title: string;
    subtitle: string;
    searchPlaceholder: string;
    searchAriaLabel: string;
    filterAriaLabel: string;
    allStatuses: string;
    countLabel: string;
    emptyTitle: string;
    emptyText: string;
    noSpecialty: string;
    noMatch: string;
    table: {
      internship: string;
      student: string;
      company: string;
      period: string;
      status: string;
      open: string;
    };
  };
  teacherInternshipDetail: {
    subtitle: string;
    backToList: string;
    infosTitle: string;
    kv: {
      student: string;
      company: string;
      period: string;
      typeLocation: string;
      description: string;
    };
    progressTitle: string;
    noProgress: string;
    attempt: string;
    noSummary: string;
    progressDeclared: string;
    comment: string;
    rejectionReason: string;
    validate: string;
    reject: string;
    rejectReasonLabel: string;
    rejectCommentLabel: string;
    confirmReject: string;
    cancel: string;
    meetingsTitle: string;
    planMeeting: string;
    editMeeting: string;
    newMeeting: string;
    dateLabel: string;
    durationLabel: string;
    mode: string;
    location: string;
    agenda: string;
    save: string;
    noMeetings: string;
    minutes: string;
    edit: string;
    cancelMeeting: string;
    observationsTitle: string;
    addObservation: string;
    type: string;
    content: string;
    publish: string;
    noObservations: string;
    notFound: string;
    meetingPlannedToast: string;
    meetingUpdatedToast: string;
    meetingCancelledToast: string;
    observationAddedToast: string;
    stepValidatedToast: string;
    stepRejectedToast: string;
  };
  teacherForm: {
    titleNew: string;
    titleEdit: string;
    subtitleNew: string;
    subtitleEdit: string;
    back: string;
    createdTitle: string;
    createdBodyBefore: string;
    createdBodyAfter: string;
    copy: string;
    emailLabel: string;
    fullNameLabel: string;
    accountLabel: string;
    active: string;
    disabled: string;
    firstNameLabel: string;
    lastNameLabel: string;
    emailRequired: string;
    firstNameRequired: string;
    lastNameRequired: string;
    titleLabel: string;
    titleUnset: string;
    departmentLabel: string;
    officeLabel: string;
    phoneLabel: string;
    saving: string;
    saveEdit: string;
    createButton: string;
    cancel: string;
    updatedToast: string;
    createdToast: string;
  };
  teachersList: {
    pageTitle: string;
    pageSubtitle: string;
    newTeacherButton: string;
    searchPlaceholder: string;
    countLabel: string;
    emptyTitle: string;
    emptyText: string;
    createTeacherButton: string;
    colName: string;
    colTitle: string;
    colDepartment: string;
    colOffice: string;
    colAccount: string;
    active: string;
    disabled: string;
    edit: string;
    noMatch: string;
  };

  studentInternshipForm: {
    title: string;
    subtitle: string;
    fields: {
      title: string;
      description: string;
      startDate: string;
      endDate: string;
      type: string;
      location: string;
      companyId: string;
      industrialSupervisorId: string;
      supervisionId: string;
      companyIdPlaceholder: string;
      industrialSupervisorPlaceholder: string;
      supervisionIdPlaceholder: string;
    };
    hints: {
      assignmentValidPeriod: string;
      industrialSupervisor: string;
      supervision: string;
      noIndustrialSupervisors: string;
      noSupervisionAssignment: string;
      universityNoCompany: string;
      companyPfaPfe: string;
      companyInitialPerfectionnement: string;
      editOnlyTitleDescDates: string;
    };
    validation: {
      titleRequired: string;
      titleMaxlength: string;
      startDateRequired: string;
      endDateRequired: string;
      endDateBeforeStart: string;
      companyIdRequired: string;
      companyIdForbidden: string;
      industrialSupervisorIdRequired: string;
      industrialSupervisorIdForbidden: string;
      supervisionIdRequired: string;
      supervisionIdForbidden: string;
    };
    buttons: {
      submit: string;
    };
    errors: {
      notDraft: string;
    };
    assignmentEndInfinite: string;
    specialtyFallback: string;
    sessionMissing: string;
  };
  adminAssignments: {
    title: string;
    subtitle: string;
    existingTitle: string;
    emptyTitle: string;
    emptyText: string;
    table: {
      student: string;
      teacher: string;
      year: string;
      assignedAt: string;
    };
    newTitle: string;
    needBoth: string;
    createStudent: string;
    createTeacher: string;
    studentLabel: string;
    studentPlaceholder: string;
    studentRequired: string;
    teacherLabel: string;
    teacherPlaceholder: string;
    teacherRequired: string;
    yearLabel: string;
    yearInvalid: string;
    submit: string;
    submitting: string;
    createdToast: string;
    studentFallback: string;
    teacherFallback: string;
  };
  teacherStudents: {
    title: string;
    subtitle: string;
    searchPlaceholder: string;
    searchAriaLabel: string;
    yearLabel: string;
    apply: string;
    countLabel: string;
    emptyTitle: string;
    emptyText: string;
    table: {
      student: string;
      number: string;
      program: string;
      yearOfStudy: string;
      academicYear: string;
    };
    noMatch: string;
  };
  studentsList: {
    pageTitle: string;
    pageSubtitle: string;
    newStudentButton: string;
    searchPlaceholder: string;
    searchAriaLabel: string;
    countLabel: string;
    resetTitle: string;
    resetBody: string;
    resetConfirm: string;
    resetSuccess: string;
    resetCopy: string;
    resetClose: string;
    emptyTitle: string;
    emptyText: string;
    createStudentButton: string;
    colStudent: string;
    colNumber: string;
    colProgram: string;
    colYear: string;
    colAccount: string;
    active: string;
    disabled: string;
    edit: string;
    resetPassword: string;
    noMatch: string;
  };
  studentForm: {
    titleNew: string;
    titleEdit: string;
    subtitleNew: string;
    subtitleEdit: string;
    back: string;
    createdTitle: string;
    createdBodyBefore: string;
    createdBodyAfter: string;
    copy: string;
    emailLabel: string;
    fullNameLabel: string;
    accountLabel: string;
    active: string;
    disabled: string;
    studentNumberLabel: string;
    firstNameLabel: string;
    lastNameLabel: string;
    emailRequired: string;
    studentNumberRequired: string;
    firstNameRequired: string;
    lastNameRequired: string;
    programLabel: string;
    yearOfStudyLabel: string;
    phoneLabel: string;
    saving: string;
    saveEdit: string;
    createButton: string;
    cancel: string;
    updatedToast: string;
    createdToast: string;
  };
  companiesList: {
    pageTitle: string;
    pageSubtitle: string;
    newCompanyButton: string;
    searchPlaceholder: string;
    countLabel: string;
    emptyTitle: string;
    emptyText: string;
    createCompanyButton: string;
    colCompany: string;
    colRegistration: string;
    colLocation: string;
    colContact: string;
    edit: string;
    noMatch: string;
  };
  companyForm: {
    titleNew: string;
    titleEdit: string;
    subtitle: string;
    back: string;
    sectionContact: string;
    nameLabel: string;
    registrationNumberLabel: string;
    countryLabel: string;
    cityLabel: string;
    addressLabel: string;
    addressLine2Label: string;
    postalCodeLabel: string;
    contactFirstNameLabel: string;
    contactLastNameLabel: string;
    contactEmailLabel: string;
    contactPhoneLabel: string;
    nameRequired: string;
    registrationNumberRequired: string;
    countryRequired: string;
    contactEmailInvalid: string;
    saving: string;
    saveEdit: string;
    createButton: string;
    cancel: string;
    updatedToast: string;
    createdToast: string;
  };
  specialtiesList: {
    pageTitle: string;
    pageSubtitle: string;
    newSpecialtyButton: string;
    searchPlaceholder: string;
    searchAriaLabel: string;
    filterAriaLabel: string;
    filterAll: string;
    filterActive: string;
    filterInactive: string;
    countLabel: string;
    emptyTitle: string;
    emptyText: string;
    createSpecialtyButton: string;
    colCode: string;
    colName: string;
    colDescription: string;
    colStatus: string;
    colActions: string;
    active: string;
    inactive: string;
    updating: string;
    deactivate: string;
    activate: string;
    edit: string;
    noMatch: string;
     activateToast: string;
     deactivateToast: string;
     confirmActivate: string;
     confirmDeactivate: string;
  };
  specialtyForm: {
    titleNew: string;
    titleEdit: string;
    subtitle: string;
    back: string;
    codeLabel: string;
    nameLabel: string;
    descriptionLabel: string;
    activeLabel: string;
    codeRequired: string;
    codeTooLong: string;
    nameRequired: string;
    nameTooLong: string;
    descriptionTooLong: string;
    saving: string;
    saveEdit: string;
    createButton: string;
    cancel: string;
    updatedToast: string;
    createdToast: string;
    confirmCreate: string;
    confirmEdit: string;
  };

  // Add more as needed
}

export interface ButtonMsgs {
  save: string;
  cancel: string;
}

export interface TopbarMsgs {
  searchPlaceholder: string;
  searchAriaLabel: string;
  searchGroupInternships: string;
  searchGroupStudents: string;
  searchGroupCompanies: string;
  searchNoResults: string;
  themeToggleTitle: string;
  themeToggleAriaLabel: string;
  todayLabel: string;
  fontScaleGroup: string;
  fontScaleDecrease: string;
  fontScaleReset: string;
  fontScaleIncrease: string;
  themeLight: string;
  themeDark: string;
  languageLabel: string;
  dateTitle: string;
}

/** Messages communs aux formulaires (labels de champs, placeholders, états de saisie). */
export interface FieldMsgs {
  email: string;
  password: string;
  currentPassword: string;
  newPassword: string;
  confirmPassword: string;
  title: string;
  description: string;
  startDate: string;
  endDate: string;
  type: string;
  location: string;
  companyId: string;
  industrialSupervisorId: string;
  supervisionId: string;
  companyIdPlaceholder: string;
  requiredMarker: string;
  required: string;
  invalidEmail: string;
  minMaxLength: string;
  mismatch: string;
  hint12to72: string;
}

/** États d'affichage génériques (loading, empty, error, success). */
export interface StateMsgs {
  loading: string;
  loadingSubtitle: string;
  emptyTitle: string;
  emptyText: string;
  errorTitle: string;
  errorText: string;
  successTitle: string;
  successText: string;
  tryAgain: string;
  noData: string;
}

/** En-têtes de tableaux et libellés de colonnes partagés. */
export interface TableMsgs {
  id: string;
  title: string;
  student: string;
  teacher: string;
  company: string;
  specialty: string;
  status: string;
  type: string;
  location: string;
  period: string;
  date: string;
  action: string;
  actions: string;
  details: string;
  edit: string;
  delete: string;
  view: string;
  createdAt: string;
  updatedAt: string;
  none: string;
  confirmDelete: string;
  confirmDeleteMessage: string;
}

/** Messages d'authentification (login, changement de mot de passe, accès refusé). */
export interface AuthMsgs {
  brandTitle: string;
  brandSubtitle: string;
  brandAriaLabel: string;
  brandLead: string;
  passwordToChange: string;
  showPassword: string;
  hidePassword: string;
  csrfError: string;
  roleAdminLabel: string;
  roleAdminText: string;
  roleTeacherLabel: string;
  roleTeacherText: string;
  roleStudentLabel: string;
  roleStudentText: string;
  loginTitle: string;
  loginLead: string;
  loginErrorTitle: string;
  restoreErrorTitle: string;
  serviceUnavailable: string;
  loginImpossible: string;
  emailLabel: string;
  passwordLabel: string;
  emailPlaceholder: string;
  passwordPlaceholder: string;
  emailRequired: string;
  emailInvalid: string;
  passwordRequired: string;
  rememberMe: string;
  forgotPassword: string;
  forgotPasswordTitle: string;
  loginButton: string;
  loginButtonLoading: string;
  changePasswordTitle: string;
  changePasswordLead: string;
  currentPasswordLabel: string;
  newPasswordLabel: string;
  confirmPasswordLabel: string;
  currentPasswordRequired: string;
  newPasswordRequired: string;
  newPasswordLength: string;
  passwordsMismatch: string;
  changePasswordErrorTitle: string;
  changePasswordButton: string;
  changePasswordButtonLoading: string;
  changePasswordSuccess: string;
  logoutButton: string;
  forbiddenTitle: string;
  forbiddenRoleUnavailable: string;
  forbiddenNoRights: string;
  returnHome: string;
  logout: string;
  login: string;
  sidebarToggle: string;
  skipLink: string;
}

export interface Msgs {
  nav: NavMsgs;
  toast: ToastMsgs;
  page: PageMsgs;
  button: ButtonMsgs;
  topbar: TopbarMsgs;
  field: FieldMsgs;
  state: StateMsgs;
  table: TableMsgs;
  auth: AuthMsgs;
  apiError: ApiErrorMsgs;
  routes: Record<string, string>;  // route titles by route key
}

export const MSGS: Record<UiLang, Msgs> = {
  fr: {
    nav: {
      role: {
        PEDAGOGICAL_ADMIN: 'Tableau de bord',
        SUPERVISOR_TEACHER: 'Enseignants',
        STUDENT: 'Étudiant',
        INDUSTRIAL_SUPERVISOR: 'Tuteur industriel',
      },
      items: {
        '/admin': 'Tableau de bord',
        '/admin/students': 'Étudiants',
        '/admin/teachers': 'Enseignants',
        '/admin/companies': 'Entreprises',
        '/admin/specialties': 'Spécialités',
        '/admin/assignments': 'Affectations',
        '/admin/internships': 'Stages',
        '/admin/parametres': 'Paramètres',
        '/teacher': 'Tableau de bord',
        '/teacher/students': 'Mes étudiants',
        '/teacher/internships': 'Stages suivis',
        '/student': 'Tableau de bord',
        '/student/internships': 'Mes stages',
        '/student/internships/new': 'Déclarer un stage',
        '/student/internships/:id/edit': 'Modifier mon stage',
        '/student/internships/:id': 'Mon stage',
      },
      disabled: 'Bientôt disponible',
      space: 'Espace',
      navAriaLabel: 'Navigation principale',
    },
    toast: {
      close: 'Fermer',
      logout: 'Vous êtes déconnecté.',
      internshipCreated: 'Stage créé à l\'état Brouillon.',
      internshipUpdated: 'Brouillon mis à jour.',
      passwordCopied: 'Mot de passe copié.',
      passwordCopyFailed: 'Copie impossible dans ce navigateur.',
    },
    page: {
      adminDashboard: {
        title: 'Tableau de bord · Administration',
        subtitle: 'Vue d’ensemble des stages, étudiants, enseignants et entreprises.',
        allInternships: 'Tous les stages',
        totalInternships: 'Stages au total',
        allPromotionsHint: 'Toutes promotions confondues',
        byStatusHint: 'Stages avec ce statut',
        internshipsByType: 'Stages par type',
        noInternships: 'Aucun stage enregistré.',
        quickAccess: 'Accès rapides',
        manageStudents: 'Gérer les étudiants',
        manageTeachers: 'Gérer les enseignants',
        manageCompanies: 'Gérer les entreprises',
        assignTeacher: 'Affecter un enseignant',
        recentInternships: 'Derniers stages',
        viewAll: 'Voir tout',
        recentEmptyTitle: 'Aucun stage',
        recentEmptyText: 'Les stages déclarés apparaîtront ici.',
        noSpecialty: 'Sans spécialité',
        studentFallback: 'Étudiant',
      },
      teacherDashboard: {
        title: 'Tableau de bord · Enseignant',
        subtitle: 'Mes étudiants et les stages dont j’assure le suivi.',
        assignedStudents: 'Étudiants affectés',
        assignedStudentsHint: 'Affectations actives visibles',
        trackedInternships: 'Stages suivis',
        trackedInternshipsHint: 'Stages accessibles à votre compte',
        toReview: 'À examiner',
        toReviewHint: 'Stages soumis ou en progression',
        recentInternships: 'Stages récents',
        allInternships: 'Tous les stages',
        emptyInternshipsTitle: 'Aucun stage suivi',
        emptyInternshipsText: 'Les stages associés à vos étudiants apparaîtront ici.',
        colInternship: 'Stage',
        colCompany: 'Entreprise',
        colStatus: 'Statut',
        studentFallback: 'Étudiant',
        track: 'Suivre',
        viewAll: 'Voir tous',
        noAssignments: 'Aucun étudiant affecté.',
      },
      studentDashboard: {
        title: 'Tableau de bord · Étudiant',
        subtitle: 'Mes stages déclarés et leur suivi.',
        declareInternship: 'Déclarer un stage',
        myInternships: 'Mes stages',
        myInternshipsHint: 'Stages accessibles à votre compte',
        inProgress: 'En cours',
        inProgressHint: 'Stages actuellement en cours',
        toFollow: 'À suivre',
        toFollowHint: 'Brouillons, soumissions ou validations',
        myInternship: 'Mon stage',
        allInternships: 'Tous mes stages',
        company: 'Entreprise',
        period: 'Période',
        supervisor: 'Encadrant',
        openTracking: 'Ouvrir le suivi',
        emptyTitle: 'Aucun stage',
        emptyText: "Aucun stage n'est actuellement associé à votre compte.",
      },
      adminInternshipList: {
        title: 'Stages · Administration',
        subtitle: 'Tous les stages de l’établissement, recherche et filtres inclus.',
        globalSearch: 'Recherche des stages',
        searchPlaceholder: 'Rechercher par titre, étudiant, entreprise…',
        navAriaLabel: 'Filtrer par statut',
        allPromotionsHint: 'Tous les statuts',
        countLabel: 'stage(s)',
        noInternships: 'Aucun stage',
        recentEmptyText: 'Aucun stage n’a encore été enregistré.',
        noSpecialty: 'Sans spécialité',
        noMatch: 'Aucun stage ne correspond aux filtres.',
        table: {
          title: 'Stage',
          student: 'Étudiant',
          company: 'Entreprise',
          period: 'Période',
          status: 'Statut',
          action: 'Action',
          view: 'Consulter',
        },
      },
      adminInternshipDetail: {
        subtitle: 'Détail administratif et cycle de vie du stage.',
        backToList: 'Retour aux stages',
        infosTitle: 'Informations du stage',
        kv: {
          student: 'Étudiant',
          company: 'Entreprise',
          supervisor: 'Encadrant',
          type: 'Type',
          location: 'Lieu',
          period: 'Période',
          description: 'Description',
        },
        actionsTitle: 'Actions administratives',
        btn: {
          validate: 'Valider le stage',
          reject: 'Rejeter le stage',
          start: 'Démarrer le stage',
          complete: 'Marquer comme terminé',
          cancel: 'Annuler le stage',
        },
        noTransitions: 'Aucune transition administrative disponible pour ce statut.',
        reasonLabel: 'Motif obligatoire',
        confirm: 'Confirmer',
        cancel: 'Annuler',
        historyTitle: 'Historique des statuts',
        noHistory: 'Aucun historique disponible.',
        notFound: 'Stage introuvable.',
        updatedToast: 'Statut du stage mis à jour.',
      },
      studentInternshipList: {
        title: 'Mes stages · Étudiant',
        subtitle: 'Stages enregistrés et suivi.',
        addButton: 'Déclarer un stage',
        allPromotionsHint: 'Tous les statuts',
        countLabel: 'stage(s)',
        noInternships: 'Aucun stage',
        recentEmptyText: 'Les stages déclarés apparaîtront ici.',
        noSpecialty: 'Sans spécialité',
        searchPlaceholder: 'Rechercher par titre ou entreprise…',
        searchAriaLabel: 'Rechercher un stage',
        filterAriaLabel: 'Filtrer par statut',
        noMatch: 'Aucun stage ne correspond aux filtres.',
        table: {
          internship: 'Stage',
          company: 'Entreprise',
          supervisor: 'Encadrant',
          period: 'Période',
          status: 'Statut',
          view: 'Consulter',
          edit: 'Modifier',
        },
      },
      studentInternshipDetail: {
        subtitle: "Informations du stage, déclarations de progression et retours de l'encadrant.",
        editDraft: 'Modifier le brouillon',
        submitting: 'Soumission…',
        submit: 'Soumettre le stage',
        backToList: 'Retour à mes stages',
        infosTitle: 'Informations du stage',
        kv: {
          company: 'Entreprise',
          supervisor: 'Encadrant',
          period: 'Période',
          typeLocation: 'Type / lieu',
          specialty: 'Spécialité',
          description: 'Description',
        },
        progressTitle: 'Mes déclarations de progression',
        declareProgress: 'Déclarer une progression',
        newDeclaration: 'Nouvelle déclaration',
        stage: 'Étape',
        percentage: 'Progression (%)',
        reportedAt: "Date de déclaration",
        summary: "Résumé de l'avancement",
        deliverablesTitle: 'Livrables et liens',
        addLink: 'Ajouter un lien',
        type: 'Type',
        title: 'Titre',
        url: 'URL',
        removeLinkAria: 'Supprimer ce lien',
        submitDeclaration: 'Envoyer la déclaration',
        cancel: 'Annuler',
        noProgress: 'Aucune progression déclarée.',
        attempt: 'Tentative',
        noSummary: 'Aucun résumé.',
        declaredOn: 'déclaré le',
        observationsTitle: "Observations de l'encadrant",
        noObservations: 'Aucune observation pour le moment.',
        notFound: 'Stage introuvable.',
        submittedToast: 'Stage soumis pour traitement administratif.',
        progressSubmittedToast: 'Progression soumise.',
        deliverableInvalid: 'Chaque livrable doit avoir un titre et une URL http(s) valide.',
      },
      teacherInternshipList: {
        title: 'Stages · Enseignant',
        subtitle: 'Suivi des stages de vos étudiants affectés.',
        searchPlaceholder: 'Stage, entreprise, étudiant…',
        searchAriaLabel: 'Rechercher un stage',
        filterAriaLabel: 'Filtrer par statut',
        allStatuses: 'Tous les statuts',
        countLabel: 'stage(s)',
        emptyTitle: 'Aucun stage suivi',
        emptyText: 'Les stages de vos étudiants affectés apparaîtront ici.',
        noSpecialty: 'Sans spécialité',
        noMatch: 'Aucun stage ne correspond aux filtres.',
        table: {
          internship: 'Stage',
          student: 'Étudiant',
          company: 'Entreprise',
          period: 'Période',
          status: 'Statut',
          open: 'Ouvrir le suivi',
        },
      },
      teacherInternshipDetail: {
        subtitle: 'Suivi du stage, rendez-vous, observations et progression.',
        backToList: 'Retour aux stages',
        infosTitle: 'Informations du stage',
        kv: {
          student: 'Étudiant',
          company: 'Entreprise',
          period: 'Période',
          typeLocation: 'Type / lieu',
          description: 'Description',
        },
        progressTitle: 'Progression et validations',
        noProgress: 'Aucune progression déclarée pour ce stage.',
        attempt: 'Tentative',
        noSummary: 'Aucun résumé.',
        progressDeclared: 'Progression déclarée',
        comment: 'Commentaire',
        rejectionReason: 'Motif du rejet',
        validate: 'Valider',
        reject: 'Rejeter',
        rejectReasonLabel: 'Motif du rejet',
        rejectCommentLabel: 'Commentaire (facultatif)',
        confirmReject: 'Confirmer le rejet',
        cancel: 'Annuler',
        meetingsTitle: 'Rendez-vous de suivi',
        planMeeting: 'Planifier un rendez-vous',
        editMeeting: 'Modifier le rendez-vous',
        newMeeting: 'Nouveau rendez-vous',
        dateLabel: 'Date et heure',
        durationLabel: 'Durée (minutes)',
        mode: 'Mode',
        location: 'Lieu ou lien',
        agenda: 'Ordre du jour',
        save: 'Enregistrer',
        noMeetings: 'Aucun rendez-vous planifié.',
        minutes: 'min',
        edit: 'Modifier',
        cancelMeeting: 'Annuler le rendez-vous',
        observationsTitle: 'Observations et recommandations',
        addObservation: 'Ajouter une observation',
        type: 'Type',
        content: 'Contenu',
        publish: 'Publier',
        noObservations: 'Aucune observation enregistrée.',
        notFound: 'Stage introuvable.',
        meetingPlannedToast: 'Rendez-vous planifié.',
        meetingUpdatedToast: 'Rendez-vous modifié.',
        meetingCancelledToast: 'Rendez-vous annulé.',
        observationAddedToast: 'Observation ajoutée.',
        stepValidatedToast: 'Étape validée.',
        stepRejectedToast: 'Étape rejetée.',
      },
      teacherForm: {
        titleNew: 'Nouvel enseignant',
        titleEdit: 'Modifier un enseignant',
        subtitleNew:
          "Un compte avec mot de passe temporaire est créé ; l'enseignant devra le changer à la première connexion.",
        subtitleEdit: 'Mettez à jour le profil professionnel de l’enseignant.',
        back: 'Retour',
        createdTitle: 'Enseignant créé',
        createdBodyBefore: 'Communiquez ce mot de passe temporaire à',
        createdBodyAfter: ' : il ne sera plus affiché.',
        copy: 'Copier',
        emailLabel: 'Email',
        fullNameLabel: 'Nom complet',
        accountLabel: 'Compte',
        active: 'Actif',
        disabled: 'Désactivé',
        firstNameLabel: 'Prénom',
        lastNameLabel: 'Nom',
        emailRequired: 'Une adresse email valide est obligatoire.',
        firstNameRequired: 'Le prénom est obligatoire.',
        lastNameRequired: 'Le nom est obligatoire.',
        titleLabel: 'Titre académique',
        titleUnset: 'Non renseigné',
        departmentLabel: 'Département',
        officeLabel: 'Bureau',
        phoneLabel: 'Téléphone',
        saving: 'Enregistrement…',
        saveEdit: 'Enregistrer les modifications',
        createButton: 'Créer l’enseignant',
        cancel: 'Annuler',
        updatedToast: 'Enseignant mis à jour.',
        createdToast: 'Enseignant créé.',
      },
      teachersList: {
        pageTitle: 'Enseignants',
        pageSubtitle: 'Comptes des enseignants encadrants et de leurs profils.',
        newTeacherButton: 'Nouvel enseignant',
        searchPlaceholder: 'Rechercher par nom, email ou département…',
        countLabel: 'enseignant(s)',
        emptyTitle: 'Aucun enseignant',
        emptyText: 'Créez un premier compte enseignant pour commencer.',
        createTeacherButton: 'Créer un enseignant',
        colName: 'Enseignant',
        colTitle: 'Titre',
        colDepartment: 'Département',
        colOffice: 'Bureau',
        colAccount: 'Compte',
        active: 'Actif',
        disabled: 'Désactivé',
        edit: 'Modifier',
        noMatch: 'Aucun enseignant ne correspond à la recherche.',
      },
      studentInternshipForm: {
        title: 'Déclarer un stage · Étudiant',
        subtitle: 'Créer un nouveau stage.',
        fields: {
          title: 'Titre du stage',
          description: 'Description',
          startDate: 'Date de début',
          endDate: 'Date de fin',
          type: 'Type',
          location: 'Lieu',
          companyId: 'Entreprise',
          industrialSupervisorId: 'Tuteur industriel',
          supervisionId: 'Encadrement académique',
          companyIdPlaceholder: 'Sélectionner une entreprise',
          industrialSupervisorPlaceholder: 'Sélectionner un tuteur industriel',
          supervisionIdPlaceholder: 'Sélectionner un encadrement académique'
        },
        hints: {
          assignmentValidPeriod: 'L\'affectation doit être valide sur toute la période du stage.',
          industrialSupervisor: 'Sélectionnez le tuteur industriel rattaché à l\'entreprise choisie.',
          supervision: 'Sélectionnez l\'encadrement académique qui vous a été affecté.',
          noIndustrialSupervisors: 'Aucun tuteur industriel n\'est encore enregistré pour cette entreprise.',
          noSupervisionAssignment: 'Aucune affectation d\'encadrement académique ne vous est encore attribuée.',
          universityNoCompany: 'Un stage en université ne peut avoir ni entreprise ni tuteur industriel, mais nécessite un encadrement académique.',
          companyPfaPfe: 'Un stage PFA/PFE en entreprise nécessite entreprise, tuteur industriel et encadrement académique.',
          companyInitialPerfectionnement: 'Un stage initial ou de perfectionnement en entreprise ne doit pas comporter d\'encadrement académique.',
          editOnlyTitleDescDates: 'Seuls le titre, la description et les dates peuvent être modifiés en DRAFT.'
        },
        validation: {
          titleRequired: 'Le titre du stage est obligatoire.',
          titleMaxlength: 'Le titre ne peut pas dépasser 200 caractères.',
          startDateRequired: 'La date de début est obligatoire.',
          endDateRequired: 'La date de fin est obligatoire.',
          endDateBeforeStart: 'La date de fin ne peut pas être antérieure à la date de début.',
          companyIdRequired: 'Sélectionnez une entreprise.',
          companyIdForbidden: 'Aucune entreprise n\'est autorisée pour un stage en université.',
          industrialSupervisorIdRequired: 'Sélectionnez un tuteur industriel.',
          industrialSupervisorIdForbidden: 'Aucun tuteur industriel n\'est autorisé pour un stage en université.',
          supervisionIdRequired: 'Sélectionnez un encadrement académique pour ce type et lieu.',
          supervisionIdForbidden: 'L\'encadrement académique est interdit pour ce type et lieu.'
        },
        buttons: {
          submit: 'Créer le brouillon'
        },
        errors: {
          notDraft: 'Ce stage n\'est plus en brouillon : sa modification n\'est pas autorisée.'
        },
        assignmentEndInfinite: 'illimité',
        specialtyFallback: 'Spécialité',
        sessionMissing: 'Session étudiante introuvable. Reconnectez-vous.'
      },
      adminAssignments: {
        title: 'Affectations',
        subtitle: "Association d'un enseignant encadrant à un étudiant pour une année académique.",
        existingTitle: 'Affectations existantes',
        emptyTitle: 'Aucune affectation',
        emptyText: 'Affectez un enseignant à un étudiant avec le formulaire ci-contre.',
        table: {
          student: 'Étudiant',
          teacher: 'Enseignant',
          year: 'Année',
          assignedAt: 'Affecté le',
        },
        newTitle: 'Nouvelle affectation',
        needBoth: 'Il faut au moins un étudiant et un enseignant.',
        createStudent: 'Créer un étudiant',
        createTeacher: 'Créer un enseignant',
        studentLabel: 'Étudiant',
        studentPlaceholder: 'Sélectionner un étudiant…',
        studentRequired: 'Sélectionnez un étudiant.',
        teacherLabel: 'Enseignant',
        teacherPlaceholder: 'Sélectionner un enseignant…',
        teacherRequired: 'Sélectionnez un enseignant.',
        yearLabel: 'Année académique',
        yearInvalid: 'Saisissez une année valide.',
        submit: "Affecter l'enseignant",
        submitting: 'Affectation…',
        createdToast: 'Affectation créée.',
        studentFallback: 'Étudiant #{id}',
        teacherFallback: 'Enseignant #{id}',
      },
      teacherStudents: {
        title: 'Mes étudiants',
        subtitle: 'Étudiants affectés à votre compte pour une année académique.',
        searchPlaceholder: 'Nom, numéro ou filière…',
        searchAriaLabel: 'Rechercher un étudiant',
        yearLabel: 'Année académique',
        apply: 'Appliquer',
        countLabel: 'étudiant(s)',
        emptyTitle: 'Aucun étudiant affecté',
        emptyText: 'Aucun étudiant ne correspond à cette année académique.',
        table: {
          student: 'Étudiant',
          number: 'Numéro',
          program: 'Filière',
          yearOfStudy: "Année d'étude",
          academicYear: 'Année académique',
        },
        noMatch: 'Aucun étudiant ne correspond à la recherche.',
      },
      studentsList: {
        pageTitle: 'Étudiants',
        pageSubtitle: 'Comptes étudiants enregistrés et leurs profils académiques.',
        newStudentButton: 'Nouvel étudiant',
        searchPlaceholder: 'Rechercher par nom, email ou numéro…',
        searchAriaLabel: 'Rechercher un étudiant',
        countLabel: 'étudiant(s)',
        resetTitle: 'Mot de passe réinitialisé pour {{firstName}} {{lastName}}',
        resetBody: 'Communiquez ce mot de passe temporaire à {{email}} : il ne sera plus affiché.',
        resetCopy: 'Copier',
        resetClose: 'Fermer',
        emptyTitle: 'Aucun étudiant',
        emptyText: 'Créez un premier compte étudiant pour commencer.',
        createStudentButton: 'Créer un étudiant',
        colStudent: 'Étudiant',
        colNumber: 'Numéro',
        colProgram: 'Filière',
        colYear: 'Année',
        colAccount: 'Compte',
        active: 'Actif',
        disabled: 'Désactivé',
        edit: 'Modifier',
        resetPassword: 'Réinitialiser MDP',
        resetConfirm: `Confirmer la réinitialisation du mot de passe pour {firstName} {lastName} ({email}) ?\nUn nouveau mot de passe temporaire sera généré et l'ancien ne fonctionnera plus.`,
        resetSuccess: 'Mot de passe réinitialisé.',
        noMatch: 'Aucun étudiant ne correspond à la recherche.',
      },
      studentForm: {
        titleNew: 'Nouvel étudiant',
        titleEdit: 'Modifier un étudiant',
        subtitleNew:
          'Un compte avec mot de passe temporaire est créé ; l’étudiant devra le changer à la première connexion.',
        subtitleEdit:
          'Le profil académique peut être mis à jour ; le compte et l’email ne sont pas modifiables ici.',
        back: 'Retour',
        createdTitle: 'Étudiant créé',
        createdBodyBefore: 'Communiquez ce mot de passe temporaire à',
        createdBodyAfter: ' : il ne sera plus affiché.',
        copy: 'Copier',
        emailLabel: 'Email',
        fullNameLabel: 'Nom complet',
        accountLabel: 'Compte',
        active: 'Actif',
        disabled: 'Désactivé',
        studentNumberLabel: 'Numéro étudiant',
        firstNameLabel: 'Prénom',
        lastNameLabel: 'Nom',
        emailRequired: 'Une adresse email valide est obligatoire.',
        studentNumberRequired: 'Le numéro étudiant est obligatoire.',
        firstNameRequired: 'Le prénom est obligatoire.',
        lastNameRequired: 'Le nom est obligatoire.',
        programLabel: 'Filière',
        yearOfStudyLabel: "Année d'étude",
        phoneLabel: 'Téléphone',
        saving: 'Enregistrement…',
        saveEdit: 'Enregistrer les modifications',
        createButton: 'Créer l’étudiant',
        cancel: 'Annuler',
        updatedToast: 'Étudiant mis à jour.',
        createdToast: 'Étudiant créé.',
      },
      companiesList: {
        pageTitle: 'Entreprises d’accueil',
        pageSubtitle: 'Catalogue des entreprises et organismes proposant des stages.',
        newCompanyButton: 'Nouvelle entreprise',
        searchPlaceholder: 'Rechercher par nom, ville ou contact…',
        countLabel: 'entreprise(s)',
        emptyTitle: 'Aucune entreprise',
        emptyText: 'Ajoutez une première entreprise d’accueil.',
        createCompanyButton: 'Créer une entreprise',
        colCompany: 'Entreprise',
        colRegistration: 'Immatriculation',
        colLocation: 'Localisation',
        colContact: 'Contact',
        edit: 'Modifier',
        noMatch: 'Aucune entreprise ne correspond à la recherche.',
      },
      companyForm: {
        titleNew: 'Nouvelle entreprise',
        titleEdit: 'Modifier une entreprise',
        subtitle: 'Coordonnées de l’entreprise et de son contact principal.',
        back: 'Retour',
        sectionContact: 'Contact principal',
        nameLabel: 'Raison sociale',
        registrationNumberLabel: 'Immatriculation',
        countryLabel: 'Pays',
        cityLabel: 'Ville',
        addressLabel: 'Adresse',
        addressLine2Label: 'Complément d’adresse',
        postalCodeLabel: 'Code postal',
        contactFirstNameLabel: 'Prénom',
        contactLastNameLabel: 'Nom',
        contactEmailLabel: 'Email',
        contactPhoneLabel: 'Téléphone',
        nameRequired: 'La raison sociale est obligatoire.',
        registrationNumberRequired: "L'immatriculation est obligatoire.",
        countryRequired: 'Le pays est obligatoire.',
        contactEmailInvalid: "L'adresse email du contact n'est pas valide.",
        saving: 'Enregistrement…',
        saveEdit: 'Enregistrer les modifications',
        createButton: 'Créer l’entreprise',
        cancel: 'Annuler',
        updatedToast: 'Entreprise mise à jour.',
        createdToast: 'Entreprise créée.',
      },
      specialtiesList: {
        pageTitle: 'Spécialités',
        pageSubtitle: 'Catalogue des spécialités proposées aux étudiants.',
        newSpecialtyButton: 'Nouvelle spécialité',
        searchPlaceholder: 'Rechercher par code, nom ou description…',
        searchAriaLabel: 'Rechercher une spécialité',
        filterAriaLabel: 'Filtrer les spécialités par statut',
        filterAll: 'Tous les statuts',
        filterActive: 'Actives',
        filterInactive: 'Inactives',
        countLabel: 'spécialité(s)',
        emptyTitle: 'Aucune spécialité',
        emptyText: 'Créez une spécialité pour commencer à alimenter le catalogue.',
        createSpecialtyButton: 'Créer une spécialité',
        colCode: 'Code',
        colName: 'Nom',
        colDescription: 'Description',
        colStatus: 'Statut',
        colActions: 'Actions',
        active: 'Active',
        inactive: 'Inactive',
        updating: 'Mise à jour…',
        deactivate: 'Désactiver',
        activate: 'Activer',
        edit: 'Modifier',
        noMatch: 'Aucune spécialité ne correspond aux filtres.',
         activateToast: 'Spécialité activée.',
         deactivateToast: 'Spécialité désactivée.',
         confirmActivate: 'Confirmer l’activation de la spécialité « {name} » ?',
         confirmDeactivate: 'Confirmer la désactivation de la spécialité « {name} » ?',
      },
      specialtyForm: {
        titleNew: 'Nouvelle spécialité',
        titleEdit: 'Modifier une spécialité',
        subtitle: 'Les spécialités référencées sont conservées dans l’historique des étudiants et des stages.',
        back: 'Retour',
        codeLabel: 'Code',
        nameLabel: 'Nom',
        descriptionLabel: 'Description',
        activeLabel: 'Spécialité active',
        codeRequired: 'Le code est obligatoire.',
        codeTooLong: 'Le code ne peut pas dépasser 50 caractères.',
        nameRequired: 'Le nom est obligatoire.',
        nameTooLong: 'Le nom ne peut pas dépasser 150 caractères.',
        descriptionTooLong: 'La description ne peut pas dépasser 1000 caractères.',
        saving: 'Enregistrement…',
        saveEdit: 'Enregistrer les modifications',
        createButton: 'Créer la spécialité',
        cancel: 'Annuler',
        updatedToast: 'Spécialité mise à jour.',
        createdToast: 'Spécialité créée.',
        confirmCreate: 'Confirmer la création de la spécialité « {name} » ?',
        confirmEdit: 'Confirmer la mise à jour de la spécialité « {name} » ?',
      },
    },
    button: {
      save: 'Enregistrer',
      cancel: 'Annuler',
    },
    topbar: {
      searchPlaceholder: 'Rechercher un stage, étudiant…',
      searchAriaLabel: 'Rechercher un stage, un étudiant ou une entreprise',
      searchGroupInternships: 'Stages',
      searchGroupStudents: 'Étudiants',
      searchGroupCompanies: 'Entreprises',
      searchNoResults: 'Aucun résultat.',
      themeToggleTitle: 'Passer en thème clair',
      themeToggleAriaLabel: 'Changer le thème sombre/clair',
      todayLabel: 'Jeudi, 17 déc. 2026',
      fontScaleGroup: 'Taille du texte',
      fontScaleDecrease: 'Réduire la taille du texte',
      fontScaleReset: 'Taille du texte par défaut',
      fontScaleIncrease: 'Agrandir la taille du texte',
      themeLight: 'Passer en thème clair',
      themeDark: 'Passer en thème sombre',
      languageLabel: 'Langue de l\'interface',
      dateTitle: 'Date du jour',
    },
    field: {
      email: 'Adresse email',
      password: 'Mot de passe',
      currentPassword: 'Mot de passe actuel',
      newPassword: 'Nouveau mot de passe',
      confirmPassword: 'Confirmer le mot de passe',
      title: 'Titre',
      description: 'Description',
      startDate: 'Date de début',
      endDate: 'Date de fin',
      type: 'Type',
      location: 'Lieu',
      companyId: 'Entreprise',
      industrialSupervisorId: 'Identifiant du tuteur industriel',
      supervisionId: 'Identifiant de l\'affectation de supervision',
      companyIdPlaceholder: 'Sélectionner une entreprise',
      requiredMarker: '*',
      required: 'Ce champ est obligatoire.',
      invalidEmail: 'L\'adresse email n\'est pas valide.',
      minMaxLength: 'La longueur doit être comprise entre 12 et 72 caractères.',
      mismatch: 'Les deux mots de passe ne correspondent pas.',
      hint12to72: '12 caractères minimum, 72 maximum.',
    },
    state: {
      loading: 'Chargement…',
      loadingSubtitle: 'Veuillez patienter pendant le chargement des données.',
      emptyTitle: 'Aucune donnée',
      emptyText: 'Aucun élément ne correspond à vos critères.',
      errorTitle: 'Erreur',
      errorText: 'Une erreur est survenue lors du chargement des données.',
      successTitle: 'Succès',
      successText: 'L\'opération a été effectuée avec succès.',
      tryAgain: 'Réessayer',
      noData: 'Aucune donnée disponible.',
    },
    table: {
      id: 'ID',
      title: 'Titre',
      student: 'Étudiant',
      teacher: 'Enseignant',
      company: 'Entreprise',
      specialty: 'Spécialité',
      status: 'Statut',
      type: 'Type',
      location: 'Lieu',
      period: 'Période',
      date: 'Date',
      action: 'Action',
      actions: 'Actions',
      details: 'Détails',
      edit: 'Modifier',
      delete: 'Supprimer',
      view: 'Voir',
      createdAt: 'Créé le',
      updatedAt: 'Modifié le',
      none: 'Aucun',
      confirmDelete: 'Confirmer la suppression',
      confirmDeleteMessage: 'Êtes-vous sûr de vouloir supprimer cet élément ?',
    },
    auth: {
      brandTitle: 'Internship Management',
      brandSubtitle: 'Le suivi des stages, de la déclaration à la validation.',
      passwordToChange: 'Mot de passe à changer',
      roleAdminLabel: 'Administration',
      roleAdminText: 'étudiants, enseignants, entreprises et affectations.',
      roleTeacherLabel: 'Enseignants',
      roleTeacherText: 'réunions, observations et validation des étapes.',
      roleStudentLabel: 'Étudiants',
      roleStudentText: 'progression du stage, livrables et retours de l\'encadrant.',
      brandAriaLabel: 'Présentation',
      brandLead:
        "Un espace unique pour l'administration pédagogique, les enseignants encadrants et les étudiants stagiaires.",
      showPassword: 'Afficher le mot de passe',
      hidePassword: 'Masquer le mot de passe',
      csrfError:
        'Jeton de sécurité CSRF refusé ou expiré. Rechargez la page puis réessayez.',
      loginTitle: 'Connexion',
      loginLead: 'Utilisez l\'adresse email et le mot de passe de votre compte universitaire.',
      loginErrorTitle: 'Connexion impossible',
      restoreErrorTitle: 'Service indisponible',
      serviceUnavailable: 'Service indisponible',
      loginImpossible: 'Connexion impossible',
      emailLabel: 'Adresse email',
      passwordLabel: 'Mot de passe',
      emailPlaceholder: 'prenom.nom@exemple.fr',
      passwordPlaceholder: '••••••••••••',
      emailRequired: 'L\'adresse email est obligatoire.',
      emailInvalid: 'L\'adresse email n\'est pas valide.',
      passwordRequired: 'Le mot de passe est obligatoire.',
      rememberMe: 'Se souvenir de moi',
      forgotPassword: 'Mot de passe oublié ?',
      forgotPasswordTitle: 'Mot de passe oublié ou compte inactif ? Contactez l\'administration pédagogique.',
      loginButton: 'Se connecter',
      loginButtonLoading: 'Connexion…',
      changePasswordTitle: 'Changement de mot de passe',
      changePasswordLead: 'Votre mot de passe est temporaire. Choisissez un nouveau mot de passe pour accéder à votre espace.',
      currentPasswordLabel: 'Mot de passe actuel',
      newPasswordLabel: 'Nouveau mot de passe',
      confirmPasswordLabel: 'Confirmer le mot de passe',
      currentPasswordRequired: 'Le mot de passe actuel est obligatoire.',
      newPasswordRequired: 'Le nouveau mot de passe est obligatoire.',
      newPasswordLength: 'Le nouveau mot de passe doit contenir entre 12 et 72 caractères.',
      passwordsMismatch: 'Les deux mots de passe ne correspondent pas.',
      changePasswordErrorTitle: 'Changement impossible',
      changePasswordButton: 'Enregistrer le nouveau mot de passe',
      changePasswordButtonLoading: 'Enregistrement…',
      changePasswordSuccess: 'Mot de passe mis à jour.',
      logoutButton: 'Se déconnecter',
      forbiddenTitle: 'Accès refusé',
      forbiddenRoleUnavailable: 'Cet espace n\'est pas disponible pour votre rôle. Contactez l\'administration pédagogique si vous pensez qu\'il s\'agit d\'une erreur.',
      forbiddenNoRights: 'Vous n\'avez pas les droits nécessaires pour consulter cette page.',
      returnHome: 'Retour à mon espace',
      logout: 'Vous êtes déconnecté.',
      login: 'Se connecter',
      sidebarToggle: 'Ouvrir le menu',
      skipLink: 'Aller au contenu',
    },
    apiError: API_ERROR_FR,
    routes: {
      login: 'Connexion · Internship Management',
      changePassword: 'Changement de mot de passe · Internship Management',
      forbidden: 'Accès refusé · Internship Management',
      adminDashboard: 'Tableau de bord · Administration',
      adminStudents: 'Étudiants · Administration',
      adminTeachers: 'Enseignants · Administration',
      adminCompanies: 'Entreprises · Administration',
      adminSpecialties: 'Spécialités · Administration',
      adminAssignments: 'Affectations · Administration',
      adminInternships: 'Stages · Administration',
      adminInternshipDetail: 'Détail du stage · Administration',
      teacherDashboard: 'Tableau de bord · Enseignant',
      teacherStudents: 'Mes étudiants · Enseignant',
      teacherInternships: 'Stages suivis · Enseignant',
      teacherInternshipDetail: 'Suivi du stage · Enseignant',
      studentDashboard: 'Tableau de bord · Étudiant',
      studentInternships: 'Mes stages · Étudiant',
      studentInternshipNew: 'Déclarer un stage · Étudiant',
      studentInternshipEdit: 'Modifier mon stage · Étudiant',
      studentInternshipDetail: 'Mon stage · Étudiant',
    },
  },
  en: {
    nav: {
      role: {
        PEDAGOGICAL_ADMIN: 'Dashboard',
        SUPERVISOR_TEACHER: 'Teacher',
        STUDENT: 'Intern',
        INDUSTRIAL_SUPERVISOR: 'Industrial Supervisor',
      },
      items: {
        '/admin': 'Dashboard',
        '/admin/students': 'Students',
        '/admin/teachers': 'Teachers',
        '/admin/companies': 'Companies',
        '/admin/specialties': 'Specialties',
        '/admin/assignments': 'Assignments',
        '/admin/internships': 'Internships',
        '/admin/parametres': 'Settings',
        '/teacher': 'Dashboard',
        '/teacher/students': 'My students',
        '/teacher/internships': 'Tracked Internships',
        '/student': 'Dashboard',
        '/student/internships': 'My Internships',
        '/student/internships/new': 'Declare an internship',
        '/student/internships/:id/edit': 'Edit my internship',
        '/student/internships/:id': 'My internship',
      },
      disabled: 'Coming soon',
      space: 'Space',
      navAriaLabel: 'Main navigation',
    },
    toast: {
      close: 'Close',
      logout: 'You are logged out.',
      internshipCreated: 'Internship created as Draft.',
      internshipUpdated: 'Draft updated.',
      passwordCopied: 'Password copied.',
      passwordCopyFailed: 'Copying is not supported in this browser.',
    },
    page: {
      adminDashboard: {
        title: 'Dashboard · Administration',
        subtitle: 'Overview of internships, students, teachers and companies.',
        allInternships: 'All internships',
        totalInternships: 'Total internships',
        allPromotionsHint: 'All academic years combined',
        byStatusHint: 'Internships in this status',
        internshipsByType: 'Internships by type',
        noInternships: 'No internship recorded.',
        quickAccess: 'Quick access',
        manageStudents: 'Manage students',
        manageTeachers: 'Manage teachers',
        manageCompanies: 'Manage companies',
        assignTeacher: 'Assign a teacher',
        recentInternships: 'Latest internships',
        viewAll: 'View all',
        recentEmptyTitle: 'No internship',
        recentEmptyText: 'Declared internships will appear here.',
        noSpecialty: 'No specialty',
        studentFallback: 'Student',
      },
      teacherDashboard: {
        title: 'Dashboard · Teacher',
        subtitle: 'My students and the internships I supervise.',
        assignedStudents: 'Assigned students',
        assignedStudentsHint: 'Visible active assignments',
        trackedInternships: 'Tracked internships',
        trackedInternshipsHint: 'Internships accessible from your account',
        toReview: 'To review',
        toReviewHint: 'Submitted or in-progress internships',
        recentInternships: 'Recent internships',
        allInternships: 'All internships',
        emptyInternshipsTitle: 'No tracked internship',
        emptyInternshipsText: 'Internships linked to your students will appear here.',
        colInternship: 'Internship',
        colCompany: 'Company',
        colStatus: 'Status',
        studentFallback: 'Student',
        track: 'Track',
        viewAll: 'View all',
        noAssignments: 'No assigned students.',
      },
      studentDashboard: {
        title: 'Dashboard · Student',
        subtitle: 'My declared internships and tracking.',
        declareInternship: 'Declare an internship',
        myInternships: 'My internships',
        myInternshipsHint: 'Internships accessible from your account',
        inProgress: 'In progress',
        inProgressHint: 'Internships currently in progress',
        toFollow: 'To follow up',
        toFollowHint: 'Drafts, submissions or validations',
        myInternship: 'My internship',
        allInternships: 'All my internships',
        company: 'Company',
        period: 'Period',
        supervisor: 'Supervisor',
        openTracking: 'Open tracking',
        emptyTitle: 'No internship',
        emptyText: 'No internship is currently linked to your account.',
      },
      adminInternshipList: {
        title: 'Internships · Administration',
        subtitle: 'All institution internships, with search and filters.',
        globalSearch: 'Search internships',
        searchPlaceholder: 'Search by title, student, company…',
        navAriaLabel: 'Filter by status',
        allPromotionsHint: 'All statuses',
        countLabel: 'internship(s)',
        noInternships: 'No internship',
        recentEmptyText: 'No internship has been registered yet.',
        noSpecialty: 'No specialty',
        noMatch: 'No internship matches the filters.',
        table: {
          title: 'Internship',
          student: 'Student',
          company: 'Company',
          period: 'Period',
          status: 'Status',
          action: 'Action',
          view: 'View',
        },
      },
      adminInternshipDetail: {
        subtitle: 'Administrative details and lifecycle of the internship.',
        backToList: 'Back to internships',
        infosTitle: 'Internship information',
        kv: {
          student: 'Student',
          company: 'Company',
          supervisor: 'Supervisor',
          type: 'Type',
          location: 'Location',
          period: 'Period',
          description: 'Description',
        },
        actionsTitle: 'Administrative actions',
        btn: {
          validate: 'Validate internship',
          reject: 'Reject internship',
          start: 'Start internship',
          complete: 'Mark as completed',
          cancel: 'Cancel internship',
        },
        noTransitions: 'No administrative transition is available for this status.',
        reasonLabel: 'Reason (required)',
        confirm: 'Confirm',
        cancel: 'Cancel',
        historyTitle: 'Status history',
        noHistory: 'No history available.',
        notFound: 'Internship not found.',
        updatedToast: 'Internship status updated.',
      },
      studentInternshipList: {
        title: 'My Internships · Student',
        subtitle: 'Registered internships and tracking.',
        addButton: 'Declare an internship',
        allPromotionsHint: 'All statuses',
        countLabel: 'internship(s)',
        noInternships: 'No internship',
        recentEmptyText: 'Declared internships will appear here.',
        noSpecialty: 'No specialty',
        searchPlaceholder: 'Search by title or company…',
        searchAriaLabel: 'Search internships',
        filterAriaLabel: 'Filter by status',
        noMatch: 'No internship matches the filters.',
        table: {
          internship: 'Internship',
          company: 'Company',
          supervisor: 'Supervisor',
          period: 'Period',
          status: 'Status',
          view: 'View',
          edit: 'Edit',
        },
      },
      studentInternshipDetail: {
        subtitle: 'Internship information, progress declarations and supervisor feedback.',
        editDraft: 'Edit draft',
        submitting: 'Submitting…',
        submit: 'Submit internship',
        backToList: 'Back to my internships',
        infosTitle: 'Internship information',
        kv: {
          company: 'Company',
          supervisor: 'Supervisor',
          period: 'Period',
          typeLocation: 'Type / location',
          specialty: 'Specialty',
          description: 'Description',
        },
        progressTitle: 'My progress declarations',
        declareProgress: 'Declare progress',
        newDeclaration: 'New declaration',
        stage: 'Stage',
        percentage: 'Progress (%)',
        reportedAt: 'Declaration date',
        summary: 'Progress summary',
        deliverablesTitle: 'Deliverables and links',
        addLink: 'Add a link',
        type: 'Type',
        title: 'Title',
        url: 'URL',
        removeLinkAria: 'Remove this link',
        submitDeclaration: 'Send declaration',
        cancel: 'Cancel',
        noProgress: 'No progress declared yet.',
        attempt: 'Attempt',
        noSummary: 'No summary.',
        declaredOn: 'declared on',
        observationsTitle: 'Supervisor observations',
        noObservations: 'No observation yet.',
        notFound: 'Internship not found.',
        submittedToast: 'Internship submitted for administrative processing.',
        progressSubmittedToast: 'Progress submitted.',
        deliverableInvalid: 'Each deliverable needs a title and a valid http(s) URL.',
      },
      teacherInternshipList: {
        title: 'Internships · Teacher',
        subtitle: 'Follow-up of your assigned students’ internships.',
        searchPlaceholder: 'Internship, company, student…',
        searchAriaLabel: 'Search internships',
        filterAriaLabel: 'Filter by status',
        allStatuses: 'All statuses',
        countLabel: 'internship(s)',
        emptyTitle: 'No tracked internship',
        emptyText: 'Internships of your assigned students will appear here.',
        noSpecialty: 'No specialty',
        noMatch: 'No internship matches the filters.',
        table: {
          internship: 'Internship',
          student: 'Student',
          company: 'Company',
          period: 'Period',
          status: 'Status',
          open: 'Open follow-up',
        },
      },
      teacherInternshipDetail: {
        subtitle: 'Internship follow-up: meetings, observations and progress.',
        backToList: 'Back to internships',
        infosTitle: 'Internship information',
        kv: {
          student: 'Student',
          company: 'Company',
          period: 'Period',
          typeLocation: 'Type / location',
          description: 'Description',
        },
        progressTitle: 'Progress and validations',
        noProgress: 'No progress declared for this internship.',
        attempt: 'Attempt',
        noSummary: 'No summary.',
        progressDeclared: 'Declared progress',
        comment: 'Comment',
        rejectionReason: 'Rejection reason',
        validate: 'Validate',
        reject: 'Reject',
        rejectReasonLabel: 'Rejection reason',
        rejectCommentLabel: 'Comment (optional)',
        confirmReject: 'Confirm rejection',
        cancel: 'Cancel',
        meetingsTitle: 'Follow-up meetings',
        planMeeting: 'Plan a meeting',
        editMeeting: 'Edit meeting',
        newMeeting: 'New meeting',
        dateLabel: 'Date and time',
        durationLabel: 'Duration (minutes)',
        mode: 'Mode',
        location: 'Location or link',
        agenda: 'Agenda',
        save: 'Save',
        noMeetings: 'No meeting planned.',
        minutes: 'min',
        edit: 'Edit',
        cancelMeeting: 'Cancel meeting',
        observationsTitle: 'Observations and recommendations',
        addObservation: 'Add an observation',
        type: 'Type',
        content: 'Content',
        publish: 'Publish',
        noObservations: 'No observation recorded.',
        notFound: 'Internship not found.',
        meetingPlannedToast: 'Meeting planned.',
        meetingUpdatedToast: 'Meeting updated.',
        meetingCancelledToast: 'Meeting cancelled.',
        observationAddedToast: 'Observation added.',
        stepValidatedToast: 'Step validated.',
        stepRejectedToast: 'Step rejected.',
      },
      teacherForm: {
        titleNew: 'New teacher',
        titleEdit: 'Edit teacher',
        subtitleNew:
          'A temporary-password account is created; the teacher will have to change it at first login.',
        subtitleEdit: 'Update the professional profile of the teacher.',
        back: 'Back',
        createdTitle: 'Teacher created',
        createdBodyBefore: 'Share this temporary password with',
        createdBodyAfter: ': it will not be shown again.',
        copy: 'Copy',
        emailLabel: 'Email',
        fullNameLabel: 'Full name',
        accountLabel: 'Account',
        active: 'Active',
        disabled: 'Disabled',
        firstNameLabel: 'First name',
        lastNameLabel: 'Last name',
        emailRequired: 'A valid email address is required.',
        firstNameRequired: 'The first name is required.',
        lastNameRequired: 'The last name is required.',
        titleLabel: 'Academic title',
        titleUnset: 'Not set',
        departmentLabel: 'Department',
        officeLabel: 'Office',
        phoneLabel: 'Phone',
        saving: 'Saving…',
        saveEdit: 'Save changes',
        createButton: 'Create teacher',
        cancel: 'Cancel',
        updatedToast: 'Teacher updated.',
        createdToast: 'Teacher created.',
      },
      teachersList: {
        pageTitle: 'Teachers',
        pageSubtitle: 'Accounts of supervising teachers and their profiles.',
        newTeacherButton: 'New teacher',
        searchPlaceholder: 'Search by name, email or department…',
        countLabel: 'teacher(s)',
        emptyTitle: 'No teacher',
        emptyText: 'Create your first teacher account to get started.',
        createTeacherButton: 'Create a teacher',
        colName: 'Teacher',
        colTitle: 'Title',
        colDepartment: 'Department',
        colOffice: 'Office',
        colAccount: 'Account',
        active: 'Active',
        disabled: 'Disabled',
        edit: 'Edit',
        noMatch: 'No teacher matches your search.',
      },
      studentInternshipForm: {
        title: 'Declare an internship · Student',
        subtitle: 'Create a new internship.',
        fields: {
          title: 'Internship Title',
          description: 'Description',
          startDate: 'Start Date',
          endDate: 'End Date',
          type: 'Type',
          location: 'Location',
          companyId: 'Company',
          industrialSupervisorId: 'Industrial supervisor',
          supervisionId: 'Academic supervision',
          companyIdPlaceholder: 'Select a company',
          industrialSupervisorPlaceholder: 'Select an industrial supervisor',
          supervisionIdPlaceholder: 'Select academic supervision'
        },
        hints: {
          assignmentValidPeriod: 'The assignment must be valid for the entire internship period.',
          industrialSupervisor: 'Select the industrial supervisor linked to the chosen company.',
          supervision: 'Select the academic supervision assignment assigned to you.',
          noIndustrialSupervisors: 'No industrial supervisor is registered for this company yet.',
          noSupervisionAssignment: 'No academic supervision assignment has been assigned to you yet.',
          universityNoCompany: 'A university internship cannot have a company or industrial supervisor, but requires academic supervision.',
          companyPfaPfe: 'A PFA/PFE internship in a company requires a company, industrial supervisor, and academic supervision.',
          companyInitialPerfectionnement: 'An initial or perfectionnement internship in a company must not have academic supervision.',
          editOnlyTitleDescDates: 'Only title, description and dates can be edited in DRAFT.'
        },
        validation: {
          titleRequired: 'Internship title is required.',
          titleMaxlength: 'Title cannot exceed 200 characters.',
          startDateRequired: 'Start date is required.',
          endDateRequired: 'End date is required.',
          endDateBeforeStart: 'End date cannot be before start date.',
          companyIdRequired: 'Select a company.',
          companyIdForbidden: 'No company is allowed for a university internship.',
          industrialSupervisorIdRequired: 'Select an industrial supervisor.',
          industrialSupervisorIdForbidden: 'No industrial supervisor is allowed for a university internship.',
          supervisionIdRequired: 'Select academic supervision for this type and location.',
          supervisionIdForbidden: 'Academic supervision is forbidden for this type and location.'
        },
        buttons: {
          submit: 'Create Draft'
        },
        errors: {
          notDraft: 'This internship is no longer a draft and cannot be modified.'
        },
        assignmentEndInfinite: 'unlimited',
        specialtyFallback: 'Specialty',
        sessionMissing: 'Student session not found. Please log in again.'
      },
      adminAssignments: {
        title: 'Assignments',
        subtitle: 'Associate a supervising teacher with a student for an academic year.',
        existingTitle: 'Existing assignments',
        emptyTitle: 'No assignment',
        emptyText: 'Assign a teacher to a student using the form alongside.',
        table: {
          student: 'Student',
          teacher: 'Teacher',
          year: 'Year',
          assignedAt: 'Assigned on',
        },
        newTitle: 'New assignment',
        needBoth: 'At least one student and one teacher are required.',
        createStudent: 'Create a student',
        createTeacher: 'Create a teacher',
        studentLabel: 'Student',
        studentPlaceholder: 'Select a student…',
        studentRequired: 'Select a student.',
        teacherLabel: 'Teacher',
        teacherPlaceholder: 'Select a teacher…',
        teacherRequired: 'Select a teacher.',
        yearLabel: 'Academic year',
        yearInvalid: 'Enter a valid year.',
        submit: 'Assign the teacher',
        submitting: 'Assigning…',
        createdToast: 'Assignment created.',
        studentFallback: 'Student #{id}',
        teacherFallback: 'Teacher #{id}',
      },
      teacherStudents: {
        title: 'My students',
        subtitle: 'Students assigned to your account for an academic year.',
        searchPlaceholder: 'Name, number or program…',
        searchAriaLabel: 'Search a student',
        yearLabel: 'Academic year',
        apply: 'Apply',
        countLabel: 'student(s)',
        emptyTitle: 'No assigned student',
        emptyText: 'No student matches this academic year.',
        table: {
          student: 'Student',
          number: 'Number',
          program: 'Program',
          yearOfStudy: 'Year of study',
          academicYear: 'Academic year',
        },
        noMatch: 'No student matches the search.',
      },
      studentsList: {
        pageTitle: 'Students',
        pageSubtitle: 'Registered student accounts and their academic profiles.',
        newStudentButton: 'New student',
        searchPlaceholder: 'Search by name, email or number…',
        searchAriaLabel: 'Search a student',
        countLabel: 'student(s)',
        resetTitle: 'Password reset for {{firstName}} {{lastName}}',
        resetBody: 'Share this temporary password with {{email}}: it will not be shown again.',
        resetCopy: 'Copy',
        resetClose: 'Close',
        emptyTitle: 'No students',
        emptyText: 'Create the first student account to get started.',
        createStudentButton: 'Create a student',
        colStudent: 'Student',
        colNumber: 'Number',
        colProgram: 'Program',
        colYear: 'Year',
        colAccount: 'Account',
        active: 'Active',
        disabled: 'Disabled',
        edit: 'Edit',
        resetPassword: 'Reset password',
        resetConfirm: `Confirm password reset for {firstName} {lastName} ({email})?\nA new temporary password will be generated and the old one will no longer work.`,
        resetSuccess: 'Password reset.',
        noMatch: 'No student matches the search.',
      },
      studentForm: {
        titleNew: 'New student',
        titleEdit: 'Edit student',
        subtitleNew:
          'An account with a temporary password is created; the student must change it at first login.',
        subtitleEdit:
          'The academic profile can be updated; the account and email are not editable here.',
        back: 'Back',
        createdTitle: 'Student created',
        createdBodyBefore: 'Share this temporary password with',
        createdBodyAfter: ': it will not be shown again.',
        copy: 'Copy',
        emailLabel: 'Email',
        fullNameLabel: 'Full name',
        accountLabel: 'Account',
        active: 'Active',
        disabled: 'Disabled',
        studentNumberLabel: 'Student number',
        firstNameLabel: 'First name',
        lastNameLabel: 'Last name',
        emailRequired: 'A valid email address is required.',
        studentNumberRequired: 'The student number is required.',
        firstNameRequired: 'The first name is required.',
        lastNameRequired: 'The last name is required.',
        programLabel: 'Program',
        yearOfStudyLabel: 'Year of study',
        phoneLabel: 'Phone',
        saving: 'Saving…',
        saveEdit: 'Save changes',
        createButton: 'Create student',
        cancel: 'Cancel',
        updatedToast: 'Student updated.',
        createdToast: 'Student created.',
      },
      companiesList: {
        pageTitle: 'Host companies',
        pageSubtitle: 'Catalogue of companies and organizations offering internships.',
        newCompanyButton: 'New company',
        searchPlaceholder: 'Search by name, city or contact…',
        countLabel: 'company(s)',
        emptyTitle: 'No companies',
        emptyText: 'Add the first host company.',
        createCompanyButton: 'Create a company',
        colCompany: 'Company',
        colRegistration: 'Registration number',
        colLocation: 'Location',
        colContact: 'Contact',
        edit: 'Edit',
        noMatch: 'No company matches the search.',
      },
      companyForm: {
        titleNew: 'New company',
        titleEdit: 'Edit company',
        subtitle: 'Company details and its main contact.',
        back: 'Back',
        sectionContact: 'Main contact',
        nameLabel: 'Legal name',
        registrationNumberLabel: 'Registration number',
        countryLabel: 'Country',
        cityLabel: 'City',
        addressLabel: 'Address',
        addressLine2Label: 'Address line 2',
        postalCodeLabel: 'Postal code',
        contactFirstNameLabel: 'First name',
        contactLastNameLabel: 'Last name',
        contactEmailLabel: 'Email',
        contactPhoneLabel: 'Phone',
        nameRequired: 'The legal name is required.',
        registrationNumberRequired: 'The registration number is required.',
        countryRequired: 'The country is required.',
        contactEmailInvalid: 'The contact email address is not valid.',
        saving: 'Saving…',
        saveEdit: 'Save changes',
        createButton: 'Create company',
        cancel: 'Cancel',
        updatedToast: 'Company updated.',
        createdToast: 'Company created.',
      },
      specialtiesList: {
        pageTitle: 'Specialties',
        pageSubtitle: 'Catalogue of specialties proposed to students.',
        newSpecialtyButton: 'New specialty',
        searchPlaceholder: 'Search by code, name or description…',
        searchAriaLabel: 'Search a specialty',
        filterAriaLabel: 'Filter specialties by status',
        filterAll: 'All statuses',
        filterActive: 'Active',
        filterInactive: 'Inactive',
        countLabel: 'specialty(ies)',
        emptyTitle: 'No specialties',
        emptyText: 'Create a specialty to start populating the catalogue.',
        createSpecialtyButton: 'Create a specialty',
        colCode: 'Code',
        colName: 'Name',
        colDescription: 'Description',
        colStatus: 'Status',
        colActions: 'Actions',
        active: 'Active',
        inactive: 'Inactive',
        updating: 'Updating…',
        deactivate: 'Deactivate',
        activate: 'Activate',
        edit: 'Edit',
        noMatch: 'No specialty matches the filters.',
        activateToast: 'Specialty activated.',
        deactivateToast: 'Specialty deactivated.',
        confirmActivate: 'Confirm activation of specialty « {name} »?',
        confirmDeactivate: 'Confirm deactivation of specialty « {name} »?',
      },
      specialtyForm: {
        titleNew: 'New specialty',
        titleEdit: 'Edit specialty',
        subtitle:
          'Referenced specialties are kept in the history of students and internships.',
        back: 'Back',
        codeLabel: 'Code',
        nameLabel: 'Name',
        descriptionLabel: 'Description',
        activeLabel: 'Specialty active',
        codeRequired: 'The code is required.',
        codeTooLong: 'The code cannot exceed 50 characters.',
        nameRequired: 'The name is required.',
        nameTooLong: 'The name cannot exceed 150 characters.',
        descriptionTooLong: 'The description cannot exceed 1000 characters.',
        saving: 'Saving…',
        saveEdit: 'Save changes',
        createButton: 'Create specialty',
        cancel: 'Cancel',
        updatedToast: 'Specialty updated.',
        createdToast: 'Specialty created.',
        confirmCreate: 'Confirm creation of specialty « {name} »?',
        confirmEdit: 'Confirm update of specialty « {name} »?',
      },
    },
    button: {
      save: 'Save',
      cancel: 'Cancel',
    },
    topbar: {
      searchPlaceholder: 'Search for an internship, student…',
      searchAriaLabel: 'Search for an internship, a student or a company',
      searchGroupInternships: 'Internships',
      searchGroupStudents: 'Students',
      searchGroupCompanies: 'Companies',
      searchNoResults: 'No results.',
      themeToggleTitle: 'Switch to light theme',
      themeToggleAriaLabel: 'Change dark/light theme',
      todayLabel: 'Thursday, Dec 17, 2026',
      fontScaleGroup: 'Text size',
      fontScaleDecrease: 'Decrease text size',
      fontScaleReset: 'Default text size',
      fontScaleIncrease: 'Increase text size',
      themeLight: 'Switch to light theme',
      themeDark: 'Switch to dark theme',
      languageLabel: 'Interface language',
      dateTitle: 'Today',
    },
    field: {
      email: 'Email address',
      password: 'Password',
      currentPassword: 'Current password',
      newPassword: 'New password',
      confirmPassword: 'Confirm password',
      title: 'Title',
      description: 'Description',
      startDate: 'Start Date',
      endDate: 'End Date',
      type: 'Type',
      location: 'Location',
      companyId: 'Company',
      industrialSupervisorId: 'Industrial Supervisor ID',
      supervisionId: 'Supervision Assignment ID',
      companyIdPlaceholder: 'Select a company',
      requiredMarker: '*',
      required: 'This field is required.',
      invalidEmail: 'The email address is not valid.',
      minMaxLength: 'Length must be between 12 and 72 characters.',
      mismatch: 'The two passwords do not match.',
      hint12to72: '12 characters minimum, 72 maximum.',
    },
    state: {
      loading: 'Loading…',
      loadingSubtitle: 'Please wait while data is loading.',
      emptyTitle: 'No data',
      emptyText: 'No items match your criteria.',
      errorTitle: 'Error',
      errorText: 'An error occurred while loading data.',
      successTitle: 'Success',
      successText: 'The operation was completed successfully.',
      tryAgain: 'Try again',
      noData: 'No data available.',
    },
    table: {
      id: 'ID',
      title: 'Title',
      student: 'Student',
      teacher: 'Teacher',
      company: 'Company',
      specialty: 'Specialty',
      status: 'Status',
      type: 'Type',
      location: 'Location',
      period: 'Period',
      date: 'Date',
      action: 'Action',
      actions: 'Actions',
      details: 'Details',
      edit: 'Edit',
      delete: 'Delete',
      view: 'View',
      createdAt: 'Created at',
      updatedAt: 'Updated at',
      none: 'None',
      confirmDelete: 'Confirm deletion',
      confirmDeleteMessage: 'Are you sure you want to delete this item?',
    },
    auth: {
      brandTitle: 'Internship Management',
      brandSubtitle: 'Internship tracking, from declaration to validation.',
      passwordToChange: 'Change your password',
      roleAdminLabel: 'Administration',
      roleAdminText: 'students, teachers, companies and assignments.',
      roleTeacherLabel: 'Teachers',
      roleTeacherText: 'meetings, observations and step validation.',
      roleStudentLabel: 'Students',
      roleStudentText: 'internship progress, deliverables and supervisor feedback.',
      brandAriaLabel: 'Presentation',
      brandLead:
        'A single space for the pedagogical administration, supervising teachers and intern students.',
      showPassword: 'Show password',
      hidePassword: 'Hide password',
      csrfError: 'CSRF security token rejected or expired. Reload the page and try again.',
      loginTitle: 'Login',
      loginLead: 'Use your university email address and password.',
      loginErrorTitle: 'Login failed',
      restoreErrorTitle: 'Service unavailable',
      serviceUnavailable: 'Service unavailable',
      loginImpossible: 'Login failed',
      emailLabel: 'Email address',
      passwordLabel: 'Password',
      emailPlaceholder: 'firstname.lastname@example.edu',
      passwordPlaceholder: '••••••••••••',
      emailRequired: 'Email address is required.',
      emailInvalid: 'The email address is not valid.',
      passwordRequired: 'Password is required.',
      rememberMe: 'Remember me',
      forgotPassword: 'Forgot password?',
      forgotPasswordTitle: 'Forgot password or inactive account? Contact the pedagogical administration.',
      loginButton: 'Sign in',
      loginButtonLoading: 'Signing in…',
      changePasswordTitle: 'Change password',
      changePasswordLead: 'Your password is temporary. Choose a new password to access your space.',
      currentPasswordLabel: 'Current password',
      newPasswordLabel: 'New password',
      confirmPasswordLabel: 'Confirm password',
      currentPasswordRequired: 'Current password is required.',
      newPasswordRequired: 'New password is required.',
      newPasswordLength: 'The new password must be between 12 and 72 characters.',
      passwordsMismatch: 'The two passwords do not match.',
      changePasswordErrorTitle: 'Unable to change password',
      changePasswordButton: 'Save new password',
      changePasswordButtonLoading: 'Saving…',
      changePasswordSuccess: 'Password updated.',
      logoutButton: 'Sign out',
      forbiddenTitle: 'Access denied',
      forbiddenRoleUnavailable: 'This area is not available for your role. Contact the pedagogical administration if you think this is an error.',
      forbiddenNoRights: 'You do not have the necessary rights to view this page.',
      returnHome: 'Return to my space',
      logout: 'You are logged out.',
      login: 'Sign in',
      sidebarToggle: 'Open menu',
      skipLink: 'Skip to content',
    },
    apiError: API_ERROR_EN,
    routes: {
      login: 'Login · Internship Management',
      changePassword: 'Change password · Internship Management',
      forbidden: 'Access denied · Internship Management',
      adminDashboard: 'Dashboard · Administration',
      adminStudents: 'Students · Administration',
      adminTeachers: 'Teachers · Administration',
      adminCompanies: 'Companies · Administration',
      adminSpecialties: 'Specialties · Administration',
      adminAssignments: 'Assignments · Administration',
      adminInternships: 'Internships · Administration',
      adminInternshipDetail: 'Internship detail · Administration',
      teacherDashboard: 'Dashboard · Teacher',
      teacherStudents: 'My students · Teacher',
      teacherInternships: 'Tracked Internships · Teacher',
      teacherInternshipDetail: 'Internship follow-up · Teacher',
      studentDashboard: 'Dashboard · Student',
      studentInternships: 'My Internships · Student',
      studentInternshipNew: 'Declare an internship · Student',
      studentInternshipEdit: 'Edit my internship · Student',
      studentInternshipDetail: 'My internship · Student',
    },
  },
  ar: {
    nav: {
      role: {
        PEDAGOGICAL_ADMIN: 'إداري',
        SUPERVISOR_TEACHER: 'مُدرِّس مُرَبِّي',
        STUDENT: 'طالب',
        INDUSTRIAL_SUPERVISOR: 'مشرف صناعي',
      },
      items: {
        '/admin': 'لوحة التحكم',
        '/admin/students': 'الطلبة',
        '/admin/teachers': 'المدرسون',
        '/admin/companies': 'الشركات',
        '/admin/specialties': 'التخصصات',
        '/admin/assignments': 'التكليفات',
        '/admin/internships': 'التدريبات',
        '/admin/parametres': 'الإعدادات',
        '/teacher': 'لوحة التحكم',
        '/teacher/students': 'طلابي',
        '/teacher/internships': 'تدريباتي',
        '/student': 'لوحة التحكم',
        '/student/internships': 'تدريباتي',
        '/student/internships/new': 'إعلان تدريب',
        '/student/internships/:id/edit': 'تعديل تدريبي',
        '/student/internships/:id': 'تدريبي',
      },
      disabled: 'قريباً',
      space: 'مساحتي',
      navAriaLabel: 'التنقل الرئيسي',
    },
    toast: {
      close: 'إغلاق',
      logout: 'تم تسجيل الخروج.',
      internshipCreated: 'تم إنشاء التدريب كمسودة.',
      internshipUpdated: 'تم تحديث المسودة.',
      passwordCopied: 'تم نسخ كلمة المرور.',
      passwordCopyFailed: 'النسخ غير مدعوم في هذا المتصفح.',
    },
    page: {
      adminDashboard: {
        title: 'لوحة التحكم · إدارة',
        subtitle: 'نظرة عامة على التدريبات والطلبة والمدرسين والشركات.',
        allInternships: 'جميع التدريبات',
        totalInternships: 'إجمالي التدريبات',
        allPromotionsHint: 'جميع الدفعات',
        byStatusHint: 'تدريبات في هذه الحالة',
        internshipsByType: 'التدريبات حسب النوع',
        noInternships: 'لا يوجد تدريب مسجل.',
        quickAccess: 'وصول سريع',
        manageStudents: 'إدارة الطلبة',
        manageTeachers: 'إدارة المدرسين',
        manageCompanies: 'إدارة الشركات',
        assignTeacher: 'إسناد مدرس',
        recentInternships: 'أحدث التدريبات',
        viewAll: 'عرض الكل',
        recentEmptyTitle: 'لا يوجد تدريب',
        recentEmptyText: 'ستظهر التدريبات المصرح بها هنا.',
        noSpecialty: 'بدون تخصص',
        studentFallback: 'طالب',
      },
      teacherDashboard: {
        title: 'لوحة التحكم · مدرس',
        subtitle: 'طلابي والتدريبات التي أشرف عليها.',
        assignedStudents: 'الطلبة المسندون',
        assignedStudentsHint: 'إسنادات نشطة ظاهرة',
        trackedInternships: 'تدريبات متابَعة',
        trackedInternshipsHint: 'تدريبات متاحة من حسابك',
        toReview: 'قيد الفحص',
        toReviewHint: 'تدريبات مقدَّمة أو قيد التقدم',
        recentInternships: 'أحدث التدريبات',
        allInternships: 'جميع التدريبات',
        emptyInternshipsTitle: 'لا يوجد تدريب متابَع',
        emptyInternshipsText: 'ستظهر التدريبات المرتبطة بطلابك هنا.',
        colInternship: 'التدريب',
        colCompany: 'الشركة',
        colStatus: 'الحالة',
        studentFallback: 'طالب',
        track: 'متابعة',
        viewAll: 'عرض الكل',
        noAssignments: 'لا يوجد طلبة مسندون.',
      },
      studentDashboard: {
        title: 'لوحة التحكم · طالب',
        subtitle: 'تدريباتي المعلنة ومتابعتها.',
        declareInternship: 'إعلان تدريب',
        myInternships: 'تدريباتي',
        myInternshipsHint: 'تدريبات متاحة من حسابك',
        inProgress: 'قيد التنفيذ',
        inProgressHint: 'تدريبات قيد التنفيذ حاليًا',
        toFollow: 'قيد المتابعة',
        toFollowHint: 'مسودات أو مقدمات أو اعتمادات',
        myInternship: 'تدريبي',
        allInternships: 'جميع تدريباتي',
        company: 'الشركة',
        period: 'الفترة',
        supervisor: 'المشرف',
        openTracking: 'فتح المتابعة',
        emptyTitle: 'لا يوجد تدريب',
        emptyText: 'لا يوجد تدريب مرتبط بحسابك حاليًا.',
      },
      adminInternshipList: {
        title: 'تدريبات · الإدارة',
        subtitle: 'جميع تدريبات المؤسسة مع البحث والتصفية.',
        globalSearch: 'البحث في التدريبات',
        searchPlaceholder: 'ابحث بالاسم أو الطالب أو الشركة…',
        navAriaLabel: 'تصفية حسب الحالة',
        allPromotionsHint: 'جميع الحالات',
        countLabel: 'تدريب/تدريبات',
        noInternships: 'لا يوجد تدريب',
        recentEmptyText: 'لم يتم تسجيل أي تدريب بعد.',
        noSpecialty: 'بدون تخصص',
        noMatch: 'لا يوجد تدريب يطابق عوامل التصفية.',
        table: {
          title: 'التدريب',
          student: 'الطالب',
          company: 'الشركة',
          period: 'الفترة',
          status: 'الحالة',
          action: 'إجراء',
          view: 'عرض',
        },
      },
      adminInternshipDetail: {
        subtitle: 'تفاصيل التدريب الإدارية ودورة حياته.',
        backToList: 'العودة إلى التدريبات',
        infosTitle: 'معلومات التدريب',
        kv: {
          student: 'الطالب',
          company: 'الشركة',
          supervisor: 'المشرف',
          type: 'النوع',
          location: 'المكان',
          period: 'الفترة',
          description: 'الوصف',
        },
        actionsTitle: 'إجراءات إدارية',
        btn: {
          validate: 'اعتماد التدريب',
          reject: 'رفض التدريب',
          start: 'بدء التدريب',
          complete: 'تحديد كمُنجَز',
          cancel: 'إلغاء التدريب',
        },
        noTransitions: 'لا توجد عملية إدارية متاحة لهذه الحالة.',
        reasonLabel: 'السبب (إلزامي)',
        confirm: 'تأكيد',
        cancel: 'إلغاء',
        historyTitle: 'سجل الحالات',
        noHistory: 'لا يوجد سجل متاح.',
        notFound: 'التدريب غير موجود.',
        updatedToast: 'تم تحديث حالة التدريب.',
      },
      studentInternshipList: {
        title: 'تدريباتي · طالب',
        subtitle: 'تدريباتي المعلنة ومتابعتها.',
        addButton: 'تقديم تدريب',
        allPromotionsHint: 'جميع الحالات',
        countLabel: 'تدريب/تدريبات',
        noInternships: 'لا يوجد تدريب',
        recentEmptyText: 'ستظهر التدريبات المعلن عنها هنا.',
        noSpecialty: 'بدون تخصص',
        searchPlaceholder: 'ابحث بالاسم أو الشركة…',
        searchAriaLabel: 'البحث في التدريبات',
        filterAriaLabel: 'تصفية حسب الحالة',
        noMatch: 'لا يوجد تدريب يطابق عوامل التصفية.',
        table: {
          internship: 'التدريب',
          company: 'الشركة',
          supervisor: 'المشرف',
          period: 'الفترة',
          status: 'الحالة',
          view: 'عرض',
          edit: 'تعديل',
        },
      },
      studentInternshipDetail: {
        subtitle: 'معلومات التدريب وإعلانات التقدم وتغذية راجعة من المشرف.',
        editDraft: 'تعديل المسودة',
        submitting: 'جارٍ الإرسال…',
        submit: 'إرسال التدريب',
        backToList: 'العودة إلى تدريباتي',
        infosTitle: 'معلومات التدريب',
        kv: {
          company: 'الشركة',
          supervisor: 'المشرف',
          period: 'الفترة',
          typeLocation: 'النوع / المكان',
          specialty: 'التخصص',
          description: 'الوصف',
        },
        progressTitle: 'إعلانات تقدمي',
        declareProgress: 'إعلان تقدم',
        newDeclaration: 'إعلان جديد',
        stage: 'المرحلة',
        percentage: 'نسبة التقدم (%)',
        reportedAt: 'تاريخ الإعلان',
        summary: 'ملخص التقدم',
        deliverablesTitle: 'المخرجات والروابط',
        addLink: 'إضافة رابط',
        type: 'النوع',
        title: 'العنوان',
        url: 'الرابط',
        removeLinkAria: 'حذف هذا الرابط',
        submitDeclaration: 'إرسال الإعلان',
        cancel: 'إلغاء',
        noProgress: 'لا يوجد تقدم معلن.',
        attempt: 'محاولة',
        noSummary: 'لا يوجد ملخص.',
        declaredOn: 'أُعلن في',
        observationsTitle: 'ملاحظات المشرف',
        noObservations: 'لا توجد ملاحظات حتى الآن.',
        notFound: 'التدريب غير موجود.',
        submittedToast: 'تم إرسال التدريب للمعالجة الإدارية.',
        progressSubmittedToast: 'تم إرسال التقدم.',
        deliverableInvalid: 'يجب أن يحمل كل مخرج عنوانًا ورابط http(s) صالحًا.',
      },
      teacherInternshipList: {
        title: 'تدريبات · مدرس',
        subtitle: 'متابعة تدريبات طلابك المسندين إليك.',
        searchPlaceholder: 'تدريب، شركة، طالب…',
        searchAriaLabel: 'البحث في التدريبات',
        filterAriaLabel: 'تصفية حسب الحالة',
        allStatuses: 'جميع الحالات',
        countLabel: 'تدريب/تدريبات',
        emptyTitle: 'لا يوجد تدريب متابع',
        emptyText: 'ستظهر تدريبات طلابك المسندين إليك هنا.',
        noSpecialty: 'بدون تخصص',
        noMatch: 'لا يوجد تدريب يطابق عوامل التصفية.',
        table: {
          internship: 'التدريب',
          student: 'الطالب',
          company: 'الشركة',
          period: 'الفترة',
          status: 'الحالة',
          open: 'فتح المتابعة',
        },
      },
      teacherInternshipDetail: {
        subtitle: 'متابعة التدريب واللقاءات والملاحظات والتقدم.',
        backToList: 'العودة إلى التدريبات',
        infosTitle: 'معلومات التدريب',
        kv: {
          student: 'الطالب',
          company: 'الشركة',
          period: 'الفترة',
          typeLocation: 'النوع / المكان',
          description: 'الوصف',
        },
        progressTitle: 'التقدم والاعتمادات',
        noProgress: 'لا يوجد تقدم معلن لهذا التدريب.',
        attempt: 'محاولة',
        noSummary: 'لا يوجد ملخص.',
        progressDeclared: 'تقدم معلن',
        comment: 'تعليق',
        rejectionReason: 'سبب الرفض',
        validate: 'اعتماد',
        reject: 'رفض',
        rejectReasonLabel: 'سبب الرفض',
        rejectCommentLabel: 'تعليق (اختياري)',
        confirmReject: 'تأكيد الرفض',
        cancel: 'إلغاء',
        meetingsTitle: 'لقاءات المتابعة',
        planMeeting: 'جدولة لقاء',
        editMeeting: 'تعديل اللقاء',
        newMeeting: 'لقاء جديد',
        dateLabel: 'التاريخ والوقت',
        durationLabel: 'المدة (بالدقائق)',
        mode: 'الطريقة',
        location: 'المكان أو الرابط',
        agenda: 'نقاط النقاش',
        save: 'حفظ',
        noMeetings: 'لا يوجد لقاء مجدول.',
        minutes: 'دقيقة',
        edit: 'تعديل',
        cancelMeeting: 'إلغاء اللقاء',
        observationsTitle: 'الملاحظات والتوصيات',
        addObservation: 'إضافة ملاحظة',
        type: 'النوع',
        content: 'المحتوى',
        publish: 'نشر',
        noObservations: 'لا توجد ملاحظات مسجلة.',
        notFound: 'التدريب غير موجود.',
        meetingPlannedToast: 'تم جدولة اللقاء.',
        meetingUpdatedToast: 'تم تعديل اللقاء.',
        meetingCancelledToast: 'تم إلغاء اللقاء.',
        observationAddedToast: 'تمت إضافة الملاحظة.',
        stepValidatedToast: 'تم اعتماد المرحلة.',
        stepRejectedToast: 'تم رفض المرحلة.',
      },
      teacherForm: {
        titleNew: 'مدرس جديد',
        titleEdit: 'تعديل مدرس',
        subtitleNew:
          'يتم إنشاء حساب بكلمة مرور مؤقتة؛ يجب على المدرس تغييرها عند تسجيل الدخول الأول.',
        subtitleEdit: 'حدّث الملف المهني للمدرس.',
        back: 'رجوع',
        createdTitle: 'تم إنشاء المدرس',
        createdBodyBefore: 'أبلغ هذا المدرس بكلمة المرور المؤقتة',
        createdBodyAfter: '؛ لن يتم عرضها مرة أخرى.',
        copy: 'نسخ',
        emailLabel: 'البريد الإلكتروني',
        fullNameLabel: 'الاسم الكامل',
        accountLabel: 'الحساب',
        active: 'نشط',
        disabled: 'معطّل',
        firstNameLabel: 'الاسم',
        lastNameLabel: 'اسم العائلة',
        emailRequired: 'عنوان البريد الإلكتروني صالح مطلوب.',
        firstNameRequired: 'الاسم مطلوب.',
        lastNameRequired: 'اسم العائلة مطلوب.',
        titleLabel: 'اللقب الأكاديمي',
        titleUnset: 'غير محدد',
        departmentLabel: 'القسم',
        officeLabel: 'المكتب',
        phoneLabel: 'الهاتف',
        saving: 'جارٍ الحفظ…',
        saveEdit: 'حفظ التعديلات',
        createButton: 'إنشاء المدرس',
        cancel: 'إلغاء',
        updatedToast: 'تم تحديث المدرس.',
        createdToast: 'تم إنشاء المدرس.',
      },
      teachersList: {
        pageTitle: 'المدرسون',
        pageSubtitle: 'حسابات المدرسين المشرفين وملفاتهم.',
        newTeacherButton: 'مدرس جديد',
        searchPlaceholder: 'البحث بالاسم أو البريد أو القسم…',
        countLabel: 'مدرس(ة)',
        emptyTitle: 'لا يوجد مدرس',
        emptyText: 'أنشئ حساب مدرس أولًا للبدء.',
        createTeacherButton: 'إنشاء مدرس',
        colName: 'المدرس',
        colTitle: 'اللقب',
        colDepartment: 'القسم',
        colOffice: 'المكتب',
        colAccount: 'الحساب',
        active: 'نشط',
        disabled: 'معطّل',
        edit: 'تعديل',
        noMatch: 'لا يوجد مدرس يطابق البحث.',
      },
      studentInternshipForm: {
        title: 'إعلان تدريب · طالب',
        subtitle: 'إنشاء تدريب جديد.',
        fields: {
          title: 'عنوان التدريب',
          description: 'الوصف',
          startDate: 'تاريخ البدء',
          endDate: 'تاريخ الانتهاء',
          type: 'النوع',
          location: 'المكان',
          companyId: 'الشركة',
          industrialSupervisorId: 'المشرف الصناعي',
          supervisionId: 'الإشراف الأكاديمي',
          companyIdPlaceholder: 'اختر شركة',
          industrialSupervisorPlaceholder: 'اختر مشرفاً صناعياً',
          supervisionIdPlaceholder: 'اختر إشرافاً أكاديمياً'
        },
        hints: {
          assignmentValidPeriod: 'يجب أن يكون التكليف صالحاً لجميع فترة التدريب.',
          industrialSupervisor: 'اختر المشرف الصناعي المرتبط بالشركة المختارة.',
          supervision: 'اختر تكليف الإشراف الأكاديمي المخصص لك.',
          noIndustrialSupervisors: 'لا يوجد مشرف صناعي مسجل لهذه الشركة بعد.',
          noSupervisionAssignment: 'لم يتم تخصيص أي تكليف إشراف أكاديمي لك بعد.',
          universityNoCompany: 'لا يمكن للتدريب الجامعي أن يحتوي على شركة أو مشرف صناعي، ولكنه يتطلب إشرافاً أكاديمياً.',
          companyPfaPfe: 'تدريب PFA/PFE في شركة يتطلب شركة ومشرفاً صناعياً وإشرافاً أكاديمياً.',
          companyInitialPerfectionnement: 'التدريب الأولي أو التحسيني في شركة لا يجب أن يحتوي على إشراف أكاديمي.',
          editOnlyTitleDescDates: 'يمكن تعديل العنوان والوصف والتواريخ فقط في حالة المسودة.'
        },
        validation: {
          titleRequired: 'عنوان التدريب مطلوب.',
          titleMaxlength: 'لا يمكن أن يتجاوز العنوان 200 حرف.',
          startDateRequired: 'تاريخ البدء مطلوب.',
          endDateRequired: 'تاريخ الانتهاء مطلوب.',
          endDateBeforeStart: 'لا يمكن أن يكون تاريخ الانتهاء قبل تاريخ البدء.',
          companyIdRequired: 'اختر شركة.',
          companyIdForbidden: 'لا يسمح بأي شركة لتدريب جامعي.',
          industrialSupervisorIdRequired: 'اختر مشرفاً صناعياً.',
          industrialSupervisorIdForbidden: 'لا يسمح بأي مشرف صناعي لتدريب جامعي.',
          supervisionIdRequired: 'اختر إشرافاً أكاديمياً لهذا النوع والمكان.',
          supervisionIdForbidden: 'الإشراف الأكاديمي محظور لهذا النوع والمكان.'
        },
        buttons: {
          submit: 'إنشاء مسودة'
        },
        errors: {
          notDraft: 'هذا التدريب لم يعد مسودة ولا يمكن تعديله.'
        },
        assignmentEndInfinite: 'غير محدود',
        specialtyFallback: 'التخصص',
        sessionMissing: 'لا يمكن العثور على جلسة الطالب. يرجى تسجيل الدخول مرة أخرى.'
      },
      adminAssignments: {
        title: 'التكليفات',
        subtitle: 'ربط مدرس مشرف بطلبة خلال سنة دراسية.',
        existingTitle: 'التكليفات الحالية',
        emptyTitle: 'لا يوجد تكليف',
        emptyText: 'أسند مدرسًا إلى طالب عبر النموذج المجاور.',
        table: {
          student: 'الطالب',
          teacher: 'المدرس',
          year: 'السنة',
          assignedAt: 'تاريخ التكليف',
        },
        newTitle: 'تكليف جديد',
        needBoth: 'يُشترط وجود طالب ومدرس على الأقل.',
        createStudent: 'إنشاء طالب',
        createTeacher: 'إنشاء مدرس',
        studentLabel: 'الطالب',
        studentPlaceholder: 'اختر طالبًا…',
        studentRequired: 'اختر طالبًا.',
        teacherLabel: 'المدرس',
        teacherPlaceholder: 'اختر مدرسًا…',
        teacherRequired: 'اختر مدرسًا.',
        yearLabel: 'السنة الدراسية',
        yearInvalid: 'أدخل سنة دراسية صالحة.',
        submit: 'تكليف المدرس',
        submitting: 'جاري التكليف…',
        createdToast: 'تم إنشاء التكليف.',
        studentFallback: 'الطالب رقم {id}',
        teacherFallback: 'المدرس رقم {id}',
      },
      teacherStudents: {
        title: 'طلبة',
        subtitle: 'الطلبة المسندون إلى حسابك خلال سنة دراسية.',
        searchPlaceholder: 'الاسم أو الرقم أو التخصص…',
        searchAriaLabel: 'البحث عن طالب',
        yearLabel: 'السنة الدراسية',
        apply: 'تطبيق',
        countLabel: 'طالب/طلبة',
        emptyTitle: 'لا يوجد طالب مسند',
        emptyText: 'لا يوجد طالب مطابق لهذه السنة الدراسية.',
        table: {
          student: 'الطالب',
          number: 'الرقم',
          program: 'التخصص',
          yearOfStudy: 'سنة الدراسة',
          academicYear: 'السنة الدراسية',
        },
        noMatch: 'لا يوجد طالب مطابق للبحث.',
      },
      studentsList: {
        pageTitle: 'الطلبة',
        pageSubtitle: 'حسابات الطلبة المسجّلة وملفاتهم الأكاديمية.',
        newStudentButton: 'طالب جديد',
        searchPlaceholder: 'ابحث بالاسم أو البريد أو الرقم…',
        searchAriaLabel: 'البحث عن طالب',
        countLabel: 'طالب/طلبة',
        resetTitle: 'تمت إعادة تعيين كلمة المرور لـ {{firstName}} {{lastName}}',
        resetBody: 'أبلغ هذا الطالب بكلمة المرور المؤقتة {{email}}؛ لن تُعرض مرة أخرى.',
        resetCopy: 'نسخ',
        resetClose: 'إغلاق',
        emptyTitle: 'لا يوجد طلبة',
        emptyText: 'أنشئ أول حساب طالب للبدء.',
        createStudentButton: 'إنشاء طالب',
        colStudent: 'الطالب',
        colNumber: 'الرقم',
        colProgram: 'التخصص',
        colYear: 'السنة',
        colAccount: 'الحساب',
        active: 'نشط',
        disabled: 'معطّل',
        edit: 'تعديل',
        resetPassword: 'إعادة تعيين كلمة المرور',
        resetConfirm: `تأكيد إعادة تعيين كلمة المرور لـ {firstName} {lastName} ({email})؟\nسيتم توليد كلمة مرور مؤقتة جديدة و لن تعمل كلمة المرور القديمة.`,
        resetSuccess: 'تمت إعادة تعيين كلمة المرور.',
        noMatch: 'لا يوجد طالب مطابق للبحث.',
      },
      studentForm: {
        titleNew: 'طالب جديد',
        titleEdit: 'تعديل طالب',
        subtitleNew:
          'يتم إنشاء حساب بكلمة مرور مؤقتة؛ يجب على الطالب تغييرها عند تسجيل الدخول الأول.',
        subtitleEdit:
          'يمكن تحديث الملف الأكاديمي؛ لا يمكن تعديل الحساب أو البريد الإلكتروني هنا.',
        back: 'رجوع',
        createdTitle: 'تم إنشاء الطالب',
        createdBodyBefore: 'أبلغ هذا الطالب بكلمة المرور المؤقتة',
        createdBodyAfter: '؛ لن تُعرض مرة أخرى.',
        copy: 'نسخ',
        emailLabel: 'البريد الإلكتروني',
        fullNameLabel: 'الاسم الكامل',
        accountLabel: 'الحساب',
        active: 'نشط',
        disabled: 'معطّل',
        studentNumberLabel: 'رقم الطالب',
        firstNameLabel: 'الاسم',
        lastNameLabel: 'اسم العائلة',
        emailRequired: 'عنوان بريد إلكتروني صالح مطلوب.',
        studentNumberRequired: 'رقم الطالب مطلوب.',
        firstNameRequired: 'الاسم مطلوب.',
        lastNameRequired: 'اسم العائلة مطلوب.',
        programLabel: 'التخصص',
        yearOfStudyLabel: 'سنة الدراسة',
        phoneLabel: 'الهاتف',
        saving: 'جارٍ الحفظ…',
        saveEdit: 'حفظ التعديلات',
        createButton: 'إنشاء الطالب',
        cancel: 'إلغاء',
        updatedToast: 'تم تحديث الطالب.',
        createdToast: 'تم إنشاء الطالب.',
      },
      companiesList: {
        pageTitle: 'الشركات المضيفة',
        pageSubtitle: 'فهرس الشركات والمنظمات التي تقدم تدريبات.',
        newCompanyButton: 'شركة جديدة',
        searchPlaceholder: 'ابحث بالاسم أو المدينة أو جهة الاتصال…',
        countLabel: 'شركة/شركات',
        emptyTitle: 'لا توجد شركات',
        emptyText: 'أضف أول شركة مضيفة.',
        createCompanyButton: 'إنشاء شركة',
        colCompany: 'الشركة',
        colRegistration: 'رقم التسجيل',
        colLocation: 'الموقع',
        colContact: 'جهة الاتصال',
        edit: 'تعديل',
        noMatch: 'لا توجد شركة مطابقة للبحث.',
      },
      companyForm: {
        titleNew: 'شركة جديدة',
        titleEdit: 'تعديل شركة',
        subtitle: 'بيانات الشركة وجهة الاتصال الأساسية.',
        back: 'رجوع',
        sectionContact: 'جهة الاتصال الأساسية',
        nameLabel: 'الاسم القانوني',
        registrationNumberLabel: 'رقم التسجيل',
        countryLabel: 'البلد',
        cityLabel: 'المدينة',
        addressLabel: 'العنوان',
        addressLine2Label: 'سطر العنوان الثاني',
        postalCodeLabel: 'الرمز البريدي',
        contactFirstNameLabel: 'الاسم',
        contactLastNameLabel: 'اسم العائلة',
        contactEmailLabel: 'البريد الإلكتروني',
        contactPhoneLabel: 'الهاتف',
        nameRequired: 'الاسم القانوني مطلوب.',
        registrationNumberRequired: 'رقم التسجيل مطلوب.',
        countryRequired: 'البلد مطلوب.',
        contactEmailInvalid: 'بريد جهة الاتصال غير صالح.',
        saving: 'جارٍ الحفظ…',
        saveEdit: 'حفظ التعديلات',
        createButton: 'إنشاء شركة',
        cancel: 'إلغاء',
        updatedToast: 'تم تحديث الشركة.',
        createdToast: 'تم إنشاء الشركة.',
      },
      specialtiesList: {
        pageTitle: 'التخصصات',
        pageSubtitle: 'فهرس التخصصات المقترحة على الطلبة.',
        newSpecialtyButton: 'تخصص جديد',
        searchPlaceholder: 'ابحث بالكود أو الاسم أو الوصف…',
        searchAriaLabel: 'البحث عن تخصص',
        filterAriaLabel: 'تصفية التخصصات حسب الحالة',
        filterAll: 'جميع الحالات',
        filterActive: 'نشطة',
        filterInactive: 'غير نشطة',
        countLabel: 'تخصص/تخصصات',
        emptyTitle: 'لا توجد تخصصات',
        emptyText: 'أنشئ تخصصاً لبدء ملء الفهرس.',
        createSpecialtyButton: 'إنشاء تخصص',
        colCode: 'الكود',
        colName: 'الاسم',
        colDescription: 'الوصف',
        colStatus: 'الحالة',
        colActions: 'إجراءات',
        active: 'نشطة',
        inactive: 'غير نشطة',
        updating: 'جارٍ التحديث…',
        deactivate: 'إلغاء التنشيط',
        activate: 'تفعيل',
        edit: 'تعديل',
        noMatch: 'لا توجد تخصصات مطابقة للفلاتر.',
        activateToast: 'تم تفعيل التخصص.',
        deactivateToast: 'تم إلغاء تفعيل التخصص.',
        confirmActivate: 'تأكيد تفعيل التخصص « {name} »؟',
        confirmDeactivate: 'تأكيد إلغاء تفعيل التخصص « {name} »؟',
      },
      specialtyForm: {
        titleNew: 'تخصص جديد',
        titleEdit: 'تعديل تخصص',
        subtitle: 'التخصصات المرجّفة محفوظة في تاريخ الطلبة والتدريبات.',
        back: 'رجوع',
        codeLabel: 'الكود',
        nameLabel: 'الاسم',
        descriptionLabel: 'الوصف',
        activeLabel: 'التخصص نشط',
        codeRequired: 'الكود مطلوب.',
        codeTooLong: 'لا يمكن أن يتجاوز الكود 50 محرفاً.',
        nameRequired: 'الاسم مطلوب.',
        nameTooLong: 'لا يمكن أن يتجاوز الاسم 150 محرفاً.',
        descriptionTooLong: 'لا يمكن أن يتجاوز الوصف 1000 محرفاً.',
        saving: 'جارٍ الحفظ…',
        saveEdit: 'حفظ التعديلات',
        createButton: 'إنشاء التخصص',
        cancel: 'إلغاء',
        updatedToast: 'تم تحديث التخصص.',
        createdToast: 'تم إنشاء التخصص.',
        confirmCreate: 'تأكيد إنشاء التخصص « {name} »؟',
        confirmEdit: 'تأكيد تحديث التخصص « {name} »؟',
      },
    },
    button: {
      save: 'حفظ',
      cancel: 'إلغاء',
    },
    topbar: {
      searchPlaceholder: 'ابحث عن تدريب، طالب…',
      searchAriaLabel: 'ابحث عن تدريب، طالب أو شركة',
      searchGroupInternships: 'التدريبات',
      searchGroupStudents: 'الطلبة',
      searchGroupCompanies: 'الشركات',
      searchNoResults: 'لا نتائج.',
      themeToggleTitle: 'الانتقال إلى الوضع الخفيف',
      themeToggleAriaLabel: 'تغيير الوضع الداكن/الوضوء',
      todayLabel: 'الخميس، ١٧ ديسمبر ٢٠٢٦',
      fontScaleGroup: 'حجم النص',
      fontScaleDecrease: 'تصغير حجم النص',
      fontScaleReset: 'حجم النص الافتراضي',
      fontScaleIncrease: 'تكبير حجم النص',
      themeLight: 'الانتقال إلى الوضع الخفيف',
      themeDark: 'الانتقال إلى الوضع الداكن',
      languageLabel: 'لغة الواجهة',
      dateTitle: 'التاريخ اليوم',
    },
    field: {
      email: 'عنوان البريد الإلكتروني',
      password: 'كلمة المرور',
      currentPassword: 'كلمة المرور الحالية',
      newPassword: 'كلمة المرور الجديدة',
      confirmPassword: 'تأكيد كلمة المرور',
      title: 'العنوان',
      description: 'الوصف',
      startDate: 'تاريخ البدء',
      endDate: 'تاريخ الانتهاء',
      type: 'النوع',
      location: 'المكان',
      companyId: 'الشركة',
      industrialSupervisorId: 'معرف المشرف الصناعي',
      supervisionId: 'معرف تكليف الإشراف',
      companyIdPlaceholder: 'اختر شركة',
      requiredMarker: '*',
      required: 'هذا الحقل إلزامي.',
      invalidEmail: 'عنوان البريد الإلكتروني غير صالح.',
      minMaxLength: 'يجب أن يكون الطول بين 12 و 72 حرفًا.',
      mismatch: 'كلمات المرور غير متطابقة.',
      hint12to72: '12 حرفًا كحد أدنى، 72 كحد أقصى.',
    },
    state: {
      loading: 'جاري التحميل…',
      loadingSubtitle: 'يرجى الانتظار أثناء تحميل البيانات.',
      emptyTitle: 'لا توجد بيانات',
      emptyText: 'لا يوجد عناصر تتوافق مع معاييرك.',
      errorTitle: 'خطأ',
      errorText: 'حدث خطأ أثناء تحميل البيانات.',
      successTitle: 'نجاح',
      successText: 'تمت العملية بنجاح.',
      tryAgain: 'محاولة مرة أخرى',
      noData: 'لا توجد بيانات متاحة.',
    },
    table: {
      id: 'المعرف',
      title: 'العنوان',
      student: 'الطالب',
      teacher: 'المدرس',
      company: 'الشركة',
      specialty: 'التخصص',
      status: 'الحالة',
      type: 'النوع',
      location: 'المكان',
      period: 'الفترة',
      date: 'التاريخ',
      action: 'إجراء',
      actions: 'إجراءات',
      details: 'تفاصيل',
      edit: 'تعديل',
      delete: 'حذف',
      view: 'عرض',
      createdAt: 'تم الإنشاء في',
      updatedAt: 'تم التحديث في',
      none: 'لا شيء',
      confirmDelete: 'تأكيد الحذف',
      confirmDeleteMessage: 'هل أنت متأكد أنك تريد حذف هذا العنصر؟',
    },
    auth: {
      brandTitle: 'إدارة التدريبات',
      brandSubtitle: 'متابعة التدريبات، من الإعلان إلى التحقق.',
      passwordToChange: 'تغيير كلمة المرور',
      roleAdminLabel: 'الإدارة',
      roleAdminText: 'الطلبة والمدرسون والشركات والتكليفات.',
      roleTeacherLabel: 'المدرسون',
      roleTeacherText: 'الاجتماعات والملاحظات والتحقق من المراحل.',
      roleStudentLabel: 'الطلبة',
      roleStudentText: 'تقدم التدريب والمخرجات وملاحظات المشرف.',
      brandAriaLabel: 'تعريف',
      brandLead: 'مساحة موحدة للإدارة التعليمية والمدرسين المشرفين والطلبة المتدربين.',
      showPassword: 'إظهار كلمة المرور',
      hidePassword: 'إخفاء كلمة المرور',
      csrfError: 'تم رفض رمز أمان CSRF أو انتهت صلاحيته. أعد تحميل الصفحة ثم أعد المحاولة.',
      loginTitle: 'تسجيل الدخول',
      loginLead: 'استخدم عنوان البريد الإلكتروني الجامعي وكلمة المرور.',
      loginErrorTitle: 'فشل تسجيل الدخول',
      restoreErrorTitle: 'الخدمة غير متاحة',
      serviceUnavailable: 'الخدمة غير متاحة',
      loginImpossible: 'فشل تسجيل الدخول',
      emailLabel: 'عنوان البريد الإلكتروني',
      passwordLabel: 'كلمة المرور',
      emailPlaceholder: 'الاسم.الاسم@example.edu',
      passwordPlaceholder: '••••••••••••',
      emailRequired: 'عنوان البريد الإلكتروني مطلوب.',
      emailInvalid: 'عنوان البريد الإلكتروني غير صالح.',
      passwordRequired: 'كلمة المرور مطلوبة.',
      rememberMe: 'تذكرني',
      forgotPassword: 'نسيت كلمة المرور؟',
      forgotPasswordTitle: 'نسيت كلمة المرور أو حساب غير نشط؟ اتصل بالإدارة التعليمية.',
      loginButton: 'تسجيل الدخول',
      loginButtonLoading: 'جاري تسجيل الدخول…',
      changePasswordTitle: 'تغيير كلمة المرور',
      changePasswordLead: 'كلمة المرور مؤقتة. اختر كلمة مرور جديدة للوصول إلى مساحتك.',
      currentPasswordLabel: 'كلمة المرور الحالية',
      newPasswordLabel: 'كلمة المرور الجديدة',
      confirmPasswordLabel: 'تأكيد كلمة المرور',
      currentPasswordRequired: 'كلمة المرور الحالية مطلوبة.',
      newPasswordRequired: 'كلمة المرور الجديدة مطلوبة.',
      newPasswordLength: 'يجب أن تتكون كلمة المرور الجديدة من 12 إلى 72 حرفًا.',
      passwordsMismatch: 'كلمات المرور غير متطابقة.',
      changePasswordErrorTitle: 'تعذر تغيير كلمة المرور',
      changePasswordButton: 'حفظ كلمة المرور الجديدة',
      changePasswordButtonLoading: 'جاري الحفظ…',
      changePasswordSuccess: 'تم تحديث كلمة المرور.',
      logoutButton: 'تسجيل الخروج',
      forbiddenTitle: 'رفض الوصول',
      forbiddenRoleUnavailable: 'هذه المساحة غير متاحة لدورك. اتصل بالإدارة التعليمية إذا كنت تعتقد أن هذا خطأ.',
      forbiddenNoRights: 'ليس لديك الحقوق اللازمة لعرض هذه الصفحة.',
      returnHome: 'العودة إلى مساحتي',
      logout: 'تم تسجيل الخروج.',
      login: 'تسجيل الدخول',
      sidebarToggle: 'فتح القائمة',
      skipLink: 'الانتقال إلى المحتوى',
    },
    apiError: API_ERROR_AR,
    routes: {
      login: 'تسجيل الدخول · إدارة التدريب',
      changePassword: 'تغيير كلمة المرور · إدارة التدريب',
      forbidden: 'رفض الوصول · إدارة التدريب',
      adminDashboard: 'لوحة التحكم · إدارة',
      adminStudents: 'الطلبة · إدارة',
      adminTeachers: 'المدرسون · إدارة',
      adminCompanies: 'الشركات · إدارة',
      adminSpecialties: 'التخصصات · إدارة',
      adminAssignments: 'التكليفات · إدارة',
      adminInternships: 'التدريبات · إدارة',
      adminInternshipDetail: 'تفاصيل التدريب · إدارة',
      teacherDashboard: 'لوحة التحكم · معلم',
      teacherStudents: 'طلابي · معلم',
      teacherInternships: 'تدريباتي · معلم',
      teacherInternshipDetail: 'متابعة التدريب · معلم',
      studentDashboard: 'لوحة التحكم · طالب',
      studentInternships: 'تدريباتي · طالب',
      studentInternshipNew: 'إعلان تدريب · طالب',
      studentInternshipEdit: 'تعديل تدريبي · طالب',
      studentInternshipDetail: 'تدريبي · طالب',





    },
  },
};
