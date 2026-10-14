package br.com.occupational.exams.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByAccessRegistration(String accessRegistration);

    @Query("""
            select user
            from UserEntity user
            where user.emailNormalized = :emailNormalized
               or lower(trim(user.email)) = :emailNormalized
            order by user.fullName asc
            """)
    List<UserEntity> findAllByEmailIdentifier(@Param("emailNormalized") String emailNormalized);

    List<UserEntity> findAllByOrderByFullNameAsc();

    long countByRoleAndStatus(UserRole role, UserStatus status);
}
