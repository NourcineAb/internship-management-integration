package com.iit.internship.web.ssr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Locale;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.mock.web.MockHttpSession;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import com.iit.internship.entity.User;

class ToastNotificationWebSsrIntegrationTest extends AbstractWebSsrIntegrationTest {

    @Autowired
    private SpringTemplateEngine templateEngine;

    @Autowired
    private MessageSource messageSource;

    private MockHttpSession adminSession;

    @BeforeEach
    void setUp() throws Exception {
        User teacher = createAdmin("toast-notification");
        adminSession = login(teacher).session();
    }

    @Test
    void rendersAllFourKindsWithAccessibleRolesAndDismissButtons() {
        for (String kind : new String[] {"success", "error", "warning", "info"}) {
            Context context = new Context(Locale.ENGLISH);
            context.setVariable("kind", kind);
            context.setVariable("message", "Toast " + kind);

            String html = templateEngine.process("toast-fragment-test", context);

            assertThat(html).contains("toast--" + kind, "data-toast=\"" + kind + "\"",
                    "role=\"" + (kind.equals("error") ? "alert" : "status") + "\"",
                    "aria-live=\"" + (kind.equals("error") ? "assertive" : "polite") + "\"",
                    "data-toast-dismiss", "aria-label=\"Dismiss notification\"", "Toast " + kind);
        }
    }

    @Test
    void redirectedFlashRendersOnceInTheToastHostAndKeepsInlineFormErrorsSeparate() throws Exception {
        String html = mockMvc.perform(get("/app/admin").session(adminSession)
                        .flashAttr("flashSuccess", "Saved exactly once"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(html).contains("data-toast-host", "data-toast=\"success\"", "Saved exactly once")
                .doesNotContain("alert--success");
        assertThat(occurrences(html, "Saved exactly once")).isEqualTo(1);
    }

    @Test
    void errorFlashUsesToastWhileBusinessFormErrorStaysInline() throws Exception {
        String html = mockMvc.perform(get("/app/admin").session(adminSession)
                        .flashAttr("flashError", "Redirect failed once")
                        .flashAttr("formError", "Inline form failure"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(html).contains("data-toast=\"error\"", "Redirect failed once", "id=\"formError\"",
                "Inline form failure");
        assertThat(occurrences(html, "Redirect failed once")).isEqualTo(1);
    }

    @Test
    void toastFlashRendersInFrenchEnglishAndArabicWithoutChangingRtl() throws Exception {
        for (String[] locale : new String[][] {{"fr", "ltr"}, {"en", "ltr"}, {"ar", "rtl"}}) {
            String closeLabel = messageSource.getMessage("toast.close", null, Locale.forLanguageTag(locale[0]));
            String html = mockMvc.perform(get("/app/admin").param("lang", locale[0]).session(adminSession)
                            .flashAttr("flashSuccess", "Localized toast"))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();

            assertThat(html).contains("lang=\"" + locale[0] + "\"", "dir=\"" + locale[1] + "\"",
                    "data-toast=\"success\"", "aria-label=\"" + closeLabel + "\"", "Localized toast");
        }
    }

    @Test
    void toastMessagesAreTranslatedForFrenchEnglishAndArabic() {
        for (Locale locale : new Locale[] {Locale.FRENCH, Locale.ENGLISH, Locale.forLanguageTag("ar")}) {
            for (String kind : new String[] {"success", "error", "warning", "info"}) {
                assertThat(messageSource.getMessage("toast.type." + kind, null, locale)).isNotBlank();
            }
            assertThat(messageSource.getMessage("toast.close", null, locale)).isNotBlank();
        }
    }

    @Test
    void javascriptSupportsTimedAndManualDismissalAndPausesForInteraction() throws Exception {
        String script = mockMvc.perform(get("/js/app.js"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(script).contains("6000", "data-toast-dismiss", "mouseenter", "mouseleave", "focusin", "focusout");
    }

    private static int occurrences(String text, String needle) {
        int count = 0;
        int position = 0;
        while ((position = text.indexOf(needle, position)) >= 0) {
            count++;
            position += needle.length();
        }
        return count;
    }
}
