-- Idempotent seed of application-level records related to the existing users,
-- students, teachers, companies, specialties and supervision assignments.
--
-- Properties:
--   * Idempotent: safe to run any number of times. Every INSERT uses
--     ON CONFLICT ... DO NOTHING, so a row that already exists is left
--     completely untouched; a missing row is added.
--   * Non-destructive: existing rows are NEVER modified or deleted. The only
--     DDL is a temporary PL/pgSQL helper function that is created and dropped
--     inside this transaction, leaving no persistent object behind.
--   * Forward-only sequences: the helper only advances a sequence when it is
--     behind the max(id) of its table; it never rewinds a healthy sequence.
--
-- Prerequisites (created earlier through the application, not by this script):
--   app_users 1..12, students, teachers, companies, specialties and
--   supervision_assignments. This script adds the "related" rows on top.
--
-- Industrial supervisor accounts are disabled placeholders (no usable password).

BEGIN;

-- ---------------------------------------------------------------------------
-- Helper: advance a sequence past the table's max(id) only if it is behind.
-- Forward-only, so re-running the seed never rewinds a healthy sequence.
-- ---------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION im_seed_advance_sequence(p_seq text, p_tbl text)
RETURNS void
LANGUAGE plpgsql
AS $$
DECLARE
    v_max  bigint;
    v_last bigint;
BEGIN
    EXECUTE format('SELECT COALESCE(max(id), 0) FROM %I', p_tbl) INTO v_max;
    IF v_max > 0 THEN
        EXECUTE format('SELECT last_value FROM %I', p_seq) INTO v_last;
        IF COALESCE(v_last, 0) < v_max THEN
            PERFORM setval(p_seq::regclass, v_max, true);
        END IF;
    END IF;
END;
$$;

-- 1. Specialty assignments for the two existing students (academic year 2027).
INSERT INTO student_specialty_assignments
    (id, student_id, specialty_id, academic_year, start_date, end_date, created_at)
VALUES
    (1, 2, 1, 2027, DATE '2026-09-01', DATE '2027-08-31', TIMESTAMPTZ '2026-09-01 08:00:00+00'),
    (2, 3, 1, 2027, DATE '2026-09-01', DATE '2027-08-31', TIMESTAMPTZ '2026-09-01 08:05:00+00')
ON CONFLICT (id) DO NOTHING;

-- 2. Teacher specialties, aligned with each existing teacher's department.
INSERT INTO teacher_specialties (teacher_id, specialty_id)
VALUES
    (4, 1),  -- Ahmed Trabelsi: Informatique -> INFO
    (5, 1),  -- Sami Ben Amor: Informatique et IA -> INFO
    (6, 1),  -- Amel Trabelsi: G&eacute;nie logiciel -> INFO
    (7, 1),  -- Hatem Gharbi: R&eacute;seaux et T&eacute;l&eacute;communications -> INFO
    (8, 1),  -- Mariem Kammoun: Business Intelligence et Data Science -> INFO
    (9, 2),  -- Nizar Mansouri: G&eacute;nie &eacute;lectrique et Automatique -> INDUS
    (10, 2), -- Sarra Ayari: G&eacute;nie m&eacute;canique -> INDUS
    (11, 2), -- Karim Jaziri: G&eacute;nie civil et Construction -> INDUS
    (12, 2)  -- Ines Chaabane: Math&eacute;matiques appliqu&eacute;es et Statistiques -> INDUS
ON CONFLICT (teacher_id, specialty_id) DO NOTHING;

-- 3. Industrial supervisor accounts (disabled, unusable password) linked to existing companies.
INSERT INTO app_users
    (id, created_at, email, enabled, first_name, last_name, password_hash, role, updated_at, must_change_password)
VALUES
    (13, TIMESTAMPTZ '2026-09-01 09:00:00+00', 'contact.techvision@example.com', false,
     'Karim', 'Ben Salah', '!', 'INDUSTRIAL_SUPERVISOR', TIMESTAMPTZ '2026-09-01 09:00:00+00', true),
    (14, TIMESTAMPTZ '2026-09-01 09:05:00+00', 'contact.electrotech@example.com', false,
     'Leila', 'Hamdi', '!', 'INDUSTRIAL_SUPERVISOR', TIMESTAMPTZ '2026-09-01 09:05:00+00', true),
    (15, TIMESTAMPTZ '2026-09-01 09:10:00+00', 'contact.financeplus@example.com', false,
     'Omar', 'Khelifi', '!', 'INDUSTRIAL_SUPERVISOR', TIMESTAMPTZ '2026-09-01 09:10:00+00', true)
ON CONFLICT (id) DO NOTHING;

INSERT INTO industrial_supervisors
    (id, name, email, phone, position, company_id, user_id, created_at, updated_at)
VALUES
    (1, 'Karim Ben Salah', 'contact.techvision@example.com', '+216 74 000 101',
     'Ingénieur logiciel', 1, 13, TIMESTAMPTZ '2026-09-01 09:00:00+00', TIMESTAMPTZ '2026-09-01 09:00:00+00'),
    (2, 'Leila Hamdi', 'contact.electrotech@example.com', '+216 73 000 202',
     'Responsable production', 2, 14, TIMESTAMPTZ '2026-09-01 09:05:00+00', TIMESTAMPTZ '2026-09-01 09:05:00+00'),
    (3, 'Omar Khelifi', 'contact.financeplus@example.com', '+216 71 000 303',
     'Consultant senior', 3, 15, TIMESTAMPTZ '2026-09-01 09:10:00+00', TIMESTAMPTZ '2026-09-01 09:10:00+00')
ON CONFLICT (id) DO NOTHING;

-- 4. Internships covering all valid type/location/supervision matrix cases used by the app.
INSERT INTO internships
    (id, created_at, description, end_date, start_date, status, title, updated_at,
     company_id, student_id, supervision_id, type, location,
     student_specialty_assignment_id, industrial_supervisor_id)
VALUES
    (1, TIMESTAMPTZ '2026-09-01 09:00:00+00',
     'Conception et développement d''une plateforme web de gestion des stages en entreprise.',
     DATE '2027-02-28', DATE '2026-09-15', 'IN_PROGRESS',
     'Développement d''une plateforme web de gestion des stages',
     TIMESTAMPTZ '2026-12-12 09:00:00+00',
     1, 2, 1, 'PFE', 'COMPANY', 1, 1),
    (2, TIMESTAMPTZ '2026-12-01 09:00:00+00',
     'Projet de perfectionnement en modélisation et analyse de données au sein de l''IIT.',
     DATE '2027-06-30', DATE '2027-04-01', 'DRAFT',
     'Perfectionnement en modélisation et analyse de données',
     TIMESTAMPTZ '2026-12-01 09:00:00+00',
     NULL, 2, 1, 'PERFECTIONNEMENT', 'UNIVERSITY', 1, NULL),
    (3, TIMESTAMPTZ '2026-09-20 09:00:00+00',
     'Stage PFA consacré à la digitalisation du reporting financier et au suivi budgétaire.',
     DATE '2027-01-31', DATE '2026-10-01', 'IN_PROGRESS',
     'Digitalisation du reporting financier',
     TIMESTAMPTZ '2026-12-16 09:00:00+00',
     3, 3, 2, 'PFA', 'COMPANY', 2, 3),
    (4, TIMESTAMPTZ '2026-12-10 09:00:00+00',
     'Stage d''initiation à la recherche appliquée en informatique.',
     DATE '2027-07-31', DATE '2027-03-01', 'SUBMITTED',
     'Initiation à la recherche appliquée en informatique',
     TIMESTAMPTZ '2026-12-15 10:00:00+00',
     NULL, 3, 2, 'INITIAL', 'UNIVERSITY', 2, NULL),
    (5, TIMESTAMPTZ '2026-11-10 09:00:00+00',
     'Initiation en entreprise aux systèmes embarqués et à la maintenance électronique.',
     DATE '2027-06-30', DATE '2027-03-15', 'VALIDATED',
     'Initiation aux systèmes embarqués',
     TIMESTAMPTZ '2026-11-20 09:00:00+00',
     2, 2, NULL, 'INITIAL', 'COMPANY', 1, 2)
ON CONFLICT (id) DO NOTHING;

-- 5. Status history for each internship, consistent with its current status and actors.
INSERT INTO internship_status_histories
    (id, internship_id, from_status, to_status, event_type, reason, actor_user_id, occurred_at)
VALUES
    (1, 1, NULL, 'DRAFT', 'CREATE', NULL, 2, TIMESTAMPTZ '2026-09-01 09:00:00+00'),
    (2, 1, 'DRAFT', 'SUBMITTED', 'SUBMIT', NULL, 2, TIMESTAMPTZ '2026-09-02 10:00:00+00'),
    (3, 1, 'SUBMITTED', 'VALIDATED', 'VALIDATE', NULL, 1, TIMESTAMPTZ '2026-09-05 11:00:00+00'),
    (4, 1, 'VALIDATED', 'IN_PROGRESS', 'START', NULL, 1, TIMESTAMPTZ '2026-09-15 08:00:00+00'),
    (5, 2, NULL, 'DRAFT', 'CREATE', NULL, 2, TIMESTAMPTZ '2026-12-01 09:00:00+00'),
    (6, 3, NULL, 'DRAFT', 'CREATE', NULL, 3, TIMESTAMPTZ '2026-09-20 09:00:00+00'),
    (7, 3, 'DRAFT', 'SUBMITTED', 'SUBMIT', NULL, 3, TIMESTAMPTZ '2026-09-22 10:00:00+00'),
    (8, 3, 'SUBMITTED', 'VALIDATED', 'VALIDATE', NULL, 1, TIMESTAMPTZ '2026-09-25 11:00:00+00'),
    (9, 3, 'VALIDATED', 'IN_PROGRESS', 'START', NULL, 1, TIMESTAMPTZ '2026-10-01 08:00:00+00'),
    (10, 4, NULL, 'DRAFT', 'CREATE', NULL, 3, TIMESTAMPTZ '2026-12-10 09:00:00+00'),
    (11, 4, 'DRAFT', 'SUBMITTED', 'SUBMIT', NULL, 3, TIMESTAMPTZ '2026-12-15 10:00:00+00'),
    (12, 5, NULL, 'DRAFT', 'CREATE', NULL, 2, TIMESTAMPTZ '2026-11-10 09:00:00+00'),
    (13, 5, 'DRAFT', 'SUBMITTED', 'SUBMIT', NULL, 2, TIMESTAMPTZ '2026-11-12 10:00:00+00'),
    (14, 5, 'SUBMITTED', 'VALIDATED', 'VALIDATE', NULL, 1, TIMESTAMPTZ '2026-11-20 09:00:00+00')
ON CONFLICT (id) DO NOTHING;

-- 6. Progress submissions for the two IN_PROGRESS internships.
INSERT INTO progress_submissions
    (id, summary, progress_percentage, reported_at, submitted_at, decided_at, decided_by,
     validator_comment, rejection_reason, submitted_by, stage, status,
     internship_id, attempt_number, created_at)
VALUES
    (1, 'Cadrage du projet, analyse des besoins et maquettes validées avec l''entreprise.',
     100, DATE '2026-10-15', TIMESTAMPTZ '2026-10-20 10:00:00+00', TIMESTAMPTZ '2026-10-25 14:00:00+00',
     4, 'Bon cadrage et planning réaliste. Poursuivre le développement.', NULL, 2,
     'INITIAL', 'VALIDATED', 1, 1, TIMESTAMPTZ '2026-10-20 10:00:00+00'),
    (2, 'Développement des modules de gestion des stages et des affectations.',
     60, DATE '2026-12-10', TIMESTAMPTZ '2026-12-12 09:00:00+00', NULL,
     NULL, NULL, NULL, 2,
     'MIDTERM', 'SUBMITTED', 1, 1, TIMESTAMPTZ '2026-12-12 09:00:00+00'),
    (3, 'Analyse des processus financiers et première version du tableau de bord.',
     100, DATE '2026-11-01', TIMESTAMPTZ '2026-11-02 10:00:00+00', TIMESTAMPTZ '2026-11-06 14:00:00+00',
     5, 'Travail sérieux et bien documenté.', NULL, 3,
     'INITIAL', 'VALIDATED', 3, 1, TIMESTAMPTZ '2026-11-02 10:00:00+00'),
    (4, 'Première version du rapport intermédiaire et des indicateurs de suivi.',
     40, DATE '2026-12-01', TIMESTAMPTZ '2026-12-02 10:00:00+00', TIMESTAMPTZ '2026-12-05 16:00:00+00',
     5, NULL, 'Le rapport intermédiaire manque de détails sur les indicateurs et les tests.', 3,
     'MIDTERM', 'REJECTED', 3, 1, TIMESTAMPTZ '2026-12-02 10:00:00+00'),
    (5, 'Rapport intermédiaire complété avec la description des indicateurs et des tests.',
     55, DATE '2026-12-15', TIMESTAMPTZ '2026-12-16 09:00:00+00', NULL,
     NULL, NULL, NULL, 3,
     'MIDTERM', 'SUBMITTED', 3, 2, TIMESTAMPTZ '2026-12-16 09:00:00+00')
ON CONFLICT (id) DO NOTHING;

-- 7. Deliverables attached to internships and (when relevant) to progress submissions.
INSERT INTO deliverables
    (id, notes, submitted_at, title, type, url, internship_id, progress_submission_id)
VALUES
    (1, 'Convention signée par l''entreprise et l''école.',
     TIMESTAMPTZ '2026-09-18 10:00:00+00', 'Convention de stage signée', 'CONTRACT',
     'https://drive.example.test/techvision/convention-ameni.pdf', 1, NULL),
    (2, 'Rapport de cadrage validé avec le tuteur.',
     TIMESTAMPTZ '2026-10-20 09:30:00+00', 'Rapport de cadrage', 'REPORT',
     'https://drive.example.test/techvision/rapport-cadrage.pdf', 1, 1),
    (3, 'Feuille de temps du mois d''octobre.',
     TIMESTAMPTZ '2026-10-31 16:00:00+00', 'Feuille de temps - octobre 2026', 'TIMESHEET',
     'https://drive.example.test/techvision/timesheet-2026-10.pdf', 1, 1),
    (4, 'Version intermédiaire du rapport de stage.',
     TIMESTAMPTZ '2026-12-12 08:45:00+00', 'Rapport intermédiaire', 'REPORT',
     'https://drive.example.test/techvision/rapport-intermediaire.pdf', 1, 2),
    (5, 'Convention signée avec FinancePlus Consulting.',
     TIMESTAMPTZ '2026-10-05 10:00:00+00', 'Convention de stage signée', 'CONTRACT',
     'https://drive.example.test/financeplus/convention-nourcine.pdf', 3, NULL),
    (6, 'Première version rejetée par le tuteur académique.',
     TIMESTAMPTZ '2026-12-02 09:30:00+00', 'Rapport intermédiaire v1', 'REPORT',
     'https://drive.example.test/financeplus/rapport-intermediaire-v1.pdf', 3, 4),
    (7, 'Version corrigée du rapport intermédiaire.',
     TIMESTAMPTZ '2026-12-16 08:45:00+00', 'Rapport intermédiaire v2', 'REPORT',
     'https://drive.example.test/financeplus/rapport-intermediaire-v2.pdf', 3, 5)
ON CONFLICT (id) DO NOTHING;

-- 8. Meetings organized by the academic supervisors of the existing students.
INSERT INTO meetings
    (id, agenda, created_at, duration_minutes, location_or_link, mode, scheduled_at,
     status, updated_at, internship_id, organizer_id)
VALUES
    (1, 'Point d''avancement mi-parcours et revue du rapport intermédiaire.',
     TIMESTAMPTZ '2026-12-15 09:00:00+00', 45, 'https://meet.example.test/ameni-suivi', 'VIDEO',
     TIMESTAMP '2027-01-15 10:00:00', 'PLANNED', TIMESTAMPTZ '2026-12-15 09:00:00+00', 1, 4),
    (2, 'Validation du cadrage et des maquettes du projet.',
     TIMESTAMPTZ '2026-10-20 11:00:00+00', 30, 'Bureau 204, IIT', 'IN_PERSON',
     TIMESTAMP '2026-10-24 10:00:00', 'COMPLETED', TIMESTAMPTZ '2026-10-24 10:45:00+00', 1, 4),
    (3, 'Revue du rapport intermédiaire et des indicateurs de suivi.',
     TIMESTAMPTZ '2026-11-30 09:00:00+00', 45, 'https://meet.example.test/nourcine-pfa', 'VIDEO',
     TIMESTAMP '2026-12-04 14:00:00', 'COMPLETED', TIMESTAMPTZ '2026-12-04 14:45:00+00', 3, 5),
    (4, 'Suivi exceptionnel de l''avancement du stage PFA.',
     TIMESTAMPTZ '2026-12-17 10:00:00+00', 30, '+216 71 000 404', 'PHONE',
     TIMESTAMP '2026-12-20 09:00:00', 'CANCELLED', TIMESTAMPTZ '2026-12-19 17:00:00+00', 3, 5)
ON CONFLICT (id) DO NOTHING;

-- 9. Observations from academic and industrial supervisors.
INSERT INTO observations
    (id, content, created_at, type, author_id, internship_id, meeting_id)
VALUES
    (1, 'Le cadrage est clair et les maquettes sont validées. Continuer sur ce rythme.',
     TIMESTAMPTZ '2026-10-24 10:30:00+00', 'FEEDBACK', 4, 1, 2),
    (2, 'Penser à documenter les tests automatisés et les choix d''architecture.',
     TIMESTAMPTZ '2026-11-10 09:00:00+00', 'RECOMMENDATION', 4, 1, NULL),
    (3, 'Bonne intégration dans l''équipe et autonomie appréciée sur les développements.',
     TIMESTAMPTZ '2026-11-18 15:00:00+00', 'OBSERVATION', 13, 1, NULL),
    (4, 'Premier retour sur le rapport intermédiaire : préciser les indicateurs et les tests.',
     TIMESTAMPTZ '2026-12-04 14:40:00+00', 'FEEDBACK', 5, 3, 3),
    (5, 'Compléter la description des indicateurs de suivi et joindre les résultats des tests.',
     TIMESTAMPTZ '2026-12-05 16:00:00+00', 'RECOMMENDATION', 5, 3, NULL),
    (6, 'Très bonne autonomie et communication régulière avec l''équipe financière.',
     TIMESTAMPTZ '2026-11-20 11:00:00+00', 'OBSERVATION', 14, 3, NULL)
ON CONFLICT (id) DO NOTHING;

-- 10. One pending specialty change request for an existing student.
INSERT INTO specialty_change_requests
    (id, student_id, requested_specialty_id, current_assignment_id, academic_year,
     requested_effective_date, reason, status, submitted_at,
     decided_by_user_id, decided_at, decision_comment)
VALUES
    (1, 3, 2, 2, 2027, DATE '2027-09-01',
     'Souhaite se spécialiser en génie industriel pour son parcours professionnel.',
     'PENDING', TIMESTAMPTZ '2026-12-10 10:00:00+00', NULL, NULL, NULL)
ON CONFLICT (id) DO NOTHING;

-- Keep Hibernate sequence generators ahead of the seeded explicit ids
-- (forward-only; a healthy sequence is left as-is).
SELECT im_seed_advance_sequence('student_specialty_assignments_seq', 'student_specialty_assignments');
SELECT im_seed_advance_sequence('industrial_supervisors_seq', 'industrial_supervisors');
SELECT im_seed_advance_sequence('internships_seq', 'internships');
SELECT im_seed_advance_sequence('internship_status_histories_seq', 'internship_status_histories');
SELECT im_seed_advance_sequence('progress_submissions_seq', 'progress_submissions');
SELECT im_seed_advance_sequence('deliverables_seq', 'deliverables');
SELECT im_seed_advance_sequence('meetings_seq', 'meetings');
SELECT im_seed_advance_sequence('observations_seq', 'observations');
SELECT im_seed_advance_sequence('specialty_change_requests_seq', 'specialty_change_requests');

DROP FUNCTION im_seed_advance_sequence(text, text);

COMMIT;
