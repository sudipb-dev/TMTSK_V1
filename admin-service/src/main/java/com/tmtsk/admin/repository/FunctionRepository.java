package com.tmtsk.admin.repository;

import com.tmtsk.admin.entity.Function;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Function Repository
 */
@Repository
public interface FunctionRepository extends JpaRepository<Function, Long> {
    Optional<Function> findByCode(String code);
    boolean existsByCode(String code);
}
