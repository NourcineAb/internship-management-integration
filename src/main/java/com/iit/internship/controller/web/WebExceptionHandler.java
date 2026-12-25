package com.iit.internship.controller.web;

import java.util.NoSuchElementException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;

import com.iit.internship.security.ApplicationUserPrincipal;
import com.iit.internship.security.WebRoutes;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Renders HTML error pages for failures raised inside the SSR controllers.
 *
 * <p>The existing {@code GlobalExceptionHandler} is an unscoped
 * {@code @RestControllerAdvice} and would answer web pages with JSON. This
 * advice is limited to the web package and ordered first, so it wins for SSR
 * controllers only. REST controllers keep using the original handler untouched.
 */
@ControllerAdvice(basePackages = "com.iit.internship.controller.web")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class WebExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(WebExceptionHandler.class);

    @ExceptionHandler({AccessDeniedException.class, SecurityException.class})
    ModelAndView forbidden(Exception exception) {
        ApplicationUserPrincipal principal = WebAdvice.principal();
        if (principal != null && principal.isMustChangePassword()) {
            return new ModelAndView("redirect:" + WebRoutes.PASSWORD_CHANGE);
        }
        return error("error/403", HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler({NoSuchElementException.class, MethodArgumentTypeMismatchException.class})
    ModelAndView notFound(Exception exception) {
        return error("error/404", HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    ModelAndView unexpected(Exception exception, HttpServletRequest request) {
        if (exception instanceof ErrorResponse errorResponse) {
            HttpStatusCode status = errorResponse.getStatusCode();
            if (status.value() == 404) {
                return error("error/404", HttpStatus.NOT_FOUND);
            }
            if (status.value() == 403) {
                return error("error/403", HttpStatus.FORBIDDEN);
            }
            if (status.is4xxClientError()) {
                return error("error", status);
            }
        }
        LOG.error("Unexpected failure on web request {} {}", request.getMethod(), request.getRequestURI(), exception);
        return error("error/500", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private static ModelAndView error(String view, HttpStatusCode status) {
        ModelAndView modelAndView = new ModelAndView(view);
        modelAndView.setStatus(status);
        modelAndView.addObject("status", status.value());
        modelAndView.addObject("pageTitle", "Erreur " + status.value());
        modelAndView.addObject("crumbs", new Object[0]);
        return modelAndView;
    }
}
