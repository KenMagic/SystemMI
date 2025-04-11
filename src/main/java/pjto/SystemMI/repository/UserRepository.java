package pjto.SystemMI.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;
import org.springframework.transaction.annotation.Transactional;
import pjto.SystemMI.model.Role;
import pjto.SystemMI.model.Status;
import pjto.SystemMI.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    @Query("SELECT u FROM User u WHERE " +
            "(:search IS NULL OR u.username LIKE CONCAT('%', :search, '%')) AND " +
            "(:role IS NULL OR u.role = :role)")
    Page<User> findUsers(@Param("search") String search, @Param("role") Role role, Pageable pageable);

    Optional<User> findById(@NonNull long id);

    Optional<User> findByEmail(@NonNull String email);
    @Query("SELECT u FROM User u WHERE u.role = :role")
    List<User> findAllByRole(@Param("role") Role role);


    @Query("select u.status from User u where u.id = ?1")
    Status getStatusById(long id);

    @Query("select u.id from User u where u.email = ?1")
    long getIdByEmail(String email);

    @Query("select u.id from User u where u.email = ?1")
    Long getIdByEmailExsist(String email);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    @Transactional
    @Modifying
    @Query("update User u set u.password = ?1 where u.id = ?2")
    int updatePasswordById(String password, Long id);

    @Transactional
    @Modifying
    @Query("update User u set u.password = ?1 where u.username = ?2")
    int updatePasswordByUsername(String password, String username);

    @Query("select u.password from User u where u.username = ?1")
    String getPasswordByUsername(String username);

    @Query("select u.username from User u where u.email = ?1")
    String getUsernameByEmail(String email);

    @Query("select u.email from User u where u.username = ?1")
    String getUserEmailByUsername(String username);

    @Query("select u.id from User u where u.phone = ?1")
    Long getIdByPhone(String phone);

    List<User> findByRole(Role role);

    @Query("select u.fullName from User u where u.username = ?1")
    String getFullNameByUsername(String username);
}