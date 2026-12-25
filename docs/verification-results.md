# Internship-Management — Verification Results

## Summary

- **Branch:** `work/working-application` (local only, not pushed)
- **Final commit:** `f7484ba` (login redesign + UI labels)
- **Verified via:** Playwright-core (system Chrome) on disposable stack `internship-verify` at `http://localhost:18081`
- **E2E workflow audit:** 27/27 PASS (`tmp-workflow.mjs`)
- **Per-role page audit:** 0 findings, 0 unexpected console errors, 0 unexpected failed requests, 44 screenshots (`tmp-audit-final.mjs`)
- **i18n/theme/font persistence audit:** 12/12 PASS (`tmp-i18n-persist.mjs`)
- **Seed verification:** idempotent (run #1 adds rows; run #2 is a no-op; base rows untouched)

## Results table

| Feature | Admin (SSR) | Teacher (CSR) | Student (CSR) | Proof |
|---       |
|---|---|---|---|---|
| Single login (Spring Security) | PASS | PASS | PASS | `ssr-login-desktop-{fr,en,ar}.png`, `ssr-login-mobile-{fr,ar}.png` |
| Forced temp-password change gate | PASS | PASS | PASS | accounts with `must_change_password=true` |
| Admin dashboard (SSR) | PASS | n/a | n/a | `ssr-admin-dashboard-{fr,en,ar,mobile-fr,mobile-ar}.png` |
| Admin internships list/detail | PASS | n/a | n/a | `ssr-admin-internships{,-mobile-ar}.png`, `ssr-admin-internship-detail.png` |
| Admin students/teachers/companies/assignments | PASS | n/a | n/a | `ssr-admin-students{,-new}.png`, `ssr-admin-teachers{,-new}.png`, `ssr-admin-companies{,-new}.png`, `ssr-admin-assignments.png` |
| Industrial "account unavailable" page | PASS | n/a | n/a | `ssr-account-industrial-unavailable-{fr,ar}.png` |
| Topbar search (role-scoped) | n/a (no SSR search) | PASS | PASS | `tmp-search-check.mjs` + workflow check "topbar search TechVision shows hits" |
| No notification bell + orange dot | PASS (no bell) | PASS (0 matches) | PASS (0 matches) | workflow checks "no notification bell" |
| Language switch FR/EN/AR (incl. login) | PASS | PASS | PASS | `audit-screenshots/login-redesign/login-{fr,en,ar}-desktop.png`, `audit-screenshots/login-redesign/login-{fr,ar}-mobile.png`, `csr-student-dashboard-{fr,en,ar}.png`, `csr-teacher-dashboard-{fr,en,ar}.png` |
| RTL layout (AR) | PASS | PASS | PASS | `csr-student-dashboard-ar.png`, `ssr-admin-dashboard-ar.png`, `audit-screenshots/login-redesign/login-ar-desktop.png` |
| Language persistence via cookie/localStorage | PASS | PASS | PASS | `tmp-i18n-persist.mjs` 12/12 |
| A−/A/A+ font scale | PASS | PASS | PASS | workflow "font scale A+ applies + persists (1.1)" |
| Dark mode | PASS | PASS | PASS | workflow "dark mode applies + persists" |
| Theme/font shared SSR↔CSR | PASS | PASS | PASS | `tmp-i18n-persist.mjs` checks 2–4 |
| Locale dates (FR/EN/AR) | PASS | PASS | PASS | workflow "FR dates", "AR dates ar-MA" |
| Teacher dashboard/students/internships/detail | n/a | PASS | n/a | `csr-teacher-dashboard-{fr,en,ar}.png`, `csr-teacher-students-fr.png`, `csr-teacher-internships-fr.png`, `csr-teacher-internship-detail-fr.png` |
| Student dashboard/internships/new/detail | n/a | n/a | PASS | `csr-student-dashboard-fr.png`, `csr-student-internships-fr.png`, `csr-student-internships-new-fr.png`, `csr-student-internship-detail-fr.png` |
| "Déclarer une progression" (declare progress) | n/a | PASS (validate) | PASS (submit) | workflow "progress button visible" + "declare progress (submit declaration)" + "validate progress" |
| 404 error state (CSR) | n/a | PASS | PASS | `csr-teacher-internship-error-state.png`, `csr-student-internship-error-state.png` |
| Mobile responsive | PASS | PASS | PASS | `*-mobile-{fr,ar}.png` screenshots |
| DB seed (Nourcine + Ameni) | n/a | n/a | n/a | `docs/database/seed_related_data.sql` (idempotent, verified) |
| Status labels translated in SSR/CSR | PASS | PASS | PASS | `src/main/resources/properties/messages_*.properties` (ui.label.*), `frontend/src/app/shared/models/labels.ts` |

## Evidence artifacts

- `audit-screenshots/workflow/` — 27-check e2e (screenshot per step + `workflow-summary.json` all PASS)
- `audit-screenshots/after-final/` — 44 screenshots + `audit-summary.json` (0 findings)
- `audit-screenshots/login-redesign/` — 9 screenshots (login page FR/EN/AR desktop/mobile, wrong password, logout)
- `tmp-workflow.mjs`, `tmp-audit-final.mjs`, `tmp-i18n-persist.mjs` — committed tests
- `tmp-search-check.mjs` — API search scoping probe (teacher sees internships 1+52 and company TechVision)

## How to run

### Disposable test stack (browser tests)
```powershell
cd C:\Projets\internship-management\internship-management
$env:DB_PASSWORD='test123'
docker compose -p internship-verify -f compose.disposable.yaml up -d --build
# accounts: admin.test@example.invalid, teacher.test@example.invalid, student1.test@example.invalid, student2.test@example.invalid, industrial.test@example.invalid, password TestPass123!
node tmp-workflow.mjs            # 27/27
node tmp-audit-final.mjs         # 44 screenshots, 0 findings
node tmp-i18n-persist.mjs        # 12/12
```

### User stack (production data)
```powershell
cd C:\Projets\internship-management\internship-management
$env:DB_PASSWORD='internship_pass'
docker compose -f compose.yaml up -d
# app: http://localhost:8080 (backend) / http://localhost:8081 (frontend)
# DB: 127.0.0.1:5433, user internship_user, db internship_db
```

### Re-running the idempotent seed
```powershell
docker cp docs/database/seed_related_data.sql internship-postgres:/tmp/seed.sql
docker exec internship-postgres psql -U internship_user -d internship_db -v ON_ERROR_STOP=1 -f /tmp/seed.sql
# Safe to run any number of times. Existing rows are never modified or deleted.
```

### Restore from backup
```powershell
# Latest backup: backups/internship_db-20261224-204426.sql (105 KB)
docker exec -i internship-postgres psql -U internship_user -d internship_db < backups/internship_db-20261224-204426.sql
```