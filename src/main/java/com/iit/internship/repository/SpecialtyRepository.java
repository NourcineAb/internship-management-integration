package com.iit.internship.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.internship.entity.Specialty;

public interface SpecialtyRepository extends JpaRepository<Specialty, Long> {

    Optional<Specialty> findByCode(String code);

    Optional<Specialty> findByName(String name);

    List<Specialty> findAllByOrderByNameAsc();

    List<Specialty> findByActiveTrueOrderByNameAsc();
}
