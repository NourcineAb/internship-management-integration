package com.iit.internship.web.ssr;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class SsrDesignHarmonizationTest {

    @Test
    void sharedPaletteTypographyAndShapeTokensMatchTheCsrSystem() throws IOException {
        String tokens = css("tokens.css");
        String base = css("base.css");

        assertThat(tokens).contains("--navy-950: #080f21", "--violet-600: #6d4aff", "--teal-600: #0f9a92",
                "--surface-3: #f1f4f9", "--radius-sm: 8px", "--radius: 12px", "--radius-lg: 16px",
                "--header-h: 68px", "--sidebar-w: 268px", "--page-pad: clamp(18px, 3vw, 34px)");
        assertThat(base).contains("font-size: calc(15px * var(--ui-scale, 1))", "outline: 2px solid var(--violet-500)");
    }

    @Test
    void controlsPanelsTablesAndBadgesUseSharedComponentTreatments() throws IOException {
        String components = css("components.css");

        assertThat(components).contains("background: var(--violet-600)", "border-color: var(--violet-500)",
                "border-radius: var(--radius-sm)", ".panel__head", "background: var(--surface-2)",
                ".table-wrap { position: relative; overflow-x: auto; border: 1px solid var(--line)", ".badge::before");
    }

    @Test
    void shellResponsiveDarkRtlAndToastRulesRemainPresent() throws IOException {
        String layout = css("layout.css");
        String components = css("components.css");
        String tokens = css("tokens.css");

        assertThat(layout).contains("@media (max-width: 1024px)", "@media (max-width: 640px)",
                "[dir=\"rtl\"] .sidebar", ".app.is-sidebar-open .sidebar");
        assertThat(tokens).contains("html[data-theme=\"dark\"]");
        assertThat(components).contains("inset-block-end: 20px", ".toast--success", ".toast--error",
                ".toast--warning", ".toast--info", "@media (max-width: 600px)");
    }

    private static String css(String name) throws IOException {
        try (InputStream stream = SsrDesignHarmonizationTest.class.getResourceAsStream("/static/css/" + name)) {
            if (stream == null) {
                throw new IOException("Missing CSS resource: " + name);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
