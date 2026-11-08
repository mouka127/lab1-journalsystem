package se.kth.journal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.kth.journal.entity.Encounter;

import java.util.List;

public interface EncounterRepository extends JpaRepository<Encounter, Integer> {
    List<Encounter> findByPatient_IdOrderByDateTimeDesc(int patientId);
}
