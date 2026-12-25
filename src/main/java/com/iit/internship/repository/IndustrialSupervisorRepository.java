package com.iit.internship.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.internship.entity.IndustrialSupervisor;

public interface IndustrialSupervisorRepository extends JpaRepository<IndustrialSupervisor, Long> {

    List<IndustrialSupervisor> findByCompanyId(Long companyId);

    Optional<IndustrialSupervisor> findByUserId(Long userId);
}
