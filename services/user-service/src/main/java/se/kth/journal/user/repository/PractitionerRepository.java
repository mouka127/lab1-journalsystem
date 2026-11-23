package se.kth.journal.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.kth.journal.user.entity.Practitioner;
import se.kth.journal.user.entity.User;

import java.util.Optional;

public interface PractitionerRepository extends JpaRepository<Practitioner, Integer> {
    Optional<Practitioner> findByUser(User user);
}
