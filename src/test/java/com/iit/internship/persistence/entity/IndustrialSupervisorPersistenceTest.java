package com.iit.internship.persistence.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.entity.Company;
import com.iit.internship.entity.IndustrialSupervisor;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.User;
import com.iit.internship.persistence.support.AbstractPersistenceIntegrationTest;
import com.iit.internship.persistence.support.PersistenceFixtures;
import com.iit.internship.repository.CompanyRepository;
import com.iit.internship.repository.IndustrialSupervisorRepository;
import com.iit.internship.repository.UserRepository;

@Transactional
class IndustrialSupervisorPersistenceTest extends AbstractPersistenceIntegrationTest {

    @Autowired
    private IndustrialSupervisorRepository industrialSupervisorRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void supervisorIsPersistedWithAllFields() {
        // given
        Company company = companyRepository.save(PersistenceFixtures.company("REG-IS-001"));
        User user = userRepository.save(PersistenceFixtures.user("is-industrial", Role.INDUSTRIAL_SUPERVISOR));
        IndustrialSupervisor supervisor = PersistenceFixtures.industrial("Is Supervisor", company, user);
        supervisor.setPhone("+21611111111");
        supervisor.setPosition("Head of Engineering");

        // when
        IndustrialSupervisor found =
                industrialSupervisorRepository.save(supervisor);
        industrialSupervisorRepository.flush();
        found = industrialSupervisorRepository.findById(found.getId()).orElseThrow();

        // then
        assertThat(found.getName()).isEqualTo("Is Supervisor");
        assertThat(found.getEmail()).isEqualTo("is.supervisor@persistence.test");
        assertThat(found.getPhone()).isEqualTo("+21611111111");
        assertThat(found.getPosition()).isEqualTo("Head of Engineering");
        assertThat(found.getCompany().getId()).isEqualTo(company.getId());
        assertThat(found.getUser().getId()).isEqualTo(user.getId());
        assertThat(found.getCreatedAt()).isNotNull();
    }

    @Test
    void companyExposesItsSupervisors() {
        // given
        Company company = companyRepository.save(PersistenceFixtures.company("REG-IS-002"));
        User user = userRepository.save(PersistenceFixtures.user("is-industrial2", Role.INDUSTRIAL_SUPERVISOR));
        IndustrialSupervisor supervisor = PersistenceFixtures.industrial("Is Supervisor Two", company, user);
        industrialSupervisorRepository.save(supervisor);

        // when
        flushAndClear();
        Company refreshed = companyRepository.findById(company.getId()).orElseThrow();

        // then
        assertThat(refreshed.getIndustrialSupervisors()).hasSize(1);
        assertThat(refreshed.getIndustrialSupervisors().get(0).getName()).isEqualTo("Is Supervisor Two");
    }
}
