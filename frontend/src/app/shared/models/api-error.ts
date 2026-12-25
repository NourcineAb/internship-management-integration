import { HttpErrorResponse } from '@angular/common/http';
import type { ApiError } from '../models/api.models';

export interface NormalizedApiError {
  message: string;
  fieldErrors: Record<string, string>;
}

/**
 * Catalogue localisable des messages d'erreur HTTP.
 * Chaque langue fournit sa version ; la version FR sert de repli par défaut.
 */
export interface ApiErrorMsgs {
  /** 401 */
  unauthorized: string;
  /** 403 (refus d'autorisation ou rejet CSRF) */
  forbidden: string;
  /** Préfixe « Conflit : » accolé au message backend d'un 409 */
  conflictPrefix: string;
  /** 409 sans message backend */
  conflictGeneric: string;
  /** Serveur inaccessible (status 0) */
  unavailable: string;
  /** Erreur générique : « {status} : {reason} » */
  generic: string;
  /** Repli lorsque le statusText HTTP est vide */
  reasonFallback: string;
  /** Erreur non-HTTP inattendue */
  unexpected: string;
}

export const API_ERROR_FR: ApiErrorMsgs = {
  unauthorized: 'Session expirée ou identifiants invalides. Connectez-vous à nouveau.',
  forbidden:
    "Accès refusé : action non autorisée, ou jeton de sécurité CSRF invalide. Rechargez la page puis réessayez.",
  conflictPrefix: 'Conflit : ',
  conflictGeneric:
    'Conflit : cette opération ne peut pas être appliquée à l’état actuel des données.',
  unavailable: 'Serveur inaccessible. Vérifiez votre connexion ou que le backend est démarré.',
  generic: 'Erreur {status} : {reason}',
  reasonFallback: 'requête refusée',
  unexpected: 'Une erreur inattendue est survenue.',
};

export const API_ERROR_EN: ApiErrorMsgs = {
  unauthorized: 'Session expired or invalid credentials. Please log in again.',
  forbidden:
    'Access denied: action not authorized, or invalid CSRF security token. Reload the page and try again.',
  conflictPrefix: 'Conflict: ',
  conflictGeneric: 'Conflict: this operation cannot be applied to the current state of the data.',
  unavailable: 'Server unreachable. Check your connection or that the backend is running.',
  generic: 'Error {status}: {reason}',
  reasonFallback: 'request refused',
  unexpected: 'An unexpected error occurred.',
};

export const API_ERROR_AR: ApiErrorMsgs = {
  unauthorized: 'انتهت الجلسة أو بيانات الاعتماد غير صالحة. يرجى تسجيل الدخول مجددًا.',
  forbidden:
    'تم رفض الوصول: إجراء غير مصرح به، أو رمز أمان CSRF غير صالح. أعد تحميل الصفحة وحاول مرة أخرى.',
  conflictPrefix: 'تعارض: ',
  conflictGeneric: 'تعارض: لا يمكن تطبيق هذه العملية على الحالة الحالية للبيانات.',
  unavailable: 'الخادم غير متاح. تحقق من اتصالك أو من أن الخلفية قيد التشغيل.',
  generic: 'خطأ {status} : {reason}',
  reasonFallback: 'طلب مرفوض',
  unexpected: 'حدث خطأ غير متوقع.',
};

/** Catalogue actif (FR par défaut, mis à jour par le I18nService). */
let activeCatalog: ApiErrorMsgs = API_ERROR_FR;

/** Fixe le catalogue d'erreurs API actif (appelé par le I18nService à chaque changement de langue). */
export function setApiErrorCatalog(catalog: ApiErrorMsgs): void {
  activeCatalog = catalog;
}

/**
 * Traduit une erreur HTTP en message affichable, à partir du format
 * ApiErrorResponse du backend, en utilisant le catalogue actif.
 * Les 401, 403, 409 et erreurs de validation partagent ainsi la même présentation.
 */
export function normalizeApiError(error: unknown): NormalizedApiError {
  const c = activeCatalog;
  if (error instanceof HttpErrorResponse) {
    const body = error.error as Partial<ApiError> | null;
    if (error.status === 401) {
      return { message: c.unauthorized, fieldErrors: {} };
    }
    if (error.status === 403) {
      // Spring renvoie le même 403 « Access denied » pour un refus
      // d'autorisation et pour un rejet CSRF : le message couvre les deux cas.
      return { message: c.forbidden, fieldErrors: {} };
    }
    if (body && typeof body.message === 'string' && body.message.length > 0) {
      return {
        message: error.status === 409 ? `${c.conflictPrefix}${body.message}` : body.message,
        fieldErrors: body.fieldErrors ?? {},
      };
    }
    if (error.status === 0) {
      return { message: c.unavailable, fieldErrors: {} };
    }
    if (error.status === 409) {
      return { message: c.conflictGeneric, fieldErrors: {} };
    }
    const reason = error.statusText || c.reasonFallback;
    return {
      message: c.generic.replace('{status}', String(error.status)).replace('{reason}', reason),
      fieldErrors: {},
    };
  }
  return { message: c.unexpected, fieldErrors: {} };
}
