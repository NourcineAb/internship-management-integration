BEGIN;

-- ---------------------------------------------------------------------------
-- 0. Protection contre les écritures concurrentes.
--    L'application doit être arrêtée avant ce point. Le verrou est pris dans
--    la même transaction que la migration, avant la garde de sécurité.
-- ---------------------------------------------------------------------------
LOCK TABLE app_users, companies, deliverables, internships, meetings, observations,
          progress_records, students, supervision_assignments, teachers
    IN ACCESS EXCLUSIVE MODE;

-- ---------------------------------------------------------------------------
-- 0b. Garde : la migration n'est autorisée que si les tables métier sont vides
--     (état vérifié lors de l'audit : 0 ligne dans les 10 tables).
-- ---------------------------------------------------------------------------
DO $$
BEGIN
    IF (SELECT count(*) FROM app_users) <> 0
       OR (SELECT count(*) FROM companies) <> 0
       OR (SELECT count(*) FROM deliverables) <> 0
       OR (SELECT count(*) FROM internships) <> 0
       OR (SELECT count(*) FROM meetings) <> 0
       OR (SELECT count(*) FROM observations) <> 0
       OR (SELECT count(*) FROM progress_records) <> 0
       OR (SELECT count(*) FROM students) <> 0
       OR (SELECT count(*) FROM supervision_assignments) <> 0
       OR (SELECT count(*) FROM teachers) <> 0 THEN
        RAISE EXCEPTION 'Migration refusée : au moins une table métier contient des lignes';
    END IF;
END $$;

-- ---------------------------------------------------------------------------
-- 1. app_users : mot de passe temporaire et vocabulaire des rôles
-- ---------------------------------------------------------------------------
ALTER TABLE app_users
    ADD COLUMN must_change_password boolean NOT NULL DEFAULT false;

ALTER TABLE app_users DROP CONSTRAINT app_users_role_check;
ALTER TABLE app_users ADD CONSTRAINT app_users_role_check
    CHECK (role IN ('PEDAGOGICAL_ADMIN', 'SUPERVISOR_TEACHER', 'STUDENT', 'INDUSTRIAL_SUPERVISOR'));

-- ---------------------------------------------------------------------------
-- 2. Séquences et tables référentielles manquantes
-- ---------------------------------------------------------------------------
CREATE SEQUENCE specialties_seq AS bigint START WITH 1 INCREMENT BY 50 NO MAXVALUE CACHE 1;

CREATE TABLE specialties (
    id bigint NOT NULL,
    code varchar(50) NOT NULL,
    name varchar(150) NOT NULL,
    description varchar(1000),
    active boolean NOT NULL,
    CONSTRAINT specialties_pkey PRIMARY KEY (id),
    CONSTRAINT uk_specialties_code UNIQUE (code),
    CONSTRAINT uk_specialties_name UNIQUE (name)
);

CREATE SEQUENCE industrial_supervisors_seq AS bigint START WITH 1 INCREMENT BY 50 NO MAXVALUE CACHE 1;

CREATE TABLE industrial_supervisors (
    id bigint NOT NULL,
    name varchar(150) NOT NULL,
    email varchar(255),
    phone varchar(30),
    position varchar(150),
    company_id bigint NOT NULL,
    user_id bigint NOT NULL,
    created_at timestamp with time zone,
    updated_at timestamp with time zone,
    CONSTRAINT industrial_supervisors_pkey PRIMARY KEY (id),
    CONSTRAINT uk_industrial_supervisors_user_id UNIQUE (user_id),
    CONSTRAINT fk_industrial_supervisors_company FOREIGN KEY (company_id) REFERENCES companies (id),
    CONSTRAINT fk_industrial_supervisors_user FOREIGN KEY (user_id) REFERENCES app_users (id)
);
CREATE INDEX idx_industrial_supervisors_company ON industrial_supervisors (company_id);
CREATE INDEX idx_industrial_supervisors_email ON industrial_supervisors (email);

CREATE SEQUENCE student_specialty_assignments_seq AS bigint START WITH 1 INCREMENT BY 50 NO MAXVALUE CACHE 1;

CREATE TABLE student_specialty_assignments (
    id bigint NOT NULL,
    student_id bigint NOT NULL,
    specialty_id bigint NOT NULL,
    academic_year integer NOT NULL,
    start_date date NOT NULL,
    end_date date,
    created_at timestamp with time zone,
    CONSTRAINT student_specialty_assignments_pkey PRIMARY KEY (id),
    CONSTRAINT fk_student_specialty_assignments_student FOREIGN KEY (student_id) REFERENCES students (user_id),
    CONSTRAINT fk_student_specialty_assignments_specialty FOREIGN KEY (specialty_id) REFERENCES specialties (id)
);
CREATE INDEX idx_student_specialty_assignments_student ON student_specialty_assignments (student_id);
CREATE INDEX idx_student_specialty_assignments_specialty ON student_specialty_assignments (specialty_id);

CREATE TABLE teacher_specialties (
    teacher_id bigint NOT NULL,
    specialty_id bigint NOT NULL,
    CONSTRAINT uk_teacher_specialties_teacher_specialty UNIQUE (teacher_id, specialty_id),
    CONSTRAINT fk_teacher_specialties_teacher FOREIGN KEY (teacher_id) REFERENCES teachers (user_id),
    CONSTRAINT fk_teacher_specialties_specialty FOREIGN KEY (specialty_id) REFERENCES specialties (id)
);

CREATE SEQUENCE internship_status_histories_seq AS bigint START WITH 1 INCREMENT BY 50 NO MAXVALUE CACHE 1;

CREATE TABLE internship_status_histories (
    id bigint NOT NULL,
    internship_id bigint NOT NULL,
    from_status varchar(30),
    to_status varchar(30) NOT NULL,
    event_type varchar(30) NOT NULL,
    reason varchar(2000),
    actor_user_id bigint,
    occurred_at timestamp with time zone NOT NULL,
    CONSTRAINT internship_status_histories_pkey PRIMARY KEY (id),
    CONSTRAINT fk_internship_status_histories_internship FOREIGN KEY (internship_id) REFERENCES internships (id),
    CONSTRAINT fk_internship_status_histories_actor FOREIGN KEY (actor_user_id) REFERENCES app_users (id),
    CONSTRAINT chk_internship_status_histories_from_status
        CHECK (from_status IN ('DRAFT','SUBMITTED','VALIDATED','IN_PROGRESS','COMPLETED','CANCELLED')),
    CONSTRAINT chk_internship_status_histories_to_status
        CHECK (to_status IN ('DRAFT','SUBMITTED','VALIDATED','IN_PROGRESS','COMPLETED','CANCELLED')),
    CONSTRAINT chk_internship_status_histories_event_type
        CHECK (event_type IN ('CREATE','SUBMIT','REJECT','VALIDATE','START','COMPLETE','CANCEL'))
);
CREATE INDEX idx_internship_status_histories_internship ON internship_status_histories (internship_id);
CREATE INDEX idx_internship_status_histories_occurred ON internship_status_histories (occurred_at);

CREATE SEQUENCE specialty_change_requests_seq AS bigint START WITH 1 INCREMENT BY 50 NO MAXVALUE CACHE 1;

CREATE TABLE specialty_change_requests (
    id bigint NOT NULL,
    student_id bigint NOT NULL,
    requested_specialty_id bigint NOT NULL,
    current_assignment_id bigint,
    academic_year integer NOT NULL,
    requested_effective_date date NOT NULL,
    reason varchar(2000) NOT NULL,
    status varchar(20) NOT NULL,
    submitted_at timestamp with time zone,
    decided_by_user_id bigint,
    decided_at timestamp with time zone,
    decision_comment varchar(2000),
    CONSTRAINT specialty_change_requests_pkey PRIMARY KEY (id),
    CONSTRAINT fk_specialty_change_requests_student FOREIGN KEY (student_id) REFERENCES students (user_id),
    CONSTRAINT fk_specialty_change_requests_specialty FOREIGN KEY (requested_specialty_id) REFERENCES specialties (id),
    CONSTRAINT fk_specialty_change_requests_assignment FOREIGN KEY (current_assignment_id) REFERENCES student_specialty_assignments (id),
    CONSTRAINT fk_specialty_change_requests_decided_by FOREIGN KEY (decided_by_user_id) REFERENCES app_users (id),
    CONSTRAINT chk_specialty_change_requests_status CHECK (status IN ('PENDING','APPROVED','REJECTED'))
);
CREATE INDEX idx_specialty_change_requests_student ON specialty_change_requests (student_id);
CREATE INDEX idx_specialty_change_requests_status ON specialty_change_requests (status);

-- ---------------------------------------------------------------------------
-- 3. internships : type, localisation, affectations et suppression du legacy
-- ---------------------------------------------------------------------------
ALTER TABLE internships
    ADD COLUMN type varchar(30) NOT NULL,
    ADD COLUMN location varchar(20) NOT NULL,
    ADD COLUMN student_specialty_assignment_id bigint NOT NULL,
    ADD COLUMN industrial_supervisor_id bigint;

ALTER TABLE internships ALTER COLUMN company_id DROP NOT NULL;

ALTER TABLE internships DROP COLUMN company_supervisor_name;
ALTER TABLE internships DROP COLUMN company_supervisor_email;
ALTER TABLE internships DROP COLUMN company_supervisor_phone;

ALTER TABLE internships ADD CONSTRAINT chk_internships_type
    CHECK (type IN ('INITIAL','PERFECTIONNEMENT','PFA','PFE'));
ALTER TABLE internships ADD CONSTRAINT chk_internships_location
    CHECK (location IN ('COMPANY','UNIVERSITY'));

ALTER TABLE internships ADD CONSTRAINT fk_internships_student_specialty_assignment
    FOREIGN KEY (student_specialty_assignment_id) REFERENCES student_specialty_assignments (id);
ALTER TABLE internships ADD CONSTRAINT fk_internships_industrial_supervisor
    FOREIGN KEY (industrial_supervisor_id) REFERENCES industrial_supervisors (id);

CREATE INDEX idx_internships_student_specialty_assignment ON internships (student_specialty_assignment_id);
CREATE INDEX idx_internships_industrial_supervisor ON internships (industrial_supervisor_id);
CREATE INDEX idx_internships_type_location ON internships (type, location);

-- ---------------------------------------------------------------------------
-- 4. progress_records -> progress_submissions
-- ---------------------------------------------------------------------------
ALTER SEQUENCE progress_records_seq RENAME TO progress_submissions_seq;
ALTER TABLE progress_records RENAME TO progress_submissions;

ALTER TABLE progress_submissions RENAME COLUMN validated_at TO decided_at;
ALTER TABLE progress_submissions RENAME COLUMN validated_by TO decided_by;

-- validator_comment est préexistante : conservée par le renommage de table, sans ajout.
ALTER TABLE progress_submissions
    ADD COLUMN attempt_number integer NOT NULL,
    ADD COLUMN submitted_by bigint NOT NULL,
    ADD COLUMN rejection_reason text,
    ADD COLUMN created_at timestamp with time zone;

ALTER TABLE progress_submissions ADD CONSTRAINT fk_progress_submissions_submitted_by
    FOREIGN KEY (submitted_by) REFERENCES app_users (id);

ALTER TABLE progress_submissions RENAME CONSTRAINT fkrib1ls1lvy9mocsdk2161aidl
    TO fk_progress_submissions_decided_by;
ALTER TABLE progress_submissions RENAME CONSTRAINT chk_progress_records_percentage
    TO chk_progress_submissions_percentage;
ALTER TABLE progress_submissions RENAME CONSTRAINT progress_records_stage_check
    TO progress_submissions_stage_check;
ALTER TABLE progress_submissions RENAME CONSTRAINT progress_records_status_check
    TO progress_submissions_status_check;

ALTER TABLE progress_submissions DROP CONSTRAINT uk_progress_records_internship_stage;
ALTER TABLE progress_submissions ADD CONSTRAINT uk_progress_submissions_internship_stage_attempt
    UNIQUE (internship_id, stage, attempt_number);
ALTER TABLE progress_submissions ADD CONSTRAINT chk_progress_submissions_attempt_number
    CHECK (attempt_number >= 1);

DROP INDEX IF EXISTS idx_progress_records_internship;
CREATE INDEX idx_progress_submissions_internship_stage ON progress_submissions (internship_id, stage);
CREATE INDEX idx_progress_submissions_submitted_by ON progress_submissions (submitted_by);

-- ---------------------------------------------------------------------------
-- 5. deliverables : la FK existante suit le renommage de colonne
-- ---------------------------------------------------------------------------
ALTER TABLE deliverables RENAME COLUMN progress_record_id TO progress_submission_id;
ALTER TABLE deliverables RENAME CONSTRAINT fkiqgnb7p8k4tfdwwn2jhb0slwx
    TO fk_deliverables_progress_submission;

-- ---------------------------------------------------------------------------
-- 6. Alignement des séquences préexistantes (tables vérifiées vides en étape 0)
-- ---------------------------------------------------------------------------
ALTER SEQUENCE app_users_seq RESTART WITH 1;
ALTER SEQUENCE companies_seq RESTART WITH 1;
ALTER SEQUENCE deliverables_seq RESTART WITH 1;
ALTER SEQUENCE internships_seq RESTART WITH 1;
ALTER SEQUENCE meetings_seq RESTART WITH 1;
ALTER SEQUENCE observations_seq RESTART WITH 1;
ALTER SEQUENCE progress_submissions_seq RESTART WITH 1;
ALTER SEQUENCE supervision_assignments_seq RESTART WITH 1;

COMMIT;
