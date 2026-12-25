# Internship Management — Project Overview

## 1. Purpose

This application manages internship supervision from student and teacher accounts through administrative workflows. It combines two browser interfaces over one Spring Boot backend:

- **SSR (server-side rendering):** Spring MVC controllers prepare page models and Thymeleaf renders complete HTML responses on the server.
- **CSR (client-side rendering):** Angular renders a single-page application in the browser. It requests data and performs actions through the backend REST API.

SSR and CSR are two presentation clients for the same domain services and PostgreSQL data. They share authentication, role permissions, business rules, and API infrastructure where applicable. The CSR is served below `/csr/`, keeping its routes separate from the SSR routes.

## 2. Runtime layout

```text
Browser
  ├── SSR pages ── HTTP ──> Spring Boot :8080
  │                           ├── Thymeleaf templates
  │                           ├── MVC web controllers
  │                           ├── application services / repositories
  │                           └── PostgreSQL internship_db
  │
  └── CSR app ── HTTP ──> Nginx :8081
                           ├── Angular static bundle under /csr/
                           ├── SSR/API proxy ──> Spring Boot :8080
                           └── same PostgreSQL database
```

The single `compose.yaml` runs the database, backend and frontend services. The database container uses the named `postgres_data` volume. The backend sets Hibernate to `validate`, so it checks mappings against the existing schema without applying DDL. Flyway baselines the existing schema.

When CSR and SSR run on different origins or ports, set `APP_PUBLIC_CSR_BASE_URL` on the backend (default in Compose: `http://localhost:8081/csr`). To point CSR links to a separate SSR origin, set `ssrBaseUrl` in `frontend/public/runtime-config.js`. The Angular dev proxy already forwards `/api`, `/login`, `/logout` and `/app` to port 8080.

## 3. SSR approach

### Request and rendering flow

1. A browser requests an SSR route such as `/app/admin` or `/app/teacher/students`.
2. Spring Security authenticates the session and enforces the role and route policy.
3. A controller in `controller/web` loads view data through the domain services and repositories.
4. Thymeleaf renders a page template inside the shared layout and fragments.
5. The browser receives HTML that already contains the page content and localized labels.

The SSR controllers are separate from REST controllers so page-specific view models and navigation concerns remain distinct from JSON API contracts. The SSR templates share `layout/base.html` and fragments for navigation, header, icons, fields, dialogs, alerts, and empty states.

### SSR structure

- `controller/web`: authentication, Admin, Teacher, and Student page routes.
- `templates/layout` and `templates/fragments`: common page chrome and reusable UI pieces.
- `templates/admin`, `templates/teacher`, `templates/student`, `templates/auth`, and `templates/account`: role and account pages.
- `static/css`: shared design tokens, base styling, components, and page layout.
- `static/js/app.js`: progressive interaction for the SSR pages, including shared UI behaviors.

## 4. CSR approach

### Request and rendering flow

1. Nginx serves the Angular entry point at `/csr/`.
2. Angular Router checks authentication and role guards before loading a feature component.
3. Feature components use typed API services under `core/services` to request JSON from `/api/...`.
4. The Nginx `/api/` location forwards requests to the same Spring Boot backend used by SSR.
5. Angular renders page state, forms, loading/errors, toast messages, and empty states in the browser.

The route configuration uses lazy-loaded feature components and role guards. API services are grouped by domain area, while shared authentication, CSRF handling, credentials, and error mapping live under `core`.

### CSR structure

- `app.routes.ts`: route tree, role guards, lazy component loading, and localized route titles.
- `layouts/shell`: authenticated navigation, top bar, language, theme, and font controls.
- `features/admin`, `features/teacher`, `features/student`, and `features/auth`: page components by role and workflow.
- `core/services`: API clients for Admin, Teacher, companies, internships, meetings, observations, progress, and specialties.
- `core/auth`, `core/guards`, and `core/interceptors`: session state, route protection, CSRF, and credentials.
- `shared/components` and `shared/models`: reusable UI, domain labels, API types, and error handling.

## 5. Shared backend and domain boundaries

The backend is the authoritative implementation of business rules. REST controllers expose JSON operations; web controllers prepare SSR views. Both use the same services and repositories rather than maintaining separate business logic for each interface.

The main domain areas represented in the source are:

- User accounts and roles: pedagogical Admin, supervising Teacher, Student, and industrial supervisor.
- Internship records, companies, supervision assignments, and specialties.
- Progress submissions, deliverables, validation decisions, observations, and follow-up meetings.
- Authentication, password changes, CSRF protection, authorization, and API error responses.

Access decisions and workflow validation are handled by security policies, validators, and services. The browser clients are not intended to replace those checks.

## 6. Localization and RTL

### SSR

Thymeleaf message bundles live in `src/main/resources/properties/messages_fr.properties`, `messages_en.properties`, and `messages_ar.properties`. The locale resolver supports locale selection and persistence. The shared document layout emits the active `lang` and text direction; Arabic uses `dir="rtl"`. SSR styles use logical CSS properties and RTL-specific rules where needed.

### CSR

The Angular message catalog lives in `frontend/src/app/core/i18n/messages.ts`; domain labels are in `shared/models/labels.ts`. `UiPrefs` persists the selected locale in browser storage and applies `lang` and `dir` to the document root. Arabic selects RTL. Route titles and API error messages use the active locale.

The two clients have separate translation catalogs and locale persistence mechanisms. A translation added to one client does not automatically appear in the other, so both need localization checks.

## 7. Security and data configuration

- Spring Security protects page and API routes, using role-based access and session authentication.
- CSR requests use the backend’s CSRF flow and credential handling.
- Runtime database coordinates are supplied through the application Compose configuration.
- `src/test/resources/application-test.properties` describes a separate test profile. It is not the runtime database configuration.
- The project-level database Compose service declares `internship_db`, maps host port `5433` to PostgreSQL container port `5432`, and uses named volume `postgres_data`.

## 8. Project tree

The tree below focuses on the maintained source, configuration, and documentation areas. Generated output such as `target/`, `frontend/dist/`, `.angular/`, and `node_modules/` is omitted.

```text
internship-management/
├── .mvn/
│   └── wrapper/
├── docs/
│   ├── database/
│   │   ├── migration.sql
│   │   └── migration_plan.md
│   └── PROJECT_OVERVIEW_SSR_CSR.md
├── frontend/
│   ├── public/
│   ├── scripts/
│   ├── src/
│   │   ├── app/
│   │   │   ├── core/
│   │   │   │   ├── auth/
│   │   │   │   ├── guards/
│   │   │   │   ├── i18n/
│   │   │   │   ├── interceptors/
│   │   │   │   ├── services/
│   │   │   │   └── ui/
│   │   │   ├── features/
│   │   │   │   ├── admin/
│   │   │   │   │   ├── assignments/
│   │   │   │   │   ├── companies/
│   │   │   │   │   ├── dashboard/
│   │   │   │   │   ├── internships/
│   │   │   │   │   ├── specialties/
│   │   │   │   │   ├── students/
│   │   │   │   │   └── teachers/
│   │   │   │   ├── auth/
│   │   │   │   ├── student/
│   │   │   │   └── teacher/
│   │   │   ├── layouts/shell/
│   │   │   ├── shared/
│   │   │   │   ├── components/
│   │   │   │   └── models/
│   │   │   ├── app.config.ts
│   │   │   └── app.routes.ts
│   │   ├── index.html
│   │   ├── main.ts
│   │   └── styles.css
│   ├── angular.json
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── package.json
│   └── tsconfig*.json
├── src/
│   ├── main/
│   │   ├── java/com/iit/internship/
│   │   │   ├── advice/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   │   ├── web/
│   │   │   │   │   └── support/
│   │   │   │   └── REST controllers by domain
│   │   │   ├── dto/request/
│   │   │   ├── dto/response/
│   │   │   ├── entity/
│   │   │   ├── exception/
│   │   │   ├── mapper/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   ├── service/
│   │   │   └── validator/
│   │   └── resources/
│   │       ├── properties/messages_{fr,en,ar}.properties
│   │       ├── static/
│   │       │   ├── css/
│   │       │   ├── img/
│   │       │   └── js/
│   │       ├── templates/
│   │       │   ├── account/
│   │       │   ├── admin/
│   │       │   ├── auth/
│   │       │   ├── error/
│   │       │   ├── fragments/
│   │       │   ├── layout/
│   │       │   ├── student/
│   │       │   └── teacher/
│   │       └── application.properties
│   └── test/
│       ├── java/com/iit/internship/
│       │   ├── config/
│       │   ├── http/
│       │   ├── persistence/
│       │   ├── unit/
│       │   └── web/ssr/
│       └── resources/application-test.properties
├── compose.apps.yaml
├── compose.yaml
├── Dockerfile
├── HELP.md
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## 9. Important entry points

| Purpose | Location |
| --- | --- |
| Spring Boot application | `src/main/java/com/iit/internship/InternshipManagementApplication.java` |
| SSR page controllers | `src/main/java/com/iit/internship/controller/web/` |
| REST controllers | `src/main/java/com/iit/internship/controller/` |
| Business services | `src/main/java/com/iit/internship/service/` |
| SSR shared layout | `src/main/resources/templates/layout/base.html` |
| SSR message bundles | `src/main/resources/properties/messages_*.properties` |
| CSR routes | `frontend/src/app/app.routes.ts` |
| CSR locale preferences | `frontend/src/app/core/ui/ui-prefs.ts` |
| CSR message catalog | `frontend/src/app/core/i18n/messages.ts` |
| CSR Nginx routing | `frontend/nginx.conf` |
| Runtime database service | `compose.yaml` |
| Runtime backend/frontend | `compose.apps.yaml` |

## 10. Local entry URLs

- SSR login: `http://localhost:8080/login`
- SSR Admin area: `http://localhost:8080/app/admin`
- SSR Teacher area: `http://localhost:8080/app/teacher`
- SSR Student area: `http://localhost:8080/app/student`
- CSR application: `http://localhost:8081/csr/`
- CSR API calls are proxied by Nginx from `/api/` to the Spring Boot backend.

Protected SSR routes require an account with the corresponding role. CSR localization is selected from its in-app language control and persisted by the browser client.

## 11. User roles and capabilities

The persisted `Role` enum is the authorization vocabulary. Routes and services must enforce access on the server; hiding a link in either browser client is not an authorization boundary.

| Role | Main responsibilities represented in the application |
| --- | --- |
| `PEDAGOGICAL_ADMIN` | Manage student and teacher accounts, companies, specialties and teacher-to-student supervision assignments; view internship records and statistics. |
| `SUPERVISOR_TEACHER` | View assigned students and their internships; review progress submissions; schedule and manage follow-up meetings; add observations/recommendations. |
| `STUDENT` | Manage their internship declaration, submit progress and deliverables, view progress decisions and teacher observations. |
| `INDUSTRIAL_SUPERVISOR` | Role and domain support exist in the backend; its navigation is empty in the current Angular shell. Industrial observations/progress support is represented by REST controllers. Do not infer a complete browser workflow from the role alone. |

The required supervision relationship in the main Admin workflow is `SupervisionAssignment` (teacher ↔ student, with academic year). `StudentSpecialtyAssignment` is a separate domain concept and is not the Admin supervision workflow.

## 12. Browser routes and page inventory

### SSR routes

The page controllers are `AuthWebController`, `AdminWebController`, `TeacherWebController`, and `StudentWebController` under `controller/web`.

| Area | Page routes |
| --- | --- |
| Public/account | `/`, `/app`, `/login`, `/app/account/password`, `/app/account/unavailable`, `/app/supervisor` |
| Admin | `/app/admin`; `/students`, `/teachers`, `/companies` (each list, create and edit); `/students/password-reset`, `/students/{id}/reset-password`, `/account-created`; `/internships`, `/internships/{id}`; `/assignments`; `/specialties` and specialty request routes where exposed by the controller. |
| Teacher | `/app/teacher`, `/students`, `/internships/{id}`; meeting create/edit/cancel routes; progress validate/reject; internship observations. |
| Student | `/app/student`, `/progress`, `/progress/new`, `/progress` (POST), `/observations`. |
| Errors | `/error`, `/error/403`, `/error/404`, `/error/500` templates and shared error rendering. |

SSR forms submit to MVC endpoints and use the session, CSRF token, flash attributes and server-side validation. The route definitions in the controllers are authoritative if this summary and code diverge.

### CSR routes

`frontend/src/app/app.routes.ts` defines lazy-loaded Angular routes under the shell. Guest routes are login, change-password and forbidden. Protected role sections are `/admin/**`, `/teacher/**` and `/student/**`. The root route redirects based on the authenticated role. Route guards cover authentication, forced password change and role checks. Admin pages include dashboard, students, teachers, companies, specialties, supervision assignments, internship list/detail and create/edit forms. Teacher pages include dashboard, students, internship list/detail. Student pages include dashboard, internship list/detail/create/edit. Route titles are localized separately from sidebar labels.

The CSR base URL is `/csr/`; Nginx falls back to the Angular entry document inside that prefix. Unknown non-CSR, non-API paths return 404 from Nginx.

## 13. REST API inventory

All API controllers are under `/api`. Exact request/response DTOs are in `dto/request` and `dto/response`; the list below is a functional index, not a replacement for controller annotations.

| Controller/base path | Operations |
| --- | --- |
| `AuthController` — `/api/auth` | Current user (`GET /me`), CSRF token (`GET /csrf`), login, logout and password change. Authentication uses the Spring session. |
| `AdminController` — `/api/admin` | Student and teacher list/read/create/update; student password reset; supervision assignment list/read/create; internship statistics. |
| `AdminSpecialtyController` — `/api/admin/specialties` | Admin specialty list/read/create/update. |
| `CompanyController` — `/api/companies` | List/read/create/update companies. |
| `TeacherController` — `/api/teacher` | Teacher’s assigned student list. |
| `InternshipController` — `/api/internships` | Internship create/list/read/update; submit, reject, validate, start, complete and cancel transitions; status history. |
| `InternshipMeetingController` — `/api/internships/{internshipId}/meetings` | List and create meetings for an internship. |
| `MeetingController` — `/api/meetings` | Read/update/cancel a meeting. |
| `ProgressManagementController` — `/api` | Create/list/latest/read progress submissions; validate or reject a submission. |
| `SupervisorObservationController` — `/api/internships/{internshipId}/supervisor-observations` | Read/create supervisor observations. |
| `IndustrialObservationController` — `/api/internships/{internshipId}/industrial-observations` | Read/create industrial observations. |
| `SpecialtyController` — `/api/specialties` | Read specialty catalog. |

`GlobalExceptionHandler` formats REST errors. `ApiErrorResponse` is the common error payload, including validation field errors where available. CSR `normalizeApiError` maps transport and status errors to localized user messages, while preserving server field errors.

## 14. Domain model and persistence

Spring Data JPA repositories are the persistence boundary. The principal entity groups are:

- **Identity:** `User`, `Student`, `Teacher`, `IndustrialSupervisor`, `Role`, `AcademicTitle`, and address/contact value objects.
- **Organizations:** `Company` and its contact/address details.
- **Internship:** `Internship`, `InternshipType`, `InternshipLocation`, `InternshipStatus`, `InternshipStatusHistory`, `InternshipStatusChangeType`.
- **Supervision and specialties:** `SupervisionAssignment`, `Specialty`, `StudentSpecialtyAssignment`, and specialty change request/status entities.
- **Progress:** `ProgressSubmission`, `ProgressStage`, `ProgressStatus`, `Deliverable`, `DeliverableType`.
- **Follow-up:** `Meeting`, `MeetingMode`, `MeetingStatus`, and `Observation`/`ObservationType`.

Repositories exist for users, students, teachers, industrial supervisors, companies, internships, status history, supervision assignments, specialties, progress submissions, deliverables, meetings and observations. DTOs isolate HTTP payloads from entities; mappers convert entities to response DTOs. Validators and access policies enforce internship/progress permissions and state-transition rules.

The database is PostgreSQL. `compose.yaml` declares the project database container, database name `internship_db`, host mapping `5433:5432`, and named volume `postgres_data` (Compose-qualified in Docker as `internship-management_postgres_data`). The runtime backend Compose environment points to the Compose hostname `postgres:5432/internship_db`; `SPRING_JPA_HIBERNATE_DDL_AUTO=validate` validates mappings without applying DDL. The standalone `application.properties` instead points to `localhost:5433/internship_db` and has `ddl-auto=update`; running the app outside Compose with that file can alter schema. Treat it accordingly.

`docs/database/migration.sql` and `migration_plan.md` are documentation/artifacts, not proof that a migration runner is configured. No Flyway or Liquibase dependency/configuration was found. The test profile sets `ddl-auto=none` and points to `localhost:5433/internship_test`; it is intended to isolate tests and is not the runtime database. The integration-test bases assert the expected database and reject `internship_db`.

## 15. Main business workflows

1. **Account access:** form login establishes a session. The role-based success handler routes users to their space. Accounts marked for a temporary password must change it before protected workflows.
2. **Admin supervision:** an Admin creates or updates Student/Teacher accounts, then creates a `SupervisionAssignment` for a student, teacher and academic year. This drives teacher student lists and access to supervised internship data.
3. **Internship lifecycle:** students create/update declarations; permitted actors submit/review them; transitions include reject, validate, start, complete and cancel. `InternshipRuleValidator` and access policies guard the lifecycle; history is exposed separately.
4. **Progress review:** a Student submits a stage and optional deliverables. A Teacher with access reviews and validates or rejects it with a reason/comment. `ProgressRuleValidator` enforces stage, attempt and percentage rules.
5. **Follow-up:** a Teacher schedules, edits or cancels meetings and records observations/recommendations. Students can read their allowed follow-up information.
6. **Organization setup:** Admin-managed companies and specialties are used by internship records and forms. Specialty catalog support is present, but does not replace teacher-to-student supervision assignment.

The service layer is the shared business-rule boundary for MVC and REST operations. Controllers should orchestrate requests and view/API models rather than reimplement domain rules.

## 16. Authentication, authorization and request protections

- Spring Security config is in `SecurityConfig`; `WebRoutes` centralizes route policy. Web and API authentication/error responses have separate handlers.
- `ApplicationUserPrincipal`, `CustomUserDetailsService`, `CurrentUserProvider` and `RoleBasedAuthenticationSuccessHandler` support identity and role routing.
- CSRF is enabled. `AuthController` exposes `/api/auth/csrf`; the Angular `csrf.service.ts` and interceptor acquire/send the token. The credentials interceptor sends same-origin session credentials.
- `SpaCsrfTokenRequestHandler` adapts the token/header flow for the SPA. Do not disable CSRF in tests or runtime.
- Role checks exist at route/controller/service-policy layers. Client guards are a UX layer only.
- First-Admin bootstrap is opt-in via `app.bootstrap-admin.enabled`; the repository default is false. When enabled, it may create an initial Admin if none exists and must be treated as an account-changing operation.

## 17. Localization, preferences and visual system

- SSR message bundles: `messages_fr.properties`, `messages_en.properties`, `messages_ar.properties`; Spring locale configuration validates supported locales and persists the selection in the `IM_LANG` cookie. Templates emit document `lang` and `dir`; Arabic uses RTL.
- CSR messages: `frontend/src/app/core/i18n/messages.ts`; domain labels: `shared/models/labels.ts`; API errors: `shared/models/api-error.ts`. `UiPrefs` persists `im.ui.lang`, `im.ui.theme` and `im.ui.fontScale` in local storage and updates the document root.
- Themes are `light` and `dark`; font scaling is bounded by constants in `ui-prefs.ts`. Theme and scaling are client preferences, not server-side account settings.
- SSR styles are split across `tokens.css`, `base.css`, `components.css`, and `layout.css`; CSR uses `frontend/src/styles.css`. They are separate design systems, so visual fixes in one client do not automatically change the other.
- Arabic RTL requires checks for document direction, logical layout properties, navigation drawer direction, controls, tables and mixed-direction text. FR/EN must remain LTR.

## 18. Error, validation and shared UI behavior

SSR uses shared Thymeleaf fragments for the shell, navigation, header/breadcrumb, form controls, validation summary, badges, empty states, confirmation dialog, icons and flash/toast regions. `static/js/app.js` provides client-side progressive behaviors such as dialog, loading, preferences or navigation interactions; server-side validation remains authoritative.

CSR uses standalone shared components under `shared/components`, the shell, typed reactive forms and `ToastService`. Components cover page headers, icons, empty/loading states and toasts. Each page controls its loading, empty, error, validation and submit states. The common global CSS provides light/dark tokens, responsive layouts and focus styles.

## 19. Build, run and configuration reference

### Backend

Requirements are Java 21 and the Maven Wrapper. From the repository root:

```powershell
.\mvnw.cmd -DskipTests package
```

The default Spring app listens on port 8080. Runtime DB configuration must be reviewed before starting outside Compose because the standalone properties use `ddl-auto=update`.

### CSR

Requirements recorded in `frontend/README.md`: Node.js 24.15.0 and npm 11.12.1 (or compatible Angular 22 tooling).

```powershell
Set-Location frontend
npm ci
npm start
```

The dev server is normally `http://localhost:4200` and uses `proxy.conf.json` to forward `/api`, `/login`, `/logout`, `/app`, `/css`, `/js` and `/img` to localhost:8080. `npm test` runs the Angular/Vitest suite; `npm run build` creates a production bundle under `frontend/dist/frontend/`.

### Docker Compose

- `compose.yaml` owns the PostgreSQL service, named data volume, backend and frontend images, ports and health checks; it expects `DB_PASSWORD` from the local Compose environment. Never place `.env` values in docs or logs.
- Compose exposes SSR/API on port 8080 and Nginx on port 8081. Nginx serves `/csr/` and proxies `/api/`, `/login`, `/logout`, `/app/**` and SSR static assets to the backend.
- Set `APP_PUBLIC_CSR_BASE_URL` on the backend when the public CSR origin or port differs from the SSR origin. The local Compose default is `http://localhost:8081/csr`; override it for remote or custom deployments.
- Inspect container state, health and bindings before any start/recreate. Do not remove or prune the project database volume.

## 20. Tests and test safety

The backend test tree contains unit, HTTP, persistence and SSR integration tests. Shared HTTP/persistence bases use `@ActiveProfiles("test")`, transactions where applicable, and database-coordinate assertions. `ArabicLocalizationWebSsrIntegrationTest` exercises real Thymeleaf responses across FR/EN/AR but uses the test profile and test fixture records.

Important exceptions for suite planning:

- `config/MessageSourceTest` has `@SpringBootTest` but no local `@ActiveProfiles`; use an explicitly controlled test profile when running it. Without that, it may inherit `application.properties` and its `ddl-auto=update` setting.
- `persistence/transaction/TransactionRollbackTest`, `persistence/locking/PessimisticLockingTest`, and parts of `config/FirstAdminBootstrapServiceTest` deliberately leave the outer test transaction (`NOT_SUPPORTED`) and perform committed fixture operations/cleanup. Do not run these against a user database or assume every failure path cleans up safely.
- The common integration guard treats `internship_db` as forbidden and expects `internship_test`. Do not override or remove that guard to target the runtime database.
- `frontend` currently has component/service specs for app bootstrap, i18n, CSRF, specialty pages, student internship pages and API errors. This is not equivalent to browser-level coverage of every route.

Prefer separate disposable/pre-provisioned test data and inspect the specific test class before running it. A backup is not a substitute for safe test isolation. Any restore of a dump produced with `--clean` drops and recreates dumped database objects; require explicit authorization.

## 21. File and package map

| Area | Contents |
| --- | --- |
| `src/main/java/.../controller` | REST controllers and `controller/web` MVC page controllers/support. |
| `dto/request`, `dto/response` | Validated request and response shapes. |
| `entity` | JPA entities and lifecycle/status enums. |
| `mapper` | Entity-to-response conversions. |
| `repository` | Spring Data JPA persistence interfaces. |
| `service` | Shared business workflows. |
| `validator` | Domain input, access and transition policies. |
| `security`, `config`, `advice`, `exception` | Authentication, route policy, MVC configuration and exception mapping. |
| `src/main/resources/templates` | SSR pages and shared Thymeleaf fragments. |
| `src/main/resources/static` | SSR styles, browser scripts and images/icons. |
| `frontend/src/app/core` | Angular authentication, guards, i18n, interceptors, services and preferences. |
| `frontend/src/app/features` | Role and workflow pages. |
| `frontend/src/app/shared` | Reusable UI and domain/API models. |
| `src/test/java` | Backend unit, HTTP, persistence and SSR integration suites. |
| `frontend/src/**/*.spec.ts` | Angular/Vitest specs. |
| `docs/database` | Database migration plan and SQL artifact; inspect before execution. |
| `target`, `frontend/dist`, `frontend/.angular`, `frontend/node_modules` | Generated/build/install output; not source documentation. |

## 22. Boundaries and maintenance notes

- SSR and CSR share domain services only on the backend; Angular has its own presentation, routing, forms, i18n and visual code.
- SSR and CSR do not share message catalogs. Add/verify copy in both systems when a user-facing concept changes.
- API contracts are consumed by both clients. DTO or route changes require checking both MVC/REST callers, role rules, CSRF behavior and frontend API services.
- Entity changes affect persistence constraints and DTO mappings. Review the documented migration plan and deployed schema separately; `ddl-auto=validate` will refuse a mismatch rather than migrate it.
- Keep generated output, credentials and database dumps out of this overview. This file is a source-based map, not a live deployment inventory; re-check Compose/container state before operational work.
- For user-visible parity work, compare the corresponding SSR and CSR route at desktop/mobile widths and in FR/EN/AR plus light/dark themes. Source inspection alone cannot establish browser-rendered parity.
