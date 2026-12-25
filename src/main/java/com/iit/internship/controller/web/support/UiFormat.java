package com.iit.internship.controller.web.support;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

/**
 * Presentation helpers exposed to Thymeleaf as {@code @ui}.
 *
 * <p>Display only: French labels, colour tones and date formatting. No
 * business rule lives here.
 */
@Component("ui")
public class UiFormat {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.FRENCH);
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm", Locale.FRENCH);
    private static final DateTimeFormatter INPUT_DT = DateTimeFormatter.ofPattern("EEE d MMM yyyy, HH:mm", Locale.FRENCH);

    private final MessageSource messages;

    public UiFormat(MessageSource messages) {
        this.messages = messages;
    }

    private static final Map<String, String> LABELS = Map.ofEntries(
            Map.entry("InternshipStatus.DRAFT", "Brouillon"),
            Map.entry("InternshipStatus.SUBMITTED", "Soumis"),
            Map.entry("InternshipStatus.VALIDATED", "Validé"),
            Map.entry("InternshipStatus.IN_PROGRESS", "En cours"),
            Map.entry("InternshipStatus.COMPLETED", "Terminé"),
            Map.entry("InternshipStatus.CANCELLED", "Annulé"),
            Map.entry("InternshipType.INITIAL", "Stage initial"),
            Map.entry("InternshipType.PERFECTIONNEMENT", "Perfectionnement"),
            Map.entry("InternshipType.PFA", "PFA"),
            Map.entry("InternshipType.PFE", "PFE"),
            Map.entry("InternshipLocation.COMPANY", "En entreprise"),
            Map.entry("InternshipLocation.UNIVERSITY", "À l’université"),
            Map.entry("ProgressStage.INITIAL", "Étape initiale"),
            Map.entry("ProgressStage.MIDTERM", "Mi-parcours"),
            Map.entry("ProgressStage.FINAL", "Étape finale"),
            Map.entry("ProgressStatus.PENDING", "À déclarer"),
            Map.entry("ProgressStatus.SUBMITTED", "En attente de validation"),
            Map.entry("ProgressStatus.VALIDATED", "Validée"),
            Map.entry("ProgressStatus.REJECTED", "Rejetée"),
            Map.entry("MeetingStatus.PLANNED", "Planifiée"),
            Map.entry("MeetingStatus.COMPLETED", "Terminée"),
            Map.entry("MeetingStatus.CANCELLED", "Annulée"),
            Map.entry("MeetingMode.IN_PERSON", "En présentiel"),
            Map.entry("MeetingMode.VIDEO", "Visioconférence"),
            Map.entry("MeetingMode.PHONE", "Téléphone"),
            Map.entry("ObservationType.OBSERVATION", "Observation"),
            Map.entry("ObservationType.RECOMMENDATION", "Recommandation"),
            Map.entry("ObservationType.FEEDBACK", "Retour"),
            Map.entry("DeliverableType.CONTRACT", "Contrat"),
            Map.entry("DeliverableType.REPORT", "Rapport"),
            Map.entry("DeliverableType.TIMESHEET", "Feuille de présence"),
            Map.entry("DeliverableType.EVALUATION_FORM", "Fiche d’évaluation"),
            Map.entry("DeliverableType.OTHER", "Autre"),
            Map.entry("AcademicTitle.PROFESSOR", "Professeur"),
            Map.entry("AcademicTitle.ASSOCIATE_PROFESSOR", "Professeur associé"),
            Map.entry("AcademicTitle.LECTURER", "Chargé de cours"),
            Map.entry("AcademicTitle.INSTRUCTOR", "Assistant"),
            Map.entry("InternshipStatusChangeType.CREATE", "Création du dossier"),
            Map.entry("InternshipStatusChangeType.SUBMIT", "Soumission"),
            Map.entry("InternshipStatusChangeType.REJECT", "Retour en brouillon"),
            Map.entry("InternshipStatusChangeType.VALIDATE", "Validation"),
            Map.entry("InternshipStatusChangeType.START", "Démarrage du stage"),
            Map.entry("InternshipStatusChangeType.COMPLETE", "Clôture du stage"),
            Map.entry("InternshipStatusChangeType.CANCEL", "Annulation"),
            Map.entry("Role.PEDAGOGICAL_ADMIN", "Administrateur pédagogique"),
            Map.entry("Role.SUPERVISOR_TEACHER", "Enseignant encadrant"),
            Map.entry("Role.STUDENT", "Étudiant stagiaire"),
            Map.entry("Role.INDUSTRIAL_SUPERVISOR", "Tuteur industriel"));

    private static final Map<String, String> TONES = Map.ofEntries(
            Map.entry("InternshipStatus.DRAFT", "neutral"),
            Map.entry("InternshipStatus.SUBMITTED", "warning"),
            Map.entry("InternshipStatus.VALIDATED", "info"),
            Map.entry("InternshipStatus.IN_PROGRESS", "teal"),
            Map.entry("InternshipStatus.COMPLETED", "success"),
            Map.entry("InternshipStatus.CANCELLED", "danger"),
            Map.entry("ProgressStatus.PENDING", "neutral"),
            Map.entry("ProgressStatus.SUBMITTED", "warning"),
            Map.entry("ProgressStatus.VALIDATED", "success"),
            Map.entry("ProgressStatus.REJECTED", "danger"),
            Map.entry("MeetingStatus.PLANNED", "info"),
            Map.entry("MeetingStatus.COMPLETED", "success"),
            Map.entry("MeetingStatus.CANCELLED", "danger"),
            Map.entry("ObservationType.OBSERVATION", "neutral"),
            Map.entry("ObservationType.RECOMMENDATION", "teal"),
            Map.entry("ObservationType.FEEDBACK", "info"));

    /** Localized label of an enum constant, or of an enum name given as a string key ("InternshipStatus", "DRAFT"). */
    public String label(Object value) {
        if (value == null) {
            return "—";
        }
        if (value instanceof Enum<?> constant) {
            String key = key(constant);
            return messages.getMessage("ui.label." + key, null, LABELS.getOrDefault(key, constant.name()),
                    LocaleContextHolder.getLocale());
        }
        return String.valueOf(value);
    }

    /** Localized label for an enum name held in a plain string (statistics maps are keyed by name). */
    public String labelOf(String enumType, String name) {
        String key = enumType + "." + name;
        return messages.getMessage("ui.label." + key, null, LABELS.getOrDefault(key, name),
                LocaleContextHolder.getLocale());
    }

    public String toneOf(String enumType, String name) {
        return TONES.getOrDefault(enumType + "." + name, "neutral");
    }

    /** Badge tone: success, warning, danger, info, teal or neutral. */
    public String tone(Object value) {
        if (value instanceof Enum<?> constant) {
            return TONES.getOrDefault(key(constant), "neutral");
        }
        return "neutral";
    }

    public String date(Object value) {
        if (value == null) {
            return "—";
        }
        if (value instanceof LocalDate date) {
            return DATE.format(date);
        }
        if (value instanceof LocalDateTime dateTime) {
            return DATE.format(dateTime);
        }
        if (value instanceof Instant instant) {
            return DATE.format(instant.atZone(ZoneId.systemDefault()));
        }
        return String.valueOf(value);
    }

    public String dateTime(Object value) {
        if (value == null) {
            return "—";
        }
        if (value instanceof LocalDateTime dateTime) {
            return DATE_TIME.format(dateTime);
        }
        if (value instanceof Instant instant) {
            return DATE_TIME.format(instant.atZone(ZoneId.systemDefault()));
        }
        return date(value);
    }

    /** Long form used for meeting headings, e.g. "ven. 5 déc. 2026, 14:30". */
    public String dateTimeLong(LocalDateTime value) {
        return value == null ? "—" : INPUT_DT.format(value);
    }

    public String day(LocalDateTime value) {
        return value == null ? "" : String.valueOf(value.getDayOfMonth());
    }

    public String monthShort(LocalDateTime value) {
        return value == null ? "" : value.format(DateTimeFormatter.ofPattern("MMM", Locale.FRENCH));
    }

    public String time(LocalDateTime value) {
        return value == null ? "" : value.format(DateTimeFormatter.ofPattern("HH:mm", Locale.FRENCH));
    }

    public String initials(String first, String last) {
        String a = first == null || first.isBlank() ? "" : first.trim().substring(0, 1);
        String b = last == null || last.isBlank() ? "" : last.trim().substring(0, 1);
        String result = (a + b).toUpperCase(Locale.ROOT);
        return result.isEmpty() ? "?" : result;
    }

    public String initialsOfEmail(String email) {
        if (email == null || email.isBlank()) {
            return "?";
        }
        return email.trim().substring(0, 1).toUpperCase(Locale.ROOT);
    }

    public String fullName(String first, String last) {
        String name = ((first == null ? "" : first.trim()) + " " + (last == null ? "" : last.trim())).trim();
        return name.isEmpty() ? "—" : name;
    }

    /**
     * Deliverable URLs are free text supplied by students. Only http(s) values
     * may become clickable links; anything else (for example a
     * {@code javascript:} URI) is shown as plain text.
     */
    public boolean isHttpUrl(String value) {
        if (value == null) {
            return false;
        }
        String lower = value.trim().toLowerCase(Locale.ROOT);
        return lower.startsWith("https://") || lower.startsWith("http://");
    }

    public String safeUrl(String value) {
        return isHttpUrl(value) ? value.trim() : "#";
    }

    private static String key(Enum<?> constant) {
        return constant.getDeclaringClass().getSimpleName() + "." + constant.name();
    }
}
