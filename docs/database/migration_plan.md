# Plan de migration officiel — `internship_db`

## Objet

Aligner le schéma de l'unique base de données du projet (`internship_db`, PostgreSQL 17 sur `localhost:5433`) sur les 15 entités JPA, les 2 classes `@Embeddable` et les 13 enums actuellement présents dans `src/main/java/com/iit/internship/entity/`.

Ce document est **préparatoire et non exécuté** : le SQL ci-dessous n'a pas été exécuté, aucune connexion à la base n'a été faite pendant sa rédaction, aucun fichier existant n'a été modifié, et la migration reste **en attente d'autorisation humaine**.

---

## 1. Sources et conventions de traduction JPA → SQL

| Java / annotation | SQL retenu |
|---|---|
| `Long` + `@GeneratedValue(SEQUENCE)` | `bigint` + séquence dédiée, `INCREMENT BY 50` (`allocationSize = 50`) |
| `String` + `length = n` | `varchar(n)` |
| `String` sans `length` | `varchar(255)` |
| `columnDefinition = "text"` | `text` |
| `boolean` / `Boolean` | `boolean` |
| `Integer` | `integer` |
| `Instant` | `timestamp with time zone` |
| `LocalDate` | `date` |
| `LocalDateTime` | `timestamp without time zone` |
| `@Enumerated(EnumType.STRING)` + `length = n` | `varchar(n)` ; le CHECK de domaine est conservé par décision D1, sans être une exigence du mapping |
| `@Column(nullable = false)` | `NOT NULL` |
| `@Column(updatable = false)` | aucune contrainte SQL supplémentaire (géré par Hibernate) |
| `@CreationTimestamp` / `@UpdateTimestamp` | colonne `timestamp with time zone` nullable sauf `nullable = false` explicite |
| `@UniqueConstraint` | `UNIQUE` nommée |
| `@Index` | index B-tree nommé |
| `@CheckConstraint` | CHECK nommée, expression reprise à l'identique ; pour `progress_percentage`, `BETWEEN 0 AND 100` et `>= 0 AND <= 100` sont sémantiquement équivalents (l'expression réellement stockée est la seconde) |
| `@JoinColumn(nullable = false)` | `bigint NOT NULL` + FK |
| `@JoinTable` | table de jointure avec deux FK et l'UNIQUE composite explicitement déclaré ; aucune PK composite n'est ajoutée (décision D4) |
| Initialiseur Java (`= true`, `= PENDING`) | valeur posée par Hibernate ; aucun défaut SQL ajouté (décision D2), sauf `columnDefinition` explicite de `must_change_password` |

---

## 2. Inventaire exact des différences

### 2.1 Tables

| Table attendue | Origine | État réel | Action |
|---|---|---|---|
| `app_users` | `@Entity User` | présente | ajout de colonne + CHECK |
| `companies` | `@Entity Company` | présente, conforme | aucune |
| `deliverables` | `@Entity Deliverable` | présente | renommage d'une colonne |
| `internships` | `@Entity Internship` | présente, incomplète | 4 colonnes à ajouter, 3 à supprimer, nullabilité à corriger |
| `meetings` | `@Entity Meeting` | présente, conforme | aucune |
| `observations` | `@Entity Observation` | présente, conforme | aucune |
| `progress_submissions` | `@Entity ProgressSubmission` | absente ; `progress_records` à la place, avec `validator_comment` déjà présente | renommage + complétion ; `validator_comment` est conservée après le renommage de table, sans ajout ni suppression |
| `specialties` | `@Entity Specialty` | absente | création |
| `teacher_specialties` | `@JoinTable` de `Teacher` | absente | création |
| `student_specialty_assignments` | `@Entity` | absente | création |
| `specialty_change_requests` | `@Entity` | absente | création |
| `internship_status_histories` | `@Entity` | absente | création |
| `industrial_supervisors` | `@Entity` | absente | création |
| `students` | `@Entity Student` | présente, conforme | aucune |
| `supervision_assignments` | `@Entity` | présente, conforme | aucune |
| `teachers` | `@Entity Teacher` | présente, conforme | aucune |

### 2.2 Colonnes

| Table | Attendu | Réel | Écart |
|---|---|---|---|
| `app_users` | `must_change_password boolean NOT NULL DEFAULT false` | absent | à ajouter |
| `internships` | `type varchar(30) NOT NULL` | absent | à ajouter |
| `internships` | `location varchar(20) NOT NULL` | absent | à ajouter |
| `internships` | `student_specialty_assignment_id bigint NOT NULL` | absent | à ajouter |
| `internships` | `industrial_supervisor_id bigint` | absent | à ajouter |
| `internships.company_id` | nullable | `NOT NULL` | `DROP NOT NULL` |
| `internships` | — | `company_supervisor_name varchar(150)`, `company_supervisor_email varchar(255)`, `company_supervisor_phone varchar(30)` | colonnes historiques à supprimer |
| `deliverables` | `progress_submission_id bigint` | `progress_record_id bigint` | à renommer |
| `progress_submissions` | `attempt_number integer NOT NULL` | absent | à ajouter |
| `progress_submissions` | `submitted_by bigint NOT NULL` | absent | à ajouter |
| `progress_submissions` | `validator_comment text` | préexistante dans `progress_records` : `text`, nullable, sans défaut | conservée par le renommage de table ; aucun `ADD COLUMN` ni `DROP COLUMN` |
| `progress_submissions` | `rejection_reason text` | absent | à ajouter |
| `progress_submissions` | `created_at timestamptz` | absent | à ajouter |
| `progress_submissions` | `decided_at timestamptz` | `validated_at` | à renommer |
| `progress_submissions` | `decided_by bigint` | `validated_by` | à renommer |

Toutes les autres colonnes présentes dans les 10 tables actuelles correspondent exactement en nom, type, longueur, nullabilité et défaut (les colonnes `created_at`/`updated_at` n'ont pas de défaut SQL, ce qui est cohérent avec `@CreationTimestamp`/`@UpdateTimestamp`).

### 2.3 Contraintes, index et séquences

| Élément | Attendu | Réel | Action |
|---|---|---|---|
| `app_users_role_check` | 4 valeurs dont `INDUSTRIAL_SUPERVISOR` | 3 valeurs | recreate |
| `uk_progress_records_internship_stage` | — | `(internship_id, stage)` | suppression |
| `uk_progress_submissions_internship_stage_attempt` | `(internship_id, stage, attempt_number)` | absent | création |
| `chk_progress_submissions_attempt_number` | `attempt_number >= 1` | absent | création |
| `chk_progress_submissions_percentage` | `progress_percentage BETWEEN 0 AND 100` (JPA) | `chk_progress_records_percentage`, définie comme `progress_percentage >= 0 AND progress_percentage <= 100` | renommage ; expressions sémantiquement équivalentes, aucun changement d'expression |
| `idx_progress_records_internship` | — | `(internship_id)` | suppression |
| `idx_progress_submissions_internship_stage` | `(internship_id, stage)` | absent | création |
| `idx_progress_submissions_submitted_by` | `(submitted_by)` | absent | création |
| `uk_industrial_supervisors_user_id` | `(user_id)` | absent | création avec la table |
| `uk_specialties_code`, `uk_specialties_name` | `(code)`, `(name)` | absentes | création avec la table |
| `uk_teacher_specialties_teacher_specialty` | `(teacher_id, specialty_id)` | absente | création avec la table |
| `idx_internships_student_specialty_assignment` | `(student_specialty_assignment_id)` | absent | création |
| `idx_internships_industrial_supervisor` | `(industrial_supervisor_id)` | absent | création |
| `idx_internships_type_location` | `(type, location)` | absent | création |
| Noms des contraintes d'association | seuls les noms d'UNIQUE, d'INDEX et de CHECK déclarés dans les annotations sont imposés ; les noms de FK générés par Hibernate ne le sont pas | noms générés pour les FK historiques | les noms `fk_*` du script sont des noms explicites choisis pour la migration ; les anciens noms générés doivent être re-vérifiés avant exécution |
| `chk_internships_dates`, `chk_meetings_duration` | présentes | conformes | conservation |
| CHECK d'enum historiques (`internships_status_check`, `deliverables_type_check`, `meetings_mode_check`, `meetings_status_check`, `observations_type_check`, `teachers_title_check`) | conformes aux enums | présentes | conservation |
| CHECK d'enum de `progress_records` (`stage`, `status`) | conformes aux enums | présentes | renommage avec la table |
| Séquences | 13 générateurs `@SequenceGenerator` distincts | 8 séquences présentes | 5 créations + 1 renommage = 13 séquences après migration |
| `progress_records_seq` | — | présente, jamais utilisée | renommage en `progress_submissions_seq` |
| Séquences existantes | `INCREMENT BY 50`, `last_value` vide | conformes à `allocationSize = 50` | `RESTART WITH 1` appliqué par le script (non exigé par JPA, mais cohérent avec l'état vide audité) |

---

## 3. Dépendances et ordre d'exécution

1. Arrêt de l'application (aucune écriture concurrentielle), puis sauvegarde et vérification d'intégrité du dump (§ 4.1).
2. Ouverture d'une transaction unique, verrouillage `ACCESS EXCLUSIVE` des 10 tables présentes, puis garde de sécurité (tables vides).
3. `app_users` : colonne et CHECK de rôle.
4. Création des séquences et tables **référentielles**, dans cet ordre : `specialties`, `industrial_supervisors`, `student_specialty_assignments`, `teacher_specialties`, `internship_status_histories`, `specialty_change_requests`.
5. `internships` : colonnes, FK vers les tables créées à l'étape 4, suppression des colonnes historiques, index.
6. `progress_records` → `progress_submissions` : séquence, table, colonnes, contraintes, index, FK.
7. `deliverables` : renommage de la colonne et de la contrainte FK (la FK suit automatiquement le renommage de colonne dans PostgreSQL).
8. Alignement des 8 séquences préexistantes sur `1` (5 séquences supplémentaires sont créées à l'étape 4 ; total final : 13).
9. Contrôles post-migration puis démarrage avec `SPRING_JPA_HIBERNATE_DDL_AUTO=validate`.

---

## 4. Sauvegarde et retour arrière

### 4.1 Sauvegarde avant migration

À exécuter par l'utilisateur, avant tout SQL d'alteration :

```powershell
# Le mot de passe est lu dans la configuration sans être affiché :
$prop = 'C:\Users\benab\OneDrive\Bureau\internship-management\internship-management\src\main\resources\application.properties'
$line = Get-Content -LiteralPath $prop | Where-Object { $_ -like 'spring.datasource.password=*' } | Select-Object -First 1
$env:PGPASSWORD = $line.Substring($line.IndexOf('=') + 1).Trim()

# Vérification du répertoire de sauvegarde, hors du workspace :
$backupDir = 'C:\Users\benab\AppData\Local\Temp\opencode'
if (-not (Test-Path -LiteralPath $backupDir -PathType Container)) {
    throw "Répertoire de sauvegarde absent : $backupDir"
}

# Sauvegarde complète, format custom :
$dump = Join-Path $backupDir 'internship_db_before_ssr_migration.dump'
& 'C:\Program Files\pgAdmin 4\runtime\pg_dump.exe' -h localhost -p 5433 -U internship_user -d internship_db -Fc -f $dump
if ($LASTEXITCODE -ne 0) { throw 'pg_dump a échoué : migration interdite.' }

# Vérification d'intégrité SANS connexion à PostgreSQL :
$sha = Get-FileHash -LiteralPath $dump -Algorithm SHA256
$sha | Format-List
$sha.Hash | Out-File -LiteralPath ($dump + '.sha256') -Encoding ascii
& 'C:\Program Files\pgAdmin 4\runtime\pg_restore.exe' --list $dump | Out-File -LiteralPath ($dump + '.list.txt') -Encoding utf8
if ($LASTEXITCODE -ne 0) { throw 'pg_restore --list a échoué : dump illisible, migration interdite.' }
```

> `pg_restore --list` lit uniquement le fichier de dump : aucun `-d`, aucun hôte et aucun port ne sont fournis, donc aucune connexion PostgreSQL n'est ouverte. Le hash SHA256 et la liste des objets doivent être conservés dans le compte rendu d'exécution ; la migration ne commence que si le hash est relevé et si la liste contient au moins les 10 tables et les 8 séquences auditées. **Ce contrôle ne remplace pas un véritable test de restauration** : il vérifie que le fichier est lisible et énumérable, pas qu'une restauration complète réussirait sur une instance isolée. Un test de restauration réel doit être réalisé par l'humain avant la migration officielle ; à défaut, ce risque résiduel doit être accepté explicitement. Le mot de passe n'est jamais écrit dans ce document. La variable `$env:PGPASSWORD` reste limitée à la session PowerShell.

### 4.2 Retour arrière

Le retour arrière ci-dessous est valable **uniquement si aucune donnée n'a été écrite après la migration** (les tables sont vides au moment de la préparation). L'application doit être arrêtée. Il inverse les opérations dans l'ordre inverse et rétablit l'état des 8 séquences préexistantes. La colonne préexistante `validator_comment` n'est ni créée ni supprimée par la migration : elle suit le renommage de la table et est conservée telle quelle par le rollback.

```sql
BEGIN;

LOCK TABLE app_users, companies, deliverables, internships, meetings, observations,
          progress_submissions, students, supervision_assignments, teachers
    IN ACCESS EXCLUSIVE MODE;

-- 1. deliverables : inverse exact du renommage
ALTER TABLE deliverables RENAME CONSTRAINT fk_deliverables_progress_submission TO fkiqgnb7p8k4tfdwwn2jhb0slwx;
ALTER TABLE deliverables RENAME COLUMN progress_submission_id TO progress_record_id;

-- 2. progress_submissions -> progress_records : inverse exact
DROP INDEX IF EXISTS idx_progress_submissions_submitted_by;
DROP INDEX IF EXISTS idx_progress_submissions_internship_stage;
CREATE INDEX idx_progress_records_internship ON progress_submissions (internship_id);
ALTER TABLE progress_submissions DROP CONSTRAINT chk_progress_submissions_attempt_number;
ALTER TABLE progress_submissions DROP CONSTRAINT uk_progress_submissions_internship_stage_attempt;
ALTER TABLE progress_submissions ADD CONSTRAINT uk_progress_records_internship_stage
    UNIQUE (internship_id, stage);
ALTER TABLE progress_submissions RENAME CONSTRAINT chk_progress_submissions_percentage TO chk_progress_records_percentage;
ALTER TABLE progress_submissions RENAME CONSTRAINT progress_submissions_stage_check TO progress_records_stage_check;
ALTER TABLE progress_submissions RENAME CONSTRAINT progress_submissions_status_check TO progress_records_status_check;
ALTER TABLE progress_submissions RENAME CONSTRAINT fk_progress_submissions_decided_by TO fkrib1ls1lvy9mocsdk2161aidl;
ALTER TABLE progress_submissions DROP CONSTRAINT fk_progress_submissions_submitted_by;
ALTER TABLE progress_submissions DROP COLUMN created_at;
ALTER TABLE progress_submissions DROP COLUMN rejection_reason;
ALTER TABLE progress_submissions DROP COLUMN submitted_by;
ALTER TABLE progress_submissions DROP COLUMN attempt_number;
ALTER TABLE progress_submissions RENAME COLUMN decided_at TO validated_at;
ALTER TABLE progress_submissions RENAME COLUMN decided_by TO validated_by;
ALTER TABLE progress_submissions RENAME TO progress_records;
ALTER SEQUENCE progress_submissions_seq RENAME TO progress_records_seq;

-- 3. Séquences préexistantes : inverse de l'alignement du script
ALTER SEQUENCE app_users_seq RESTART WITH 1;
ALTER SEQUENCE companies_seq RESTART WITH 1;
ALTER SEQUENCE deliverables_seq RESTART WITH 1;
ALTER SEQUENCE internships_seq RESTART WITH 1;
ALTER SEQUENCE meetings_seq RESTART WITH 1;
ALTER SEQUENCE observations_seq RESTART WITH 1;
ALTER SEQUENCE progress_records_seq RESTART WITH 1;
ALTER SEQUENCE supervision_assignments_seq RESTART WITH 1;

-- 4. internships : inverse exact
DROP INDEX IF EXISTS idx_internships_type_location;
DROP INDEX IF EXISTS idx_internships_industrial_supervisor;
DROP INDEX IF EXISTS idx_internships_student_specialty_assignment;
ALTER TABLE internships DROP CONSTRAINT fk_internships_industrial_supervisor;
ALTER TABLE internships DROP CONSTRAINT fk_internships_student_specialty_assignment;
ALTER TABLE internships DROP CONSTRAINT chk_internships_location;
ALTER TABLE internships DROP CONSTRAINT chk_internships_type;
ALTER TABLE internships ADD COLUMN company_supervisor_phone varchar(30);
ALTER TABLE internships ADD COLUMN company_supervisor_email varchar(255);
ALTER TABLE internships ADD COLUMN company_supervisor_name varchar(150);
ALTER TABLE internships ALTER COLUMN company_id SET NOT NULL;
ALTER TABLE internships DROP COLUMN industrial_supervisor_id;
ALTER TABLE internships DROP COLUMN student_specialty_assignment_id;
ALTER TABLE internships DROP COLUMN location;
ALTER TABLE internships DROP COLUMN type;

-- 5. Tables et séquences créées : ordre inverse de création
DROP TABLE specialty_change_requests;
DROP SEQUENCE specialty_change_requests_seq;
DROP TABLE internship_status_histories;
DROP SEQUENCE internship_status_histories_seq;
DROP TABLE teacher_specialties;
DROP TABLE student_specialty_assignments;
DROP SEQUENCE student_specialty_assignments_seq;
DROP TABLE industrial_supervisors;
DROP SEQUENCE industrial_supervisors_seq;
DROP TABLE specialties;
DROP SEQUENCE specialties_seq;

-- 6. app_users : inverse exact
ALTER TABLE app_users DROP CONSTRAINT app_users_role_check;
ALTER TABLE app_users ADD CONSTRAINT app_users_role_check
  CHECK (role IN ('PEDAGOGICAL_ADMIN','SUPERVISOR_TEACHER','STUDENT'));
ALTER TABLE app_users DROP COLUMN must_change_password;

COMMIT;
```

En dernier recours : restauration intégrale depuis le dump `internship_db_before_ssr_migration.dump` (nécessite une fenêtre d'arrêt de l'application et la suppression préalable des objets créés).

---

## 5. Script de migration complet

> À exécuter application arrêtée, dans une transaction unique avec `psql -v ON_ERROR_STOP=1` ; le script contient explicitement `BEGIN;`, le verrou `ACCESS EXCLUSIVE` et `COMMIT;`. Le SQL ne contient aucun placeholder et aucun nom supposé : tous les identifiants proviennent des annotations JPA ou du schéma réel audité. Une alternative au verrou de table est un advisory lock applicatif, à condition qu'il soit pris par tous les writers avant toute écriture.

```sql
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
```

### 5.1 Vérification statique des dépendances et de l'ordre

| Bloc du script | Dépendance vérifiée | Résultat statique |
|---|---|---|
| `BEGIN`, `LOCK TABLE`, garde `count(*)` | Le verrou est pris avant la garde, dans la même transaction. L'application doit être arrêtée. | Ordre correct : aucune écriture concurrente ne peut s'insérer entre le verrou et le contrôle des tables vides. |
| `app_users` | La colonne `must_change_password` et le CHECK élargi n'ont aucune dépendance vers les tables créées ensuite. | Ordre correct. D2 respecté : aucun `DEFAULT` ajouté à `enabled`. |
| `specialties` | La séquence est créée avant la table qui l'utilise ; les UNIQUE sont déclarées dans le `CREATE TABLE`. | Ordre correct. |
| `industrial_supervisors` | `companies` et `app_users` existent déjà ; la séquence précède la table ; les index suivent la table. | Ordre correct. |
| `student_specialty_assignments` | `students` et `specialties` existent déjà ; la séquence précède la table ; les index suivent la table. | Ordre correct. |
| `teacher_specialties` | `teachers` et `specialties` existent déjà ; aucune séquence n'est nécessaire. | Ordre correct. D4 respecté : UNIQUE composite seul, sans PK composite. |
| `internship_status_histories` | `app_users` et `internships` existent déjà ; la FK ne porte que sur `internships.id`, donc les nouvelles colonnes de `internships` ne sont pas requises. | Ordre correct. D1 respecté : CHECK sur `from_status`, `to_status` et `event_type`. |
| `specialty_change_requests` | `students`, `specialties`, `student_specialty_assignments` et `app_users` existent déjà ; la séquence précède la table. | Ordre correct. D1 respecté : CHECK sur `status`. D2 respecté : aucun `DEFAULT` sur `status`. |
| `internships` | Les tables référencées par les deux nouvelles FK sont créées au bloc précédent ; l'ajout de colonnes `NOT NULL` est sans danger car la garde a confirmé 0 ligne. | Ordre correct. D1 respecté : CHECK sur `type` et `location`. D3 respecté : trois colonnes `company_supervisor_*` supprimées. |
| `progress_records` vers `progress_submissions` | La séquence et la table sont renommées avant les colonnes, contraintes et index ; `app_users` existe pour la FK `submitted_by`. `validator_comment` est préexistante et simplement transportée par le renommage de table. | Ordre correct. L'ancien index est supprimé avant la création des deux nouveaux. Aucune colonne `validator_comment` n'est ajoutée : elle est conservée, pas recréée. |
| `deliverables` | La table `progress_submissions` existe déjà après le renommage ; le renommage de colonne et celui de la FK n'ont pas de dépendance circulaire. | Ordre correct. |
| Alignement des séquences | Toutes les tables sont vides selon la garde ; les renommages de séquences sont déjà effectués. | Ordre correct. |
| `COMMIT` | Toutes les opérations sont dans la même transaction. | Ordre correct. |

Le rollback inverse les opérations du script : verrou pris sur les noms de tables présents après migration, renommages de `deliverables` et de `progress_submissions` inversés, ancien index recréé avant le renommage de table, ancienne unicité restaurée, séquences préexistantes reposées, colonnes et tables créées par la migration supprimées, puis anciennes colonnes `company_supervisor_*` et ancien CHECK de rôle restaurés. La colonne `validator_comment` n'est pas concernée : elle préexiste à la migration, n'est ni ajoutée ni supprimée par celle-ci, et reste présente après rollback. L'inversion porte donc sur les seules opérations réellement effectuées par la migration ; les choix D1 à D4 sont tous annulés par le rollback.

---

## 6. Contrôles de cohérence

### 6.0 Préconditions à contrôler immédiatement avant la migration

1. Application arrêtée ; aucun writer externe connecté à `internship_db`.
2. Répertoire de sauvegarde existant, dump créé, hash SHA256 relevé et liste `pg_restore --list` enregistrée. Le test de restauration réel reste à accomplir ou à accepter explicitement comme risque (§ 4.1).
3. Session de contrôle en lecture seule : `BEGIN READ ONLY;`. Sans cela, `current_setting('transaction_read_only')` renverra `off` et ne constitue pas une preuve.
4. Les 10 tables métier doivent être vides (requête du § 6.1) et les 8 séquences auditées doivent être celles attendues.
5. Les deux noms de FK historiques doivent être confirmés tels quels :

```sql
SELECT conname, conrelid::regclass AS table_name, pg_get_constraintdef(oid)
FROM pg_constraint
WHERE (conrelid = 'deliverables'::regclass AND conname = 'fkiqgnb7p8k4tfdwwn2jhb0slwx')
   OR (conrelid = 'progress_records'::regclass AND conname = 'fkrib1ls1lvy9mocsdk2161aidl')
ORDER BY table_name, conname;
-- Attendu : exactement 2 lignes, une par nom de FK.
```

6. Les anciennes colonnes doivent être présentes et les nouveaux objets absents, afin d'écarter une migration partielle déjà appliquée :

```sql
SELECT table_name, column_name
FROM information_schema.columns
WHERE table_schema = 'public'
  AND ((table_name = 'deliverables' AND column_name = 'progress_record_id')
    OR (table_name = 'progress_records' AND column_name IN ('validated_at', 'validated_by')))
ORDER BY table_name, column_name;
-- Attendu : exactement 3 lignes.

SELECT table_name FROM information_schema.tables
WHERE table_schema = 'public'
  AND table_name IN ('specialties', 'teacher_specialties', 'student_specialty_assignments',
                     'specialty_change_requests', 'internship_status_histories', 'industrial_supervisors',
                     'progress_submissions');
-- Attendu : 0 ligne.
```

7. La colonne préexistante `validator_comment` doit être présente dans `progress_records` avec le type `text`, nullable et sans défaut SQL ; elle est conservée telle quelle par la migration, sans ajout ni suppression :

```sql
SELECT column_name, data_type, is_nullable, column_default
FROM information_schema.columns
WHERE table_schema = 'public'
  AND table_name = 'progress_records'
  AND column_name = 'validator_comment';
-- Attendu : exactement 1 ligne : validator_comment | text | YES | NULL.
```

Si l'un de ces contrôles échoue, la migration ne doit pas être lancée et le plan doit être réexaminé.

### 6.1 Avant migration (lecture seule)

```sql
-- À exécuter dans une session ouverte avec BEGIN READ ONLY;
SELECT current_setting('transaction_read_only');

SELECT 'app_users' AS table_name, count(*) FROM app_users
UNION ALL SELECT 'companies', count(*) FROM companies
UNION ALL SELECT 'deliverables', count(*) FROM deliverables
UNION ALL SELECT 'internships', count(*) FROM internships
UNION ALL SELECT 'meetings', count(*) FROM meetings
UNION ALL SELECT 'observations', count(*) FROM observations
UNION ALL SELECT 'progress_records', count(*) FROM progress_records
UNION ALL SELECT 'students', count(*) FROM students
UNION ALL SELECT 'supervision_assignments', count(*) FROM supervision_assignments
UNION ALL SELECT 'teachers', count(*) FROM teachers
ORDER BY table_name;

SELECT sequencename, last_value FROM pg_sequences WHERE schemaname = 'public' ORDER BY sequencename;
```

Attendu : `transaction_read_only = on`, 10 lignes à `0`, et exactement 8 séquences : `app_users_seq`, `companies_seq`, `deliverables_seq`, `internships_seq`, `meetings_seq`, `observations_seq`, `progress_records_seq`, `supervision_assignments_seq`, toutes avec `last_value` vide.

### 6.2 Après migration

```sql
SELECT table_name FROM information_schema.tables
WHERE table_schema = 'public' ORDER BY table_name;
-- Attendu : exactement 16 tables :
-- app_users, companies, deliverables, internships, meetings, observations,
-- progress_submissions, specialties, teacher_specialties, student_specialty_assignments,
-- specialty_change_requests, internship_status_histories, industrial_supervisors,
-- students, supervision_assignments, teachers.
SELECT count(*) AS total_tables FROM information_schema.tables WHERE table_schema = 'public';
-- Attendu : 16.

SELECT sequencename, increment_by FROM pg_sequences
WHERE schemaname = 'public' ORDER BY sequencename;
-- Attendu : exactement 13 séquences, toutes avec increment_by = 50 :
-- app_users_seq, companies_seq, deliverables_seq, internships_seq, meetings_seq,
-- observations_seq, supervision_assignments_seq, progress_submissions_seq,
-- specialties_seq, industrial_supervisors_seq, student_specialty_assignments_seq,
-- internship_status_histories_seq, specialty_change_requests_seq.
SELECT count(*) AS total_sequences FROM pg_sequences WHERE schemaname = 'public';
-- Attendu : 13. Aucune séquence ne doit avoir été consommée (last_value reposé à 1).

SELECT conname, contype, pg_get_constraintdef(oid)
FROM pg_constraint
WHERE conrelid IN (
  'app_users'::regclass, 'internships'::regclass, 'progress_submissions'::regclass,
  'deliverables'::regclass, 'specialties'::regclass, 'teacher_specialties'::regclass,
  'student_specialty_assignments'::regclass, 'industrial_supervisors'::regclass,
  'internship_status_histories'::regclass, 'specialty_change_requests'::regclass)
ORDER BY conname;

SELECT tablename, indexname FROM pg_indexes
WHERE schemaname = 'public' ORDER BY tablename, indexname;

SELECT table_name, column_name, data_type, character_maximum_length, is_nullable, column_default
FROM information_schema.columns
WHERE table_schema = 'public' ORDER BY table_name, ordinal_position;

-- D2 : seul must_change_password doit posséder un défaut SQL.
SELECT table_name, column_name, column_default
FROM information_schema.columns
WHERE table_schema = 'public'
  AND ((table_name = 'app_users' AND column_name IN ('must_change_password', 'enabled'))
    OR (table_name = 'specialties' AND column_name = 'active')
    OR (table_name = 'specialty_change_requests' AND column_name = 'status'))
ORDER BY table_name, column_name;
-- Attendu : must_change_password -> false ; enabled, active et status -> NULL.

-- D3 : les trois colonnes historiques doivent être absentes.
SELECT column_name FROM information_schema.columns
WHERE table_schema = 'public' AND table_name = 'internships'
  AND column_name IN ('company_supervisor_name', 'company_supervisor_email', 'company_supervisor_phone');
-- Attendu : 0 ligne.

-- D4 : UNIQUE composite présent, aucune PRIMARY KEY composite.
SELECT conname, contype, pg_get_constraintdef(oid)
FROM pg_constraint WHERE conrelid = 'teacher_specialties'::regclass ORDER BY conname;
-- Attendu : uk_teacher_specialties_teacher_specialty (contype 'u') et deux FOREIGN KEY (contype 'f') ; aucune PRIMARY KEY (contype 'p').

-- D1 : les six CHECK supplémentaires décidés doivent être présents.
SELECT conname FROM pg_constraint
WHERE conname IN ('chk_internships_type', 'chk_internships_location',
                  'chk_internship_status_histories_from_status',
                  'chk_internship_status_histories_to_status',
                  'chk_internship_status_histories_event_type',
                  'chk_specialty_change_requests_status')
ORDER BY conname;
-- Attendu : 6 lignes.
```

Contrôle final fonctionnel : redémarrer avec `SPRING_JPA_HIBERNATE_DDL_AUTO=validate` (surcharge de session, aucun fichier modifié). Le démarrage doit afficher `Started InternshipManagementApplication` sans `SchemaManagementException`.

> La validation Hibernate porte sur les tables, colonnes, types et séquences attendus ; elle ne certifie pas les noms de FK, les CHECK ni les index. Les requêtes `pg_constraint` et `pg_indexes` ci-dessus restent donc nécessaires pour le contrôle humain.

---

## 7. Risques, décisions et incertitudes

### 7.1 Risques

- Le garde-fou rend la migration **irréversible sans dump** dès qu'une ligne est écrite dans n'importe quelle table. Le dump vérifié (SHA256 + `pg_restore --list`) est donc obligatoire avant exécution.
- Une écriture concurrente pendant la transaction pourrait contourner le garde-fou : l'application doit être arrêtée et le verrou `ACCESS EXCLUSIVE` sur les 10 tables présentes doit être pris avant le `count(*)`.
- Les colonnes `company_supervisor_*` sont supprimées définitivement. Le code source ne les référence pas (vérifié : aucune occurrence de `company_supervisor_`, `companySupervisor`, `progress_records`, `progress_record_id`, `validated_at`, `validated_by` dans `src/`), mais tout script externe éventuel devra être revu.
- `internships.company_id` devient nullable : des stages universitaires sans entreprise deviennent possibles, conformément à l'entité, mais la logique métier doit continuer à vérifier les combinaisons type/location.
- L'unicité des soumissions de progrès passe de `(internship_id, stage)` à `(internship_id, stage, attempt_number)`, ce qui autorise les resoumissions après rejet, comme prévu par `ProgressSubmission`.
- Les deux noms de FK historiques utilisés dans les `RENAME CONSTRAINT` proviennent de l'audit ; ils doivent être re-confirmés immédiatement avant exécution si la base a été recréée.
- `progress_records.validator_comment` est une colonne **préexistante** (`text`, nullable, sans défaut), déjà mappée par `ProgressSubmission.validatorComment` et utilisée par le code applicatif. Elle doit être **conservée** : elle suit le renommage de la table et n'est ni ajoutée ni supprimée par la migration.
- La version antérieure du plan prévoyait à tort un ajout de la colonne `validator_comment` et sa suppression au rollback : elle n'était **pas exécutable** (échec sur colonne déjà existante) et le rollback aurait détruit une colonne préexistante. Ces deux opérations ont été retirées du présent plan.
- Si le rollback supprimait `validator_comment`, tout commentaire de validation saisi après la migration serait perdu et le mapping JPA serait à nouveau invalide après retour arrière.

### 7.2 Décisions D1 à D4 intégrées

| ID | Contexte JPA / SQL | Décision retenue | État du SQL |
|---|---|---|---|
| **D1** | Seuls les `@CheckConstraint` déclarés sont imposés par JPA. Les CHECK d'enum supplémentaires sont une bonne pratique SQL et reprennent les valeurs des enums. | **Conserver** les CHECK supplémentaires sur `internships.type`, `internships.location`, `internship_status_histories.from_status/to_status/event_type` et `specialty_change_requests.status`. | Conforme : ces six CHECK sont présents dans le script. L'élargissement de `app_users_role_check` est également conservé car il est nécessaire à l'enum `Role`. |
| **D2** | Seul `must_change_password` porte un `columnDefinition` avec défaut SQL. Les initialiseurs `enabled = true`, `active = true` et `status = PENDING` sont appliqués par Hibernate. | **Ne pas ajouter** de `DEFAULT` SQL à `enabled`, `active` ni `status` ; ne conserver que `DEFAULT false` sur `must_change_password`. | Conforme : aucun `DEFAULT` supplémentaire n'apparaît dans le script. |
| **D3** | Aucune entité ne mappe les trois colonnes historiques ; des colonnes en excès ne font pas échouer `ddl-auto=validate`, mais elles créent une dérive. | **Supprimer physiquement** `company_supervisor_name`, `company_supervisor_email` et `company_supervisor_phone`. | Conforme : trois `DROP COLUMN` sont présents ; le rollback les rétablit. |
| **D4** | `@JoinTable` déclare l'UNIQUE composite ; aucune PK composite n'est déclarée ni imposée par la validation Hibernate. | **Conserver l'UNIQUE composite seul**, sans PRIMARY KEY supplémentaire sur `teacher_specialties`. | Conforme : `uk_teacher_specialties_teacher_specialty` est créée, sans contrainte `PRIMARY KEY`. |

Les quatre décisions sont désormais arbitrées et le SQL leur correspond exactement. Cela ne constitue pas une autorisation d'exécution : le plan reste non exécuté et en attente d'autorisation humaine.

### 7.3 Incertitudes nécessitant un contrôle réel avant migration

- Aucun identifiant ni type n'a été deviné : les noms, types, longueurs, nullabilités, relations et contraintes proviennent des annotations JPA et du schéma réel audité. En revanche, cet audit n'a pas été rejoué pendant cette revue (connexion interdite) : son état doit être re-confirmé avant exécution.
- L'origine exacte et la date de création de `validator_comment` ne sont pas déterminables : PostgreSQL ne conserve pas d'horodatage DDL exploitable ici. Le catalogue indique seulement que la colonne a été créée avec le reste de la table ; aucun nom d'auteur ni date ne peut être affirmé.
- Les noms des FK générées automatiquement (`fkiqgnb7p8k4tfdwwn2jhb0slwx`, `fkrib1ls1lvy9mocsdk2161aidl`) sont ceux relevés dans `pg_constraint` ; s'ils ont changé, les deux `RENAME CONSTRAINT` échoueront. Le contrôle du § 6.0 doit être exécuté immédiatement avant la migration.
- Aucun test de restauration réel du dump n'a été effectué. `pg_restore --list` valide la lisibilité du fichier, pas la restaurabilité complète ; ce point doit être traité par l'humain avant migration ou accepté explicitement comme risque résiduel.
- Le comportement exact de `ddl-auto=validate` n'a pas été re-testé depuis la correction du plan (aucun démarrage d'application autorisé). Le dernier démarrage connu échouait sur `missing column [must_change_password] in table [app_users]` ; le succès après migration reste à confirmer par la validation humaine.
- Les chemins de `pg_dump.exe` et `pg_restore.exe` correspondent à l'installation pgAdmin observée sur cette machine ; à adapter si l'environnement change.
- L'autorisation humaine d'exécution n'est pas donnée dans ce document : toutes les vérifications ci-dessus sont statiques ou à réaliser par l'humain.

---

## 8. État

Ce document est le seul fichier créé puis corrigé. Aucun SQL n'a été exécuté, aucune connexion PostgreSQL n'a été ouverte, `internship_db` n'a pas été modifiée, et le backend, les configurations, Docker, Spring Boot, les tests, Git et SmartCampus-AI n'ont pas été touchés.

Les décisions D1 à D4 sont intégrées et le SQL leur correspond. La revue a en outre vérifié statiquement l'ordre et les dépendances de chaque opération, l'inversion complète du rollback, la vérification du répertoire de sauvegarde, les préconditions immédiates et les contrôles couvrant les 16 tables et les 13 séquences. Le plan reste **non exécuté et en attente d'autorisation humaine** ; les contrôles réels listés au § 7.3 demeurent nécessaires avant toute migration.
