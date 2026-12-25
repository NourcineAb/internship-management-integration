import { Injectable, inject, computed, effect } from '@angular/core';
import type { UiLang } from '../ui/lang';
import { UiPrefs } from '../ui/ui-prefs';
import { LABELS } from '../../shared/models/labels';
import { MSGS } from './messages';
import { setApiErrorCatalog } from '../../shared/models/api-error';

/**
 * Service centralisant la langue active et les traductions de l'interface.
 *
 * La langue provient de `UiPrefs` (persistée dans localStorage `im.ui.lang`).
 * Ce service expose :
 * - `lang` : signal de la langue courante ;
 * - `labels` : signal du map de libellés domaine actif (LABELFr etc.) ;
 * - `msgs` : signal du catalogue de messages UI (nav, toast, page, button, topbar) ;
 * - `setLang` : change la langue (persistée et appliquée sur `<html>`) ;
 * - `formatDate` / `formatDateTime` : formats de date selon la locale active.
 */
@Injectable({ providedIn: 'root' })
export class I18nService {
  private readonly ui = inject(UiPrefs);

  /** Signal de la langue courante (fr, en, ar). */
  readonly lang = computed<UiLang>(() => this.ui.lang());

  /** Map de libellés domaine pour la langue courante. */
  readonly labels = computed(() => LABELS[this.lang()]);

  /** Catalogue de messages UI pour la langue courante. */
  readonly msgs = computed(() => MSGS[this.lang()]);

  constructor() {
    // Synchroniser les signaux de la langue avec UiPrefs (persistence)
    effect(() => {
      const lang = this.ui.lang();
      setApiErrorCatalog(MSGS[lang].apiError);
    });
  }

  /** Retourne la langue active. */
  currentLang(): UiLang {
    return this.lang();
  }

  /**
   * Change la langue active (persistée et appliquée sur `<html>`).
   * Appelle `setLang` sur UiPrefs.
   */
  setLang(lang: UiLang): void {
    this.ui.setLang(lang);
    setApiErrorCatalog(MSGS[lang].apiError);
  }

  /**
   * Retourne la locale active (fr-FR, en-US, ar-MA).
   */
  get activeLocale(): string {
    const map: Record<UiLang, string> = {
      fr: 'fr-FR',
      en: 'en-US',
      ar: 'ar-MA',
    };
    return map[this.lang()] || 'fr-FR';
  }

  /**
   * Formate une date selon la locale active.
   * @param value Valeur de date (ISO string ou null)
   * @returns Date formatée ou '—' si invalide
   */
  formatDate(value: string | null | undefined): string {
    if (!value) return '—';
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return value;
    return new Intl.DateTimeFormat(this.activeLocale, { dateStyle: 'medium' }).format(date);
  }

  /**
   * Formate une date et une heure selon la locale active.
   * @param value Valeur de date (ISO string ou null)
   * @returns Date et heure formatées ou '—' si invalide
   */
  formatDateTime(value: string | null | undefined): string {
    if (!value) return '—';
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return value;
    return new Intl.DateTimeFormat(this.activeLocale, {
      dateStyle: 'medium',
      timeStyle: 'short',
    }).format(date);
  }

  /**
   * Retourne le libellé traduit selon la map locale et la valeur.
   * @param map Map locale-keyed (ex: INTERNSHIP_STATUS_LABELS)
   * @param value Valeur à traduire (clé de la map ou null)
   */
  labelOf<T extends string>(
    map: Record<T, string>,
    value: T | null | undefined,
  ): string {
    return value ? (map[value] ?? value) : '—';
  }
}
