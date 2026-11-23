package se.kth.journal.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.kth.journal.user.entity.User;

public interface UserRepository extends JpaRepository<User, Integer> {
    User findByUsername(String username);
}
