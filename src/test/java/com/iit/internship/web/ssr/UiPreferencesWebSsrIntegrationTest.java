package com.iit.internship.web.ssr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.web.MockHttpSession;

import com.iit.internship.entity.User;

class UiPreferencesWebSsrIntegrationTest extends AbstractWebSsrIntegrationTest {

    private MockHttpSession adminSession;

    @BeforeEach
    void setUp() throws Exception {
        User teacher = createAdmin("ui-preferences");
        adminSession = login(teacher).session();
    }

    @Test
    void themeAndScaleControlsRenderAccessiblyAndPreserveLanguageSelector() throws Exception {
        String html = mockMvc.perform(get("/app/admin").session(adminSession))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(html).contains("data-theme-toggle", "data-font-scale-decrease", "data-font-scale-reset",
                "data-font-scale-increase", "role=\"group\"", "aria-live=\"polite\"", "data-label-light",
                "data-label-dark", "lang-selector__panel");
    }

    @Test
    void themeAndScaleControlsRenderWithFrenchEnglishAndArabicRtl() throws Exception {
        assertLocaleControls("fr", "ltr");
        assertLocaleControls("en", "ltr");
        assertLocaleControls("ar", "rtl");
    }

    @Test
    void preferenceScriptsPersistThemeAndClampedFontScale() throws IOException {
        String script = new String(new ClassPathResource("static/js/app.js").getInputStream().readAllBytes(),
                StandardCharsets.UTF_8);
        String html = new String(new ClassPathResource("templates/layout/base.html").getInputStream().readAllBytes(),
                StandardCharsets.UTF_8);

        assertThat(script).contains("localStorage.setItem(key, value)", "im.ui.theme", "im.ui.fontScale",
                "Math.min(1.4", "Math.max(0.9", "scaleButtons.increase.addEventListener",
                "scaleButtons.decrease.addEventListener", "scaleButtons.reset.addEventListener");
        assertThat(html).contains("localStorage.getItem('im.ui.theme')", "localStorage.getItem('im.ui.fontScale')",
                "root.setAttribute('data-theme', theme)", "root.style.setProperty('--ui-scale', String(scale))");
    }

    private void assertLocaleControls(String locale, String direction) throws Exception {
        String html = mockMvc.perform(get("/app/admin").param("lang", locale).session(adminSession))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(html).contains("lang=\"" + locale + "\"", "dir=\"" + direction + "\"",
                "data-theme-toggle", "data-font-scale-increase", "lang-selector__panel");
    }
}
