# Comprendre le projet — application de gestion des stages

> Document d'aide à l'oral, écrit **uniquement à partir du code actuel** du dépôt
> (branche `work/working-application`). Les fichiers cités sont à chercher à la
> racine du projet : `C:\Projets\internship-management\internship-management`.
> Quand quelque chose ne peut pas être vérifié dans le dépôt, c'est signalé
> avec **⚠️ non vérifiable**.

---

## 1. À quoi sert le projet et ce que peut faire chaque rôle

### Le but

L'application permet à un établissement (IIT) de gérer les **stages des
étudiants** : créer un stage, le soumettre, le valider, le suivre au fil de
l'eau (progression, réunions, observations, livrables). C'est le sujet du
mini-projet Spring du S2, « Gestion des stages et du suivi des étudiants »
(`docs/specs/subject.pdf`).

L'application est une seule application Spring Boot avec **deux types
d'interfaces qui partagent la même session** :

- **SSR (Server-Side Rendering)** : pages Thymeleaf générées par le serveur,
  utilisées par l'administrateur pédagogique (`src/main/resources/templates/`).
- **CSR (Client-Side Rendering)** : application Angular 22.3.3
  (`frontend/`, TypeScript 6.0.3), servie par Nginx, utilisée par les
  enseignants et les étudiants.

### Les rôles (le code en contient 4)

L'énumération des rôles est dans
`src/main/java/com/iit/internship/entity/Role.java` :

| Rôle | Interface | Ce qu'il peut faire (d'après le code) |
|---|---|---|
| `PEDAGOGICAL_ADMIN` (Admin pédagogique) | SSR, espace `/app/admin` | Gérer les étudiants, les enseignants, les entreprises, les spécialités et les affectations de suivi ; consulter les stages et les statistiques ; faire avancer un stage (valider, démarrer, terminer, annuler, rejeter) avec motif. `src/main/java/com/iit/internship/controller/web/AdminWebController.java`, `service/AdminService.java`, `service/CompanyService.java`, `service/SpecialtyService.java` |
| `SUPERVISOR_TEACHER` (Enseignant encadrant) | CSR, `/csr/teacher` | Consulter les étudiants qui lui sont affectés et leurs stages, gérer les réunions de suivi, ajouter des observations, déclarer des observations industrielles, valider ou rejeter les déclarations de progression. `controller/MeetingController.java`, `controller/SupervisorObservationController.java`, `service/ProgressManagementService.java` |
| `STUDENT` (Étudiant stagiaire) | CSR, `/csr/student` | Voir et créer ses stages (brouillon), soumettre un stage, déclarer sa progression par étape (INITIAL / MIDTERM / FINAL) avec % et livrables (liens), consulter les réunions et les observations qui le concernent. `controller/InternshipController.java`, `controller/ProgressManagementController.java` |
| `INDUSTRIAL_SUPERVISOR` (Encadrant industriel) | **pas d'espace UI** | Il n'y a aucune page pour lui : à la connexion il est renvoyé vers « compte indisponible » (`WebRoutes.java` → `/app/account/unavailable`, `templates/account/unavailable.html`). Il ne sert que de référent sur une entreprise (table `industrial_supervisor`, entités `IndustrialSupervisor.java`, `ContactPerson.java`). ⚠️ Le sujet du PDF ne demande que 3 rôles ; le 4ᵉ est une extension du code. |

Boucle de vie d'un stage (`entity/InternshipStatus.java`) :
`DRAFT → SUBMITTED → VALIDATED → IN_PROGRESS → COMPLETED` (et `CANCELLED` en
sortie, avec motif obligatoire). Chaque changement est horodaté dans une
historique append-only (`entity/InternshipStatusHistory.java`).

**À dire à l'oral** : « Un rôle = une ligne dans une enum ; chaque espace
UI est protégé par rôle, et les règles fines (qui peut agir sur quel stage)
sont dans les services, pas dans l'interface. »

---

## 2. Comment faire démarrer l'application

### 2.1 Prérequis

- Docker + Docker Compose sur la machine.
- Un fichier `.env` dans la racine, copié depuis `.env.example` :
  il faut y écrire `DB_PASSWORD=` avec un mot de passe **nouveau**
  (le fichier d'exemple contient un texte de remplacement, pas un mot de
  passe réel). Les variables `POSTGRES_DB` et `POSTGRES_USER` sont déjà
  données par défaut.

### 2.2 Démarrer le tout en une commande

```powershell
docker compose -f compose.yaml up -d
```

Cela démarre 3 conteneurs (voir `compose.yaml`) :

| Conteneur | Rôle | Accès |
|---|---|---|
| `internship-postgres` | PostgreSQL 17, données dans le volume `postgres_data` | `127.0.0.1:5433` (base `internship_db`, utilisateur `internship_user`) |
| `internship-backend` | Application Spring Boot (SSR + API REST) | port 8080 interne |
| `internship-frontend` | Nginx qui sert Angular + inverse de proxy vers l'API | `http://localhost:8081` |

Les URLs à retenir :

- **Connexion (SSR)** : `http://localhost:8080/login` ou
  `http://localhost:8081/login` (Nginx redirige).
- **Espace Admin (SSR)** : `http://localhost:8080/app/admin`.
- **Espace Enseignant (CSR)** : `http://localhost:8081/csr/teacher`.
- **Espace Étudiant (CSR)** : `http://localhost:8081/csr/student`.

Les deux espaces partagent la **même session HTTP** (cookies `.8080` et
`.8081` : Nginx et le backend échangent le même `SESSION`).

### 2.3 Créer le tout premier compte Admin

C'est une fonction **facultative** (off par défaut), activée par variables
d'environnement, cf. `config/FirstAdminBootstrapRunner.java`
(annoté `@ConditionalOnProperty(prefix="app.bootstrap-admin", name="enabled")`) :

```powershell
$env:APP_BOOTSTRAP_ADMIN_ENABLED="true"
$env:APP_BOOTSTRAP_ADMIN_EMAIL="admin@iit.example"
$env:APP_BOOTSTRAP_ADMIN_FIRST_NAME="Admin"
$env:APP_BOOTSTRAP_ADMIN_LAST_NAME="IIT"
$env:APP_BOOTSTRAP_ADMIN_PASSWORD="..."   # à inventer soi-même
docker compose -f compose.yaml up -d
```

Ce que fait le code (`config/FirstAdminBootstrapService.java`) :

- une **verrou advisory PostgreSQL** (clé fixe) empêche deux démarrages
  simultanés de créer deux admins ;
- l'admin créé a `mustChangePassword = true` : il est forcé de changer ce
  mot de passe provisoire à la première connexion, et **pendant qu'il n'a
  pas changé son mot de passe, tous les endpoints métier sont bloqués**
  (le gate `roleGate` de `config/SecurityConfig.java`, voir §7).

### 2.4 Jargon de données de démonstration (optionnel)

`docs/database/seed_related_data.sql` est un script **idempotent**
(`ON CONFLICT DO NOTHING`) : on peut le relancer autant de fois, il n'écrase
jamais les lignes existantes. Procédure documentée dans
`docs/verification-results.md` :

```powershell
docker cp docs/database/seed_related_data.sql internship-postgres:/tmp/seed.sql
docker exec internship-postgres psql -U internship_user -d internship_db -v ON_ERROR_STOP=1 -f /tmp/seed.sql
```

Il existe aussi `docs/database/migration.sql` (migration de schéma).

### 2.5 Sauvegarde et restauration

**Il n'y a pas de tâche de sauvegarde automatique dans le code** (recherche
de « backup » dans `src/` : aucun résultat). La sauvegarde est une
**procédure manuelle** : un `pg_dump` SQL déposé dans le dossier
`backups/`. On y trouve actuellement 3 dump horodatés
(`backups/internship_db-20261224-204426.sql`, etc.) et un
`backups/fingerprint.sql` (empreinte des lignes pour comparer après
restauration).

Sauvegarder :

```powershell
docker exec internship-postgres pg_dump -U internship_user internship_db > backups\internship_db-manuel.sql
```

Restaurer (procédure décrite dans `docs/verification-results.md`, section
« Restore from backup ») :

```powershell
docker exec -i internship-postgres psql -U internship_user -d internship_db < backups\internship_db-20261224-204426.sql
```

Le dump contient le schéma + les données ; comme le schéma est géré par
Flyway en mode `validate` (§8), la restauration reste compatible avec le code.

### 2.6 Pile « jetable » pour les tests navigateur

`compose.disposable.yaml` = le même stack mais : base `internship_test`,
données sur **tmpfs** (disparues à l'arrêt), sans volume, sans port publié
pour la base. On la lance avec un mot de passe jeté en variable de
shell (`$env:DB_PASSWORD='...'`). C'est ce stack que les scripts
Playwright `tmp-workflow.mjs`, `tmp-audit-final.mjs`, `tmp-i18n-persist.mjs`
utilisent (port 18081 côté front).

**À dire à l'oral** : « Une commande `docker compose up` suffit ; le premier
admin se crée par variables d'environnement ; les tests navigateur tournent
sur une pile jetable qui ne touche jamais les données de production. »

---

## 3. Architecture de l'application

### 3.1 Vue d'ensemble

Une application Spring Boot **monolithique** avec :

- une couche **web** qui existe en deux exemplaires partageant les mêmes
  services : MVC/Thymeleaf (SSR) et `@RestController` (API REST pour le CSR),
- une couche **métier** (services + règles de validation),
- une couche **persistance** (Spring Data JPA + PostgreSQL + Flyway),
- une couche **sécurité** (Spring Security : sessions, CSRF, rôles).

### 3.2 Diagramme de paquetages (code réel)

```mermaid
graph TD
    subgraph config[config]
        SC[SecurityConfig]
        WMC[WebMvcConfig]
        FABR[FirstAdminBootstrapRunner]
    end
    subgraph webweb[controller.web — SSR]
        AW[AdminWebController]
        AWB[AuthWebController]
        WE[WebExceptionHandler / WebAdvice]
    end
    subgraph api[controller — REST]
        IC[InternshipController]
        PMC[ProgressManagementController]
        AC[AuthController]
        OC[Observation/Meeting/Company/...]
    end
    subgraph svc[service]
        AS[AdminService]
        IS[InternshipService]
        PMS[ProgressManagementService]
        PDS[PasswordChangeService]
        VS[validator: ProgressRuleValidator, *AccessPolicy]
    end
    subgraph sec[security]
        CUP[CurrentUserProvider]
        CUF[CsrfCookieFilter]
        SPRA[RoleBasedAuthenticationSuccessHandler]
        CUP2[CustomUserDetailsService]
    end
    subgraph rep[repository — Spring Data JPA]
        UR[UserRepository]
        IR[InternshipRepository]
        PR[ProgressSubmissionRepository]
    end
    subgraph ent[entity]
        U[User]
        I[Internship]
        PS[ProgressSubmission]
    end
    subgraph dto[dto.request / dto.response]
        R1[InternshipCreateRequest]
        R2[InternshipResponse]
        E[ApiErrorResponse]
    end
    AD[advice: GlobalExceptionHandler]

    AW --> AS
    AW --> IS
    IC --> IS
    PMC --> PMS
    AC --> PDS
    AS --> rep
    IS --> rep
    PMS --> rep
    PMS --> VS
    AS --> CUP
    IS --> CUP
    PMS --> CUP
    rep --> ent
    IC --> dto
    PMC --> dto
    AD --> E
    SC --> sec
    webweb --> sec
```

**Ce que représente le diagramme** : les contrôleurs (SSR et REST) ne
font que router ; les règles métier sont dans `service` ; `security`
fournit l'identité authentifiée ; `repository` + `entity` sont la
persistance ; `dto` sépare le monde JSON de l'entité JPA ; `advice`
centralise les erreurs REST ; `config` monte la sécurité et le premier
admin.

**Pourquoi ce découpage** : c'est le découpage en couches demandé par le
sujet ; il permet que le même service serve l'admin SSR et l'enseignant
CSR sans dupliquer les règles (ex. `InternshipService` est appelé à la
fois par `AdminWebController` et par `InternshipController`).

### 3.3 Classes principales par couche (et leur rôle)

| Couche | Classe | Rôle |
|---|---|---|
| web SSR | `controller/web/AdminWebController.java` | Toutes les pages admin (`/app/admin/*`) : tableaux de bord, listes, formulaires de création/édition, transitions de statut. ~600 lignes. |
| web SSR | `controller/web/AuthWebController.java` | Page de connexion, changement de mot de passe, page « compte indisponible ». |
| web SSR | `controller/web/support/WebControllerSupport.java` | Aides communes : fil d'Ariane, flash messages, formatage. |
| web SSR | `controller/web/WebExceptionHandler.java` + `WebAdvice.java` | Gestion des erreurs côté SSR : redirection vers les pages d'erreur (`templates/error/`) avec message flash. |
| REST | `controller/*.java` (13 contrôleurs) | Endpoints `/api/**`, cf. §6. |
| métier | `service/InternshipService.java` | La machine à états du stage + règles de transition + enregistrement dans l'historique. |
| métier | `service/ProgressManagementService.java` | Soumissions de progression (append-only), validation/rejet enseignant, règles. |
| métier | `service/AdminService.java` | CRUD étudiants/enseignants/affectations + statistiques stages. |
| métier | `service/PasswordChangeService.java` | Changement de son mot de passe + reset par l'admin (mot de passe temporaire généré par `security/TemporaryPasswordGenerator.java`). |
| règles | `validator/ProgressRuleValidator.java`, `ProgressAccessPolicy.java`, `validator/*AccessPolicy.java` | Vérifications métier (stages éligibles, ordre des étapes, % 0-100, livrables, qui a le droit). |
| identité | `security/CurrentUserProvider.java` | **Seule** source de l'utilisateur courant pour les services : lit le `SecurityContextHolder`, refuse les comptes à mot de passe temporaire, ne prend jamais d'identité fournie par le client. |
| identité | `security/CustomUserDetailsService.java` | Charge l'utilisateur depuis `UserRepository` (BCrypt). |
| sécurité | `config/SecurityConfig.java` | Tout le câblage : form login, endpoints `/api/auth/**`, CSRF par cookie, règles par rôle, `roleGate` (rôle + pas de mot de passe temporaire), renvoi par rôle après login. |
| persistance | `repository/*.java` (14 interfaces) | Spring Data JPA, une par entité principale. |
| données | `entity/*.java` (29 classes) | Entités JPA + enums, cf. §6. |
| erreurs | `advice/GlobalExceptionHandler.java` | `@RestControllerAdvice` : traduit toutes les exceptions en `ApiErrorResponse`. |
| démarrage | `config/FirstAdminBootstrapRunner.java` | Crée le premier admin si activé (§2.3). |

### 3.4 Diagramme de classes (métier + persistance, simplifié)

```mermaid
classDiagram
    class User {
        +Long id
        +String email
        +String password
        +Role role
        +boolean mustChangePassword
        +Student student
        +Teacher teacher
    }
    class Student {
        +String firstName
        +String lastName
        +String studentNumber
        +List~StudentSpecialtyAssignment~ specialties
    }
    class Teacher {
        +String firstName
        +String lastName
        +List~SupervisionAssignment~ assignments
    }
    class Company {
        +String name
        +Address address
        +ContactPerson contactPerson
        +List~IndustrialSupervisor~ industrialSupervisors
    }
    class SupervisionAssignment {
        +Student student
        +Teacher teacher
        +Specialty specialty
    }
    class Internship {
        +String title
        +InternshipStatus status
        +LocalDate startDate
        +LocalDate endDate
        +Student student
        +SupervisionAssignment supervision
        +Company company
        +IndustrialSupervisor industrialSupervisor
        +List~ProgressSubmission~ progressSubmissions
        +List~Meeting~ meetings
        +List~Observation~ observations
        +List~InternshipStatusHistory~ history
    }
    class ProgressSubmission {
        +ProgressStage stage
        +ProgressStatus status
        +int attemptNumber
        +String summary
        +Integer progressPercentage
        +List~Deliverable~ deliverables
        +User submittedBy
        +User decidedBy
    }
    class Meeting {
        +LocalDateTime date
        +MeetingMode mode
        +MeetingStatus status
    }
    class Observation {
        +ObservationType type
        +String content
        +User author
    }
    User "1" --> "0..1" Student
    User "1" --> "0..1" Teacher
    Student "1" --> "*" SupervisionAssignment
    Teacher "1" --> "*" SupervisionAssignment
    Internship "*" --> "1" Student
    Internship "*" --> "1" SupervisionAssignment
    Internship "*" --> "1" Company
    Internship "1" --> "*" ProgressSubmission
    Internship "1" --> "*" Meeting
    Internship "1" --> "*" Observation
    Internship "1" --> "*" InternshipStatusHistory
    ProgressSubmission "1" --> "*" Deliverable
```

**Ce que représente le diagramme** : le modèle du domaine. `User` est la
table d'identité unique ; les profils `Student` / `Teacher` sont des
tables satellite en 1-1. `Internship` est l'agrégat central relié à
l'étudiant, à l'affectation de suivi, à l'entreprise et à l'encadrant
industriel. Les sous-tables (progression, réunions, observations,
historique) pendent sur le stage.

### 3.5 Diagramme de déploiement

```mermaid
graph LR
    subgraph host["Machine (Docker Compose)"]
        subgraph c_postgres[conteneur internship-postgres]
            PG[(PostgreSQL 17<br/>volume postgres_data<br/>127.0.0.1:5433)]
        end
        subgraph c_backend[conteneur internship-backend]
            JAR["Spring Boot<br/>maven:3.9-temurin-21 (build)<br/>temurin:21-jre (runtime)<br/>port 8080"]
        end
        subgraph c_frontend[conteneur internship-frontend]
            NGX["nginx:1.27-alpine<br/>serve /csr (Angular statique)<br/>proxy /api + /login + /app/admin<br/>port 80 → hôte 8081"]
        end
    end
    browser["Navigateur"] -->|":8081"| NGX
    browser -->|":8080 (optionnel)"| JAR
    NGX -->|"/api/**"| JAR
    JAR -->|JDBC| PG
```

**Ce que représente le diagramme** : le même que `compose.yaml`. Le
navigateur peut toucher directement le backend (`:8080`) ou passer par
Nginx (`:8081`) ; dans les deux cas c'est la même session et le même
cookie CSRF.

**À dire à l'oral** : « Le backend est monolithique ; le frontend n'est
qu'un conteneur Nginx qui sert les fichiers Angular et fait de l'inverse
proxy sur `/api` — pas de 2ᵉ backend. »

---

## 4. SSR : tracer une action concrète de l'admin (clic → base de données → retour)

**Scénario** : l'admin est sur la page « Détail du stage »
(`GET /app/admin/internships/{id}`) et clique sur **Valider** — un
formulaire HTML classique qui envoie `POST /app/admin/internships/{id}/validate`
(`controller/web/AdminWebController.java`, `@PostMapping("/internships/{id}/validate")`).

Étape par étape, avec les fichiers exacts :

1. **Le clic** : le formulaire Thymeleaf (template
   `src/main/resources/templates/admin/internship-detail.html`) est
   POSTé vers `/app/admin/internships/{id}/validate`. Le champ caché
   `_csrf` de la page et le cookie `XSRF-TOKEN` (lecture autorisée, cf. §7)
   partent ensemble.
2. **Filtres de sécurité** : Spring Security vérifie la session, le rôle
   (gate « rôle admin + mot de passe provisoire changé ») et le CSRF
   (le cookie et le token `_csrf` doivent correspondre).
3. **Contrôleur** : `AdminWebController.validate()` appelle, via un petit
   helper `transition(...)` : `internshipService.validateForCurrentAdmin(id)`
   puis renvoie un `RedirectView` avec un **message flash**
   (« stage validé ») vers la liste des stages.
4. **Service** : dans `service/InternshipService.java`,
   `validateForCurrentAdmin` → `validate(id, actorUserId)` →
   `transition(id, VALIDATED, VALIDATE, null, actor)`. La méthode
   `transition` fait :
   - récupérer le stage (`requireById`) ;
   - refuser si déjà annulé et **vérifier la transition autorisée**
     (`ruleValidator.assertTransition(from, to)`) — machine à états ;
   - changer le statut : `internship.setStatus(VALIDATED)` ;
   - **enregistrer l'historique** : `historyService.record(...)` ajoute une
     ligne append-only dans `internship_status_history` (qui, depuis
     quand, qui a fait quoi).
5. **Base de données** : tout est dans **une seule transaction**
   (`@Transactional`) : la ligne `internship` est mise à jour ET la ligne
   d'historique est insérée. PostgreSQL (conteneur `internship-postgres`).
6. **Le retour** : le `302` ramène le navigateur sur
   `/app/admin/internships` ; la page Thymeleaf affiche le message flash
   et la liste avec le nouveau statut du stage.

```mermaid
sequenceDiagram
    actor A as Admin (navigateur)
    participant N as Nginx (:8081, optionnel)
    participant C as AdminWebController
    participant S as InternshipService
    participant H as InternshipStatusHistoryService
    participant R as InternshipRepository (JPA)
    participant DB as PostgreSQL

    A->>N: GET /app/admin/internships/42 (page détail)
    N->>C: proxy
    C->>R: requireById(42) + listStatusHistory
    R->>DB: SELECT internship + history
    DB-->>C: données
    C-->>A: HTML Thymeleaf (bouton Valider)
    A->>C: POST /app/admin/internships/42/validate (+ cookie CSRF)
    C->>S: validateForCurrentAdmin(42)
    S->>S: CurrentUserProvider : rôle PEDAGOGICAL_ADMIN, mdp changé
    S->>R: transition : assertTransition(SUBMITTED→VALIDATED)
    S->>H: record(stage, SUBMITTED, VALIDATED, VALIDATE, admin)
    H->>R: INSERT internship_status_history
    R->>DB: UPDATE internship + INSERT history (1 transaction)
    DB-->>S: OK
    S-->>C: InternshipResponse
    C-->>A: 302 /app/admin/internships + message flash
    A->>C: GET /app/admin/internships (nouveau statut visible)
```

**Explication courte** : le SSR, c'est « le serveur renvoie du HTML tout
prêt ». L'action de l'admin est un POST de formulaire classique ; le
contrôleur ne fait que router vers le service ; le service applique la
machine à états et écrit l'historique dans la même transaction ; le
navigateur revient sur une page HTML régénérée.

---

## 5. CSR : tracer une action concrète de l'étudiant (Angular → API → base)

**Scénario** : l'étudiant est sur `http://localhost:8081/csr/student/…`
et déclare sa progression (étape INITIAL, %, résumé, lien livrable) dans
la page détail de son stage.

1. **Composant Angular** :
   `frontend/src/app/features/student/internships/student-internship-detail.ts`,
   méthode `submitProgress()` : valide le formulaire Reactif
   (étape, %, résumé, livrables avec URL http(s)), puis appelle
   `progressApi.submit(id, payload)`.
2. **Service API Angular** :
   `frontend/src/app/core/services/progress-api.service.ts`
   (`ProgressApi`) : `POST /api/internships/{id}/progress-submissions`
   via `HttpClient`.
3. **Intercepteur CSRF** :
   `frontend/src/app/core/interceptors/csrf.interceptor.ts` : avant tout
   POST/PUT/PATCH/DELETE vers `/api/**`, il fait d'abord un
   `GET /api/auth/csrf` (service `core/auth/csrf.service.ts`) et ajoute le
   jeton dans l'en-tête `X-XSRF-TOKEN`. Le cookie `XSRF-TOKEN`
   correspondant part automatiquement avec la requête (double-submit).
4. **Nginx** (conteneur frontend) : la location `/api/` de
   `frontend/nginx.conf` fait proxy vers `http://backend:8080`.
5. **Contrôleur REST** : `controller/ProgressManagementController.java`,
   `submit(...)`. Le contrôleur **ne vérifie rien** : il délègue tout à
   `progressService.submitForStudent(...)`.
6. **Service** : `service/ProgressManagementService.java`,
   `submitForStudent` (transaction) :
   - `CurrentUserProvider.requireUserId()` : qui est vraiment connecté ;
   - `accessPolicy.assertStudentOwner(principal, internship)` : l'étudiant
     doit être propriétaire du stage ;
   - `ruleValidator` : stage éligible (ni annulé ni terminé), ordre des
     étapes (INITIAL avant MIDTERM avant FINAL), pourcentage 0-100,
     livrables valides, nouvelle tentative autorisée ;
   - **numéro de tentative** = `countByInternshipIdAndStage + 1` : une
     resoumission **insère une nouvelle ligne** et n'écrase jamais une
     tentative précédente (append-only) ;
   - crée `ProgressSubmission` (statut `SUBMITTED`) + ses `Deliverable`
     (`repository/ProgressSubmissionRepository.java`).
7. **Base de données** : `INSERT` sur `progress_submission` et
   `deliverable` dans PostgreSQL.
8. **Le retour** : le contrôleur répond `201 Created` avec un
   `ProgressSubmissionResponse` (DTO, jamais l'entité JPA). Angular
   affiche un toast de succès, réinitialise le formulaire et recharge la
   liste (`load()` dans le composant).

```mermaid
sequenceDiagram
    actor E as Étudiant (navigateur)
    participant A as Angular StudentInternshipDetail
    participant I as csrfInterceptor + HttpClient
    participant G as Nginx (frontend)
    participant C as ProgressManagementController
    participant S as ProgressManagementService
    participant P as ProgressAccessPolicy / ProgressRuleValidator
    participant R as ProgressSubmissionRepository
    participant DB as PostgreSQL

    E->>A: clique « Déclarer une progression » (formulaire)
    A->>I: progressApi.submit(id, {stage, %, livrables})
    I->>C: GET /api/auth/csrf puis POST /api/.../progress-submissions<br/>(en-tête X-XSRF-TOKEN + cookie XSRF-TOKEN)
    C->>S: submitForStudent(id, stage, ...)
    S->>S: CurrentUserProvider : identité + rôle STUDENT
    S->>P: assertStudentOwner + règles (étape, %, livrables)
    S->>R: countByInternshipIdAndStage → attemptNumber+1
    R->>DB: INSERT progress_submission (SUBMITTED) + deliverables (1 transaction)
    DB-->>S: OK
    S-->>C: ProgressSubmissionResponse
    C-->>I: 201 Created (JSON)
    I-->>A: Observable résolu
    A-->>E: toast « déclaration envoyée », liste rechargée
```

**Explication courte** : le CSR, c'est « le navigateur exécute de
l'Angular qui parle à l'API en JSON ». La session et le CSRF sont les
mêmes que pour le SSR ; la différence, c'est que les données transitent en
JSON via Nginx et que l'UI réagit côté client.

---

## 6. Modèle de données, endpoints REST, DTOs, validation, erreurs

### 6.1 Entités JPA et leurs relations (réel, cf. `entity/`)

| Entité | Table | Rôle / relations principales |
|---|---|---|
| `User` | `user_account` (cf. `@Table` de `User.java`) | Identité unique des 4 rôles ; 1-0..1 `Student`, 1-0..1 `Teacher`. |
| `Student` / `Teacher` | profils | Étudiant (numéro, spécialités) ; enseignant (affectations de suivi). |
| `Company` | `company` | + `Address`, `ContactPerson`, 1-N `IndustrialSupervisor`. |
| `Specialty` + `StudentSpecialtyAssignment` | — | Spécialités et leur affectation aux étudiants (N-N décomposée). |
| `SupervisionAssignment` | `supervision_assignment` | L'enseignant affecté à l'étudiant (+ spécialité) ; base du suivi. |
| `Internship` | `internship` | L'agrégat : `student`, `supervision`, `company`, `industrialSupervisor`, statut, dates, type, lieu. |
| `ProgressSubmission` | `progress_submission` | Tentatives append-only : `stage`, `status`, `attemptNumber`, `submittedBy`, `decidedBy`, 1-N `Deliverable`. |
| `Deliverable` | `deliverable` | Lien vers un livrable (titre, type, URL). |
| `Meeting` | `meeting` | Réunion de suivi : date, mode (`MeetingMode`), statut (`MeetingStatus`). |
| `Observation` | `observation` | Observation/recommandation : type, contenu, auteur. |
| `InternshipStatusHistory` | `internship_status_history` | Historique append-only des changements de statut (qui, quand, motif). |
| `IndustrialSupervisor` | `industrial_supervisor` | Référent côté entreprise. |
| `SpecialtyChangeRequest` | — | Demande de changement de spécialité (+ statut). |

Enumérations à connaître : `Role` (4), `InternshipStatus`
(DRAFT/SUBMITTED/VALIDATED/IN_PROGRESS/COMPLETED/CANCELLED),
`ProgressStage` (INITIAL/MIDTERM/FINAL), `ProgressStatus`
(PENDING/SUBMITTED/VALIDATED/REJECTED), `MeetingStatus`, `MeetingMode`,
`ObservationType`, `DeliverableType`, `InternshipType`, `InternshipLocation`.

### 6.2 Endpoints REST (groupés par contrôleur, `controller/`)

| Base path | Contrôleur | Exemples d'actions |
|---|---|---|
| `/api/auth` | `AuthController` | `GET /me`, `GET /csrf`, `POST /login`, `POST /logout`, `POST /change-password` |
| `/api/internships` | `InternshipController` | `GET/PUT /{id}`, `POST /{id}/submit`, `/reject`, `/validate`, `/start`, `/complete`, `/cancel`, `GET /{id}/status-history` |
| `/api` (progress) | `ProgressManagementController` | `POST /internships/{id}/progress-submissions` (étudiant), `GET` listes + `GET .../latest` (par rôle), `GET /progress-submissions/{id}`, `POST /progress-submissions/{id}/validate` ou `/reject` (enseignant) |
| `/api/internships/{id}/meetings` + `/api/meetings` | `InternshipMeetingController`, `MeetingController` | CRUD des réunions de suivi |
| `/api/internships/{id}/supervisor-observations` | `SupervisorObservationController` | Observations de l'enseignant |
| `/api/internships/{id}/industrial-observations` | `IndustrialObservationController` | Observations de l'encadrant industriel |
| `/api/companies` | `CompanyController` | Entreprises (+ leurs encadrants : `InternshipCatalogController`) |
| `/api/specialties` / `/api/admin/specialties` | `SpecialtyController` / `AdminSpecialtyController` | Spécialités (accès admin élargi) |
| `/api/teacher` | `TeacherController` | Vue enseignant (étudiants affectés…) |
| `/api/admin` | `AdminController` | Actions admin via REST (ex. reset de mot de passe étudiant : `HttpAdminStudentPasswordResetIntegrationTest`) |
| `/api/search` | `GlobalSearchController` | Recherche globale scope par rôle : `GET /api/search?q=…` |

### 6.3 DTOs (`dto/request` et `dto/response`, 22 + 27 classes)

- Les requêtes JSON partent toujours par un **DTO de demande** validé
  (`@Valid`, annotations Jakarta : taille, obligatoires, URL…).
- Les réponses sont des **DTO de réponse** construits dans les services :
  l'entité JPA ne quitte jamais la couche persistance (ex.
  `InternshipResponse`, `ProgressSubmissionResponse`). Pour un même
  endpoint, le DTO dépend du rôle connecté : l'étudiant/enseignant voit
  `ProgressSubmissionResponse`, l'encadrant industriel une version
  restreinte `ProgressSubmissionIndustrialResponse`
  (`ProgressManagementController`, cf. le commentaire de classe).

### 6.4 Validation et gestion des erreurs

- **Contrôle à l'entrée** : `GlobalExceptionHandler`
  (`advice/GlobalExceptionHandler.java`) est un `@RestControllerAdvice`
  qui transforme chaque exception en un JSON `ApiErrorResponse`
  (`timestamp, status, error, message, path, fieldErrors`) :
  - `MethodArgumentNotValidException` / `ConstraintViolationException`
    → **400** avec `fieldErrors` (message par champ) ;
  - corps JSON illisible, paramètre manquant → **400** ;
  - `NoSuchElementException` → **404** ;
  - `AccessDeniedException` / `SecurityException` → **403** ;
  - `AuthenticationException` → **401** ;
  - `IllegalStateException` (ex. « transition de statut interdite »)
    → **409** ; doublons (compte, affectation, spécialité) → **409** ;
  - inattendu → **500** avec message masqué.
- **Côté SSR** : les erreurs du contrôleur web sont gérées par
  `controller/web/WebExceptionHandler.java` : redirection vers
  `templates/error/403.html`, `404.html`, `500.html` avec message flash ;
  la validation des formulaires passe par `BindingResult` et redirige sur
  la page avec les erreurs affichées.
- **Côté CSR** : l'erreur JSON est normalisée par
  `frontend/src/app/shared/models/api-error.ts` (`normalizeApiError`) et
  affichée dans les composants (panneau `alert--error`).

**À dire à l'oral** : « Une seule brique traduit les exceptions en
erreurs HTTP propres, et l'UI Angular transforme ce JSON en messages
lisibles ; les règles métier sont testées par des validateurs dédiés
(cf. §9). »

---

## 7. Sécurité : connexion, session, CSRF, rôles, propriété

Tout est câblé dans `config/SecurityConfig.java` + le paquet `security/`.
Pas de JWT : **authentification par session HTTP**, une seule session
partagée entre le SSR (port 8080) et le CSR (port 8081).

### 7.1 Connexion

- **SSR** : formulaire `POST /login` (`templates/auth/login.html`,
  `AuthWebController`). Vérification BCrypt des mots de passe
  (`security/CustomUserDetailsService.java` charge l'utilisateur ; les
  mots de passe sont hachés en BCrypt dans `user_account`).
- **CSR** : `POST /api/auth/login` (`AuthController`) avec le même
  `AuthenticationManager` → **même provider, même session**.
- **Après connexion réussie** :
  `security/RoleBasedAuthenticationSuccessHandler.java` renvoie chacun
  chez lui : admin → `/app/admin` (SSR), enseignant → `/csr/teacher`,
  étudiant → `/csr/student` (CSR, port 8081 via
  `security/PublicUrlResolver.java` + la propriété
  `app.public.csr-base-url=/csr`).
  L'encadrant industriel tombe sur `/app/account/unavailable`
  (page « votre compte n'a pas d'espace d'interface »).
- Le **changement d'identifiant de session** après login
  (`changeSessionId` dans `AuthController.login`) protège de la
  fixation de session.
- **Mot de passe temporaire** : un compte créé par l'admin
  (étudiant/enseignant) reçoit un mot de passe temporaire
  (`security/TemporaryPasswordGenerator.java`) et
  `mustChangePassword=true` ; tant qu'il ne l'a pas changé,
  l'interface l'envoie vers `/app/account/password`
  (`templates/account/password-change.html`) et **tous les endpoints
  métier sont bloqués** (voir 7.3).

### 7.2 CSRF (double-submit par cookie + en-tête)

- Le jeton CSRF vit dans un **cookie `XSRF-TOKEN`** avec
  `CookieCsrfTokenRepository.withHttpOnlyFalse()` (lisible en JS par
  l'SPA ; `SecurityConfig`, bean `csrfTokenRepository`).
- **SSR** : le template affiche le token masqué `_csrf` dans le
  formulaire ; `security/CsrfCookieFilter.java` force l'écriture du
  cookie **avant** que la page ne soit rendue (sinon le cookie serait
  perdu sur les grosses pages Thymeleaf).
- **CSR** : `GET /api/auth/csrf` rend le token ;
  `SpaCsrfTokenRequestHandler` (`security/SpaCsrfTokenRequestHandler.java`)
  le rend disponible côté SPA ; l'intercepteur Angular
  (`csrf.interceptor.ts`) envoie `X-XSRF-TOKEN` sur toutes les écritures.
- La vérification reste stricte : le cookie **et** l'en-tête doivent
  correspondre.

### 7.3 Rôles et règles d'accès (le « roleGate »)

- Les routes métier (espaces `/app/admin/**`, `/csr/teacher/**`,
  `/csr/student/**`, et `/api/**` en général) demandent :
  **rôle exact ET pas de mot de passe temporaire** — c'est le gate
  personnalisé `roleGate` d'`SecurityConfig` (qui renvoie
  `403/401` sinon).
- `anyRequest().denyAll()` : ce qui n'est pas explicitement autorisé est
  refusé.
- **Accès aux données (propriété)** : dans les services, jamais le
  client ne dit « je suis l'utilisateur 42 » : c'est
  `security/CurrentUserProvider.java` qui lit **l'identité depuis la
  session** (`SecurityContextHolder`), et refuse un compte à mot de
  passe temporaire. Puis :
  - `assertStudentOwner` : l'étudiant n'accède qu'à ses stages ;
  - `assertTeacherAssignee` : l'enseignant n'agit que sur les stages de
    ses étudiants affectés ;
  - `assertIndustrialAssignee` : l'encadrant industriel voit uniquement la
    projection restreinte de ses stages.

**À dire à l'oral** : « La sécurité est à deux niveaux : Spring
Security contrôle l'accès aux **routes** (rôle + mot de passe changé),
et la couche service contrôle l'accès aux **lignes** (propriété du
stage). L'identité vient toujours de la session, jamais du client. »

---

## 8. Docker, Compose, Nginx, Flyway — fichier par fichier

### `Dockerfile` (racine, backend)

- **Étape build** : `maven:3.9-eclipse-temurin-21` → `mvn package`
  (tests sautés) → extrait le jar.
- **Étape runtime** : `eclipse-temurin:21-jre-jammy`, curl installé
  (healthcheck), **utilisateur non-root** `appuser` (uid 10001),
  `EXPOSE 8080`, entrée `java -jar /app/app.jar`.

### `frontend/Dockerfile`

- **Étape build** : `node:24.15.0-alpine` → `npm ci` → build Angular
  production avec `--base-href /csr/` (l'app vit sous `/csr`).
- **Étape runtime** : `nginx:1.27-alpine`, `COPY nginx.conf` en
  `default.conf`, les fichiers Angular dans `/usr/share/nginx/html`.

### `frontend/nginx.conf`

- `listen 80`, `absolute_redirect off`.
- **`/csr/`** : sert les fichiers Angular avec *fallback* SPA
  (`try_files ... @angular` → `index.html`) pour les routes Angular.
- **`/api/`** : proxy `http://backend:8080` (avec `X-Forwarded-*`).
- **Redirections** : `/app/teacher` → `/csr/teacher`, `/app/student`
  → `/csr/student` (l'ancien lien SSR pointe vers l'UI moderne).
- **Proxy vers le backend** : `/app/admin/`, `/app/account/`, `/login`,
  `/app/supervisor`, et par défaut `/` (les pages SSR + les assets
  `/css /js /img`).

### `compose.yaml` (le stack utilisateur, 3 services)

- `postgres` : `postgres:17`, base + utilisateur depuis `.env`,
  **port publié `127.0.0.1:5433`**, volume `postgres_data`, healthcheck
  `pg_isready`, `restart: unless-stopped`.
- `backend` : construit depuis `Dockerfile` (image
  `internship-management-backend:phase4`), env
  `SPRING_DATASOURCE_*` (mot de passe = `DB_PASSWORD`, **obligatoire**,
  `:?` Compose refuse de démarrer sans), `ddl-auto=validate`, port
  interne 8080, healthcheck `curl /login`, **dépends de postgres
  healthy**, variables bootstrap admin (§2.3, défauts vides/faux).
- `frontend` : construit depuis `frontend/Dockerfile`,
  **`8081:80`**, dépend de backend healthy, healthcheck `wget /csr/`.

### `compose.disposable.yaml` (le stack tests)

Même chose mais : base `internship_test`, **tmpfs** pour les données
Postgres (rien ne persiste), `SPRING_FLYWAY_BASELINE_ON_MIGRATE=false`,
`DB_PASSWORD` exigé dans la **variable de shell** (pas de `.env`),
aucun port de base publié. C'est le stack utilisé par
`tmp-workflow.mjs` / `tmp-audit-final.mjs` (port front 18081).

### Flyway + `application.properties`

- `spring.flyway.enabled=true`, **`baseline-on-migrate=false`**,
  `baseline-version=1` : la base « vivante » a déjà l'historique
  Flyway (baseline v1, le schéma initial), donc on ne recrée pas
  d'historique.
- La migration : `src/main/resources/db/migration/V1__baseline.sql`
  (le DDL de référence du schéma).
- `spring.jpa.hibernate.ddl-auto=validate` : Hibernate ne fait que
  **vérifier** que les entités correspondent au schéma ; s'il y a une
  divergence, l'app refuse de démarrer (sécurité contre un schéma
  pourri).

### `.env.example`

`POSTGRES_DB=internship_db`, `POSTGRES_USER=internship_user`,
`DB_PASSWORD=<à remplacer>` : on copie ce fichier en `.env` avec un mot
de passe local ; **le `.env` réel ne doit jamais être commité**
(`.gitignore`), et on ne réutilise jamais un mot de passe de
production.

**À dire à l'oral** : « Le schéma est géré par Flyway (une migration
baseline), Hibernate ne vérifie ; le conteneur de base n'est jamais
public, et le stack de tests est jetable (tmpfs). »

---

## 9. Les tests : ce qui est couvert, comment les lancer en sécurité, ce qui manque

### Ce qu'il y a (réel, `src/test/` : 66 classes Java + 1 template)

| Famille | Classes (exemples) | Ce qu'elles vérifient |
|---|---|---|
| **Unitaires service** | `unit/service/AdminServiceTest`, `InternshipServiceTest`, `ProgressManagementServiceTest`, `MeetingServiceTest`, `ObservationServiceTest`, `PasswordChangeServiceTest`, `SpecialtyServiceTest`, `TeacherServiceTest`, `GlobalSearchServiceTest` | Logique métier (statuts, droits, créations, reset de mdp) avec repositories **mockés**. |
| **Unitaires règles** | `unit/validator/ProgressRuleValidatorTest`, `ProgressAccessPolicyTest`, `InternshipAccessPolicyTest`, `unit/validation/SpecialtyUpsertRequestValidationTest` | Les règles de progression et la validation des DTOs. |
| **Unitaires sécurité** | `unit/security/CurrentUserProviderTest`, `security/PublicUrlResolverTest` | Le provider d'identité et les URLs publiques. |
| **Bootstrap admin** | `config/FirstAdminBootstrapRunnerTest`, `FirstAdminBootstrapServiceTest`, `MessageSourceTest` | Création du premier admin (verrou, idempotence) + i18n. |
| **Persistance (intégration réelle)** | `persistence/entity/*PersistenceTest` (10), `persistence/repository/*RepositoryTest` (8), `persistence/history/*`, `persistence/locking/PessimisticLockingTest`, `persistence/transaction/TransactionRollbackTest` + `DirtyCheckingTest` | Le JPA **sur une vraie base PostgreSQL Testcontainer** : mapping, requêtes repository, verrouillage pessimiste, rollback de transaction. |
| **HTTP (intégration)** | `http/HttpAuthenticationIntegrationTest`, `HttpCsrfAuthIntegrationTest`, `HttpPasswordChangeIntegrationTest`, `HttpRoleAuthorizationIntegrationTest`, `HttpAdminStudentPasswordResetIntegrationTest` (+ support `HttpFixtures`) | Les endpoints `/api/auth/**`, le CSRF, les rôles sur les vraies routes. |
| **SSR (intégration Thymeleaf)** | `web/ssr/AdminWebSsrIntegrationTest`, `SecurityWebSsrIntegrationTest`, `RenderingWebSsrIntegrationTest`, `LocaleSwitchingTest`, `ArabicLocalizationWebSsrIntegrationTest`, `SsrDesignHarmonizationTest`, `ToastNotificationWebSsrIntegrationTest`, `UiPreferencesWebSsrIntegrationTest` | Le rendu HTML des pages admin, la sécurité des routes SSR, i18n AR (RTL), toasts. |
| **Navigateur (Playwright)** | `tmp-workflow.mjs` (27 checks), `tmp-audit-final.mjs` (44 écrans), `tmp-i18n-persist.mjs` (12), `tmp-search-check.mjs`, `tmp-logout-test.mjs` | Le vrai parcours dans Chrome (comptes de test `*.test@example.invalid`). |

### Comment les lancer en sécurité

- **Tests Java** : `mvn test` (ou `.\mvnw test`).
  - Les tests de persistance utilisent **Testcontainers** : PostgreSQL
    **éphémère**, hors Compose, `ddl-auto=create-drop` et Flyway
    désactivés (`src/test/resources/application-test.properties`) :
    **la base utilisateur n'est jamais touchée**.
  - Les tests HTTP/SSR tournent sur le même contexte éphémère.
- **Tests navigateur** : le stack **jetable** (`compose.disposable.yaml`)
  en tmpfs — encore une fois aucune donnée durable n'est modifiée ; on
  termine par `docker compose -p internship-verify down -v`.

### Ce qui manque (être honnête à l'oral)

- **Aucun outil de couverture** de code (pas de JaCoCo dans
  `pom.xml`) : on ne peut pas produire un chiffre de couverture.
- Les tests de persistance couvrent bien les entités ; **les services
  ne sont testés qu'en unitaire** (mocks), pas sur une vraie base.
- Les scripts Playwright sont préfixés `tmp-*.mjs` : ils sont des
  scripts d'audit, pas une suite E2E reproductible en CI.
- L'UI Angular a un test racine minimal (`frontend/src/app/app.spec.ts`)
  mais pas de suite de tests composants.
- ⚠️ Aucun fichier de CI/CD (GitHub Actions, etc.) n'est présent dans le
  dépôt local — les tests se lancent à la main.

---

## 10. Git / GitHub : ce que l'historique **montre réellement**

> Ici, on ne décrit que ce qui est **vraiment visible dans ce dépôt
> local** (pas ce que le rapport raconte).

### Les branches

| Branche | État observé |
|---|---|
| `master` | Branch de base du projet, pointe sur `5ae9aca` « Restore point: Arabic localization updates » (2026-12-24). |
| `work/working-application` | La branche de travail **actuelle** : `master` + **17 commits** (jusqu'à `8d773d6`, 2026-12-25). |
| (aucune branche distante) | `git branch -r` renvoie **rien** : aucune branche du distant n'est référencée localement. |

### Le distant GitHub

- Le distant **est configuré** : `git remote -v` montre
  `origin → https://github.com/NourcineAb/internship-management.git`.
- Mais **aucune branche distante n'est visible dans ce clone**
  (`git branch -r` vide, pas de `refs/remotes`), et
  `docs/verification-results.md` précise que
  `work/working-application` est **« local only, not pushed »** : le
  travail récent n'est donc **pas poussé** vers GitHub.

### Les auteurs visibles dans l'historique

- **`Benab`** : la quasi-totalité des commits de feature (feat/fix/docs/test/chore).
- **`Orca`** : des **commits de checkpoint** automatiques (format
  « orca checkpoint ref=refs/orca/checkpoints/... ») — l'agent IA qui a
  aidé au développement a laissé des points de contrôle.

### Les conventions observées

- Messages de type **conventionnel** : `feat(login): ...`,
  `docs/database: ...`, `test(verify): ...`, `chore(csr): ...`.
- Un commit par tâche ; les docs de vérification
  (`docs/verification-results.md`) sont commités avec les preuves
  (captures d'écran, résultats des scripts).

### Ce qui est **⚠️ non vérifiable** depuis le dépôt local

- Le distant `origin` pointe vers GitHub
  (`NourcineAb/internship-management`), mais **les branches distantes et
  les Pull Requests ne sont pas visibles dans ce clone** (`git branch -r`
  est vide : on n'a pas fait de `git fetch`). Le rapport parle de
  branches et de PR ; **on ne peut pas les montrer ici sans pousser**.

### Conseil pratique pour l'oral

Avant la soutenance, **pousser la branche de travail**
(`git push origin work/working-application`, et éventuellement ouvrir la
PR) pour pouvoir montrer le GitHub. En attendant, on peut dire : « le
travail est organisé sur une branche de feature `work/working-application`
avec des commits conventionnels et des checkpoints ; le dépôt distant
existe (`origin`) mais la branche n'est pas encore poussée sur ce clone. »

---

## 11. Objectifs du sujet vs ce qui est réalisé (table de synthèse)

Légende : ✅ réalisé · 🟰 partiel · ❌ manquant · ⚠️ non vérifiable.

| Objectif du sujet (`docs/specs/subject.pdf`) | État | Preuve (fichier) |
|---|---|---|
| Architecture en couches (contrôleur / service / repository) | ✅ | `controller/`, `service/`, `repository/`, `entity/` (cf. §3) |
| Application Spring Boot + MVC + JPA + Thymeleaf (SSR) | ✅ | `pom.xml` (starters thymeleaf/data-jpa/webmvc), `templates/admin/*`, `AdminWebController` |
| Interface SSR | ✅ | Espaces `/app/admin/**`, `templates/` (login, admin, account, error) |
| Exposer des services REST pour une interface CSR | ✅ | 13 contrôleurs `@RestController` (`controller/*.java`), `frontend/` Angular qui les appelle |
| Interface CSR | ✅ | `frontend/src/app` (features student/teacher, services API) |
| Code en paquets cohérents + séparation des responsabilités | ✅ | Diagramme de paquetages §3.2 ; contrôleurs = router, services = règles, repos = persistance |
| 3 rôles avec leurs fonctionnalités (admin / enseignant / étudiant) | ✅ | `Role.java` (4 rôles), `AdminWebController`, `ProgressManagementController`, `MeetingController`, etc. (cf. §1) |
| Collaborer à 3 avec Git/GitHub (branches + PR) | 🟰 | Localement : branches + commits ✅ (§10). **Remote + PR : ⚠️ non visibles dans ce clone** (pas poussé) — à pousser avant l'oral. |
| Conteneuriser + déployer avec Docker/Compose | ✅ | `Dockerfile`, `frontend/Dockerfile`, `frontend/nginx.conf`, `compose.yaml`, `compose.disposable.yaml` (§8) |
| Rapport d'architecture + diagrammes UML | 🟰 | Les **diagrammes UML demandés** (paquetages, classes, déploiement, séquences SSR/CSR) sont fournis dans **ce document** (§3, §4, §5). Le rapport complet (15-20 pages) doit être écrit par l'équipe. |
| Tests + stratégie de tests | ✅ | §9 (unitaires, persistance Testcontainers, HTTP, SSR, Playwright) |
| Vidéo de présentation | ❌ | Aucune vidéo dans le dépôt (non vérifiable ici) |

**À dire à l'oral** : « Tout l'aspect technique est en place et testé ;
le point faible est la **collaboration GitHub** : le travail est bien
organisé en branches et commits, mais le remote et les PR ne sont pas
encore poussés sur ce clone — on peut le faire avant la soutenance. »

---

## 12. Questions probables à l'oral (et quoi répondre)

> Réponses courtes, fondées sur le code. On ne ment pas : si c'est non
> vérifiable, on le dit.

1. **« Pourquoi deux interfaces (SSR + CSR) dans la même appli ? »**
   — Le sujet impose d'intégrer les deux rendus. L'admin reste en SSR
   (Thymeleaf, pages complètes), l'enseignant/l'étudiant sont en CSR
   (Angular, plus réactif pour le suivi). **Même backend, même
   session, même sécurité** ; seul le rendu change.

2. **« Comment la session est-elle partagée entre le SSR et le CSR ? »**
   — Authentification par **session HTTP** (pas de JWT). Nginx fait
   proxy sur `/api` et `/login`, donc le cookie de session et le cookie
   CSRF `XSRF-TOKEN` sont les mêmes des deux côtés.

3. **« Comment protèges-tu contre le CSRF ? »**
   — **Double-submit** : cookie `XSRF-TOKEN` (lecture JS autorisée) +
   jeton envoyé dans l'en-tête `X-XSRF-TOKEN` (CSR) ou le champ `_csrf`
   (SSR). `CsrfCookieFilter` garantit que le cookie est écrit à temps.

4. **« Un étudiant peut-il voir le stage d'un autre étudiant ? »**
   — Non. Chaque service passe par `CurrentUserProvider` (identité de la
   session) puis une **règle de propriété** (`assertStudentOwner`,
   `assertTeacherAssignee`) : seul le propriétaire / l'enseignant
   affecté y accède. Sinon **403**.

5. **« Que se passe-t-il si un stage déjà validé est rejeté ? »**
   — La machine à états refuse la transition interdite
   (`ProgressRuleValidator` / `assertTransition`) → erreur **409**
   « business conflict ». L'historique append-only est conservé.

6. **« Pourquoi les sous-versions de progression sont-elles
   append-only ? »**
   — Une resoumission insère une **nouvelle tentative**
   (`attemptNumber+1`) ; on ne modifie jamais l'historique : c'est une
   trace d'audit fiable du suivi du stage.

7. **« Comment gères-tu le schéma de base ? »**
   — **Flyway** avec une migration baseline `V1__baseline.sql`
   (schéma de référence), `ddl-auto=validate` : Hibernate ne vérifie
   pas de recréer. La base vivante a déjà l'historique Flyway.

8. **« Comment crées-tu le premier admin ? »**
   — Option par **variables d'environnement**
   (`APP_BOOTSTRAP_ADMIN_*`), désactivée par défaut ; un **verrou
   advisory** PostgreSQL empêche deux admins ; le compte a
   `mustChangePassword` → mot de passe temporaire forcé.

9. **« Comment testes-tu la persistance sans casser ta base ? »**
   — **Testcontainers** : un PostgreSQL éphémère, `create-drop`,
   Flyway off (`application-test.properties`). La base utilisateur est
   intacte. Le stack navigateur tourne sur `compose.disposable.yaml`
   (tmpfs).

10. **« Le mot de passe est-il en clair ? »**
    — Non : **BCrypt** (dans `user_account`). Le mot de passe n'est
    **jamais renvoyé** par une API (pas d'écho de credentials).

11. **« L'encadrant industriel, c'est quoi ? »**
    — Un **4ᵉ rôle** ajouté au sujet (le sujet en demande 3) : référent
    côté entreprise ; il n'a **pas d'interface** (page « compte
    indisponible »), il n'est que **donnée** (table
    `industrial_supervisor`) et voit une **projection restreinte** de
    ses stages via l'API.

12. **« Que ferait l'admin pédagogique dans cette appli ? »**
    — Gère le « qui » : étudiants, enseignants, entreprises,
    spécialités, **affectations de suivi** (enseignant↔étudiant),
    consulte les stages + statistiques, et **fait avancer** les stages
    (valide/démarre/termine/annule/rejette avec motif).

---

## Annexe — où trouver quoi (index rapide)

| Besoin | Emplacement |
|---|---|
| Rôles / statuts / étapes | `src/main/java/com/iit/internship/entity/*.java` |
| Règles métier | `service/*Service.java`, `validator/*` |
| Sécurité | `config/SecurityConfig.java`, `security/*` |
| Pages admin (SSR) | `controller/web/AdminWebController.java`, `templates/admin/` |
| API REST | `controller/*.java` (cf. §6.2) |
| App CSR (Angular) | `frontend/src/app/{features,core,shared}` |
| Docker / Compose / Nginx | `Dockerfile`, `frontend/Dockerfile`, `frontend/nginx.conf`, `compose.yaml`, `compose.disposable.yaml` |
| Schéma / migrations | `src/main/resources/db/migration/V1__baseline.sql`, `application.properties` |
| Tests | `src/test/java/...`, `tmp-*.mjs` |
| Données de démo / backup | `docs/database/seed_related_data.sql`, `backups/` |



