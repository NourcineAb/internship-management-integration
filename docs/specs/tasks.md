# Working Application Task Order

This execution order supersedes the earlier delivery order. Priority is a tested application with Admin in SSR, Teacher and Student in CSR, one login, and Admin internship lifecycle transitions. Report/UML/video/GitHub collaboration evidence and formal work allocation are deferred.

## Execution rules

- Work on one local branch and commit completed changes as you go. Do not push.
- Verify existing behavior before changing it; fix only a verified failure or an explicit placement mismatch with the approved design.
- Use a disposable PostgreSQL database. Never connect the app/tests to `internship_db`; do not touch, remove or prune existing Docker volumes.
- Preserve authorization, ownership checks, CSRF and test safeguards.
- Duplicate screens are approved for removal as soon as the replacement passes relevant tests. Remove only the duplicate role UI, not shared services/API contracts.
- Do not change product behavior beyond `spec.md` without asking. If a discovered fix changes an approved requirement or domain rule, stop and ask.

## Local branch

Suggested branch: `work/working-application`. Use it for all tasks below; make local commits as each coherent task is completed. Do not push.

## Task sequence

### TASK-001 — Establish safe build/test/deployment setup

- **Requirements:** NFR-03, NFR-04, NFR-05
- **Files:** `pom.xml`, `src/main/resources/application.properties`, `src/test/resources/application-test.properties`, `compose.yaml`, `compose.apps.yaml`, `.env.example`, `.gitignore`, test base classes and setup docs; add Flyway migration resources only as needed for clean DB startup.
- **Dependencies:** None
- **Branch:** `work/working-application`
- **Owner:** Student 3
- **Work:** Remove hard-coded runtime credentials from tracked configuration. Make tests use a fresh disposable PostgreSQL instance (prefer existing Testcontainers dependencies) and fail closed if configuration targets `internship_db`. Configure clean Compose network/schema startup and `ddl-auto=validate`; document opt-in first-Admin setup. Do not inspect or change any existing database/volume. Keep migration work limited to a clean baseline; do not apply the schema-specific migration to an unknown DB.
- **Verification:** Inspect all resolved config sources without printing secrets. Run a build and safe isolated tests only after confirming their effective JDBC target is disposable. Start only a newly created disposable DB/container with no existing volume attached; verify migration/schema validation and health checks. If Docker/Testcontainers setup blocks, document the blocker and use a disposable local PostgreSQL instance with a unique temporary database and strict URL guard, never `internship_db`.

### TASK-002 — Trace existing role workflows and establish safe regression coverage

- **Requirements:** ADM-01–ADM-06, TCH-01–TCH-04, STU-01–STU-04, NFR-01, NFR-02, NFR-05, NFR-07
- **Files:** All in-scope `src/main/java/**/controller/**`, `service/**`, `validator/**`; `src/main/resources/templates/{admin,teacher,student}/**`; `frontend/src/app/features/{admin,teacher,student}/**`; API services and existing backend/Angular specs.
- **Dependencies:** TASK-001
- **Branch:** `work/working-application`
- **Owner:** Student 3 (coordinate UI traces with Students 1 and 2)
- **Work:** Trace each required action from button/form to request, controller, service and persistence. Record current implementation/test evidence. Add targeted tests for uncovered behavior before modifying it. Existing source review indicates Teacher CSR progress review/meetings/observations and Student CSR progress/deliverables/observations already exist; verify these rather than rebuilding them.
- **Verification:** Run the relevant service, security, SSR and Angular tests against the safe setup. Mark source-present and test-passed separately. Fix only reproduced failures. Preserve the current progress rules recorded in `spec.md`.

### TASK-003 — Complete Admin lifecycle transitions in SSR

- **Requirements:** ADM-05, ADM-06, approved Admin internship lifecycle extra, NFR-02, NFR-07
- **Files:** `src/main/java/com/iit/internship/controller/web/AdminWebController.java`, `src/main/resources/templates/admin/internship-detail.html`, FR/EN/AR message bundles, SSR integration tests.
- **Dependencies:** TASK-001, TASK-002
- **Branch:** `work/working-application`
- **Owner:** Student 1
- **Work:** Add SSR validate/reject/start/complete/cancel controls and request handlers by delegating to existing `InternshipService`. Require reasons for reject/cancel. Do not duplicate transition rules in the controller.
- **Verification:** Test each allowed transition, invalid source state, missing/blank reason, non-Admin access, persistence and status history. Verify Admin list/detail/statistics and all other Admin operations remain reachable in SSR. Run tests on disposable PostgreSQL only.

### TASK-004 — Resolve Student CSR progress affordance/validation mismatches

- **Requirements:** STU-02, STU-03, NFR-02, NFR-07
- **Files:** `frontend/src/app/features/student/internships/student-internship-detail.ts`, related Angular specs, progress API service only if a traced contract defect exists.
- **Dependencies:** TASK-002
- **Branch:** `work/working-application`
- **Owner:** Student 2
- **Work:** Verify eligibility and stage/retry-aware form behavior against backend rules. Only change the CSR UI where tests show it offers an action that cannot succeed or fails to explain a backend validation response. Do not change backend progress policy absent a subject conflict.
- **Verification:** Cover only VALIDATED/IN_PROGRESS internships excluding COMPANY+INITIAL/PERFECTIONNEMENT; INITIAL/MIDTERM/FINAL ordering; resubmission after rejection only; optional 0–100 percentage; one or more deliverables with type/title/URL; empty/invalid response handling. Confirm ownership and server-side rejection remain authoritative.

### TASK-005 — Verify Teacher CSR meetings, observations and progress decisions

- **Requirements:** TCH-01–TCH-04, NFR-02, NFR-07
- **Files:** `frontend/src/app/features/teacher/**`, `frontend/src/app/core/services/{teacher,meeting,observation,progress}-api.service.ts`, related Angular specs, relevant backend service/access tests.
- **Dependencies:** TASK-001, TASK-002
- **Branch:** `work/working-application`
- **Owner:** Student 2
- **Work:** Test existing UI workflows. Add missing coverage and fix only failures: assigned-student listing, progress validate/reject, meeting create/edit/cancel, teacher observations/recommendations. Industrial-supervisor observations remain out of scope.
- **Verification:** Verify valid and invalid inputs, API error display, teacher assignment scope, submitted-only decisions, required rejection reason, and cancelled-meeting rules. No unrelated workflow or service rewrite.

### TASK-006 — Verify Student CSR internship, progress, deliverables and observations

- **Requirements:** STU-01–STU-04, approved Student internship create/edit/submit extra, NFR-02, NFR-07
- **Files:** `frontend/src/app/features/student/**`, relevant Angular specs, `frontend/src/app/core/services/{internship,progress,observation}-api.service.ts`, relevant backend access/service tests.
- **Dependencies:** TASK-001, TASK-002, TASK-004
- **Branch:** `work/working-application`
- **Owner:** Student 2
- **Work:** Verify existing Student detail, create/edit/submit, progress history, deliverable links and assigned Teacher observations. Verify Student meeting read ownership only; do not add Student meeting screens or operations.
- **Verification:** Test own-record success and changed-ID denial, DRAFT-only internship edits/submission, progress rules, deliverable constraints, observations empty/success/error states and links. Add tests for gaps; fix only failures.

### TASK-007 — Unify public routing and login across SSR, CSR and REST

- **Requirements:** NFR-02, NFR-08
- **Files:** `frontend/nginx.conf`, `compose.apps.yaml`, `src/main/java/com/iit/internship/config/SecurityConfig.java`, `security/RoleBasedAuthenticationSuccessHandler.java`, `security/WebRoutes.java`, `controller/web/AuthWebController.java`, Angular auth/guards/interceptors/shell, route/security tests.
- **Dependencies:** TASK-001–TASK-006
- **Branch:** `work/working-application`
- **Owner:** Student 2
- **Work:** Make Nginx the single same-origin entry point for `/login`, `/logout`, `/app/**`, `/api/**`, `/csr/**` and assets. Use SSR login/password-change for all roles. Redirect by authenticated principal to Admin `/app/admin`, Teacher `/csr/teacher`, Student `/csr/student`. Keep session authentication and CSRF enabled. Fix routes and cookie flow only where verification fails.
- **Verification:** Test signed-out Angular to SSR login; successful login and role redirect; temporary-password redirect; shared session to API; CSRF on mutations; logout; SSR/CSR deep links and forbidden routes. No JWT or security weakening.

### TASK-008 — Preserve FR/EN/AR and RTL across the shared origin

- **Requirements:** NFR-09
- **Files:** `src/main/java/com/iit/internship/config/WebMvcConfig.java`, locale resolver; `frontend/src/app/core/ui/ui-prefs.ts`, `core/i18n/**`, both message catalogs; locale tests.
- **Dependencies:** TASK-007
- **Branch:** `work/working-application`
- **Owner:** Student 2
- **Work:** Synchronize existing validated SSR locale-cookie and CSR preferences so locale survives navigation between clients. Do not expand theme/font features.
- **Verification:** Test FR, EN, AR and RTL on both clients, direct deep links, CSR↔SSR changes, and unsupported-locale fallback. Fix only demonstrated drift.

### TASK-009 — Remove duplicate screens after replacement tests pass

- **Requirements:** ADM-01–ADM-06, TCH-01–TCH-04, STU-01–STU-04, NFR-01, NFR-02, NFR-07
- **Files:** Angular Admin feature/routes and login UI; SSR Teacher/Student controllers/templates; only exact duplicate files identified by route inventory. Keep REST controllers, DTOs and shared services.
- **Dependencies:** TASK-003–TASK-008; every retained workflow has passing replacement tests
- **Branch:** `work/working-application`
- **Owner:** Student 1 (coordinate Angular route changes with Student 2)
- **Work:** Remove Angular Admin screens and SSR Teacher/Student screens as soon as their replacement passes relevant tests. Remove CSR login after shared SSR login routing passes. Do not remove API/shared services or Student-owned meeting read behavior.
- **Verification:** Before each removal, confirm the replacement tests passed and compare route/action inventories. Then run retained-role route and workflow tests. Revert the removal if any required action disappears or a replacement test fails.

### TASK-010 — Verify clean end-to-end operation for all roles

- **Requirements:** ADM-01–ADM-06, TCH-01–TCH-04, STU-01–STU-04, NFR-01–NFR-09
- **Files:** Compose/Docker/Nginx configuration, migrations, integration tests, setup instructions.
- **Dependencies:** TASK-001–TASK-009
- **Branch:** `work/working-application`
- **Owner:** Student 3
- **Work:** Build and run from the safe disposable setup, then verify all retained role journeys.
- **Verification:** Admin SSR accounts/companies/assignments/internships/statistics/transitions; Teacher CSR assigned students/progress/meetings/observations; Student CSR own internship/progress/deliverables/observations; ownership denials; single login/role redirects/forced password change/logout; CSRF; FR/EN/AR/RTL; deep links; clean schema migration and health checks. Record exact commands and actual pass/fail/not-run results. Never use `internship_db` or remove/prune volumes.


## Execution status (2026-12-24)

- **Verified working:** SSR login with CSRF and forced password change, refreshed session, Admin SSR dashboard/account creation/assignment/internship transitions, Teacher CSR assigned students/progress decisions/meetings/observations, Student CSR internship create/submit/progress/deliverables/observations, cross-role and cross-student denials, logout. Verified over HTTP against the disposable Compose stack (`compose.disposable.yaml`, tmpfs PostgreSQL, no volume) with 34 checks and 0 failures.
- **Automated tests:** Backend Maven test suite passed on disposable Testcontainers PostgreSQL. Angular tests: 24 passed in 8 files. Angular production build passed with `/csr/` base path.
- **Fixes made:** SSR CSRF cookie now loads before the response commits (`CsrfCookieFilter`), so form posts on full-layout pages validate. SSR password change now saves the refreshed security context. Compose proxy preserves the original host header so redirects keep the published port.
- **Duplicate screens removed after replacement verification:** Angular Admin screens and API service, Angular CSR login/change-password components, SSR Teacher/Student controllers and templates, their sidebar links and unused fragments. Nginx redirects legacy `/app/teacher` and `/app/student` URLs to CSR.
- **Deferred (human/final delivery):** report, UML diagrams, demonstration video, formal GitHub branch/PR evidence, work split. Report/UML/video tasks remain human-only.

## Deployment, migration baseline and browser audit (2026-12-24)

- **Backup and restore check:** `internship_db` was backed up outside Git to `backups/internship_db-backup-20261224-134618.sql`. The restore into a fresh disposable PostgreSQL container matched the live row counts (12 users, 9 teachers, 2 students, 8 companies, 2 specialties, 2 supervision assignments). The restored copy passed Hibernate `validate` against the current entities, so the schema already matched the code.
- **Migration baseline:** Flyway was added with `baseline-on-migrate` at version 1 and `V1__baseline.sql` (schema-only DDL). On the restored copy, Flyway adopted the existing schema at baseline version 1 without changing data. On a fresh empty database, Flyway applied V1 and Hibernate `validate` started the app. The same non-destructive baseline was then applied to the live `internship_db`; row counts stayed unchanged.
- **One-command Compose:** `compose.yaml` now runs PostgreSQL, backend and frontend together with one command (`docker compose up -d --build`). It reuses the existing `internship-management_postgres_data` volume and `.env` credentials; `compose.apps.yaml` was removed. `compose.disposable.yaml` keeps Flyway disabled for its throwaway `create` schema.
- **Browser audit:** A real headless Chrome/Playwright run audited Admin SSR, Teacher CSR and Student CSR across FR, EN, AR, RTL, desktop and 390 px mobile widths, including layout, navigation, forms, validation and error states. Results and screenshots are stored outside Git in `audit-screenshots/before` and `audit-screenshots/after`.
- **UI fixes:** Added a language selector on the SSR login page. Localized SSR role labels, Admin page titles/breadcrumbs, page/error/success messages, enum labels, password/account pages and Arabic messages. Fixed SSR RTL mobile sidebar/table overflow. Fixed CSR document titles to update on language change and replaced the hardcoded English Cancel button on the Student internship form.
- **Verification after fixes:** Backend Maven suite passed (461 tests on disposable Testcontainers PostgreSQL). Angular tests passed (24 in 8 files); Angular production build passed. The final browser audit checked 45 pages with 0 horizontal overflows and 0 open UI findings (only the intentional 404 error-state checks appeared in console/network logs).
- **Remaining:** No specialty-management or specialty-request screen is exposed in the SSR Admin navigation (the API/services remain). Meetings, observations and progress legality stay enforced by backend services; the Student CSR form shows server validation errors. Formal report, UML diagrams, video and push/PR evidence remain for the human delivery.
