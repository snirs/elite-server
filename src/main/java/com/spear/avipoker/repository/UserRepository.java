package com.spear.avipoker.repository;

import com.spear.avipoker.domain.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for the User entity.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findOneByActivationKey(String activationKey);

    Optional<User> findOneByUuid(UUID uuid);

    List<User> findAllByActivatedIsFalseAndCreatedDateBefore(Instant dateTime);

    Optional<User> findOneByResetKey(String resetKey);

    Optional<User> findOneByEmailIgnoreCase(String email);

    Optional<User> findOneByLogin(String login);

    Optional<User> findOneByNickname(String nickname);

    @EntityGraph(attributePaths = "authorities")
    Optional<User> findOneWithAuthoritiesById(Long id);

    @EntityGraph(attributePaths = "authorities")
    Optional<User> findOneWithAuthoritiesByLogin(String login);

    @EntityGraph(attributePaths = "authorities")
    Optional<User> findOneWithAuthoritiesByEmail(String email);

    Page<User> findAllByLoginNot(Pageable pageable, String login);

    @Query(value = " select count( distinct u.id) from jhi_user u inner join jhi_user_authority ua on u.id = ua.user_id where u.activated=1 and ua.authority_name = 'ROLE_USER' and (u.is_apple_user is null || u.is_apple_user = 1) ;", nativeQuery = true)
    Long getCountActivatedUsersRegular();

    @Query(value = " select count( distinct u.id) from jhi_user u inner join jhi_user_authority ua on u.id = ua.user_id where u.activated=1 and ua.authority_name = 'ROLE_USER' and u.is_apple_user = 1  ;", nativeQuery = true)
    Long getCountActivatedUsersForApple();

    @Query(value = " select * from jhi_user u inner join jhi_user_authority ua on u.id = ua.user_id where ua.authority_name = 'ROLE_MANAGER';", nativeQuery = true)
    List<User> findAllManagers();

    @Query(value = " select * from jhi_user u inner join jhi_user_authority ua on u.id = ua.user_id where u.activated=1 and ua.authority_name = 'ROLE_MANAGER';", nativeQuery = true)
    List<User> findAllActiveManagers();

    //Optional<User> findOneWithManagerUserForId(Long id);
}
