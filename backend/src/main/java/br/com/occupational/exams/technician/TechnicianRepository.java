package br.com.occupational.exams.technician;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TechnicianRepository extends JpaRepository<TechnicianEntity, String> {
    List<TechnicianEntity> findByActiveTrueOrderByNameAsc();
    List<TechnicianEntity> findAllByOrderByNameAsc();
}
