package com.tmtsk.master.repository;

import com.tmtsk.master.entity.Designation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Designation Repository
 */
@Repository
public interface DesignationRepository extends JpaRepository<Designation, Long> {
    Optional<Designation> findByCode(String code);
    boolean existsByCode(String code);
}
