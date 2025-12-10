package pp.jiger.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pp.jiger.entity.User;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);

    @Query("SELECT COUNT(s) FROM User u JOIN u.subscriptions s WHERE u.id = :userId")
    Long countSubscriptions(Long userId);

    @Query("SELECT COUNT(s) FROM User u JOIN u.subscribers s WHERE u.id = :userId")
    Long countSubscribers(Long userId);
}