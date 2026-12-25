import { TestBed } from '@angular/core/testing';
import { I18nService } from './i18n.service';
import { MSGS } from './messages';
import { UiPrefs } from '../ui/ui-prefs';
import { LABELS } from '../../shared/models/labels';

function strings(value: unknown): string[] {
  if (typeof value === 'string') return [value];
  if (Array.isArray(value)) return value.flatMap(strings);
  if (value && typeof value === 'object') return Object.values(value).flatMap(strings);
  return [];
}

describe('Arabic localization', () => {
  beforeEach(() => {
    localStorage.clear();
    localStorage.setItem('im.ui.theme', 'light');
    TestBed.configureTestingModule({ providers: [UiPrefs, I18nService] });
  });

  it('persists the selected locale and applies Arabic document direction', () => {
    const prefs = TestBed.inject(UiPrefs);
    prefs.setLang('ar');

    expect(localStorage.getItem('im.ui.lang')).toBe('ar');
    expect(document.documentElement.getAttribute('lang')).toBe('ar');
    expect(document.documentElement.getAttribute('dir')).toBe('rtl');

    TestBed.resetTestingModule();
    TestBed.configureTestingModule({ providers: [UiPrefs, I18nService] });
    const restored = TestBed.inject(UiPrefs);
    expect(restored.lang()).toBe('ar');
    expect(document.documentElement.getAttribute('dir')).toBe('rtl');
  });

  it('uses Arabic messages across the main CSR page catalogs and shared labels', () => {
    const i18n = TestBed.inject(I18nService);
    i18n.setLang('ar');

    expect(i18n.msgs().page.adminDashboard.title).toContain('لوحة التحكم');
    expect(i18n.msgs().page.teacherDashboard.title).toContain('لوحة التحكم');
    expect(i18n.msgs().page.studentDashboard.title).toContain('لوحة التحكم');
    expect(i18n.msgs().page.adminAssignments.title).toContain('التكليفات');
    expect(i18n.msgs().page.adminInternshipList.title).toContain('تدريبات');
    expect(i18n.msgs().nav.navAriaLabel).toContain('التنقل');
    expect(i18n.labels().role.PEDAGOGICAL_ADMIN).toContain('المدير');

    const arabicMessages = strings(MSGS.ar);
    expect(arabicMessages.length).toBeGreaterThan(600);
    for (const message of arabicMessages) {
      expect(message).not.toMatch(/#\{|\?\?[^?]+\?\?/);
      expect(message).toMatch(/[\u0600-\u06ff]|^[*•]+$/u);
    }

    for (const label of strings(LABELS.ar)) {
      expect(label).toMatch(/[\u0600-\u06ff]|^(PFA|PFE)$/u);
    }
  });

  it('keeps French and English message catalogs available after locale switches', () => {
    const i18n = TestBed.inject(I18nService);

    i18n.setLang('fr');
    expect(i18n.msgs().page.adminDashboard.title).toBe('Tableau de bord · Administration');
    expect(document.documentElement.getAttribute('dir')).toBe('ltr');

    i18n.setLang('en');
    expect(i18n.msgs().page.adminDashboard.title).toBe('Dashboard · Administration');
    expect(document.documentElement.getAttribute('lang')).toBe('en');
    expect(document.documentElement.getAttribute('dir')).toBe('ltr');
  });
});



