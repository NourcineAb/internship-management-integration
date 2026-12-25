package com.iit.internship.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import com.iit.internship.config.FirstAdminBootstrapService.Command;
import com.iit.internship.config.FirstAdminBootstrapService.Outcome;

/**
 * Verifies the opt-in wiring only: the runner must not exist unless the
 * dedicated property is enabled, and it must forward the environment values
 * unchanged to the provisioning service.
 */
class FirstAdminBootstrapRunnerTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withBean(FirstAdminBootstrapService.class, () -> mock(FirstAdminBootstrapService.class))
            .withUserConfiguration(FirstAdminBootstrapRunner.class);

    @Test
    void isNotRegisteredWhenBootstrapIsDisabled() {
        runner.withPropertyValues("app.bootstrap-admin.enabled=false")
                .run(context -> assertThat(context).doesNotHaveBean(FirstAdminBootstrapRunner.class));
    }

    @Test
    void isNotRegisteredWhenPropertyIsAbsent() {
        runner.run(context -> assertThat(context).doesNotHaveBean(FirstAdminBootstrapRunner.class));
    }

    @Test
    void forwardsConfiguredValuesWhenEnabled() {
        FirstAdminBootstrapService service = mock(FirstAdminBootstrapService.class);
        when(service.bootstrap(any())).thenReturn(Outcome.CREATED);

        new ApplicationContextRunner()
                .withBean(FirstAdminBootstrapService.class, () -> service)
                .withUserConfiguration(FirstAdminBootstrapRunner.class)
                .withPropertyValues(
                        "app.bootstrap-admin.enabled=true",
                        "app.bootstrap-admin.email=first.admin@example.test",
                        "app.bootstrap-admin.first-name=First",
                        "app.bootstrap-admin.last-name=Admin",
                        "app.bootstrap-admin.password=Initial-Password-2026!",
                        "app.bootstrap-admin.exit-after-run=false")
                .run(context -> {
                    assertThat(context).hasSingleBean(FirstAdminBootstrapRunner.class);

                    context.getBean(FirstAdminBootstrapRunner.class).run(null);

                    ArgumentCaptor<Command> captor = ArgumentCaptor.forClass(Command.class);
                    verify(service).bootstrap(captor.capture());
                    assertThat(captor.getValue().email()).isEqualTo("first.admin@example.test");
                    assertThat(captor.getValue().firstName()).isEqualTo("First");
                    assertThat(captor.getValue().lastName()).isEqualTo("Admin");
                    assertThat(captor.getValue().password()).isEqualTo("Initial-Password-2026!");
                });
    }
}
