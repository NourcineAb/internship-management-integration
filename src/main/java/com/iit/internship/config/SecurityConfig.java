package com.iit.internship.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.web.authentication.DelegatingAuthenticationEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.util.matcher.RequestMatcherEntry;
import org.thymeleaf.spring6.SpringTemplateEngine;

import com.iit.internship.entity.Role;
import com.iit.internship.security.ApiAuthenticationEntryPoint;
import com.iit.internship.security.ApiRequestMatcher;
import com.iit.internship.security.ApiSecurityErrorWriter;
import com.iit.internship.security.ApplicationUserPrincipal;
import com.iit.internship.security.CsrfCookieFilter;
import com.iit.internship.security.CustomUserDetailsService;
import com.iit.internship.security.PublicUrlResolver;
import com.iit.internship.security.RoleBasedAuthenticationSuccessHandler;
import com.iit.internship.security.SpaCsrfTokenRequestHandler;
import com.iit.internship.security.WebAccessDeniedHandler;
import com.iit.internship.security.WebRoutes;

/**
 * Authentication-only security baseline.
 *
 * <p>Business endpoints remain authenticated only; no controller or login page
 * is created here. The SSR login page ({@code /login}) is rendered by
 * {@code AuthWebController}; form login, sessions and CSRF are unchanged. No JWT is added.
 *
 * <p>The explicit provider blocks {@code LEGACY_UNKNOWN} credentials before
 * {@link PasswordEncoder#matches(CharSequence, String)} is ever called. Since
 * no {@code password_format} column or SQL migration exists in this stage,
 * legacy detection is a strict syntactic BCrypt check; its limits are documented
 * in the phase report.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String GENERIC_FAILURE = "Invalid email or password";
    private static final Role[] ALL_ROLES = Role.values();

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationProvider legacyAwareAuthenticationProvider(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        return new LegacyAwareAuthenticationProvider(userDetailsService, passwordEncoder);
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationProvider legacyAwareAuthenticationProvider) {
        return new ProviderManager(legacyAwareAuthenticationProvider);
    }

    /** Readable cookie so a same-origin SPA can echo it in the CSRF header. */
    @Bean
    CsrfTokenRepository csrfTokenRepository() {
        return CookieCsrfTokenRepository.withHttpOnlyFalse();
    }

    /** Shared so the JSON login controller can save the same session context. */
    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            CsrfTokenRepository csrfTokenRepository,
            SecurityContextRepository securityContextRepository,
            ApiSecurityErrorWriter apiSecurityErrorWriter,
            SpringTemplateEngine templateEngine,
            ValidatingCookieLocaleResolver localeResolver,
            PublicUrlResolver publicUrlResolver) throws Exception {
        http
                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfTokenRepository)
                        .csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler()))
                .securityContext(context -> context
                        .securityContextRepository(securityContextRepository))
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/login", "/error").permitAll()
                        // API authentication entry points. CSRF stays active on POSTs.
                        .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
                        .requestMatchers(
                                HttpMethod.POST,
                                "/logout",
                                "/api/auth/logout",
                                "/api/auth/change-password")
                        .authenticated()

                        // SSR web UI (Thymeleaf). Static assets are public and read-only.
                        .requestMatchers(HttpMethod.GET, "/css/**", "/js/**", "/img/**").permitAll()
                        // The root routes are public: unauthenticated visitors see the login
                        // page, connected users are redirected to their role dashboard.
                        .requestMatchers(HttpMethod.GET, "/", "/app").permitAll()
                        // Password change and the "no space" page: any authenticated account,
                        // including one that still has a temporary password.
                        .requestMatchers("/app/account/**").authenticated()
                        // Industrial supervisor entry point: once authenticated, the controller
                        // redirects to the "no space" page (this role has no SSR area).
                        .requestMatchers(HttpMethod.GET, "/app/supervisor").authenticated()
                        // Role spaces use the same gate as /api/**: role match AND no temporary password.
                        .requestMatchers("/app/admin/**").access(roleGate(Role.PEDAGOGICAL_ADMIN))

                        // Administrative and teacher-only areas.
                        .requestMatchers("/api/admin/**").access(roleGate(Role.PEDAGOGICAL_ADMIN))
                        .requestMatchers("/api/teacher/**").access(roleGate(Role.SUPERVISOR_TEACHER))

                        // Internship collection and detail. The service policy still
                        // enforces ownership/assignment for every path id.
                        .requestMatchers(HttpMethod.POST, "/api/internships")
                        .access(roleGate(Role.STUDENT))
                        .requestMatchers(HttpMethod.GET, "/api/internships", "/api/internships/*")
                        .access(roleGate(ALL_ROLES))
                        .requestMatchers(HttpMethod.PUT, "/api/internships/*")
                        .access(roleGate(Role.STUDENT, Role.PEDAGOGICAL_ADMIN))
                        .requestMatchers(HttpMethod.POST, "/api/internships/*/submit")
                        .access(roleGate(Role.STUDENT))
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/internships/*/reject",
                                "/api/internships/*/validate",
                                "/api/internships/*/start",
                                "/api/internships/*/complete",
                                "/api/internships/*/cancel")
                        .access(roleGate(Role.PEDAGOGICAL_ADMIN))
                        .requestMatchers(HttpMethod.GET, "/api/internships/*/status-history")
                        .access(roleGate(ALL_ROLES))

                        // Meetings nested under an internship.
                        .requestMatchers(HttpMethod.POST, "/api/internships/*/meetings")
                        .access(roleGate(Role.SUPERVISOR_TEACHER))
                        .requestMatchers(HttpMethod.GET, "/api/internships/*/meetings")
                        .access(roleGate(Role.SUPERVISOR_TEACHER, Role.STUDENT))

                        // Observations nested under an internship.
                        .requestMatchers(HttpMethod.GET, "/api/internships/*/industrial-observations")
                        .access(roleGate(ALL_ROLES))
                        .requestMatchers(HttpMethod.POST, "/api/internships/*/industrial-observations")
                        .access(roleGate(Role.INDUSTRIAL_SUPERVISOR))
                        .requestMatchers(HttpMethod.GET, "/api/internships/*/supervisor-observations")
                        .access(roleGate(Role.SUPERVISOR_TEACHER, Role.STUDENT))
                        .requestMatchers(HttpMethod.POST, "/api/internships/*/supervisor-observations")
                        .access(roleGate(Role.SUPERVISOR_TEACHER))

                        // Progress nested under an internship: admin has no progress access.
                        .requestMatchers(HttpMethod.POST, "/api/internships/*/progress-submissions")
                        .access(roleGate(Role.STUDENT))
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/internships/*/progress-submissions",
                                "/api/internships/*/progress-submissions/latest")
                        .access(roleGate(
                                Role.STUDENT, Role.SUPERVISOR_TEACHER, Role.INDUSTRIAL_SUPERVISOR))

                        // Progress by submission id: decisions are teacher-only.
                        .requestMatchers(HttpMethod.GET, "/api/progress-submissions/*")
                        .access(roleGate(
                                Role.STUDENT, Role.SUPERVISOR_TEACHER, Role.INDUSTRIAL_SUPERVISOR))
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/progress-submissions/*/validate",
                                "/api/progress-submissions/*/reject")
                        .access(roleGate(Role.SUPERVISOR_TEACHER))

                        // Meetings by id.
                        .requestMatchers(HttpMethod.GET, "/api/meetings/*")
                        .access(roleGate(Role.SUPERVISOR_TEACHER, Role.STUDENT))
                        .requestMatchers(HttpMethod.PUT, "/api/meetings/*")
                        .access(roleGate(Role.SUPERVISOR_TEACHER))
                        .requestMatchers(HttpMethod.POST, "/api/meetings/*/cancel")
                        .access(roleGate(Role.SUPERVISOR_TEACHER))

                        // Student catalog: own supervision assignments only.
                        .requestMatchers(HttpMethod.GET, "/api/student/supervision-assignments")
                        .access(roleGate(Role.STUDENT))

                        // Company catalog: open reads, admin writes.
                        .requestMatchers(HttpMethod.GET, "/api/companies/*/industrial-supervisors")
                        .access(roleGate(ALL_ROLES))
                        .requestMatchers(HttpMethod.GET, "/api/companies", "/api/companies/*")
                        .access(roleGate(ALL_ROLES))
                        .requestMatchers(HttpMethod.POST, "/api/companies")
                        .access(roleGate(Role.PEDAGOGICAL_ADMIN))
                        .requestMatchers(HttpMethod.PUT, "/api/companies/*")
                        .access(roleGate(Role.PEDAGOGICAL_ADMIN))

                        // Specialty catalog is readable by every authenticated role.
                        .requestMatchers(HttpMethod.GET, "/api/specialties", "/api/specialties/*")
                        .access(roleGate(ALL_ROLES))

                        // Global topbar search: readable by every role, scoped in the service.
                        .requestMatchers(HttpMethod.GET, "/api/search")
                        .access(roleGate(ALL_ROLES))

                        // Unmatched routes are denied by default.
                        .anyRequest().denyAll())
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler(new RoleBasedAuthenticationSuccessHandler(publicUrlResolver)))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(
                                authenticationEntryPoint(apiSecurityErrorWriter))
                        .accessDeniedHandler(new WebAccessDeniedHandler(apiSecurityErrorWriter, templateEngine, localeResolver)))
                .requestCache(cache -> cache.requestCache(ssrRequestCache()))
                .logout(Customizer.withDefaults())
                .addFilterAfter(new CsrfCookieFilter(), CsrfFilter.class);
        return http.build();
    }

    /**
     * JSON API requests get a 401 payload; every other request keeps the SSR
     * redirect to the login page.
     */
    private static AuthenticationEntryPoint authenticationEntryPoint(
            ApiSecurityErrorWriter apiSecurityErrorWriter) {
        LoginUrlAuthenticationEntryPoint loginEntryPoint =
                new LoginUrlAuthenticationEntryPoint(WebRoutes.LOGIN);
        return new DelegatingAuthenticationEntryPoint(
                loginEntryPoint,
                new RequestMatcherEntry<AuthenticationEntryPoint>(
                        ApiRequestMatcher.INSTANCE,
                        new ApiAuthenticationEntryPoint(apiSecurityErrorWriter)));
    }

    /** API calls must not create a session just to store a saved request. */
    private static RequestCache ssrRequestCache() {
        HttpSessionRequestCache requestCache = new HttpSessionRequestCache();
        requestCache.setRequestMatcher(request -> !ApiRequestMatcher.INSTANCE.matches(request));
        return requestCache;
    }

    /**
     * URL-level defense in depth. A request is allowed only when the
     * authenticated principal has one of the allowed roles AND no longer has a
     * temporary password. The detailed ownership/assignment checks stay in the
     * service policies; this gate only refuses roles that can never reach an
     * operation.
     */
    private AuthorizationManager<RequestAuthorizationContext> roleGate(Role... allowedRoles) {
        return (authentication, context) -> {
            Authentication current = authentication.get();
            if (current == null
                    || !current.isAuthenticated()
                    || current instanceof AnonymousAuthenticationToken
                    || !(current.getPrincipal() instanceof ApplicationUserPrincipal principal)
                    || principal.isMustChangePassword()) {
                return new AuthorizationDecision(false);
            }
            Role role = principal.getRole();
            for (Role allowed : allowedRoles) {
                if (allowed == role) {
                    return new AuthorizationDecision(true);
                }
            }
            return new AuthorizationDecision(false);
        };
    }

    /**
     * Provider that refuses unknown-format hashes before any password check.
     * Supported tokens are the standard username/password tokens used by formLogin.
     */
    private static final class LegacyAwareAuthenticationProvider implements AuthenticationProvider {

        private final CustomUserDetailsService userDetailsService;
        private final PasswordEncoder passwordEncoder;

        private LegacyAwareAuthenticationProvider(
                CustomUserDetailsService userDetailsService,
                PasswordEncoder passwordEncoder) {
            if (userDetailsService == null || passwordEncoder == null) {
                throw new IllegalArgumentException("UserDetailsService and PasswordEncoder are required");
            }
            this.userDetailsService = userDetailsService;
            this.passwordEncoder = passwordEncoder;
        }

        @Override
        public Authentication authenticate(Authentication authentication) throws AuthenticationException {
            if (!(authentication instanceof UsernamePasswordAuthenticationToken request)) {
                return null;
            }
            Object credentials = request.getCredentials();
            if (credentials == null) {
                throw new BadCredentialsException(GENERIC_FAILURE);
            }
            String submittedPassword = credentials.toString();

            UserDetails loaded = load(request.getName());
            if (!(loaded instanceof ApplicationUserPrincipal principal)) {
                throw new BadCredentialsException(GENERIC_FAILURE);
            }

            // Explicit legacy guard: no unknown-format hash reaches matches(...).
            if (principal.getCredentialState() != ApplicationUserPrincipal.CredentialState.MANAGED_BCRYPT) {
                throw new CredentialsExpiredException("Password must be reset before login");
            }
            if (!principal.isEnabled()) {
                throw new DisabledException("Account is disabled");
            }
            if (!principal.isAccountNonLocked()) {
                throw new LockedException("Account is locked");
            }
            if (!principal.isAccountNonExpired()) {
                throw new AccountExpiredException("Account has expired");
            }
            if (!principal.isCredentialsNonExpired()) {
                throw new CredentialsExpiredException("Password must be reset before login");
            }

            if (!passwordEncoder.matches(submittedPassword, principal.getPassword())) {
                throw new BadCredentialsException(GENERIC_FAILURE);
            }
            return UsernamePasswordAuthenticationToken.authenticated(
                    principal, null, principal.getAuthorities());
        }

        private UserDetails load(String email) {
            try {
                return userDetailsService.loadUserByUsername(email);
            } catch (UsernameNotFoundException exception) {
                throw new BadCredentialsException(GENERIC_FAILURE);
            }
        }

        @Override
        public boolean supports(Class<?> authentication) {
            return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
        }
    }
}
