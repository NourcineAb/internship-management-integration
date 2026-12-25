package com.iit.internship.config;

import com.iit.internship.InternshipManagementApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import com.iit.internship.persistence.support.DisposablePostgresTestConfiguration;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = InternshipManagementApplication.class)
@ActiveProfiles("test")
@Import(DisposablePostgresTestConfiguration.class)
public class MessageSourceTest {

    @Autowired
    private MessageSource messageSource;

    @Test
    void testFrenchMessagesLoad() {
        LocaleContextHolder.setLocale(Locale.FRENCH);
        String title = messageSource.getMessage("student.overview.title", null, Locale.FRENCH);
        assertThat(title).isEqualTo("Mon stage");
    }

    @Test
    void testEnglishMessagesLoad() {
        LocaleContextHolder.setLocale(Locale.ENGLISH);
        String title = messageSource.getMessage("student.overview.title", null, Locale.ENGLISH);
        assertThat(title).isEqualTo("My internship");
    }

    @Test
    void testArabicMessagesLoad() {
        LocaleContextHolder.setLocale(new Locale("ar"));
        String title = messageSource.getMessage("student.overview.title", null, new Locale("ar"));
        assertThat(title).isEqualTo("التدريب");
    }

    @Test
    void testCriticalKeysExistInAllLocales() {
        String[] criticalKeys = {
            "student.overview.title",
            "student.overview.subtitle",
            "base.title-suffix",
            "base.skip-link",
            "base.footer",
            "teacher.internship-detail.title",
            "teacher.internship-detail.subtitle",
            "teacher.students.title",
            "teacher.meeting-form.title"
        };

        for (String key : criticalKeys) {
            String fr = messageSource.getMessage(key, null, Locale.FRENCH);
            String en = messageSource.getMessage(key, null, Locale.ENGLISH);
            String ar = messageSource.getMessage(key, null, new Locale("ar"));
            
            // Verify no "???" placeholder (which means key not found)
            assertThat(fr).doesNotContain("???");
            assertThat(en).doesNotContain("???");
            assertThat(ar).doesNotContain("???");
        }
    }
}
