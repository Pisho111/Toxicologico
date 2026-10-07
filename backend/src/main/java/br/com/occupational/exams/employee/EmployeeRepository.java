package br.com.occupational.exams.employee;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeRepository extends JpaRepository<EmployeeEntity, Long> {

    @Query("""
            SELECT e FROM EmployeeEntity e WHERE (
              :query IS NULL
              OR LOWER(e.fullName) LIKE LOWER(CONCAT('%', :query, '%'))
              OR LOWER(e.registration) LIKE LOWER(CONCAT('%', :query, '%'))
              OR e.cpfDigits LIKE CONCAT('%', :query, '%')
              OR e.cpf LIKE CONCAT('%', :query, '%')
            ) AND (:active IS NULL OR e.active = :active)
            ORDER BY e.fullName ASC
            """)
    Page<EmployeeEntity> search(
            @Param("query") String query,
            @Param("active") Boolean active,
            Pageable pageable);

    boolean existsByRegistrationIgnoreCaseAndIdNot(String registration, Long id);

    boolean existsByRegistrationIgnoreCase(String registration);

    long countByActive(boolean active);
}
