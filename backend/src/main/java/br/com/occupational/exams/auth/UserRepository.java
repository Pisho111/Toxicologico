package br.com.occupational.exams.auth;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByAccessRegistration(String accessRegistration);

    List<UserEntity> findAllByEmailNormalizedAndStatusOrderByFullNameAsc(
            String emailNormalized, UserStatus status);

    List<UserEntity> findAllByOrderByFullNameAsc();

    long countByRoleAndStatus(UserRole role, UserStatus status);
}