package se.kth.journal.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.kth.journal.user.entity.Patient;
import se.kth.journal.user.entity.User;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Integer> {
    Optional<Patient> findByUser(User user);
}
