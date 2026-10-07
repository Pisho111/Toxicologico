package br.com.occupational.exams.company;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<CompanyEntity, String> {
    List<CompanyEntity> findByActiveTrueOrderByNameAsc();
    List<CompanyEntity> findAllByOrderByNameAsc();
    Optional<CompanyEntity> findByNameIgnoreCase(String name);
}
