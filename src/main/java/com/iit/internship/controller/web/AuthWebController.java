package com.iit.internship.controller.web;

import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.iit.internship.controller.web.support.Crumb;
import com.iit.internship.controller.web.support.WebControllerSupport;
import com.iit.internship.dto.request.PasswordChangeRequest;
import com.iit.internship.security.ApplicationUserPrincipal;
import com.iit.internship.security.PublicUrlResolver;
import com.iit.internship.security.WebRoutes;
import com.iit.internship.service.PasswordChangeService;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Login page, role-based entry point and the (mandatory) password change page.
 * Authentication itself stays in Spring Security: this controller only renders.
 */
@Controller
public class AuthWebController extends WebControllerSupport {

    private final PasswordChangeService passwordChangeService;
    private final SecurityContextRepository securityContextRepository;
    private final PublicUrlResolver publicUrlResolver;

    public AuthWebController(
            MessageSource messages,
            PasswordChangeService passwordChangeService,
            SecurityContextRepository securityContextRepository,
            PublicUrlResolver publicUrlResolver) {
        super(messages);
        this.passwordChangeService = passwordChangeService;
        this.securityContextRepository = securityContextRepository;
        this.publicUrlResolver = publicUrlResolver;
    }

    /** Passwords are never trimmed or altered by the binder. */
    @Override
    protected boolean trimStrings() {
        return false;
    }

    @GetMapping("/login")
    String login(Model model) {
        ApplicationUserPrincipal principal = WebAdvice.principal();
        if (principal != null) {
            return "redirect:" + publicUrlResolver.resolve(WebRoutes.landingFor(principal));
        }
        model.addAttribute("pageTitle", "Connexion");
        return "auth/login";
    }

    /** Connected users go to the dashboard of their own role; visitors see the login page. */
    @GetMapping({"/", "/app"})
    String home(Model model) {
        ApplicationUserPrincipal principal = WebAdvice.principal();
        if (principal == null) {
            return login(model);
        }
        return "redirect:" + WebRoutes.landingFor(principal);
    }

    /** Industrial supervisors have no SSR space: the entry point redirects to the "no space" page. */
    @GetMapping("/app/supervisor")
    String supervisor() {
        return "redirect:" + WebRoutes.UNAVAILABLE;
    }

    @GetMapping("/app/account/password")
    String passwordForm(Model model) {
        model.addAttribute("form", new PasswordChangeRequest());
        return passwordPage(model);
    }

    @PostMapping("/app/account/password")
    String changePassword(
            @Valid @ModelAttribute("form") PasswordChangeRequest form,
            BindingResult bindingResult,
            @RequestParam(name = "confirmPassword", required = false) String confirmPassword,
            Model model,
            RedirectAttributes redirect,
            HttpServletRequest request,
            HttpServletResponse response) {
        boolean mismatch = confirmPassword == null || !confirmPassword.equals(form.getNewPassword());
        if (bindingResult.hasErrors() || mismatch) {
            model.addAttribute("confirmMismatch", mismatch && !bindingResult.hasFieldErrors("newPassword"));
            return passwordPage(model);
        }
        try {
            passwordChangeService.changeOwnPassword(form);
            securityContextRepository.saveContext(SecurityContextHolder.getContext(), request, response);
        } catch (IllegalArgumentException exception) {
            model.addAttribute("formError", msg("auth.password.current-incorrect"));
            return passwordPage(model);
        }
        success(redirect, msg("auth.password.changed"));
        return "redirect:" + publicUrlResolver.resolve(WebRoutes.landingFor(WebAdvice.principal()));
    }

    @GetMapping("/app/account/unavailable")
    String unavailable(Model model) {
        String title = msg("auth.unavailable.title");
        return page(model, "account/unavailable", "none", title, Crumb.current(title));
    }

    private String passwordPage(Model model) {
        return page(model, "account/password-change", "password", msg("auth.password.title"),
                Crumb.current(msg("auth.password.crumb")));
    }
}
