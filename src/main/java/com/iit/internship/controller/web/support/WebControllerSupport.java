package com.iit.internship.controller.web.support;

import java.beans.PropertyEditorSupport;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;

import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.iit.internship.exception.DuplicateAccountException;
import com.iit.internship.exception.DuplicateSupervisionAssignmentException;

/**
 * Shared plumbing for the SSR controllers: page metadata, flash messages and
 * the translation of business exceptions into readable messages.
 *
 * <p>Exceptions raised by the services are the source of truth. Like the REST
 * {@code GlobalExceptionHandler}, the web layer never echoes raw exception
 * messages: it maps each exception family to a fixed, safe sentence.
 */
public abstract class WebControllerSupport {

    private final MessageSource messages;

    protected WebControllerSupport(MessageSource messages) {
        this.messages = messages;
    }

    /** Resolves a localized UI message for the current request locale. */
    protected String msg(String key) {
        return messages.getMessage(key, null, LocaleContextHolder.getLocale());
    }

    /** Resolves a localized UI message with arguments for the current request locale. */
    protected String msg(String key, Object... args) {
        return messages.getMessage(key, args, LocaleContextHolder.getLocale());
    }

    /**
     * Form binding: HTML date inputs send ISO values and blank text fields
     * become {@code null}. Secret fields must override {@link #trimStrings()}.
     */
    @InitBinder
    protected void initBinder(WebDataBinder binder) {
        if (trimStrings()) {
            binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
        }
        binder.registerCustomEditor(LocalDate.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                try {
                    setValue(text == null || text.isBlank() ? null : LocalDate.parse(text.trim()));
                } catch (DateTimeParseException exception) {
                    throw new IllegalArgumentException("Invalid date", exception);
                }
            }

            @Override
            public String getAsText() {
                return getValue() == null ? "" : getValue().toString();
            }
        });
        binder.registerCustomEditor(LocalDateTime.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                try {
                    setValue(text == null || text.isBlank() ? null : LocalDateTime.parse(text.trim()));
                } catch (DateTimeParseException exception) {
                    throw new IllegalArgumentException("Invalid date and time", exception);
                }
            }

            @Override
            public String getAsText() {
                return getValue() == null ? "" : getValue().toString();
            }
        });
    }

    protected boolean trimStrings() {
        return true;
    }

    protected String page(Model model, String template, String nav, String title, Crumb... crumbs) {
        model.addAttribute("nav", nav);
        model.addAttribute("pageTitle", title);
        model.addAttribute("crumbs", crumbs);
        return template;
    }

    protected void success(RedirectAttributes redirect, String message) {
        redirect.addFlashAttribute("flashSuccess", message);
    }

    protected void failure(RedirectAttributes redirect, String message) {
        redirect.addFlashAttribute("flashError", message);
    }

    /** Fixed sentence for a business failure. {@code stateMessage} describes a refused transition. */
    protected String businessMessage(RuntimeException exception, String stateMessage) {
        if (exception instanceof DuplicateAccountException) {
            return msg("web.error.duplicate-account");
        }
        if (exception instanceof DuplicateSupervisionAssignmentException) {
            return msg("web.error.duplicate-assignment");
        }
        if (exception instanceof IllegalStateException) {
            return stateMessage;
        }
        if (exception instanceof IllegalArgumentException) {
            return msg("web.error.invalid-fields");
        }
        if (exception instanceof NoSuchElementException) {
            return msg("web.error.not-found");
        }
        throw exception;
    }
}
