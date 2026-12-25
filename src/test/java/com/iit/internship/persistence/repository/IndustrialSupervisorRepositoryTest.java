package com.iit.internship.persistence.repository;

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
class IndustrialSupervisorRepositoryTest extends AbstractPersistenceIntegrationTest {

    @Autowired
    private IndustrialSupervisorRepository industrialSupervisorRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByCompanyIdReturnsSupervisors() {
        // given
        Company company = companyRepository.save(PersistenceFixtures.company("REG-ISU-001"));
        User user = userRepository.save(PersistenceFixtures.user("isu-sup1", Role.INDUSTRIAL_SUPERVISOR));
        industrialSupervisorRepository.save(PersistenceFixtures.industrial("Isu One", company, user));
        User user2 = userRepository.save(PersistenceFixtures.user("isu-sup2", Role.INDUSTRIAL_SUPERVISOR));
        industrialSupervisorRepository.save(PersistenceFixtures.industrial("Isu Two", company, user2));

        // when
        var found = industrialSupervisorRepository.findByCompanyId(company.getId());

        // then
        assertThat(found).hasSize(2);
    }

    @Test
    void findByCompanyIdReturnsEmptyWhenNone() {
        // given
        Company company = companyRepository.save(PersistenceFixtures.company("REG-ISU-002"));

        // when
        var found = industrialSupervisorRepository.findByCompanyId(company.getId());

        // then
        assertThat(found).isEmpty();
    }

    @Test
    void findByUserIdReturnsSupervisor() {
        // given
        Company company = companyRepository.save(PersistenceFixtures.company("REG-ISU-003"));
        User user = userRepository.save(PersistenceFixtures.user("isu-sup3", Role.INDUSTRIAL_SUPERVISOR));
        IndustrialSupervisor supervisor = industrialSupervisorRepository.save(
                PersistenceFixtures.industrial("Isu Three", company, user));

        // when
        var found = industrialSupervisorRepository.findByUserId(user.getId());

        // then
        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(supervisor.getId());
    }

    @Test
    void findByUserIdReturnsEmptyWhenNotFound() {
        // given
        User user = userRepository.save(PersistenceFixtures.user("isu-orphan", Role.INDUSTRIAL_SUPERVISOR));

        // when
        var found = industrialSupervisorRepository.findByUserId(user.getId());

        // then
        assertThat(found).isEmpty();
    }
}
