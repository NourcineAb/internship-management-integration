/**
 * Langues d'interface supportées. `ar` est la troisième langue (RTL).
 * Le tableau est la source unique pour la liste des options du sélecteur.
 */
export const UI_LANGS = ['fr', 'en', 'ar'] as const;
export type UiLang = (typeof UI_LANGS)[number];
export const UI_DEFAULT_LANG: UiLang = 'fr';