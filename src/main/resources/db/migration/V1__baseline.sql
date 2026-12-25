--
-- PostgreSQL database dump
--


-- Dumped from database version 17.12 (Debian 17.12-1.pgdg13+1)
-- Dumped by pg_dump version 17.12 (Debian 17.12-1.pgdg13+1)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: app_users; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.app_users (
    id bigint NOT NULL,
    created_at timestamp(6) with time zone,
    email character varying(255) NOT NULL,
    enabled boolean NOT NULL,
    first_name character varying(100) NOT NULL,
    last_name character varying(100) NOT NULL,
    password_hash character varying(255) NOT NULL,
    role character varying(30) NOT NULL,
    updated_at timestamp(6) with time zone,
    must_change_password boolean DEFAULT false NOT NULL,
    CONSTRAINT app_users_role_check CHECK (((role)::text = ANY (ARRAY[('PEDAGOGICAL_ADMIN'::character varying)::text, ('SUPERVISOR_TEACHER'::character varying)::text, ('STUDENT'::character varying)::text, ('INDUSTRIAL_SUPERVISOR'::character varying)::text])))
);


--
-- Name: app_users_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.app_users_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: companies; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.companies (
    id bigint NOT NULL,
    city character varying(100),
    address_line1 character varying(255),
    address_line2 character varying(255),
    postal_code character varying(20),
    contact_email character varying(255),
    contact_first_name character varying(100),
    contact_last_name character varying(100),
    contact_phone character varying(30),
    country character varying(100) NOT NULL,
    created_at timestamp(6) with time zone,
    name character varying(200) NOT NULL,
    registration_number character varying(100) NOT NULL,
    updated_at timestamp(6) with time zone
);


--
-- Name: companies_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.companies_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: deliverables; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.deliverables (
    id bigint NOT NULL,
    notes text,
    submitted_at timestamp(6) with time zone,
    title character varying(200) NOT NULL,
    type character varying(30) NOT NULL,
    url character varying(2048) NOT NULL,
    internship_id bigint NOT NULL,
    progress_submission_id bigint,
    CONSTRAINT deliverables_type_check CHECK (((type)::text = ANY (ARRAY[('CONTRACT'::character varying)::text, ('REPORT'::character varying)::text, ('TIMESHEET'::character varying)::text, ('EVALUATION_FORM'::character varying)::text, ('OTHER'::character varying)::text])))
);


--
-- Name: deliverables_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.deliverables_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: industrial_supervisors; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.industrial_supervisors (
    id bigint NOT NULL,
    name character varying(150) NOT NULL,
    email character varying(255),
    phone character varying(30),
    "position" character varying(150),
    company_id bigint NOT NULL,
    user_id bigint NOT NULL,
    created_at timestamp with time zone,
    updated_at timestamp with time zone
);


--
-- Name: industrial_supervisors_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.industrial_supervisors_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: internship_status_histories; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.internship_status_histories (
    id bigint NOT NULL,
    internship_id bigint NOT NULL,
    from_status character varying(30),
    to_status character varying(30) NOT NULL,
    event_type character varying(30) NOT NULL,
    reason character varying(2000),
    actor_user_id bigint,
    occurred_at timestamp with time zone NOT NULL,
    CONSTRAINT chk_internship_status_histories_event_type CHECK (((event_type)::text = ANY (ARRAY[('CREATE'::character varying)::text, ('SUBMIT'::character varying)::text, ('REJECT'::character varying)::text, ('VALIDATE'::character varying)::text, ('START'::character varying)::text, ('COMPLETE'::character varying)::text, ('CANCEL'::character varying)::text]))),
    CONSTRAINT chk_internship_status_histories_from_status CHECK (((from_status)::text = ANY (ARRAY[('DRAFT'::character varying)::text, ('SUBMITTED'::character varying)::text, ('VALIDATED'::character varying)::text, ('IN_PROGRESS'::character varying)::text, ('COMPLETED'::character varying)::text, ('CANCELLED'::character varying)::text]))),
    CONSTRAINT chk_internship_status_histories_to_status CHECK (((to_status)::text = ANY (ARRAY[('DRAFT'::character varying)::text, ('SUBMITTED'::character varying)::text, ('VALIDATED'::character varying)::text, ('IN_PROGRESS'::character varying)::text, ('COMPLETED'::character varying)::text, ('CANCELLED'::character varying)::text])))
);


--
-- Name: internship_status_histories_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.internship_status_histories_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: internships; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.internships (
    id bigint NOT NULL,
    created_at timestamp(6) with time zone,
    description text,
    end_date date NOT NULL,
    start_date date NOT NULL,
    status character varying(30) NOT NULL,
    title character varying(200) NOT NULL,
    updated_at timestamp(6) with time zone,
    company_id bigint,
    student_id bigint NOT NULL,
    supervision_id bigint,
    type character varying(30) NOT NULL,
    location character varying(20) NOT NULL,
    student_specialty_assignment_id bigint NOT NULL,
    industrial_supervisor_id bigint,
    CONSTRAINT chk_internships_dates CHECK ((end_date >= start_date)),
    CONSTRAINT chk_internships_location CHECK (((location)::text = ANY (ARRAY[('COMPANY'::character varying)::text, ('UNIVERSITY'::character varying)::text]))),
    CONSTRAINT chk_internships_type CHECK (((type)::text = ANY (ARRAY[('INITIAL'::character varying)::text, ('PERFECTIONNEMENT'::character varying)::text, ('PFA'::character varying)::text, ('PFE'::character varying)::text]))),
    CONSTRAINT internships_status_check CHECK (((status)::text = ANY (ARRAY[('DRAFT'::character varying)::text, ('SUBMITTED'::character varying)::text, ('VALIDATED'::character varying)::text, ('IN_PROGRESS'::character varying)::text, ('COMPLETED'::character varying)::text, ('CANCELLED'::character varying)::text])))
);


--
-- Name: internships_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.internships_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: meetings; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.meetings (
    id bigint NOT NULL,
    agenda text,
    created_at timestamp(6) with time zone,
    duration_minutes integer NOT NULL,
    location_or_link character varying(500),
    mode character varying(20) NOT NULL,
    scheduled_at timestamp(6) without time zone NOT NULL,
    status character varying(20) NOT NULL,
    updated_at timestamp(6) with time zone,
    internship_id bigint NOT NULL,
    organizer_id bigint NOT NULL,
    CONSTRAINT chk_meetings_duration CHECK ((duration_minutes > 0)),
    CONSTRAINT meetings_mode_check CHECK (((mode)::text = ANY (ARRAY[('IN_PERSON'::character varying)::text, ('VIDEO'::character varying)::text, ('PHONE'::character varying)::text]))),
    CONSTRAINT meetings_status_check CHECK (((status)::text = ANY (ARRAY[('PLANNED'::character varying)::text, ('COMPLETED'::character varying)::text, ('CANCELLED'::character varying)::text])))
);


--
-- Name: meetings_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.meetings_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: observations; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.observations (
    id bigint NOT NULL,
    content text NOT NULL,
    created_at timestamp(6) with time zone,
    type character varying(30) NOT NULL,
    author_id bigint NOT NULL,
    internship_id bigint NOT NULL,
    meeting_id bigint,
    CONSTRAINT observations_type_check CHECK (((type)::text = ANY (ARRAY[('OBSERVATION'::character varying)::text, ('RECOMMENDATION'::character varying)::text, ('FEEDBACK'::character varying)::text])))
);


--
-- Name: observations_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.observations_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: progress_submissions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.progress_submissions (
    id bigint NOT NULL,
    progress_percentage integer,
    reported_at date,
    stage character varying(30) NOT NULL,
    status character varying(30) NOT NULL,
    submitted_at timestamp(6) with time zone,
    summary text,
    decided_at timestamp(6) with time zone,
    validator_comment text,
    internship_id bigint NOT NULL,
    decided_by bigint,
    attempt_number integer NOT NULL,
    submitted_by bigint NOT NULL,
    rejection_reason text,
    created_at timestamp with time zone,
    CONSTRAINT chk_progress_submissions_attempt_number CHECK ((attempt_number >= 1)),
    CONSTRAINT chk_progress_submissions_percentage CHECK (((progress_percentage >= 0) AND (progress_percentage <= 100))),
    CONSTRAINT progress_submissions_stage_check CHECK (((stage)::text = ANY (ARRAY[('INITIAL'::character varying)::text, ('MIDTERM'::character varying)::text, ('FINAL'::character varying)::text]))),
    CONSTRAINT progress_submissions_status_check CHECK (((status)::text = ANY (ARRAY[('PENDING'::character varying)::text, ('SUBMITTED'::character varying)::text, ('VALIDATED'::character varying)::text, ('REJECTED'::character varying)::text])))
);


--
-- Name: progress_submissions_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.progress_submissions_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: specialties; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.specialties (
    id bigint NOT NULL,
    code character varying(50) NOT NULL,
    name character varying(150) NOT NULL,
    description character varying(1000),
    active boolean NOT NULL
);


--
-- Name: specialties_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.specialties_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: specialty_change_requests; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.specialty_change_requests (
    id bigint NOT NULL,
    student_id bigint NOT NULL,
    requested_specialty_id bigint NOT NULL,
    current_assignment_id bigint,
    academic_year integer NOT NULL,
    requested_effective_date date NOT NULL,
    reason character varying(2000) NOT NULL,
    status character varying(20) NOT NULL,
    submitted_at timestamp with time zone,
    decided_by_user_id bigint,
    decided_at timestamp with time zone,
    decision_comment character varying(2000),
    CONSTRAINT chk_specialty_change_requests_status CHECK (((status)::text = ANY (ARRAY[('PENDING'::character varying)::text, ('APPROVED'::character varying)::text, ('REJECTED'::character varying)::text])))
);


--
-- Name: specialty_change_requests_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.specialty_change_requests_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: student_specialty_assignments; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.student_specialty_assignments (
    id bigint NOT NULL,
    student_id bigint NOT NULL,
    specialty_id bigint NOT NULL,
    academic_year integer NOT NULL,
    start_date date NOT NULL,
    end_date date,
    created_at timestamp with time zone
);


--
-- Name: student_specialty_assignments_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.student_specialty_assignments_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: students; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.students (
    user_id bigint NOT NULL,
    phone character varying(30),
    program character varying(150),
    student_number character varying(50) NOT NULL,
    year_of_study integer
);


--
-- Name: supervision_assignments; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.supervision_assignments (
    id bigint NOT NULL,
    academic_year integer NOT NULL,
    assigned_at timestamp(6) with time zone NOT NULL,
    student_id bigint NOT NULL,
    teacher_id bigint NOT NULL
);


--
-- Name: supervision_assignments_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.supervision_assignments_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: teacher_specialties; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.teacher_specialties (
    teacher_id bigint NOT NULL,
    specialty_id bigint NOT NULL
);


--
-- Name: teachers; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.teachers (
    user_id bigint NOT NULL,
    department character varying(150),
    office character varying(100),
    phone character varying(30),
    title character varying(30),
    CONSTRAINT teachers_title_check CHECK (((title)::text = ANY (ARRAY[('PROFESSOR'::character varying)::text, ('ASSOCIATE_PROFESSOR'::character varying)::text, ('LECTURER'::character varying)::text, ('INSTRUCTOR'::character varying)::text])))
);


--
-- Name: app_users app_users_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.app_users
    ADD CONSTRAINT app_users_pkey PRIMARY KEY (id);


--
-- Name: companies companies_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.companies
    ADD CONSTRAINT companies_pkey PRIMARY KEY (id);


--
-- Name: deliverables deliverables_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.deliverables
    ADD CONSTRAINT deliverables_pkey PRIMARY KEY (id);


--
-- Name: industrial_supervisors industrial_supervisors_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.industrial_supervisors
    ADD CONSTRAINT industrial_supervisors_pkey PRIMARY KEY (id);


--
-- Name: internship_status_histories internship_status_histories_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.internship_status_histories
    ADD CONSTRAINT internship_status_histories_pkey PRIMARY KEY (id);


--
-- Name: internships internships_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.internships
    ADD CONSTRAINT internships_pkey PRIMARY KEY (id);


--
-- Name: meetings meetings_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.meetings
    ADD CONSTRAINT meetings_pkey PRIMARY KEY (id);


--
-- Name: observations observations_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.observations
    ADD CONSTRAINT observations_pkey PRIMARY KEY (id);


--
-- Name: progress_submissions progress_records_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.progress_submissions
    ADD CONSTRAINT progress_records_pkey PRIMARY KEY (id);


--
-- Name: specialties specialties_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.specialties
    ADD CONSTRAINT specialties_pkey PRIMARY KEY (id);


--
-- Name: specialty_change_requests specialty_change_requests_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.specialty_change_requests
    ADD CONSTRAINT specialty_change_requests_pkey PRIMARY KEY (id);


--
-- Name: student_specialty_assignments student_specialty_assignments_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.student_specialty_assignments
    ADD CONSTRAINT student_specialty_assignments_pkey PRIMARY KEY (id);


--
-- Name: students students_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.students
    ADD CONSTRAINT students_pkey PRIMARY KEY (user_id);


--
-- Name: supervision_assignments supervision_assignments_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.supervision_assignments
    ADD CONSTRAINT supervision_assignments_pkey PRIMARY KEY (id);


--
-- Name: teachers teachers_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.teachers
    ADD CONSTRAINT teachers_pkey PRIMARY KEY (user_id);


--
-- Name: app_users uk_app_users_email; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.app_users
    ADD CONSTRAINT uk_app_users_email UNIQUE (email);


--
-- Name: companies uk_companies_registration_number; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.companies
    ADD CONSTRAINT uk_companies_registration_number UNIQUE (registration_number);


--
-- Name: industrial_supervisors uk_industrial_supervisors_user_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.industrial_supervisors
    ADD CONSTRAINT uk_industrial_supervisors_user_id UNIQUE (user_id);


--
-- Name: progress_submissions uk_progress_submissions_internship_stage_attempt; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.progress_submissions
    ADD CONSTRAINT uk_progress_submissions_internship_stage_attempt UNIQUE (internship_id, stage, attempt_number);


--
-- Name: specialties uk_specialties_code; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.specialties
    ADD CONSTRAINT uk_specialties_code UNIQUE (code);


--
-- Name: specialties uk_specialties_name; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.specialties
    ADD CONSTRAINT uk_specialties_name UNIQUE (name);


--
-- Name: students uk_students_student_number; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.students
    ADD CONSTRAINT uk_students_student_number UNIQUE (student_number);


--
-- Name: supervision_assignments uk_supervision_assignment_student_teacher_year; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.supervision_assignments
    ADD CONSTRAINT uk_supervision_assignment_student_teacher_year UNIQUE (student_id, teacher_id, academic_year);


--
-- Name: teacher_specialties uk_teacher_specialties_teacher_specialty; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.teacher_specialties
    ADD CONSTRAINT uk_teacher_specialties_teacher_specialty UNIQUE (teacher_id, specialty_id);


--
-- Name: idx_app_users_role; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_app_users_role ON public.app_users USING btree (role);


--
-- Name: idx_companies_name; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_companies_name ON public.companies USING btree (name);


--
-- Name: idx_deliverables_internship; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_deliverables_internship ON public.deliverables USING btree (internship_id);


--
-- Name: idx_industrial_supervisors_company; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_industrial_supervisors_company ON public.industrial_supervisors USING btree (company_id);


--
-- Name: idx_industrial_supervisors_email; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_industrial_supervisors_email ON public.industrial_supervisors USING btree (email);


--
-- Name: idx_internship_status_histories_internship; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_internship_status_histories_internship ON public.internship_status_histories USING btree (internship_id);


--
-- Name: idx_internship_status_histories_occurred; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_internship_status_histories_occurred ON public.internship_status_histories USING btree (occurred_at);


--
-- Name: idx_internships_company; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_internships_company ON public.internships USING btree (company_id);


--
-- Name: idx_internships_industrial_supervisor; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_internships_industrial_supervisor ON public.internships USING btree (industrial_supervisor_id);


--
-- Name: idx_internships_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_internships_status ON public.internships USING btree (status);


--
-- Name: idx_internships_student; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_internships_student ON public.internships USING btree (student_id);


--
-- Name: idx_internships_student_specialty_assignment; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_internships_student_specialty_assignment ON public.internships USING btree (student_specialty_assignment_id);


--
-- Name: idx_internships_supervision; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_internships_supervision ON public.internships USING btree (supervision_id);


--
-- Name: idx_internships_type_location; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_internships_type_location ON public.internships USING btree (type, location);


--
-- Name: idx_meetings_internship; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_meetings_internship ON public.meetings USING btree (internship_id);


--
-- Name: idx_meetings_scheduled_at; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_meetings_scheduled_at ON public.meetings USING btree (scheduled_at);


--
-- Name: idx_observations_created_at; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_observations_created_at ON public.observations USING btree (created_at);


--
-- Name: idx_observations_internship; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_observations_internship ON public.observations USING btree (internship_id);


--
-- Name: idx_progress_submissions_internship_stage; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_progress_submissions_internship_stage ON public.progress_submissions USING btree (internship_id, stage);


--
-- Name: idx_progress_submissions_submitted_by; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_progress_submissions_submitted_by ON public.progress_submissions USING btree (submitted_by);


--
-- Name: idx_specialty_change_requests_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_specialty_change_requests_status ON public.specialty_change_requests USING btree (status);


--
-- Name: idx_specialty_change_requests_student; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_specialty_change_requests_student ON public.specialty_change_requests USING btree (student_id);


--
-- Name: idx_student_specialty_assignments_specialty; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_student_specialty_assignments_specialty ON public.student_specialty_assignments USING btree (specialty_id);


--
-- Name: idx_student_specialty_assignments_student; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_student_specialty_assignments_student ON public.student_specialty_assignments USING btree (student_id);


--
-- Name: idx_supervision_assignments_teacher; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_supervision_assignments_teacher ON public.supervision_assignments USING btree (teacher_id);


--
-- Name: idx_supervision_assignments_year; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_supervision_assignments_year ON public.supervision_assignments USING btree (academic_year);


--
-- Name: supervision_assignments fk11ny0e1rnxof0hb387qdp0o0t; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.supervision_assignments
    ADD CONSTRAINT fk11ny0e1rnxof0hb387qdp0o0t FOREIGN KEY (student_id) REFERENCES public.students(user_id);


--
-- Name: deliverables fk11w8v6wrptstk7gvonbolrotq; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.deliverables
    ADD CONSTRAINT fk11w8v6wrptstk7gvonbolrotq FOREIGN KEY (internship_id) REFERENCES public.internships(id);


--
-- Name: meetings fk2a84rvv2x2h4ihrpn30735vsr; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.meetings
    ADD CONSTRAINT fk2a84rvv2x2h4ihrpn30735vsr FOREIGN KEY (organizer_id) REFERENCES public.teachers(user_id);


--
-- Name: deliverables fk_deliverables_progress_submission; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.deliverables
    ADD CONSTRAINT fk_deliverables_progress_submission FOREIGN KEY (progress_submission_id) REFERENCES public.progress_submissions(id);


--
-- Name: industrial_supervisors fk_industrial_supervisors_company; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.industrial_supervisors
    ADD CONSTRAINT fk_industrial_supervisors_company FOREIGN KEY (company_id) REFERENCES public.companies(id);


--
-- Name: industrial_supervisors fk_industrial_supervisors_user; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.industrial_supervisors
    ADD CONSTRAINT fk_industrial_supervisors_user FOREIGN KEY (user_id) REFERENCES public.app_users(id);


--
-- Name: internship_status_histories fk_internship_status_histories_actor; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.internship_status_histories
    ADD CONSTRAINT fk_internship_status_histories_actor FOREIGN KEY (actor_user_id) REFERENCES public.app_users(id);


--
-- Name: internship_status_histories fk_internship_status_histories_internship; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.internship_status_histories
    ADD CONSTRAINT fk_internship_status_histories_internship FOREIGN KEY (internship_id) REFERENCES public.internships(id);


--
-- Name: internships fk_internships_industrial_supervisor; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.internships
    ADD CONSTRAINT fk_internships_industrial_supervisor FOREIGN KEY (industrial_supervisor_id) REFERENCES public.industrial_supervisors(id);


--
-- Name: internships fk_internships_student_specialty_assignment; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.internships
    ADD CONSTRAINT fk_internships_student_specialty_assignment FOREIGN KEY (student_specialty_assignment_id) REFERENCES public.student_specialty_assignments(id);


--
-- Name: progress_submissions fk_progress_submissions_decided_by; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.progress_submissions
    ADD CONSTRAINT fk_progress_submissions_decided_by FOREIGN KEY (decided_by) REFERENCES public.teachers(user_id);


--
-- Name: progress_submissions fk_progress_submissions_submitted_by; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.progress_submissions
    ADD CONSTRAINT fk_progress_submissions_submitted_by FOREIGN KEY (submitted_by) REFERENCES public.app_users(id);


--
-- Name: specialty_change_requests fk_specialty_change_requests_assignment; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.specialty_change_requests
    ADD CONSTRAINT fk_specialty_change_requests_assignment FOREIGN KEY (current_assignment_id) REFERENCES public.student_specialty_assignments(id);


--
-- Name: specialty_change_requests fk_specialty_change_requests_decided_by; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.specialty_change_requests
    ADD CONSTRAINT fk_specialty_change_requests_decided_by FOREIGN KEY (decided_by_user_id) REFERENCES public.app_users(id);


--
-- Name: specialty_change_requests fk_specialty_change_requests_specialty; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.specialty_change_requests
    ADD CONSTRAINT fk_specialty_change_requests_specialty FOREIGN KEY (requested_specialty_id) REFERENCES public.specialties(id);


--
-- Name: specialty_change_requests fk_specialty_change_requests_student; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.specialty_change_requests
    ADD CONSTRAINT fk_specialty_change_requests_student FOREIGN KEY (student_id) REFERENCES public.students(user_id);


--
-- Name: student_specialty_assignments fk_student_specialty_assignments_specialty; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.student_specialty_assignments
    ADD CONSTRAINT fk_student_specialty_assignments_specialty FOREIGN KEY (specialty_id) REFERENCES public.specialties(id);


--
-- Name: student_specialty_assignments fk_student_specialty_assignments_student; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.student_specialty_assignments
    ADD CONSTRAINT fk_student_specialty_assignments_student FOREIGN KEY (student_id) REFERENCES public.students(user_id);


--
-- Name: teacher_specialties fk_teacher_specialties_specialty; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.teacher_specialties
    ADD CONSTRAINT fk_teacher_specialties_specialty FOREIGN KEY (specialty_id) REFERENCES public.specialties(id);


--
-- Name: teacher_specialties fk_teacher_specialties_teacher; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.teacher_specialties
    ADD CONSTRAINT fk_teacher_specialties_teacher FOREIGN KEY (teacher_id) REFERENCES public.teachers(user_id);


--
-- Name: students fkaxlph8dqkilnnhhxdvqthd18b; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.students
    ADD CONSTRAINT fkaxlph8dqkilnnhhxdvqthd18b FOREIGN KEY (user_id) REFERENCES public.app_users(id);


--
-- Name: internships fked66ngjgoaaoycrxe12e2cnbv; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.internships
    ADD CONSTRAINT fked66ngjgoaaoycrxe12e2cnbv FOREIGN KEY (supervision_id) REFERENCES public.supervision_assignments(id);


--
-- Name: meetings fkeoibdxr14el8qxq1usl9ta8p7; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.meetings
    ADD CONSTRAINT fkeoibdxr14el8qxq1usl9ta8p7 FOREIGN KEY (internship_id) REFERENCES public.internships(id);


--
-- Name: progress_submissions fkjyfo6o6dha11pqsy6h36c1man; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.progress_submissions
    ADD CONSTRAINT fkjyfo6o6dha11pqsy6h36c1man FOREIGN KEY (internship_id) REFERENCES public.internships(id);


--
-- Name: internships fkkmqhv1l86m6qrqgfftoy92vy6; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.internships
    ADD CONSTRAINT fkkmqhv1l86m6qrqgfftoy92vy6 FOREIGN KEY (student_id) REFERENCES public.students(user_id);


--
-- Name: internships fkkw009ia6w9ui3095scywptogh; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.internships
    ADD CONSTRAINT fkkw009ia6w9ui3095scywptogh FOREIGN KEY (company_id) REFERENCES public.companies(id);


--
-- Name: supervision_assignments fkm9bf540p8sg83b2dls2u1t1j0; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.supervision_assignments
    ADD CONSTRAINT fkm9bf540p8sg83b2dls2u1t1j0 FOREIGN KEY (teacher_id) REFERENCES public.teachers(user_id);


--
-- Name: observations fknq16jbcexaclvf6gpuu79y2a1; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.observations
    ADD CONSTRAINT fknq16jbcexaclvf6gpuu79y2a1 FOREIGN KEY (author_id) REFERENCES public.app_users(id);


--
-- Name: observations fknv5db8xa2pybwno6ndcjhhhm5; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.observations
    ADD CONSTRAINT fknv5db8xa2pybwno6ndcjhhhm5 FOREIGN KEY (meeting_id) REFERENCES public.meetings(id);


--
-- Name: observations fkp89l4h2oah7k6y41kg9tsjabo; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.observations
    ADD CONSTRAINT fkp89l4h2oah7k6y41kg9tsjabo FOREIGN KEY (internship_id) REFERENCES public.internships(id);


--
-- Name: teachers fktpbp91r3k9yfq3lqeu7ajx1kw; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.teachers
    ADD CONSTRAINT fktpbp91r3k9yfq3lqeu7ajx1kw FOREIGN KEY (user_id) REFERENCES public.app_users(id);


--
-- PostgreSQL database dump complete
--


