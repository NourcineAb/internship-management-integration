import {
  Component,
  computed,
  inject,
  signal,
  effect,
} from '@angular/core';
import { Title } from '@angular/platform-browser';
import { toSignal } from '@angular/core/rxjs-interop';
import {
  NavigationEnd,
  Router,
  RouterLink,
  RouterOutlet,
} from '@angular/router';
import { filter, map } from 'rxjs';
import { AuthService } from '../../core/auth/auth.service';
import { ToastService } from '../../core/services/toast.service';
import {
  UI_FONT_SCALE_DEFAULT,
  UI_LANGS,
  UiLang,
  UiPrefs,
} from '../../core/ui/ui-prefs';
import { I18nService } from '../../core/i18n/i18n.service';
import { routeTitleKey } from '../../core/i18n/route-titles';
import { Icon, type IconName } from '../../shared/components/icon/icon';
import { GlobalSearchApi } from '../../core/services/global-search-api.service';
import { normalizeApiError } from '../../shared/models/api-error';
import { debounceTime, distinctUntilChanged, Subject } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { initials } from '../../shared/models/labels';
import { ssrUrl } from '../../core/config/public-urls';
import type { Role } from '../../shared/models/api.models';
import type { GlobalSearchResponse } from '../../core/services/global-search-api.service';

interface NavItem {
  label: string;
  path: string;
  icon: IconName;
  /** Élément affiché mais inactif (aucune route ; « bientôt disponible »). */
  disabled?: boolean;
}

// NAV items par rôle (les libellés seront traduits via i18n)
const NAV_ITEMS: Record<Role, readonly NavItem[]> = {
  PEDAGOGICAL_ADMIN: [],
  SUPERVISOR_TEACHER: [
    { label: '/teacher', path: '/teacher', icon: 'dashboard' },
    { label: '/teacher/students', path: '/teacher/students', icon: 'users' },
    { label: '/teacher/internships', path: '/teacher/internships', icon: 'work' },
  ],
  STUDENT: [
    { label: '/student', path: '/student', icon: 'dashboard' },
    { label: '/student/internships', path: '/student/internships', icon: 'work' },
    { label: '/student/internships/new', path: '/student/internships/new', icon: 'plus' },
  ],
  INDUSTRIAL_SUPERVISOR: [],
};

@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, Icon],
  template: `
    <a class="skip-link" href="#main-content">{{ i18n.msgs().auth?.skipLink ?? 'Aller au contenu' }}</a>

    <div class="shell">
      @if (sidebarOpen()) {
        <div class="shell__backdrop" (click)="closeSidebar()" aria-hidden="true"></div>
      }

      <aside class="sidebar" [class.sidebar--open]="sidebarOpen()">
        <a class="sidebar__brand" routerLink="/">
          <span class="brand-mark">IM</span>
          <span class="brand-name"><strong>Internship</strong><span>Management</span></span>
        </a>

        <nav class="nav" [attr.aria-label]="i18n.msgs().nav.navAriaLabel">
          <span class="nav__section">{{ roleLabel() }}</span>
          @for (item of navItems(); track item.path) {
            @if (item.disabled) {
              <span
                class="nav-link nav-link--disabled"
                title="{{ i18n.msgs().nav.disabled }}"
                aria-disabled="true"
              >
                <app-icon [name]="item.icon" />
                <span>{{ i18n.msgs().nav.items[item.label] }}</span>
              </span>
            } @else {
              <a
                class="nav-link"
                [class.nav-link--active]="activePath() === item.path"
                [routerLink]="item.path"
                (click)="closeSidebar()"
              >
                <app-icon [name]="item.icon" />
                <span>{{ i18n.msgs().nav.items[item.label] }}</span>
              </a>
            }
          }
        </nav>

        <div class="sidebar__foot">
          <div class="user-card">
            <span class="user-card__avatar">{{ userInitials() }}</span>
            <span class="user-card__body">
              <span class="user-card__name">{{ user()?.firstName }} {{ user()?.lastName }}</span>
              <span class="user-card__email">{{ user()?.email }}</span>
              <span class="user-card__chip">{{ roleLabel() }}</span>
            </span>
            <button
              class="icon-btn"
              type="button"
              (click)="logout()"
              title="{{ i18n.msgs().toast.logout }}"
              aria-label="{{ i18n.msgs().toast.logout }}"
            >
              <app-icon name="logout" />
            </button>
          </div>
        </div>
      </aside>

      <div class="main">
        <header class="topbar">
          <div class="topbar__left">
            <button
              class="icon-btn menu-btn"
              type="button"
              (click)="toggleSidebar()"
              [attr.aria-expanded]="sidebarOpen()"
              aria-label="{{ i18n.msgs().auth?.sidebarToggle ?? 'Menu' }}"
              title="{{ i18n.msgs().auth?.sidebarToggle ?? 'Menu' }}"
            >
              <app-icon name="menu" />
            </button>
            <span class="topbar__title">{{ pageTitle() }}</span>
            <form
              class="topbar__search"
              role="search"
              (submit)="$event.preventDefault(); triggerSearch()"
            >
              <app-icon name="search" [size]="16" />
              <input
                type="search"
                name="q"
                [value]="searchQuery()"
                (input)="onSearchInput($event)"
                placeholder="{{ i18n.msgs().topbar.searchPlaceholder }}"
                aria-label="{{ i18n.msgs().topbar.searchAriaLabel }}"
              />
              @if (searchOpen()) {
                <div class="topbar__search-results">
                  @if (searchLoading()) {
                    <div class="topbar__search-empty">…</div>
                  } @else if (searchResults(); as r) {
                    @if (r.internships.length === 0 && r.students.length === 0 && r.companies.length === 0) {
                      <div class="topbar__search-empty">{{ i18n.msgs().topbar.searchNoResults }}</div>
                    } @else {
                      @if (r.internships.length > 0) {
                        <div class="topbar__search-group">
                          <span class="topbar__search-group-label">{{ i18n.msgs().topbar.searchGroupInternships }}</span>
                          @for (h of r.internships; track h.id) {
                            <button type="button" class="topbar__search-hit" (click)="openInternship(h.id)">
                              {{ h.title }}
                              @if (h.studentName) {
                                <span class="topbar__search-hit-sub">— {{ h.studentName }}</span>
                              }
                            </button>
                          }
                        </div>
                      }
                      @if (r.students.length > 0) {
                        <div class="topbar__search-group">
                          <span class="topbar__search-group-label">{{ i18n.msgs().topbar.searchGroupStudents }}</span>
                          @for (h of r.students; track h.id) {
                            <button type="button" class="topbar__search-hit" (click)="openStudent(h.id)">
                              {{ h.firstName }} {{ h.lastName }}
                              @if (h.studentNumber) {
                                <span class="topbar__search-hit-sub">{{ h.studentNumber }}</span>
                              }
                            </button>
                          }
                        </div>
                      }
                      @if (r.companies.length > 0) {
                        <div class="topbar__search-group">
                          <span class="topbar__search-group-label">{{ i18n.msgs().topbar.searchGroupCompanies }}</span>
                          @for (h of r.companies; track h.id) {
                            <button type="button" class="topbar__search-hit" (click)="openCompany(h.id)">
                              {{ h.name }}
                              @if (h.city) {
                                <span class="topbar__search-hit-sub">{{ h.city }}</span>
                              }
                            </button>
                          }
                        </div>
                      }
                    }
                  }
                </div>
              }
            </form>
          </div>
          <div class="topbar__right">
            @if (mustChangePassword()) {
              <span class="role-chip role-chip--warning">{{ i18n.msgs().auth?.passwordToChange }}</span>
            }
            <div class="topbar__tools">
              <div class="font-scale" role="group" aria-label="{{ i18n.msgs().topbar.fontScaleGroup }}">
                <button
                  class="tool-btn"
                  type="button"
                  (click)="ui.decreaseFontScale()"
                  [disabled]="!ui.canDecreaseScale()"
                  [title]="i18n.msgs().topbar.fontScaleDecrease"
                  [attr.aria-label]="i18n.msgs().topbar.fontScaleDecrease"
                >
                  A−
                </button>
                <button
                  class="tool-btn"
                  type="button"
                  (click)="ui.setFontScale(defaultFontScale)"
                  [title]="i18n.msgs().topbar.fontScaleReset"
                  [attr.aria-label]="i18n.msgs().topbar.fontScaleReset"
                >
                  A
                </button>
                <button
                  class="tool-btn"
                  type="button"
                  (click)="ui.increaseFontScale()"
                  [disabled]="!ui.canIncreaseScale()"
                  [title]="i18n.msgs().topbar.fontScaleIncrease"
                  [attr.aria-label]="i18n.msgs().topbar.fontScaleIncrease"
                >
                  A+
                </button>
              </div>
              <label class="lang-select">
                <span class="visually-hidden">{{ i18n.msgs().topbar.languageLabel }}</span>
                <app-icon name="globe" [size]="14" />
                <select
                  [value]="ui.lang()"
                  (change)="onLangChange($event)"
                  [attr.aria-label]="i18n.msgs().topbar.languageLabel"
                >
                  @for (code of langs; track code) {
                    <option [value]="code">{{ langNames[code] }}</option>
                  }
                </select>
              </label>
              <button
                class="icon-btn tool-btn tool-btn--icon"
                type="button"
                (click)="toggleTheme()"
                [title]="ui.theme() === 'dark' ? i18n.msgs().topbar.themeLight : i18n.msgs().topbar.themeDark"
                [attr.aria-label]="ui.theme() === 'dark' ? i18n.msgs().topbar.themeLight : i18n.msgs().topbar.themeDark"
              >
                <app-icon [name]="ui.theme() === 'dark' ? 'sun' : 'moon'" />
              </button>
            </div>
            <span class="topbar__date" [title]="i18n.msgs().topbar.dateTitle">{{ todayLabel() }}</span>
            <div class="topbar__user">
              <span class="topbar__avatar">{{ userInitials() }}</span>
              <span class="topbar__identity">
                <strong>{{ user()?.firstName }} {{ user()?.lastName }}</strong>
                <small>{{ roleLabel() }}</small>
              </span>
            </div>
          </div>
        </header>

        <main class="content" id="main-content" tabindex="-1">
          <router-outlet />
        </main>
      </div>
    </div>
  `,
})
export class Shell {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly title = inject(Title);
  private readonly toast = inject(ToastService);
  private readonly searchApi = inject(GlobalSearchApi);
  private readonly i18n = inject(I18nService);

  protected readonly ui = inject(UiPrefs);
  protected readonly langs = UI_LANGS;
  protected readonly langNames: Record<UiLang, string> = {
    fr: 'Français',
    en: 'English',
    ar: 'العربية',
  };
  protected readonly defaultFontScale = UI_FONT_SCALE_DEFAULT;
  protected readonly user = this.auth.user;
  protected readonly mustChangePassword = this.auth.mustChangePassword;
  protected readonly sidebarOpen = signal(false);

  // Global search (topbar).
  protected readonly searchQuery = signal('');
  protected readonly searchResults = signal<GlobalSearchResponse | null>(null);
  protected readonly searchLoading = signal(false);
  protected readonly searchOpen = signal(false);
  private readonly searchTrigger = new Subject<string>();

  protected readonly roleLabel = computed(() => {
    const role = this.user()?.role;
    return role ? this.i18n.labels().role[role] : '';
  });

  protected readonly userInitials = computed(() =>
    initials(this.user()?.firstName ?? null, this.user()?.lastName ?? null),
  );

  protected readonly navItems = computed(() => {
    const role = this.user()?.role;
    return role ? NAV_ITEMS[role] : [];
  });

  private readonly currentUrl = toSignal(
    this.router.events.pipe(
      filter((event): event is NavigationEnd => event instanceof NavigationEnd),
      map((event) => event.urlAfterRedirects),
    ),
    { initialValue: this.router.url },
  );

  constructor() {
    // Re-apply the localized document title when the user changes language.
    effect(() => {
      const key = routeTitleKey(this.currentUrl());
      if (!key) return;
      const localized = this.i18n.msgs().routes[key];
      if (localized) this.title.setTitle(localized);
    });

    // Debounce keystrokes, then fetch role-scoped results.
    this.searchTrigger
      .pipe(debounceTime(250), distinctUntilChanged(), takeUntilDestroyed())
      .subscribe((q: string) => {
        if (q.trim().length < 2) {
          this.searchOpen.set(false);
          this.searchResults.set(null);
          return;
        }
        this.searchLoading.set(true);
        this.searchOpen.set(true);
        this.searchApi.search(q).subscribe({
          next: (r) => {
            this.searchResults.set(r);
            this.searchLoading.set(false);
          },
          error: () => {
            this.searchLoading.set(false);
            this.searchOpen.set(false);
          },
        });
      });
  }

  protected readonly activePath = computed(() => {
    const url = this.currentUrl().split('?')[0] ?? '';
    return (
      this.navItems()
        .filter((item) => !item.disabled)
        .map((item) => item.path)
        .filter((path) => url === path || url.startsWith(`${path}/`))
        .sort((a, b) => b.length - a.length)[0] ?? ''
    );
  });

  protected readonly pageTitle = computed(() => {
    const item = this.navItems().find((item) => item.path === this.activePath());
    return item ? this.i18n.msgs().nav.items[item.label] : this.i18n.msgs().nav.space;
  });

  protected toggleSidebar(): void {
    this.sidebarOpen.update((open) => !open);
  }

  protected closeSidebar(): void {
    this.sidebarOpen.set(false);
  }

  protected toggleTheme(): void {
    this.ui.toggleTheme();
  }

  protected onLangChange(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;
    if (UI_LANGS.includes(value as UiLang)) {
      this.i18n.setLang(value as UiLang);
    }
  }

  protected async logout(): Promise<void> {
    try {
      await this.auth.logout();
      this.toast.info(this.i18n.msgs().toast.logout);
      await this.router.navigateByUrl('/login');
    } catch (error) {
      this.toast.error(normalizeApiError(error).message);
    }
  }

  protected onSearchInput(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.searchQuery.set(value);
    this.searchTrigger.next(value);
  }

  protected triggerSearch(): void {
    const q = this.searchQuery().trim();
    if (q.length < 2) return;
    this.searchTrigger.next(q);
  }

  protected openInternship(id: number): void {
    this.searchOpen.set(false);
    const role = this.user()?.role;
    if (role === 'PEDAGOGICAL_ADMIN') {
      window.location.assign(ssrUrl(`/app/admin/internships/${id}`));
      return;
    }
    const base = role === 'SUPERVISOR_TEACHER' ? '/teacher' : '/student';
    void this.router.navigateByUrl(`${base}/internships/${id}`);
  }

  protected openStudent(id: number): void {
    this.searchOpen.set(false);
    const role = this.user()?.role;
    if (role === 'SUPERVISOR_TEACHER') {
      void this.router.navigateByUrl('/teacher/students');
      return;
    }
    if (role === 'PEDAGOGICAL_ADMIN') {
      window.location.assign(ssrUrl('/app/admin/students'));
      return;
    }
  }

  protected openCompany(id: number): void {
    this.searchOpen.set(false);
    const role = this.user()?.role;
    if (role === 'PEDAGOGICAL_ADMIN') {
      window.location.assign(ssrUrl('/app/admin/companies'));
      return;
    }
  }

  /** « Jeudi, 17 déc. 2026 » — calculé selon la langue active via I18nService. */
  protected readonly todayLabel = computed(() => {
    const now = new Date();
    const locale = this.i18n.activeLocale;
    // Formatte "Thursday, December 17, 2026" / "Jeudi, 17 dÃ©c. 2026" / "Ø§Ù„Ø®Ù…ÙŠØ³ØŒ Ù¡Ù§ Ø¯ÙŠØ³Ù…Ø¨Ø± Ù¢Ù Ù¢Ù¦"
    return new Intl.DateTimeFormat(locale, {
      weekday: 'long',
      day: 'numeric',
      month: 'short',
      year: 'numeric',
    }).format(now);
  });
}
