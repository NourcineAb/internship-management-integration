package com.iit.internship.web.ssr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockCookie;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.iit.internship.entity.User;
import com.iit.internship.http.support.AbstractHttpIntegrationTest;
import com.iit.internship.web.ssr.AbstractWebSsrIntegrationTest;

/**
 * Integration tests for SSR language switching, persistence, and RTL support.
 * Covers Phase 6.4 requirements:
 * - Locale switching via ?lang=fr|en|ar
 * - Cookie persistence across requests
 * - Invalid locale rejection (fallback to French)
 * - Default locale (French)
 * - lang and dir attributes in HTML
 * - RTL rendering for Arabic
 */
class LocaleSwitchingTest extends AbstractWebSsrIntegrationTest {

    private User adminUser;
    private MockHttpSession adminSession;

    @BeforeEach
    void setUp() throws Exception {
        // Create a real teacher user in the test database
        adminUser = createAdmin("locale-test");
        adminSession = login(adminUser).session();
    }

    @Test
    void defaultLocaleIsFrench() throws Exception {
        mockMvc.perform(get("/login"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type", "text/html;charset=UTF-8"))
            .andExpect(header().string("Content-Language", "fr"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("lang=\"fr\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("dir=\"ltr\"")))
            .andExpect(cookie().exists("IM_LANG"));
    }

    @Test
    void switchesToEnglishAndPersistsViaCookie() throws Exception {
        // Switch to English
        mockMvc.perform(get("/app/admin").param("lang", "en").session(adminSession))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("lang=\"en\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("dir=\"ltr\"")))
            .andExpect(cookie().value("IM_LANG", "en"));

        // Subsequent request without lang param should use cookie
        mockMvc.perform(get("/app/admin").session(adminSession))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("lang=\"en\"")));
    }

    @Test
    void switchesToArabicAndEnablesRTL() throws Exception {
        mockMvc.perform(get("/app/admin").param("lang", "ar").session(adminSession))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("lang=\"ar\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("dir=\"rtl\"")))
            .andExpect(cookie().value("IM_LANG", "ar"));
    }

    @Test
    void invalidLocaleFallsBackToFrench() throws Exception {
        mockMvc.perform(get("/app/admin").param("lang", "de").session(adminSession)) // German not supported
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("lang=\"fr\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("dir=\"ltr\"")))
            .andExpect(cookie().value("IM_LANG", "fr"));
    }

    @Test
    void arabicLocaleAppliesRTLStyles() throws Exception {
        mockMvc.perform(get("/app/admin").param("lang", "ar").session(adminSession))
            .andExpect(status().isOk())
            // Check RTL-specific CSS classes/attributes are applied
            .andExpect(content().string(org.hamcrest.Matchers.containsString("dir=\"rtl\"")))
            // Verify language selector labels are in Arabic
            .andExpect(content().string(org.hamcrest.Matchers.containsString("اختيار اللغة")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("العربية")));
    }

    @Test
    void languageSelectorShowsCurrentLanguage() throws Exception {
        // French (default)
        mockMvc.perform(get("/app/admin").session(adminSession))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Français")));

        // English
        mockMvc.perform(get("/app/admin").param("lang", "en").session(adminSession))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("English")));

        // Arabic
        mockMvc.perform(get("/app/admin").param("lang", "ar").session(adminSession))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("العربية")));
    }

    @Test
    void publicRoutesAlsoSupportLocaleSwitching() throws Exception {
        // Login page should support locale switching
        mockMvc.perform(get("/login").param("lang", "en"))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("lang=\"en\"")));

        mockMvc.perform(get("/").param("lang", "ar"))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("lang=\"ar\"")));
    }

    @Test
    void publicLoginSwitchesLocaleInCurrentResponseAndPersistsCookie() throws Exception {
        MockCookie localeCookie = null;
        for (String[] transition : new String[][] {
                {"fr", "fr", "ltr", "Connexion"},
                {"en", "en", "ltr", "Sign in"},
                {"ar", "ar", "rtl", "تسجيل الدخول"},
                {"fr", "fr", "ltr", "Connexion"}}) {
            var request = get("/login").param("lang", transition[0]);
            if (localeCookie != null) {
                request.cookie(localeCookie);
            }

            var response = mockMvc.perform(request)
                    .andExpect(status().isOk())
                    .andExpect(header().string("Content-Language", transition[1]))
                    .andExpect(cookie().value("IM_LANG", transition[1]))
                    .andExpect(content().string(org.hamcrest.Matchers.containsString(
                            "<html lang=\"" + transition[1] + "\" dir=\"" + transition[2] + "\"")))
                    .andExpect(content().string(org.hamcrest.Matchers.containsString(
                            "<h2>" + transition[3] + "</h2>")))
                    .andExpect(content().string(org.hamcrest.Matchers.containsString(
                            ">" + transition[3] + "</button>")))
                    .andReturn().getResponse();

            localeCookie = new MockCookie("IM_LANG", response.getCookie("IM_LANG").getValue());
        }

        mockMvc.perform(get("/login").cookie(localeCookie))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Language", "fr"))
                .andExpect(cookie().value("IM_LANG", "fr"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("dir=\"ltr\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Connexion")));
    }

    @Test
    void invalidLocaleFallsBackToFrenchInCurrentResponseAndCookie() throws Exception {
        mockMvc.perform(get("/login").param("lang", "de"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Language", "fr"))
                .andExpect(cookie().value("IM_LANG", "fr"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("lang=\"fr\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("dir=\"ltr\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("<h2>Connexion</h2>")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(">Connexion</button>")));
    }
}
