package se.kth.journal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.kth.journal.entity.Practitioner;
import se.kth.journal.entity.User;

import java.util.Optional;

public interface PractitionerRepository extends JpaRepository<Practitioner, Integer> {
    Optional<Practitioner> findByUser(User user);
}
