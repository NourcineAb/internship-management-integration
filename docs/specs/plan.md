# Implementation Plan

**Phase:** 2 — planning only  
**Related specification:** [`spec.md`](spec.md)  
**Status:** Proposed; stop for approval before Phase 3. No code, tests, app, database or Docker volume were changed or run for this plan.

## 1. Source comparison and corrected parity matrix

The complete four-page subject is at [`subject.pdf`](subject.pdf). Its full comparison is recorded in §9; the role-workflow matrix below is source-based and distinguishes implementation from test evidence.

**Legend:** `Implemented` means a source path exists and was traced to a backend service/API. `Partial` means there is a surfaced UI or path with a known rules/UI mismatch or incomplete client placement. `Missing` means the target client has no corresponding workflow. `N/A` means the subject does not require that action. **Tests** lists source test evidence only; no tests were run and nothing marked implemented should be read as test-passed.

| Subject action | Target | SSR code | CSR code | REST/service code | Test evidence present (not run) | Gap/plan |
|---|---|---|---|---|---|---|
| Admin list/create/edit students | Admin SSR | Implemented | Implemented in duplicate Admin CSR | `AdminController` -> `AdminService` | Admin SSR integration and Admin service tests; no matching Angular feature spec found | Keep SSR as primary; remove CSR duplicate only in approved group 5 after SSR trace is complete. |
| Admin list/create/edit teachers | Admin SSR | Implemented | Implemented in duplicate Admin CSR | `AdminController` -> `AdminService` | Admin SSR integration and Admin service tests; no matching Angular feature spec found | Same as above. |
| Admin list/create/edit companies | Admin SSR | Implemented | Implemented in duplicate Admin CSR | `CompanyController` -> `CompanyService` | SSR integration and Company service tests; no matching Angular feature spec found | Same as above. |
| Admin assign teacher to student | Admin SSR | Implemented | Implemented in duplicate Admin CSR | `/api/admin/supervision-assignments` -> `AdminService.createSupervisionAssignment` | SSR integration and Admin service tests; no matching Angular feature spec found | Keep SSR; preserve duplicate removal for final approved phase. |
| Admin view internships | Admin SSR | Implemented (list, status filter, detail/history) | Implemented (list/filter/detail) | `GET /api/internships`, `/{id}` -> `InternshipService` | Admin SSR integration; Admin CSR has no direct feature spec | Keep SSR list/detail and verify transitions in group 3. |
| Admin view statistics | Admin SSR | Implemented | Implemented in Admin dashboard | `GET /api/admin/internships/stats` -> `AdminService.getInternshipStats` | Admin service/SSR suite evidence; no specific CSR stats spec found | Keep SSR statistics and confirm dashboard trace while reviewing Admin operations. |
| Admin internship lifecycle *(approved extra scope)* | Admin SSR | **Missing** transition handlers/buttons | Implemented: validate, reject, start, complete and cancel actions in Admin CSR detail | `POST /api/internships/{id}/{validate,reject,start,complete,cancel}` -> `InternshipService` | Service/unit and validator coverage exists; no SSR transition test established; no Admin CSR component spec found | Build SSR actions in group 3, reusing existing service rules; cover authorized, invalid-state and reason cases. |
| Teacher view assigned students | Teacher CSR | Implemented | Implemented | `GET /api/teacher/students` -> `TeacherService.listAssignedStudents` | Teacher SSR integration and Teacher service test; no Teacher CSR spec found | No feature gap; preserve assignment scope and add CSR coverage. |
| Teacher manage follow-up meetings | Teacher CSR | Implemented (list/create/edit/cancel) | Implemented (list/create/edit/cancel) | Nested `/api/internships/{id}/meetings`; `/api/meetings/{id}` -> `MeetingService` | Teacher SSR integration and Meeting service test; no Teacher CSR spec found | No feature gap found. Add CSR request/validation/access tests. |
| Teacher add observations/recommendations | Teacher CSR | Implemented | Implemented | `/api/internships/{id}/supervisor-observations` -> `ObservationService` | Teacher SSR integration and Observation service test; no Teacher CSR spec found | No feature gap found. Industrial observation routes are excluded from the client plan. |
| Teacher validate/reject progress stages | Teacher CSR | Implemented | Implemented in Teacher internship detail | `/api/progress-submissions/{id}/validate|reject` -> `ProgressManagementService` | Teacher SSR integration, progress service and validator tests; no Teacher CSR spec found | No feature gap found. Add CSR coverage for both decisions and invalid/repeated decisions. |
| Student view own internship details | Student CSR | Implemented through SSR overview/selection | Implemented in Student internship detail | `GET /api/internships/{id}` -> `InternshipService` | SSR Student integration and Angular detail spec | Confirm own-record denial in both route suites; preserve ownership service check. |
| Student internship create/edit/submit *(approved extra scope)* | Student CSR | **Missing** internship declaration/edit/submit pages | Implemented: list links to create/edit, detail submits DRAFT | `POST /api/internships`, `PUT /api/internships/{id}`, `POST /api/internships/{id}/submit` -> `InternshipService` | Student SSR integration does not cover internship CRUD; Angular form/list/detail specs cover pieces, but no end-to-end route/API/security test established | Keep CSR. Verify fields, DRAFT-only edits, submit transitions and ownership before any SSR Student removal. |
| Student declare progress | Student CSR | Implemented | Implemented in Angular detail with form and progress API | `POST /api/internships/{id}/progress-submissions` -> `ProgressManagementService.submitForStudent` | SSR Student integration, service/validator tests; Angular detail spec mocks progress calls but does not test the full declaration rules | Add Angular tests for rule-rejection/error behavior and align form affordance with backend eligibility/order rules. |
| Student submit/view deliverables | Student CSR | Implemented in SSR progress flow | Implemented in Angular progress form/history with type, title and URL | Same progress submission endpoint; DTO validation and service attach new deliverables | SSR Student integration and service/validator tests; Angular detail spec does not establish deliverable validation coverage | Add Angular success, malformed/empty deliverable and API error tests. Links only; no file upload API was found. |
| Student view own supervisor observations | Student CSR | Implemented | Implemented in Student internship detail using `ObservationApi` | `/api/internships/{id}/supervisor-observations` -> `ObservationService.findAllForSupervisorReader` | SSR Student integration; Angular detail spec mocks the observation API but does not assert behavior | Add CSR success/empty/error and forbidden cross-student request coverage. |
| Student view own meetings *(existing behavior; not a subject action)* | No new feature | SSR Student meeting UI not found | CSR Student meeting UI not found | `MeetingService.assertCanReadMeetings` allows Student reads only when internship student ID equals principal user ID; teacher read requires assignment | No Student-specific meeting UI test found | Ownership check is present in source. Keep existing behavior and do not add a Student meeting screen/workflow. |
| Search/filter/pagination/export | All | Admin status and Teacher academic-year filters exist; no general search/pagination/export | Local search/filter exists in some Admin lists; no pagination/export | No general server-side search/page/export contract found | No relevant tests required by subject | Out of scope. Do not add. |

### Corrected audit statements

- The earlier audit matrix was wrong about **Teacher CSR**: the Angular Teacher detail implements progress decision, meetings and observation workflows.
- It was also wrong about **Student CSR**: the Angular Student detail implements progress creation/history, deliverables and supervisor observation display. These features exist in source but are not comprehensively tested by the present Angular detail spec.
- Admin CSR lifecycle operations are implemented; the actual placement gap is that Admin’s retained SSR screen has no corresponding transition actions.
- These are source-trace results, not runtime proof. All endpoint/service rules remain server-side authorities.
- The earlier parity matrix also incorrectly marked Student SSR internship create/edit as implemented. SSR Student supports the internship overview and progress/observation flows, but has no internship creation/edit/submission page; those actions exist in CSR and REST.
- The earlier report’s generalized “missing search” wording needs qualification: some CSR Admin lists implement local search/filter, while there is no general server-side search or pagination. Search is out of scope by decision.

## 2. Architecture and route plan

### Target structure

- Spring MVC/Thymeleaf remains the Admin UI and owns `/app/admin/**`.
- Angular remains the Teacher and Student UI under `/csr/**`, with Angular client routes `/teacher/**` and `/student/**` relative to `/csr/`.
- Spring REST remains under `/api/**` and returns DTOs. Angular calls REST; SSR controllers and REST controllers continue to share service-layer workflows.
- Security decisions stay in Spring Security and service/access-policy/validator code. No client guard substitutes for authorization.
- Industrial-supervisor screens/endpoints are not part of this work; do not remove or weaken their existing server authorization while working in shared services.

### Proposed public routing through Nginx

| Public path | Destination | Behavior |
|---|---|---|
| `/login`, `/logout`, `/app/**`, `/app/account/**`, `/css/**`, `/js/**`, `/img/**` | Spring backend | Shared SSR login/password-change, Admin, and backend static resources. |
| `/api/**` | Spring backend | Existing JSON API and session/CSRF behavior. |
| `/csr` and `/csr/**` | Angular static app | SPA deep-link fallback to Angular index under `/csr/`. |
| `/` | Spring role-aware landing or `/login` | Avoid current frontend-root unconditional CSR redirect; role resolution belongs to Spring after authentication. |

The current frontend Nginx file only proxies `/api/`, sends `/` to `/csr/`, and returns 404 for other paths. Group 4 must make `/login` and SSR routes reachable through the same public origin, preserve `JSESSIONID` and CSRF cookies, and verify nested Angular and SSR links without changing database/container state in this planning phase.

### Post-login and session flow

1. Signed-out requests to `/csr/**` reach the shared `/login` page; Angular must not present a separate usable login flow.
2. SSR login authenticates through Spring Security. The existing success handler sends temporary-password accounts to `/app/account/password` first.
3. After password change, route from the authenticated principal’s role: Admin to `/app/admin`; Teacher to `/csr/teacher`; Student to `/csr/student`. Never accept a client-supplied role for routing.
4. CSR bootstrap calls `GET /api/auth/me` with same-origin credentials and hydrates the user state. A 401 navigates to `/login`; a forbidden route remains a 403/forbidden outcome.
5. Keep Spring session authentication. Do not introduce JWT or weaken CSRF. CSR state-changing calls obtain the CSRF token/cookie and send the configured header; login, logout and password changes retain CSRF protection.
6. Logout from either shell invalidates the shared session and clears the CSRF token, then navigates to `/login`.

### API gap conclusion

The subject-required APIs already exist for Admin account/company/assignment/statistics, Teacher students/meetings/observations/progress decisions, and Student internship/progress/deliverable/observation flows. No new domain endpoint is currently justified by source inspection. The principal gaps are UI placement (Admin transitions in SSR), UI/backend progress affordance mismatch, tests, and unified entry-point routing. Keep DTO contracts unless the full subject reveals a missing field or behavior.

## 3. Progress rules to preserve

Implement client affordance changes and tests against these current rules; do not redefine them without surfacing a code/subject conflict:

1. Only internships in `VALIDATED` or `IN_PROGRESS` are eligible for progress. Exclude `location=COMPANY` with `type=INITIAL` or `type=PERFECTIONNEMENT`.
2. Only the owning Student submits. Attempt actor/internship IDs are derived from the authenticated principal/path, not trusted payload user IDs.
3. `progressPercentage` is optional; if provided it must be 0 through 100 inclusive. Summary and reported date have no explicit required validation in the current create request.
4. Each attempt requires one or more new deliverables. Every deliverable requires a type, nonblank title (maximum 200 characters) and nonblank URL (maximum 2048 characters), and must be bound to that same internship. Deliverable URLs are the storage mechanism; there is no upload flow.
5. `INITIAL` has no previous-stage prerequisite. `MIDTERM` requires the latest `INITIAL` attempt to be `VALIDATED`. `FINAL` requires the latest `MIDTERM` attempt to be `VALIDATED`.
6. The first attempt for a stage is allowed. A later attempt is allowed only when that stage’s latest attempt is `REJECTED`; prior attempts are append-only. A submitted or validated latest attempt cannot be resubmitted.
7. Only a `SUBMITTED` attempt can be decided. Only the assigned academic Teacher can validate or reject. Reject requires a nonblank reason; validator comment is optional.
8. **UI mismatch:** Angular Student detail exposes the declaration control without first checking eligibility, stage order or retry state. SSR computes eligibility for display but the entry point should also be reviewed for equivalent affordance. The backend rejects invalid submissions; group 2 should conditionally guide/disable submission and display server error details without changing backend rules.

## 4. Localization and RTL persistence plan

- Keep FR/EN/AR catalogs in both existing systems; verify equivalent labels/errors for in-scope workflows. Arabic must set document `lang="ar"` and `dir="rtl"` in Angular and SSR.
- Current SSR uses the `IM_LANG` cookie and accepts `lang` on `/`, `/login`, `/app/**`. CSR stores `im.ui.lang` in local storage. These mechanisms can drift across a shared route.
- Make the SSR locale cookie the cross-client persistence source. On CSR language selection, update Angular document state immediately and issue a same-origin request to an existing locale-changing SSR route using the validated `lang` parameter so the backend writes `IM_LANG`; on boot, align CSR with that validated cookie via a small server-provided locale value or boot response. Avoid making the locale cookie JavaScript-readable solely to synchronize it.
- Keep `IM_LANG` accepted values constrained to `fr`, `en`, `ar`; test SSR→CSR and CSR→SSR navigation, direct deep links, Arabic direction and unsupported-locale fallback.
- Existing theme/font preferences can remain CSR-only; do not add theme account persistence or new design features.

## 5. Database migration and baseline

1. **No database inspection or mutation is authorized by this plan.** Never connect tests or application to `internship_db`; never remove/prune volumes. Any later request to inspect/change an existing database requires separate approval.
2. Group 1 should add Flyway and an initial versioned PostgreSQL schema migration that matches all current JPA mappings, constraints, indexes, sequences and enum storage. Configure Flyway before Hibernate and set `ddl-auto=validate` in all runtime profiles.
3. Existing `docs/database/migration.sql` is a prepared, schema-specific migration artifact; it is not a Flyway migration and its assumptions include renames/drops. Do not simply copy/run it as an initial clean-database baseline. First create a clean baseline migration from entity mappings and review schema consistency statically.
4. For an already populated installation, establish a separate, explicitly approved adoption/migration path after an authorized schema inventory and verified backup. Do not baseline or apply migrations against an unknown existing database during this work.
5. Clean Compose startup should start PostgreSQL, wait for health, run Flyway, then start backend with validation. Remove the external-network prerequisite by declaring a Compose-managed network. Keep data volume persistent; no `down -v`/prune workflow.
6. Provide an operator-only first-Admin procedure using the existing opt-in bootstrap service and environment-supplied credentials, force password change, and avoid logging/printing credentials. Ensure the normal app does not enable bootstrap by default.

## 6. Test strategy and evidence rules

### Test isolation

- Use disposable PostgreSQL (prefer the project’s existing Testcontainers dependencies) and create a fresh isolated database/schema for test runs. Never point a test at `internship_db` or a persistent developer DB.
- Replace the current test profile’s fixed `localhost:5433/internship_test` configuration and hard-coded DB credentials with Testcontainers-provided connection details or another disposable instance that is uniquely created and destroyed without volume deletion.
- Add guard assertions for database name/URL and fail closed if `internship_db` appears. Inspect all tests with `NOT_SUPPORTED`, manual commits or cleanup before running them; isolate those in a disposable container.
- No tests are run in Phase 2. Every matrix entry above distinguishes implementation from test files present; presence is not a passing result.

### Coverage to add/retain

- **Group 1:** Flyway migration on an empty disposable database, schema validation, clean Compose network/configuration checks, bootstrap configuration behavior, test-profile rejection of `internship_db`.
- **Group 2 Angular Student:** eligibility conditions, stage prerequisites, retry only after rejection, percentage boundaries, deliverable required/title/URL constraints, progress API errors, owner-only observations and progress results.
- **Group 2 Angular Teacher:** assigned-student scoping, validate/reject only submitted attempts, mandatory reason, meeting create/edit/cancel validation and owner/assignment errors, observation/recommendation submit and display.
- **Group 3 SSR Admin:** each lifecycle transition’s valid source state, invalid state, reject/cancel reason validation, service authorization, status history and detail/list refresh.
- **Group 4 routing/security/locales:** one-origin signed-out redirect, role landing, forced password change, session preservation, CSRF on all mutations/logout, deep links, locale persistence both directions and Arabic RTL.
- Preserve existing unit, service, persistence, HTTP and SSR test suites. Add tests as part of implementation groups, then run only after the disposable DB guard is established.
- Test final behavior by role from clean Compose in group 6 only after the safer isolated test strategy and migration path are approved.

## 7. Ordered implementation groups, dependencies and branches

Each group gets a feature branch and a PR into `main`, reviewed by a teammate. Do not merge or remove duplicate clients without review/approval. Suggested branch names are provisional and must follow any repository convention the user supplies.

| Order | Group | Requirements | Main files/areas expected | Depends on | Suggested branch | Verification goal |
|---:|---|---|---|---|---|---|
| 1 | Safety and setup | NFR-03, NFR-04, NFR-05; persistence/test isolation | `pom.xml`, `src/main/resources/application.properties`, Compose files, Dockerfiles as needed, `src/test/resources/application-test.properties`, test bases, `docs/database`, setup docs | Approval of this plan | `feat/safety-flyway-compose` | Disposable empty Postgres migrates; Hibernate validates; no hard-coded credentials; Compose has managed network; test safety checks fail closed; first-Admin steps documented. |
| 2 | Angular Student/Teacher workflows and test coverage | STU-01–04, TCH-01–04, NFR-02, NFR-07, NFR-09 | `frontend/src/app/features/student/**`, `frontend/src/app/features/teacher/**`, `frontend/src/app/core/services/**`, Angular specs; service code only if source/subject conflict is found | Group 1 test isolation; keep existing service rules | `feat/csr-student-teacher-workflows` | CSR paths call scoped APIs, respect current progress rules, show validation/API errors and pass focused disposable/mocked component tests plus safe backend tests. No work on out-of-scope industrial observations. |
| 3 | SSR Admin internship lifecycle | ADM-05/06, approved Admin lifecycle extra, NFR-02 | `src/main/java/.../controller/web/AdminWebController.java`, `src/main/resources/templates/admin/internship-detail.html`, message bundles, SSR integration tests | Group 1; existing `InternshipService` rules | `feat/ssr-admin-internship-lifecycle` | Admin can perform valid transitions and provide reasons; invalid/forbidden transitions do not mutate; history updates; tests verify SSR requests and service behavior. |
| 4 | Single entry point, shared login and locale continuity | NFR-02, NFR-08, NFR-09 | `frontend/nginx.conf`, `compose.apps.yaml`, Angular auth/guards/shell/ui preferences, `SecurityConfig`, `RoleBasedAuthenticationSuccessHandler`, `WebRoutes`, locale support, routing tests | Groups 1–3 routes stabilized | `feat/shared-entry-auth-routing` | Same-origin SSR/CSR/API routes work; signed-out CSR uses SSR login; role redirects and forced password change work; session/CSRF survive; deep links and FR/EN/AR continuity work. |
| 5 | Remove duplicate clients after replacements pass | ADM-01–06, TCH-01–04, STU-01–04, NFR-01/02/07 | Angular Admin feature tree/routes; SSR Teacher/Student controllers/templates/tests; navigation and docs | Groups 2–4 verified and explicit user approval listing files to remove | `refactor/remove-duplicate-role-clients` | Only Admin CSR and SSR Teacher/Student duplicates are removed; API/shared services remain; all retained-role journeys and route guards pass. Do not delete files before approval. |
| 6 | Clean deployment verification for all roles | All subject IDs and NFRs | Compose/deployment config, tests, setup docs | Groups 1–5 and approved disposable deployment environment | `test/clean-compose-role-journeys` | From clean disposable Compose setup, test Admin SSR, Teacher CSR and Student CSR including migrations, login, forced password change, permissions, CSRF, locales and core workflows. Never remove/prune volumes. |

## 8. Risks and rollback

| Risk | Mitigation | Rollback approach |
|---|---|---|
| Migration baseline does not match an existing schema | Treat clean baseline and existing-install adoption separately; no live DB inspection without approval; review generated SQL against mappings and disposable PG. | Before applying to any persistent DB, take/verify an approved backup and use a separately reviewed forward/restore plan. Do not roll back by dropping user data or deleting volumes. |
| Existing migration SQL drops/renames data-bearing objects | Do not apply it as V1 automatically; it is a schema-specific artifact and must be reconciled against an authorized inventory. | Stop before migration on mismatch; prefer corrective forward migration. Any data restore requires explicit approval. |
| Angular UI appears to offer progress submission the service rejects | Reuse the current eligibility/order/retry policy in UI guidance and tests; keep service authoritative. | Revert UI-only affordance change; no data rollback needed. |
| Routing/session/CSRF regressions across Nginx | Stage proxy changes with route, cookie and CSRF integration coverage on disposable setup; preserve original backend routes during transition. | Revert Nginx/security-routing changes as a unit; keep backend API and old routes until replacement is verified. |
| Locale choice diverges between localStorage and `IM_LANG` | Use a defined cross-client synchronization path and test direct route changes in all three locales. | Revert synchronization change while retaining current per-client locale behavior; no user data is affected. |
| Removing a duplicate removes an unrecognized workflow | Group 5 is last, requires route/feature inventory, passing retained-client coverage, and user approval with exact file list. | Restore removed files in the feature branch/PR before merge; do not rewrite Git history. |
| Teammate/PR evidence cannot be verified | Record only actual branch names, PR links and reviewer evidence supplied by GitHub. | Leave placeholders in the final report; never invent collaboration. |

## 9. Full subject comparison and final deliverables

The complete four-page [`subject.pdf`](subject.pdf) was read. Its extractable text covers all four pages. This table maps every substantive subject section and bullet to `spec.md` and this plan. The earlier `spec.md`/`plan.md` omitted requirements are marked **CORRECTED** below; no role workflow was found to conflict with the approved client split.

| Subject page/line group | Subject requirement | Spec mapping | Plan mapping / disposition |
|---|---|---|---|
| p.1 Objectives, first paragraph | Evaluate software architecture and UML, Spring Boot, CSR/SSR integration, GitHub collaboration, Docker deployment | §1, NFR-01, NFR-06, NFR-08, NFR-11–13 | §§2, 5–7, 9; required final report/video. |
| p.1 Objective bullets | Separate responsibilities; Spring Boot, Spring MVC, Spring Data JPA, Thymeleaf SSR; REST for CSR; SSR UI; coherent layers/packages | NFR-01, NFR-07, NFR-11 | §§2, 7; preserve controller/service/repository/DTO boundaries. |
| p.1 Objective bullets | Three-person Git/GitHub branches and PRs | NFR-06, NFR-10, NFR-12 | §7 requires one feature branch per task group, PR into `main`, teammate review; §9 requires real evidence. |
| p.1 Objective bullets | Docker and Docker Compose | NFR-04 | §§2, 5–7; setup and clean disposable deployment verification. |
| p.1 Objective bullet | Architecture report with requested UML | NFR-13 | §9 defines content, page count and diagram commentary. |
| p.2 Architecture paragraph | Modular, evolvable application using Spring Boot/OOP best practices | NFR-01, NFR-11 (**CORRECTED**) | §§2, 7; architecture and layer responsibilities stay explicit. |
| p.2 Presentation | University internship/student follow-up domain | §1, ADM/TCH/STU stories | §1 matrix covers all supplied domain workflows. |
| p.2 Admin bullets | Manage students and teachers | ADM-01, ADM-02 | §1 matrix; Admin remains SSR. |
| p.2 Admin bullet | Manage host companies | ADM-03 | §1 matrix; Admin remains SSR. |
| p.2 Admin bullet | Assign a Teacher to a Student | ADM-04 | §1 matrix; assignment API/service retained. |
| p.2 Admin bullet | View internships and statistics | ADM-05, ADM-06 | §1 matrix; SSR transitions are an approved scope extension and are planned in group 3. |
| p.2 Teacher bullets | View assigned students | TCH-01 | §1 matrix; CSR remains target. |
| p.2 Teacher bullet | Manage follow-up meetings | TCH-02 | §1 matrix; no new Student meeting workflow. |
| p.2 Teacher bullet | Add observations and recommendations | TCH-03 | §1 matrix; industrial supervisor observations explicitly excluded. |
| p.2 Teacher bullet | Validate internship progress stages | TCH-04 | §1 matrix; existing decisions, assignment and validation rules preserved. |
| p.2 Student bullet | View own internship information | STU-01 | §1 matrix; ownership enforced server-side. |
| p.2 Student bullet | Declare progress | STU-02 | §§1, 3; current stage/eligibility/retry rules are documented and must not be redefined. |
| p.2 Student bullet | Submit deliverable information or links | STU-03 | §§1, 3; link-based deliverables only. |
| p.2 Student bullet | View supervisor observations | STU-04 | §1 matrix; owner-scoped teacher observations. |
| p.3 Team organization | Work collaboratively as three students | NFR-06, NFR-10, NFR-12 (**CORRECTED**) | §7 group branch/PR process; actual team identities remain evidence-dependent. |
| p.3 Student 1 role | Thymeleaf pages and MVC controllers | NFR-12 (**CORRECTED**) | §7 includes SSR Admin lifecycle and shared route tasks. |
| p.3 Student 1 role | Forms and navigation | NFR-12 (**CORRECTED**) | §7 verification covers SSR forms/navigation and shared routing. |
| p.3 Student 2 role | REST controllers and DTOs | NFR-12 (**CORRECTED**) | §§1–3 retain DTO APIs and client/server validation boundaries. |
| p.3 Student 2 role | CSR UI and HTTP calls | NFR-12 (**CORRECTED**) | §7 group 2 and group 4; existing Angular workflows get verification tasks where already present. |
| p.3 Student 3 role | Services, repositories, JPA entities/relationships | NFR-01, NFR-12 (**CORRECTED**) | §§2, 5; shared service rules and migration mapping. |
| p.3 Student 3 role | Docker integration and persistence tests | NFR-04, NFR-05, NFR-12 (**CORRECTED**) | §§5–7 use disposable PostgreSQL and clean Compose. |
| p.3 Report item 1 | Introduction/requirements: context, objectives, actors, functional/non-functional requirements | NFR-13 (**CORRECTED**) | §9 report outline. |
| p.3 Report item 2 | Architecture style, logical and physical decomposition, justification | NFR-11, NFR-13 (**CORRECTED**) | §§2 and 9 report outline. |
| p.3 Report item 3 | Package diagram; class diagrams by layer; deployment diagram; if possible SSR and CSR sequence diagrams | NFR-13 (**CORRECTED**) | §9; include both sequence diagrams if possible and explain each diagram’s content and design rationale. |
| p.3 Report item 4 | Technologies, REST endpoints, persistence, validation and error handling | NFR-13 (**CORRECTED**) | §§1, 3, 9 report outline; only verified implementation/test behavior may be claimed. |
| p.3 Report item 5 | GitHub organization, branches/PRs, work split and conflict resolution | NFR-06, NFR-10, NFR-12, NFR-13 (**CORRECTED**) | §§7, 9; use actual evidence or placeholders. |
| p.4 Report item 6 | Test strategy/results, Docker configuration and install procedure | NFR-04, NFR-05, NFR-13 (**CORRECTED**) | §§5–7, 9; distinguish not-run from pass/fail and never invent results. |
| p.4 Diagram instruction | Every diagram comments on what it represents and why the design was chosen | NFR-13 (**CORRECTED**) | §9 report acceptance list. |
| p.4 Deliverable 1 | Submit source code | NFR-13 (**CORRECTED**) | §9 includes source repository/versioned project as a delivery item. |
| p.4 Deliverable 2 | Submit report | NFR-13 (**CORRECTED**) | §9: 15–20 pages excluding annexes. |
| p.4 Deliverable 3 | Prepare project presentation video | NFR-13 (**CORRECTED**) | §9 adds video preparation and review; this deliverable was previously missing. |

### Required report and submission acceptance checklist

- Report length is **15–20 pages excluding annexes**.
- Cover the subject’s six report sections: introduction/requirements; architecture; UML design; technical realization; collaboration/integration; tests/deployment.
- Include the package diagram, class diagrams by layer, deployment diagram and, if possible, one SSR and one CSR sequence diagram. Every included diagram has a comment describing what it shows and why the design was selected.
- Include actual technologies, endpoints, persistence, validation, error handling, real GitHub branch/PR/review/work-allocation/conflict evidence, test strategy and verified results, Docker configuration and installation instructions.
- Deliver the project source, report and a presentation video. Do not invent test, collaboration or video results.

The earlier documents omitted the modular/evolvable/OOP design requirement, the subject’s suggested responsibility split for three students, the report length and full report/diagram criteria, and the video deliverable. These omissions are now addressed in `spec.md` and this plan. The approved Admin SSR / Teacher and Student CSR design does not contradict the subject, which asks for SSR and CSR but does not assign a role to either client.

