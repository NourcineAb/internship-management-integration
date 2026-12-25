import { Injectable, signal } from '@angular/core';
import { UI_LANGS, UI_DEFAULT_LANG, type UiLang } from './lang';

export { UI_LANGS, UI_DEFAULT_LANG };
export type { UiLang } from './lang';

export const UI_FONT_SCALE_MIN = 0.9;
export const UI_FONT_SCALE_MAX = 1.4;
export const UI_FONT_SCALE_STEP = 0.1;
export const UI_FONT_SCALE_DEFAULT = 1;

/** Thèmes disponibles ; l'absence de valeur stockée suit `prefers-color-scheme`. */
export type UiTheme = 'light' | 'dark';

/**
 * Langue sélectionnée par défaut. Le script pré-peint de `index.html`
 * applique `lang` et `dir` sur `<html>` avant la première render.
 */

const STORAGE_KEYS = {
  fontScale: 'im.ui.fontScale',
  lang: 'im.ui.lang',
  theme: 'im.ui.theme',
} as const;

function readStorage(key: string): string | null {
  try {
    return window.localStorage.getItem(key);
  } catch {
    return null;
  }
}

function writeStorage(key: string, value: string): void {
  try {
    window.localStorage.setItem(key, value);
  } catch {
    // Stockage indisponible (mode privé, quota) : la préférence reste en mémoire.
  }
}

/** Arrondi à l'étape de 0,1 puis borné entre 0.9 et 1.4. */
export function clampFontScale(value: number): number {
  const parsed = Number.isFinite(value) ? value : UI_FONT_SCALE_DEFAULT;
  const snapped = Math.round(parsed / UI_FONT_SCALE_STEP) * UI_FONT_SCALE_STEP;
  const clamped = Math.min(UI_FONT_SCALE_MAX, Math.max(UI_FONT_SCALE_MIN, snapped));
  // Corrige les artefacts de virgule flottante (ex. 1.0000000000000002).
  return Math.round(clamped * 1000) / 1000;
}

function resolveStoredTheme(): UiTheme {
  const stored = readStorage(STORAGE_KEYS.theme);
  if (stored === 'light' || stored === 'dark') {
    return stored;
  }
  // Aucune valeur persistée : on suit le thème système.
  return window.matchMedia('(prefers-color-scheme: dark)').matches
    ? 'dark'
    : 'light';
}

function resolveStoredLang(): UiLang {
  const stored = readStorage(STORAGE_KEYS.lang);
  return UI_LANGS.includes(stored as UiLang) ? (stored as UiLang) : UI_DEFAULT_LANG;
}

function resolveStoredScale(): number {
  const stored = readStorage(STORAGE_KEYS.fontScale);
  if (stored === null) {
    return UI_FONT_SCALE_DEFAULT;
  }
  const parsed = Number(stored);
  return Number.isFinite(parsed) ? clampFontScale(parsed) : UI_FONT_SCALE_DEFAULT;
}

/**
 * Préférences d'interface globales (taille de police, langue, thème).
 *
 * Les valeurs sont persistées dans `localStorage` (clés `im.ui.*`) et
 * appliquées sur `document.documentElement` :
 * - `data-theme="light|dark"` pour le thème sombre ;
 * - `--ui-scale` pour la taille de la police (échelle 0.9 à 1.4).
 *
 * Le script pré-peint de `index.html` applique les mêmes valeurs avant la
 * première render pour éviter tout flash de mauvais thème.
 */
@Injectable({ providedIn: 'root' })
export class UiPrefs {
  readonly fontScale = signal(resolveStoredScale());
  readonly lang = signal<UiLang>(resolveStoredLang());
  readonly theme = signal<UiTheme>(resolveStoredTheme());

  readonly canDecreaseScale = signal(this.fontScale() > UI_FONT_SCALE_MIN + 0.0001);
  readonly canIncreaseScale = signal(this.fontScale() < UI_FONT_SCALE_MAX - 0.0001);

  constructor() {
    this.applyLang(this.lang());
    this.applyTheme(this.theme());
    this.applyFontScale(this.fontScale());
  }

  /** Bascule light/dark (persisté et appliqué). */
  toggleTheme(): void {
    this.setTheme(this.theme() === 'dark' ? 'light' : 'dark');
  }

  setTheme(theme: UiTheme): void {
    if (theme === 'light' || theme === 'dark') {
      this.theme.set(theme);
      writeStorage(STORAGE_KEYS.theme, theme);
      this.applyTheme(theme);
    }
  }

  /** Réduit l'échelle de police d'un cran (borné 0.9 à 1.4). */
  decreaseFontScale(): void {
    this.setFontScale(this.fontScale() - UI_FONT_SCALE_STEP);
  }

  /** Augmente l'échelle de police d'un cran (borné 0.9 à 1.4). */
  increaseFontScale(): void {
    this.setFontScale(this.fontScale() + UI_FONT_SCALE_STEP);
  }

  setFontScale(scale: number): void {
    const next = clampFontScale(scale);
    this.fontScale.set(next);
    this.canDecreaseScale.set(next > UI_FONT_SCALE_MIN + 0.0001);
    this.canIncreaseScale.set(next < UI_FONT_SCALE_MAX - 0.0001);
    writeStorage(STORAGE_KEYS.fontScale, String(next));
    this.applyFontScale(next);
  }

  /** Enregistre la langue choisie (persistée et appliquée sur `<html>`). */
  setLang(lang: UiLang): void {
    if ((UI_LANGS as readonly string[]).includes(lang)) {
      this.lang.set(lang);
      writeStorage(STORAGE_KEYS.lang, lang);
      this.applyLang(lang);
    }
  }

  /** Applique `lang` et `dir`/`rtl` sur `document.documentElement`. */
  private applyLang(lang: UiLang): void {
    const root = document.documentElement;
    root.setAttribute('lang', lang);
    root.setAttribute('dir', lang === 'ar' ? 'rtl' : 'ltr');
  }

  private applyTheme(theme: UiTheme): void {
    document.documentElement.setAttribute('data-theme', theme);
  }

  private applyFontScale(scale: number): void {
    document.documentElement.style.setProperty('--ui-scale', String(scale));
  }
}
