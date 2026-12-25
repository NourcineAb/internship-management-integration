package com.iit.internship.web.ssr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

import com.iit.internship.entity.User;

/** Checks real SSR pages in all supported locales using the test profile. */
class ArabicLocalizationWebSsrIntegrationTest extends AbstractWebSsrIntegrationTest {

    private record Page(String path, MockHttpSession session, String arabicText) {}

    @Test
    void mainRolePagesRenderArabicAndKeepFrenchEnglishLocalization() throws Exception {
        assertThat(environment.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("create-drop");
        assertThat(dataSource.getConnection().getMetaData().getURL()).contains("/internship_test").doesNotContain("internship_db");

        User admin = createAdmin("arabic-pages-admin");
        MockHttpSession adminSession = login(admin).session();

        List<Page> pages = List.of(
                new Page("/app/admin", adminSession, "لوحة التحكم"),
                new Page("/app/admin/students", adminSession, "إدارة الطلاب"),
                new Page("/app/admin/teachers", adminSession, "إدارة المشرفين"),
                new Page("/app/admin/companies", adminSession, "إدارة الشركات"),
                new Page("/app/admin/assignments", adminSession, "إدارة التعيينات"),
                new Page("/app/admin/internships", adminSession, "إدارة التدريبات"));

        for (Page page : pages) {
            for (String[] locale : new String[][] {{"fr", "ltr"}, {"en", "ltr"}, {"ar", "rtl"}}) {
                String html = mockMvc.perform(get(page.path()).param("lang", locale[0]).session(page.session()))
                        .andExpect(status().isOk())
                        .andReturn().getResponse().getContentAsString();

                assertThat(html).contains("lang=\"" + locale[0] + "\"", "dir=\"" + locale[1] + "\"")
                        .doesNotContain("#{")
                        .doesNotContain("??");
                if (locale[0].equals("ar")) {
                    assertThat(html).contains(page.arabicText());
                }
            }
        }
    }
}
