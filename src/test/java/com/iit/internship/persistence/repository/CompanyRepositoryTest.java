package com.iit.internship.persistence.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.iit.internship.entity.Company;
import com.iit.internship.entity.Role;
import com.iit.internship.entity.User;
import com.iit.internship.persistence.support.AbstractPersistenceIntegrationTest;
import com.iit.internship.persistence.support.PersistenceFixtures;
import com.iit.internship.repository.CompanyRepository;
import com.iit.internship.repository.UserRepository;

@Transactional
class CompanyRepositoryTest extends AbstractPersistenceIntegrationTest {

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByRegistrationNumberReturnsCompany() {
        // given
        Company company = PersistenceFixtures.company("REG-001");
        companyRepository.save(company);

        // when
        var found = companyRepository.findByRegistrationNumber(company.getRegistrationNumber());

        // then
        assertThat(found).isPresent();
        assertThat(found.get()).isSameAs(company);
    }

    @Test
    void findByRegistrationNumberReturnsEmptyWhenNotFound() {
        // when
        var found = companyRepository.findByRegistrationNumber("NON-EXISTENT");

        // then
        assertThat(found).isEmpty();
    }

    @Test
    void existsByRegistrationNumberReturnsTrueWhenExists() {
        // given
        Company company = companyRepository.save(PersistenceFixtures.company("REG-001"));

        // when
        boolean exists = companyRepository.existsByRegistrationNumber(company.getRegistrationNumber());

        // then
        assertThat(exists).isTrue();
    }

    @Test
    void existsByRegistrationNumberReturnsFalseWhenNotExists() {
        // when
        boolean exists = companyRepository.existsByRegistrationNumber("NON-EXISTENT");

        // then
        assertThat(exists).isFalse();
    }

    @Test
    void existsByRegistrationNumberAndIdNotReturnsTrueWhenConflict() {
        // given
        Company company1 = companyRepository.save(PersistenceFixtures.company("REG-001"));
        Company company2 = companyRepository.save(PersistenceFixtures.company("REG-002"));

        // when
        boolean exists = companyRepository.existsByRegistrationNumberAndIdNot(
                company1.getRegistrationNumber(), company2.getId());

        // then
        assertThat(exists).isTrue();
    }

    @Test
    void existsByRegistrationNumberAndIdNotReturnsFalseWhenSameId() {
        // given
        Company company = companyRepository.save(PersistenceFixtures.company("REG-001"));

        // when
        boolean exists = companyRepository.existsByRegistrationNumberAndIdNot(
                company.getRegistrationNumber(), company.getId());

        // then
        assertThat(exists).isFalse();
    }

    @Test
    void findAllByOrderByNameAscReturnsOrderedList() {
        // given
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        Company company1 = companyRepository.save(new Company("Zebra Company " + suffix, "REG-Z-" + suffix, "Tunisia"));
        Company company2 = companyRepository.save(new Company("Alpha Company " + suffix, "REG-A-" + suffix, "Tunisia"));
        Company company3 = companyRepository.save(new Company("Beta Company " + suffix, "REG-B-" + suffix, "Tunisia"));

        // when
        List<Company> found = companyRepository.findAllByOrderByNameAsc();

        // then
        assertThat(found).contains(company1, company2, company3);
        assertThat(found.indexOf(company2)).isLessThan(found.indexOf(company3));
        assertThat(found.indexOf(company3)).isLessThan(found.indexOf(company1));
    }
}
