# Internship Management Specification

**Phase:** 1 — specification only  
**Baseline:** Full four-page subject at [`subject.pdf`](subject.pdf), the supplied design prompt, and user decisions approved through Phase 2. The PDF text was extracted from all four pages for comparison.  
**Status:** Proposed; approval is required before Phase 2.

## 1. Scope and source of truth

The subject requires these user capabilities and technical outcomes:

- Admin manages students, teachers and companies; assigns a teacher to a student; views internships and statistics.
- Teacher views assigned students; manages follow-up meetings; adds observations and recommendations; validates internship progress stages.
- Student views internship details; declares progress; submits deliverable information or links; views supervisor observations.
- Technical requirements: Spring Boot, Spring MVC, Spring Data JPA, Thymeleaf SSR, REST API with DTOs for a CSR client, layered packages, Docker and Docker Compose, persistence tests, and GitHub branches and Pull Requests.
- Architecture and learning outcomes: modular, evolvable design; separation of responsibilities; coherent layers/packages; and object-oriented design practices.
- Collaboration: work as a team of three using Git/GitHub branches and Pull Requests.
- Deliverables: submit the source code and a 15–20 page report (annexes excluded); prepare a project demonstration video.
- Report content: context/objectives/actors/functional and non-functional requirements; architectural style, logical and physical decomposition and justification; UML package diagram, class diagrams by layer, deployment diagram, and where possible SSR and CSR sequence diagrams; implementation technologies/endpoints/persistence/validation/error handling; GitHub collaboration and integration; test strategy/results and Docker configuration/installation procedure. Every diagram needs a comment explaining its content and why the design was chosen.

The supplied design decision is that Admin uses SSR, Teacher and Student use Angular CSR, users share one Nginx entry point and one SSR login/password-change flow, and the REST API/shared services remain. These are design requirements for the intended solution, not requirements imposed by the subject.

This specification does not claim that current tests pass or that deployment behavior has been reproduced. Phase 1 is static inspection only.

## 2. User stories and acceptance criteria

Each story includes success, validation-error and forbidden-access outcomes. “Forbidden” includes either a 403 response or the application’s deliberate unauthenticated redirect, as appropriate. The backend must enforce access independently of client-side route guards.

### Admin

#### ADM-01 — Manage student accounts

As an Admin, I can list, create and update student accounts.

- **Success:** A valid create persists one Student account and returns/displays its created-account confirmation; a valid update changes only permitted student fields; the list reflects the saved account.
- **Validation error:** Missing or invalid required fields, duplicate email or student number, or invalid field lengths leave persisted data unchanged and show actionable field/form feedback.
- **Forbidden:** A non-Admin cannot list, create or update student accounts, including by direct REST request or a changed account ID.

#### ADM-02 — Manage teacher accounts

As an Admin, I can list, create and update teacher accounts.

- **Success:** A valid create persists one Teacher account and displays its created-account confirmation; a valid update persists permitted changes and the list reflects them.
- **Validation error:** Invalid required fields, duplicate email or invalid lengths leave persisted data unchanged and show actionable feedback.
- **Forbidden:** A non-Admin cannot list, create or update teacher accounts by either client or direct API request.

#### ADM-03 — Manage companies

As an Admin, I can list, view, create and update company records.

- **Success:** Valid company data is persisted and appears in the list/detail view; an update changes the selected company.
- **Validation error:** Missing/invalid fields or duplicate registration number leave the existing data unchanged and return field/form feedback.
- **Forbidden:** A non-Admin cannot create or update companies. Read access follows the approved access policy and must not expose data outside that policy.

#### ADM-04 — Assign a teacher to a student

As an Admin, I can create a supervision assignment connecting a student and a teacher.

- **Success:** A valid assignment for the selected student, teacher and academic year is persisted and is visible in assignment lists and the teacher’s assigned-student view.
- **Validation error:** Missing/invalid references, duplicate assignment, or invalid academic-year data leave no partial assignment and produce actionable feedback.
- **Forbidden:** A non-Admin cannot create or manage assignments.

#### ADM-05 — View internships

As an Admin, I can view internship records and their details.

- **Success:** The list and detail show the persisted internship, its student/company context, status and available history.
- **Validation error:** An invalid identifier or unavailable record produces a not-found response/page without leaking unrelated records.
- **Forbidden:** A non-Admin cannot use Admin-only internship screens or operations. Read access through another role’s API must remain limited to that role’s own/assigned records.

#### ADM-06 — View internship statistics

As an Admin, I can view internship statistics derived from persisted internship statuses.

- **Success:** Counts correspond to the records/statuses included by the defined statistics scope and update after lifecycle changes.
- **Validation error:** Invalid statistic parameters, if any are introduced, are rejected with a clear response and no mutation.
- **Forbidden:** A non-Admin cannot retrieve Admin statistics.

### Teacher

#### TCH-01 — View assigned students

As a Teacher, I can view the students assigned to me.

- **Success:** The list contains only students assigned to the authenticated Teacher for the requested scope.
- **Validation error:** An invalid optional scope (such as academic year) produces a clear validation response or a documented empty result; it must not broaden access.
- **Forbidden:** A Teacher cannot retrieve another Teacher’s assigned students by changing a query parameter or identifier; a Student cannot access this operation.

#### TCH-02 — Manage follow-up meetings

As a Teacher, I can view, create, edit and cancel follow-up meetings for internships I supervise.

- **Success:** A valid meeting is persisted; a permitted edit updates it; cancellation records the cancelled state; the affected internship view reflects each change.
- **Validation error:** Invalid schedule, duration, mode or required meeting data is rejected without partial persistence and with useful feedback.
- **Forbidden:** A Teacher not assigned to the internship cannot read or mutate its meetings. A Student may read only meetings for their own internship and cannot create, edit or cancel them.

#### TCH-03 — Add observations and recommendations

As a Teacher, I can record an observation or recommendation for an internship I supervise.

- **Success:** Valid content and type are persisted with the authenticated Teacher as author and are visible to the relevant Student.
- **Validation error:** Missing/blank/oversized content or an invalid type is rejected without persistence and with field/form feedback.
- **Forbidden:** A Teacher not assigned to that internship cannot add or view its supervisor observations; a Student cannot create them.

#### TCH-04 — Validate internship progress stages

As a Teacher, I can review a Student’s submitted progress stage and validate or reject it.

- **Success:** A submitted stage transitions to the selected valid review state; a rejection reason/comment is preserved when required; the Student can see the updated state.
- **Validation error:** A stage that is not reviewable, an invalid decision, or a missing required rejection reason is rejected without changing the submission.
- **Forbidden:** A Teacher not assigned to the internship, an Admin without the specified Teacher capability, and a Student cannot perform Teacher review actions.

### Student

#### STU-01 — View internship details

As a Student, I can view the details of my internship.

- **Success:** The detail view shows the authenticated Student’s persisted internship information and current status.
- **Validation error:** An invalid or nonexistent identifier returns a not-found result without disclosing another Student’s record.
- **Forbidden:** A Student cannot view another Student’s internship by changing an ID in a route or API request.

#### STU-02 — Declare progress

As a Student, I can submit a progress declaration for my internship.

- **Success:** A valid declaration is persisted as a new submission for the authenticated Student’s internship and becomes available for the assigned Teacher’s review.
- **Validation error:** Invalid stage/order, percentage, date, summary or other required values are rejected without partial persistence and with actionable feedback.
- **Forbidden:** A Student cannot submit progress for another Student’s internship; Teacher/Admin roles cannot submit as that Student.

#### STU-03 — Submit deliverable information or links

As a Student, I can include deliverable information or links with a progress declaration.

- **Success:** Each valid deliverable is persisted with the correct progress submission and internship; the Student and authorized Teacher can view it.
- **Validation error:** Invalid deliverable type/title/link or malformed list entries reject the submission without orphan deliverables.
- **Forbidden:** A Student cannot attach deliverables to another Student’s submission or alter another user’s deliverables.

#### STU-04 — View supervisor observations

As a Student, I can view observations and recommendations from my assigned supervisor.

- **Success:** The view shows supervisor-authored entries for the Student’s own internship, including their type and content.
- **Validation error:** An invalid/nonexistent internship identifier returns not found without returning another user’s observations.
- **Forbidden:** A Student cannot read another Student’s observations by changing an ID; an unassigned Teacher cannot read them.

## 3. Non-functional requirements

### NFR-01 — Technology and layers

The solution uses Spring Boot, Spring MVC, Spring Data JPA, Thymeleaf SSR, a REST API with request/response DTOs for Angular CSR, and layered controller/service/repository packages. Controllers must not bypass business services for domain persistence or authorization.

### NFR-02 — Authentication and authorization

The intended design uses one SSR login and password-change flow, role-based post-login routing, and the same backend session for SSR and CSR. Signed-out CSR requests return the user to the shared login entry point. Server-side role, ownership and assignment checks are authoritative. CSRF remains enabled for state-changing requests.

### NFR-03 — Persistence integrity

Operations that create or change related domain records must not leave partial state when validation or persistence fails. Schema creation/evolution must be reproducible and must not depend on Hibernate mutating a deployed schema at application startup.

### NFR-04 — Deployment

Backend, frontend and database deployment are documented and runnable with Docker and Docker Compose. A clean setup must not rely on undocumented manual network or schema preparation. Secrets must be supplied outside tracked source files; Docker volumes must not be removed as part of routine setup or rollback.

### NFR-05 — Testing

Persistence behavior is covered by tests using an isolated disposable database. Tests must not target `internship_db`; committing tests must be identified and isolated. Do not claim test results until the tests have actually run safely.

### NFR-06 — Collaboration evidence

GitHub collaboration is performed through branches and Pull Requests. Final project documentation must use real repository evidence and must not invent contributors, review activity or test outcomes.

### NFR-07 — Client consistency

The SSR Admin and CSR Teacher/Student surfaces implement the same subject-required behavior and enforce equivalent server-side permissions and domain validation. Language and RTL behavior must remain coherent across the shared entry point and both clients.

### NFR-08 — Entry point and role routing *(beyond the subject)*

Nginx is the single public entry point. After the shared login/password-change flow, users are routed to the client selected for their role. Deep links and API requests must retain the session and CSRF behavior needed by the selected client.

### NFR-09 — Localization and RTL *(approved existing behavior)*

Preserve French, English and Arabic in both clients. Arabic pages set RTL direction; changing language must remain coherent when navigation crosses between SSR and CSR. Existing light/dark theme and font-scale preferences are not new subject requirements and must not be expanded as part of this work.

### NFR-10 — GitHub workflow *(approved collaboration convention)*

Use one feature branch per task group and submit a Pull Request into `main`, reviewed by a teammate. Report actual branch/PR/review evidence only; do not invent collaboration history.

### NFR-11 — Modularity and object-oriented design

Keep the application modular and evolvable, separate responsibilities, and use coherent layers/packages and object-oriented design practices. Document the logical and physical decomposition and justify the selected architectural style.

### NFR-12 — Three-person collaboration

Plan the project for three students. The subject’s suggested responsibility split is: (1) Thymeleaf SSR pages, MVC controllers, forms and navigation; (2) REST controllers/DTOs and CSR interface/HTTP calls; (3) services/repositories, JPA entities/relationships, Docker integration and persistence tests. Actual contributors and assignments in the final report must be supported by GitHub evidence.

### NFR-13 — Submission and report deliverables

Submit the project source, a report of 15–20 pages excluding annexes, and a presentation video. The report covers all items in §1 and attaches explanatory comments to every included diagram. Report test results only when verified.

## 4. Out of scope

- Industrial supervisor workflows and role. Industrial-supervisor observations are explicitly out of scope.
- Search, pagination and export; these are not stated in the supplied subject requirements.
- Removing the REST API or shared services; the design explicitly retains them.
- Removing duplicate client screens before replacement functionality is implemented and approved.
- Admin-managed specialties, specialty requests, password reset/temporary-password workflows and theme/font features. Preserve adjacent security behavior, but do not expand these capabilities.
- Search, pagination and export; they are not required by the subject.

## 5. Items that go beyond the subject

Only the following approved scope extensions are retained:

- Admin internship lifecycle transitions (validate, reject, start, complete and cancel), while Admin uses SSR.
- Student internship create, edit and submit, while Student uses CSR.
- One Nginx entry point and one shared SSR login/password-change flow.

No other capability beyond the supplied subject and these three approved extensions is to be added. Existing specialty, password-reset, theme and other adjacent code may remain, but this work must not expand those features.

## 6. Open questions

1. The subject describes the three responsibility areas as a suggested distribution. Confirm the actual three students and allocation from the team; use placeholders until verified.
2. The code permits Students to view meetings for their own internship, but the subject does not explicitly require this. Keep only existing owner-scoped behavior; add no Student meeting feature.
3. Exact validation constraints for meetings and observations should follow existing DTO/service rules. If they conflict with subject details found later, flag the conflict before changing either.
4. The approved test strategy is a disposable PostgreSQL database. Confirm its exact provisioning approach before implementation; never use `internship_db`.

## 7. Subject traceability and source-check notes

The full subject was compared against this specification and plan. Its role workflows and core stack are covered. The following requirements were missing or incomplete in the earlier versions and have now been added: modular/evolvable architecture and object-oriented design; the three-person responsibility split; the report’s exact length and required sections/diagrams/commentary; and the presentation video. No conflict was found between the approved SSR/CSR design and the subject; the subject permits both SSR and CSR without prescribing role-to-client mapping.

The supplied read-only audit report was compared with source, without running the application or tests:

- **Contradicted:** The report’s claim that Teacher CSR lacks progress review, meeting create/edit/cancel and observation entry. `frontend/src/app/features/teacher/internships/teacher-internship-detail.ts` contains these forms/actions and calls the progress, meeting and observation API services. Its earlier parity matrix marks these CSR actions missing; that classification is stale/incorrect.
- **Contradicted:** The report’s Admin CSR transition classification as partial. `frontend/src/app/features/admin/internships/admin-internship-detail.ts` exposes validate, reject, start, complete and cancel and calls the API for each. This does not satisfy the design’s intended **Admin SSR** placement, but it is implemented in CSR.
- **Confirmed:** The report’s concern that the inspected SSR Admin internship detail lacks lifecycle action handling. `AdminWebController` exposes internship list/detail handlers but no transition POST handlers; the Admin SSR detail template is view-oriented.
- **Contradicted:** The report’s claim that Student CSR lacks progress declaration/history/deliverables and supervisor-observation views. `student-internship-detail.ts` loads and displays submissions, deliverables and teacher observations, and includes a progress form. This is implemented in code. The component spec mocks those API calls and tests internship submission; it does not establish that every progress/observation behavior is tested.
- **Confirmed:** Student SSR has progress declaration/history and supervisor observation views. Student SSR does not provide internship create/edit/submit screens; those exist in CSR and remain approved extra scope.
- **Contradicted:** The earlier parity matrix marked Student SSR internship create/edit as implemented. Source has Student SSR overview, progress and observation routes, but no internship create/edit/submit handlers or templates. Those internship workflows are in CSR and REST.
- **Confirmed:** Existing progress rules are: only VALIDATED or IN_PROGRESS internships are eligible, excluding COMPANY + INITIAL and COMPANY + PERFECTIONNEMENT combinations; actor must be the owning Student; percentage is optional and if present is 0–100; every attempt requires at least one new deliverable with type, nonblank title and URL, attached to the same internship; INITIAL has no stage prerequisite, MIDTERM requires the latest INITIAL attempt to be VALIDATED, FINAL requires the latest MIDTERM attempt to be VALIDATED; first attempt is allowed, later attempts only after that stage’s latest attempt is REJECTED. Only SUBMITTED attempts may receive a decision, only from the assigned academic supervisor; rejection requires a nonblank reason. Attempts are append-only.
- **Potential UI/backend mismatch, confirmed in source:** Angular Student detail displays the progress-declaration control without first checking internship eligibility or stage/retry prerequisites. The service remains authoritative and rejects invalid submissions. Phase 2 must plan UI alignment to the existing rules, not changes to those rules.
- **Confirmed:** The standalone application properties use `ddl-auto=update`, while app Compose uses `validate`; the project has migration SQL/docs but no Flyway/Liquibase dependency. Compose app setup requires an external network declaration.
- **Confirmed:** Admin CSR has local search/filter functionality in some lists, and Admin internship filtering/search is performed in memory. The report’s general statement that search is missing is too broad if read as saying no client has it. No server-side search or pagination was found.
- **Confirmed:** `subject.pdf` has four pages and extractable text was read from all four pages. See `plan.md` §9 for the full-subject comparison and identified corrections.
- **Still unverified:** The prior report’s suspected Nginx alias/deep-link issue requires runtime/container verification, which safety rules prohibit in this phase.

